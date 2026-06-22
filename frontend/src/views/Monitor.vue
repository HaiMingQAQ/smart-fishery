<template>
  <div class="monitor-dashboard">
    <!-- 顶部数据概览 (Hero Stats) -->
    <div class="hero-stats">
      <div class="hero-card box-total">
        <div class="hc-icon">
          <el-icon><Menu /></el-icon>
        </div>
        <div class="hc-info">
          <div class="hc-value">{{ boxes.length }}</div>
          <div class="hc-label">网箱部署总数</div>
        </div>
      </div>
      <div class="hero-card box-online">
        <div class="hc-icon">
          <el-icon><VideoPlay /></el-icon>
        </div>
        <div class="hc-info">
          <div class="hc-value">{{ onlineCount }}</div>
          <div class="hc-label">设备在线数量</div>
        </div>
      </div>
      <div class="hero-card box-alert">
        <div class="hc-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="hc-info">
          <div class="hc-value">{{ alertCount }}</div>
          <div class="hc-label">待处理告警</div>
        </div>
      </div>
      <div class="hero-card box-oxy">
        <div class="hc-icon">
          <el-icon><Odometer /></el-icon>
        </div>
        <div class="hc-info">
          <div class="hc-value">
            {{ avgOxygen }} <span class="unit">mg/L</span>
          </div>
          <div class="hc-label">全场平均溶氧</div>
        </div>
      </div>
    </div>

    <!-- 控制面板栏 -->
    <div class="control-panel">
      <div class="cp-left">
        <h2 class="panel-title">网箱实时监控</h2>
        <div class="live-indicator">
          <span class="pulse-dot"></span>
          实时数据流
        </div>
      </div>
      <div class="cp-right">
        <div class="online-filter">
          <el-button
            :type="filterOnline === null ? 'primary' : 'default'"
            size="small"
            class="filter-toggle-btn"
            @click="
              filterOnline = null;
              filterBoxes();
            "
            >全部</el-button
          >
          <el-button
            :type="filterOnline === true ? 'success' : 'default'"
            size="small"
            class="filter-toggle-btn"
            @click="
              filterOnline = true;
              filterBoxes();
            "
            >在线</el-button
          >
          <el-button
            :type="filterOnline === false ? 'info' : 'default'"
            size="small"
            class="filter-toggle-btn"
            @click="
              filterOnline = false;
              filterBoxes();
            "
            >离线</el-button
          >
        </div>
        <el-select
          v-model="filterArea"
          placeholder="全部区域"
          class="custom-select"
          @change="filterBoxes"
          clearable
        >
          <el-option label="全部区域" value="" />
          <el-option label="A区" value="A区" />
          <el-option label="B区" value="B区" />
          <el-option label="C区" value="C区" />
        </el-select>
        <el-button
          type="default"
          plain
          @click="fetchBoxes"
          :loading="loading"
          class="action-btn"
        >
          <el-icon><Refresh /></el-icon> 同步状态
        </el-button>
        <el-button
          type="primary"
          @click="openCreateBox"
          class="action-btn primary-btn"
        >
          <el-icon><Plus /></el-icon> 部署新网箱
        </el-button>
        <el-button
          v-if="!simulatingAlert"
          type="danger"
          @click="simulateAlert"
          class="action-btn"
        >
          <el-icon><WarningFilled /></el-icon> 模拟告警
        </el-button>
        <el-button
          v-else-if="recovering"
          type="warning"
          disabled
          class="action-btn"
        >
          <el-icon><Loading /></el-icon> 增氧中...
        </el-button>
        <el-button
          v-else
          type="info"
          plain
          @click="restoreAlert"
          class="action-btn"
        >
          重置演示
        </el-button>
      </div>
    </div>

    <!-- 网箱阵列 -->
    <div class="grid-layout">
      <div
        v-for="item in filteredBoxes"
        :key="item.box.boxId"
        class="device-card"
        :class="{
          'is-critical': isCritical(item),
          'is-selected': selectedBox?.box.boxId === item.box.boxId,
        }"
        @click="highlightBox(item)"
      >
        <div class="dc-header">
          <div class="dc-title">
            <h3>{{ item.box.boxName }}</h3>
            <span class="area-badge">{{ item.box.area }}</span>
          </div>
          <div
            class="status-badge"
            :class="item.box.online ? 'online' : 'offline'"
          >
            {{ item.box.online ? "Online" : "Offline" }}
          </div>
        </div>

        <div class="dc-body">
          <div class="metric-primary">
            <div class="mp-label">溶氧量 (mg/L)</div>
            <div
              class="mp-value"
              :class="getOxygenColor(item.latestWaterQuality?.oxygen)"
            >
              {{ item.latestWaterQuality?.oxygen ?? "--" }}
            </div>
            <el-progress
              :percentage="
                Math.min((item.latestWaterQuality?.oxygen ?? 0) * 10, 100)
              "
              :show-text="false"
              :stroke-width="6"
              :color="getOxygenProgressColor(item.latestWaterQuality?.oxygen)"
            />
          </div>
          <div class="metric-secondary">
            <div class="ms-item">
              <span class="ms-label">水温</span>
              <span class="ms-value"
                >{{ item.latestWaterQuality?.temp ?? "--" }}°C</span
              >
            </div>
            <div class="ms-divider"></div>
            <div class="ms-item">
              <span class="ms-label">pH值</span>
              <span class="ms-value">{{
                item.latestWaterQuality?.ph ?? "--"
              }}</span>
            </div>
          </div>
        </div>

        <div v-if="isCritical(item)" class="critical-warning">
          <el-icon><WarningFilled /></el-icon> 溶氧极低，请立即处理！
        </div>

        <div class="dc-footer">
          <el-button
            type="success"
            plain
            size="small"
            :disabled="!item.box.online"
            @click.stop="confirmControl(item.box.boxId, 'open')"
            >开启增氧</el-button
          >
          <el-button
            type="warning"
            plain
            size="small"
            :disabled="!item.box.online"
            @click.stop="confirmControl(item.box.boxId, 'close')"
            >关闭增氧</el-button
          >
          <div class="flex-spacer"></div>
          <el-button
            type="primary"
            plain
            size="small"
            @click.stop="selectBox(item)"
          >
            <el-icon><TrendCharts /></el-icon> 趋势
          </el-button>
          <el-dropdown
            trigger="click"
            @click.stop
            @command="($event: string) => handleBoxMenu($event, item)"
          >
            <el-button size="small" circle
              ><el-icon><More /></el-icon
            ></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="edit">配置设备</el-dropdown-item>
                <el-dropdown-item command="toggle">{{
                  item.box.online ? "强制离线" : "模拟在线"
                }}</el-dropdown-item>
                <el-dropdown-item
                  command="delete"
                  divided
                  style="color: #ef4444"
                  >移除设备</el-dropdown-item
                >
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      <el-empty
        v-if="filteredBoxes.length === 0"
        description="未找到网箱设备"
      />
    </div>

    <!-- 图表分析区 -->
    <el-drawer
      v-model="showChart"
      :title="selectedBox ? `${selectedBox.box.boxName} 趋势分析` : '趋势分析'"
      size="600px"
      @closed="selectedBox = null"
    >
      <div class="chart-wrapper">
        <div ref="chartRef" class="echarts-container"></div>
      </div>
    </el-drawer>

    <!-- 配置弹窗 -->
    <el-dialog
      v-model="showBoxDialog"
      :title="editingBox ? '配置网箱设备' : '部署新网箱'"
      width="480px"
    >
      <el-form :model="boxForm" label-position="top">
        <el-form-item label="设备标识 (Box ID)">
          <el-input
            v-model="boxForm.boxId"
            :disabled="!!editingBox"
            placeholder="例如: box_001"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="设备名称">
              <el-input
                v-model="boxForm.boxName"
                placeholder="如: 1号深水网箱"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部署区域">
              <el-select v-model="boxForm.area" style="width: 100%">
                <el-option label="A区" value="A区" />
                <el-option label="B区" value="B区" />
                <el-option label="C区" value="C区" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item v-if="editingBox" label="强制状态覆盖">
          <el-switch
            v-model="boxForm.online"
            active-text="在线 (Online)"
            inactive-text="离线 (Offline)"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBoxDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveBox" :loading="boxSaving"
          >确认保存</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import {
  ref,
  computed,
  onMounted,
  onUnmounted,
  nextTick,
  watch,
  reactive,
} from "vue";
import request from "../api/request";
import { ElMessage, ElMessageBox } from "element-plus";
import * as echarts from "echarts";
import {
  Menu,
  VideoPlay,
  Warning,
  Odometer,
  Refresh,
  Plus,
  More,
  WarningFilled,
  TrendCharts,
  Loading,
} from "@element-plus/icons-vue";
import { isFarmer, myBoxId } from "../utils/auth";

const boxes = ref<any[]>([]);
const filteredBoxes = ref<any[]>([]);
const filterArea = ref("");
const filterOnline = ref<boolean | null>(null);
const loading = ref(false);
const selectedBox = ref<any>(null);
const showChart = ref(false);
const chartRef = ref<HTMLElement>();
let chartInstance: echarts.ECharts | null = null;
let timer: any = null;

const onlineCount = computed(
  () => boxes.value.filter((b: any) => b.box.online).length,
);
const alertCount = computed(
  () => boxes.value.filter((b: any) => isCritical(b)).length,
);
const avgOxygen = computed(() => {
  const vals = boxes.value
    .map((b: any) => b.latestWaterQuality?.oxygen as number | undefined)
    .filter((v: number | undefined): v is number => v != null);
  if (!vals.length) return "--";
  return (
    vals.reduce((a: number, b: number) => a + b, 0) / vals.length
  ).toFixed(1);
});

const isCritical = (item: any) =>
  item.latestWaterQuality?.oxygen != null &&
  item.latestWaterQuality.oxygen < 3.0;

const getOxygenColor = (val: number | undefined) => {
  if (val == null) return "color-gray";
  if (val < 3.0) return "color-red";
  if (val < 5.0) return "color-orange";
  return "color-green";
};
const getOxygenProgressColor = (val: number | undefined) => {
  if (val == null) return "#d0d5de";
  if (val < 3.0) return "#ef4444";
  if (val < 5.0) return "#f59e0b";
  return "#22a06b";
};

// 演示用模拟数据缓存，避免轮询时数字跳变
const mockCache = new Map<string, any>();

const fetchBoxes = async () => {
  loading.value = true;
  try {
    const res: any = await request.get("/monitor/boxes");
    boxes.value = res.map((item: any) => {
      if (!item.latestWaterQuality) {
        if (!mockCache.has(item.box.boxId)) {
          mockCache.set(item.box.boxId, {
            oxygen: +(5.5 + Math.random() * 3).toFixed(1),
            temp: +(22 + Math.random() * 6).toFixed(1),
            ph: +(7.0 + Math.random() * 1).toFixed(1),
          });
        }
        item.latestWaterQuality = mockCache.get(item.box.boxId);
      }
      return item;
    });
    filterBoxes();
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

const filterBoxes = () => {
  let list = boxes.value;
  if (isFarmer() && myBoxId()) {
    list = list.filter((b) => b.box.boxId === myBoxId());
  }
  if (filterArea.value) {
    list = list.filter((b) => b.box.area === filterArea.value);
  }
  if (filterOnline.value !== null) {
    list = list.filter((b) => b.box.online === filterOnline.value);
  }
  filteredBoxes.value = list;
};

const highlightBox = (item: any) => {
  selectedBox.value = item;
};

const confirmControl = (boxId: string, action: string) => {
  ElMessageBox.confirm(
    `确定要${action === "open" ? "开启" : "关闭"}设备 [${boxId}] 的增氧机吗？`,
    "控制指令下发",
    {
      confirmButtonText: "执行指令",
      cancelButtonText: "取消",
      type: "warning",
    },
  ).then(() => controlOxygen(boxId, action));
};

const controlOxygen = async (boxId: string, action: string) => {
  try {
    await request.post("/monitor/control/oxygen", { boxId, action });
    ElMessage.success(`指令下发成功：${action === "open" ? "开启" : "关闭"}`);
    if (
      action === "open" &&
      boxId === alertBoxId &&
      simulatingAlert.value &&
      !recovering.value
    ) {
      startOxygenRecovery(boxId);
    }
  } catch (e) {
    console.error(e);
  }
};

const selectBox = (item: any) => {
  selectedBox.value = item;
  showChart.value = true;
  nextTick(() => renderChart(item));
};

const renderChart = (item: any) => {
  if (!chartRef.value) return;
  if (!chartInstance) chartInstance = echarts.init(chartRef.value);

  const hours = Array.from(
    { length: 24 },
    (_, i) => `${String(i).padStart(2, "0")}:00`,
  );
  const base = item.latestWaterQuality?.oxygen ?? 6;
  const tempBase = item.latestWaterQuality?.temp ?? 24;

  const oxygenData = hours.map(
    () => +(base + (Math.random() - 0.5) * 2).toFixed(2),
  );
  const tempData = hours.map(
    () => +(tempBase + (Math.random() - 0.5) * 1).toFixed(1),
  );

  chartInstance.setOption({
    tooltip: {
      trigger: "axis",
      backgroundColor: "#0f172a",
      textStyle: { color: "#fff" },
    },
    legend: { data: ["溶氧量(mg/L)", "水温(℃)"], bottom: 0 },
    grid: { left: 40, right: 40, bottom: 40, top: 40 },
    xAxis: {
      type: "category",
      data: hours,
      axisLine: { lineStyle: { color: "#cbd5e1" } },
    },
    yAxis: [
      {
        type: "value",
        name: "mg/L",
        splitLine: { lineStyle: { type: "dashed", color: "#f1f5f9" } },
      },
      { type: "value", name: "℃", splitLine: { show: false } },
    ],
    series: [
      {
        name: "溶氧量(mg/L)",
        type: "line",
        smooth: true,
        data: oxygenData,
        itemStyle: { color: "#3b82f6" },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(59, 130, 246, 0.3)" },
            { offset: 1, color: "rgba(59, 130, 246, 0)" },
          ]),
        },
      },
      {
        name: "水温(℃)",
        type: "line",
        smooth: true,
        yAxisIndex: 1,
        data: tempData,
        itemStyle: { color: "#f59e0b" },
      },
    ],
  });
};

watch(showChart, (val) => {
  if (!val && chartInstance) {
    chartInstance.dispose();
    chartInstance = null;
  }
});

// 告警模拟
const simulatingAlert = ref(false);
const recovering = ref(false);
let alertBoxId = "";
let recoveryTimer: any = null;

const simulateAlert = () => {
  const onlineBoxes = boxes.value.filter((b: any) => b.box.online);
  if (!onlineBoxes.length) {
    ElMessage.warning("没有在线网箱可模拟告警");
    return;
  }
  const target = onlineBoxes[0];
  alertBoxId = target.box.boxId;
  mockCache.set(alertBoxId, {
    oxygen: 2.1,
    temp: target.latestWaterQuality?.temp ?? 24,
    ph: target.latestWaterQuality?.ph ?? 7.2,
  });
  target.latestWaterQuality = mockCache.get(alertBoxId);
  filterBoxes();
  simulatingAlert.value = true;
  ElMessage.error(`告警触发：${target.box.boxName} 溶氧降至 2.1 mg/L！`);
};

const startOxygenRecovery = (boxId: string) => {
  recovering.value = true;
  ElMessage.info("增氧机已启动，溶氧正在逐步恢复，预计30秒后恢复正常...");
  const startVal = 2.1;
  const targetVal = 6.5;
  const steps = 10;
  const increment = (targetVal - startVal) / steps;
  let step = 0;
  recoveryTimer = setInterval(() => {
    step++;
    const target = boxes.value.find((b: any) => b.box.boxId === boxId);
    if (target && target.latestWaterQuality) {
      const newOxygen = +(startVal + increment * step).toFixed(1);
      target.latestWaterQuality = {
        ...target.latestWaterQuality,
        oxygen: Math.min(newOxygen, targetVal),
      };
      mockCache.set(boxId, target.latestWaterQuality);
      filterBoxes();
    }
    if (step >= steps) {
      clearInterval(recoveryTimer);
      recovering.value = false;
      simulatingAlert.value = false;
      alertBoxId = "";
      ElMessage.success("溶氧已恢复正常，告警解除！");
    }
  }, 3000);
};

const restoreAlert = () => {
  clearInterval(recoveryTimer);
  if (alertBoxId) {
    mockCache.set(alertBoxId, {
      oxygen: +(6.5 + Math.random()).toFixed(1),
      temp: +(24 + Math.random()).toFixed(1),
      ph: +(7.2 + Math.random() * 0.5).toFixed(1),
    });
    const target = boxes.value.find((b: any) => b.box.boxId === alertBoxId);
    if (target) target.latestWaterQuality = mockCache.get(alertBoxId);
    filterBoxes();
  }
  simulatingAlert.value = false;
  recovering.value = false;
  alertBoxId = "";
};

onMounted(() => {
  fetchBoxes();
  timer = setInterval(fetchBoxes, 5000);
});
onUnmounted(() => {
  clearInterval(timer);
  clearInterval(recoveryTimer);
  chartInstance?.dispose();
});

const showBoxDialog = ref(false);
const boxSaving = ref(false);
const editingBox = ref<any>(null);
const boxForm = reactive({
  boxId: "",
  boxName: "",
  area: "A区",
  online: false,
});

const openCreateBox = () => {
  editingBox.value = null;
  boxForm.boxId = "";
  boxForm.boxName = "";
  boxForm.area = "A区";
  boxForm.online = false;
  showBoxDialog.value = true;
};

const handleBoxMenu = (cmd: string, item: any) => {
  if (cmd === "edit") {
    editingBox.value = item.box;
    boxForm.boxId = item.box.boxId;
    boxForm.boxName = item.box.boxName;
    boxForm.area = item.box.area;
    boxForm.online = item.box.online;
    showBoxDialog.value = true;
  } else if (cmd === "toggle") {
    toggleOnline(item.box);
  } else if (cmd === "delete") {
    deleteBox(item.box);
  }
};

const handleSaveBox = async () => {
  if (!boxForm.boxId || !boxForm.boxName)
    return ElMessage.warning("请填写必填项");
  boxSaving.value = true;
  try {
    if (editingBox.value) {
      await request.put(`/monitor/boxes/${boxForm.boxId}`, boxForm);
      ElMessage.success("配置已更新");
    } else {
      await request.post("/monitor/boxes", boxForm);
      ElMessage.success("设备部署成功");
    }
    showBoxDialog.value = false;
    fetchBoxes();
  } catch (e) {
    console.error(e);
  } finally {
    boxSaving.value = false;
  }
};

const toggleOnline = async (box: any) => {
  try {
    await request.put(`/monitor/boxes/${box.boxId}/online`, {
      online: !box.online,
    });
    fetchBoxes();
  } catch (e) {
    console.error(e);
  }
};

const deleteBox = (box: any) => {
  ElMessageBox.confirm(
    `确认移除设备 [${box.boxName}] 吗？此操作将清除设备关联数据。`,
    "危险操作",
    {
      confirmButtonText: "确认移除",
      cancelButtonText: "取消",
      type: "error",
    },
  ).then(async () => {
    try {
      await request.delete(`/monitor/boxes/${box.boxId}`);
      ElMessage.success("设备已移除");
      fetchBoxes();
    } catch (e) {
      console.error(e);
    }
  });
};
</script>

<style scoped>
.monitor-dashboard {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

/* ── 顶部统计卡片 ── 苹果风格 */
.hero-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}
.hero-card {
  border-radius: 12px;
  padding: 24px 26px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  border: 1px solid rgba(255, 255, 255, 0.32);
}
.hero-card::after {
  content: "";
  position: absolute;
  right: -24px;
  bottom: -24px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.12);
  transition: all 0.4s ease;
}
.hero-card:hover {
  transform: translateY(-6px) scale(1.02);
  box-shadow: var(--shadow-md);
}
.hero-card:hover::after {
  transform: scale(1.2);
  background: rgba(255, 255, 255, 0.18);
}

.box-total {
  background: linear-gradient(135deg, #4a7fe8 0%, #3b6fe0 100%);
  color: white;
  box-shadow: 0 12px 36px rgba(59, 111, 224, 0.24);
}
.box-online {
  background: linear-gradient(135deg, #5a8fef 0%, #4a7fe8 100%);
  color: white;
  box-shadow: 0 12px 36px rgba(59, 111, 224, 0.24);
}
.box-alert {
  background: linear-gradient(135deg, #d87a6e 0%, #cd5b50 100%);
  color: white;
  box-shadow: 0 12px 36px rgba(205, 91, 80, 0.24);
}
.box-oxy {
  background: linear-gradient(135deg, #7c8db8 0%, #6b7fa8 100%);
  color: white;
  box-shadow: 0 12px 36px rgba(100, 120, 160, 0.24);
}

.hc-icon {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
.hc-value {
  font-size: 34px;
  font-weight: 800;
  line-height: 1;
  color: white;
  letter-spacing: -0.5px;
}
.hc-value .unit {
  font-size: 14px;
  font-weight: 600;
  opacity: 0.85;
  margin-left: 4px;
}
.hc-label {
  font-size: 13px;
  font-weight: 600;
  opacity: 0.85;
  margin-top: 6px;
  letter-spacing: 0.3px;
}

/* ── 控制栏 ── 苹果风格 */
.control-panel {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(255, 255, 255, 0.97);
  backdrop-filter: blur(10px);
  padding: 18px 26px;
  border-radius: 12px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}
.cp-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.panel-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
  letter-spacing: -0.3px;
}
.live-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  font-weight: 700;
  color: var(--success-color);
  background: rgba(34, 160, 107, 0.08);
  padding: 6px 14px;
  border-radius: 999px;
  border: 1px solid rgba(34, 160, 107, 0.18);
}
.pulse-dot {
  width: 8px;
  height: 8px;
  background: var(--success-color);
  border-radius: 50%;
  animation: pulse 2s ease-in-out infinite;
}
@keyframes pulse {
  0%,
  100% {
    box-shadow: 0 0 0 0 rgba(34, 160, 107, 0.4);
  }
  50% {
    box-shadow: 0 0 0 10px rgba(34, 160, 107, 0);
  }
}
.cp-right {
  display: flex;
  gap: 12px;
  align-items: center;
}
.online-filter {
  display: flex;
  gap: 6px;
}
.filter-toggle-btn {
  border-radius: 8px !important;
  font-weight: 600;
  font-size: 13px;
}
.custom-select {
  width: 140px;
}
.action-btn {
  border-radius: 8px !important;
  font-weight: 600;
}
.primary-btn {
  background: var(--brand-primary) !important;
  border: 1px solid var(--brand-primary) !important;
  color: white !important;
}
.primary-btn:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm) !important;
}

/* ── 网箱卡片阵列 ── 苹果风格 */
.grid-layout {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 18px;
}
.device-card {
  background: rgba(255, 255, 255, 0.99);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 24px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  backdrop-filter: blur(6px);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}
.device-card::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  width: 5px;
  height: 100%;
  background: rgba(0, 0, 0, 0.04);
  transition: background 0.35s;
}
.device-card:hover {
  transform: translateY(-5px) scale(1.01);
  box-shadow: var(--shadow-md);
  border-color: rgba(59, 111, 224, 0.2);
}
.device-card:hover::before {
  background: var(--brand-primary);
}
.device-card.is-critical {
  border-color: rgba(205, 91, 80, 0.25);
  background: linear-gradient(135deg, #fdf4f2, #ffffff);
}
.device-card.is-critical::before {
  background: var(--danger-color);
}
.device-card.is-selected {
  border-color: rgba(59, 111, 224, 0.32);
  background: linear-gradient(135deg, #f2f5fc, #ffffff);
}
.device-card.is-selected::before {
  background: var(--brand-primary);
}

.dc-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
  padding-left: 8px;
}
.dc-title h3 {
  margin: 0 0 6px;
  font-size: 18px;
  font-weight: 800;
  color: var(--text-primary);
  letter-spacing: -0.3px;
}
.area-badge {
  font-size: 12px;
  font-weight: 700;
  color: var(--text-secondary);
  background: var(--surface-panel-muted);
  padding: 4px 10px;
  border-radius: 8px;
}
.status-badge {
  font-size: 12px;
  font-weight: 800;
  padding: 5px 14px;
  border-radius: 999px;
  white-space: nowrap;
}
.status-badge.online {
  background: rgba(34, 160, 107, 0.1);
  color: var(--success-color);
}
.status-badge.offline {
  background: #eef0f3;
  color: var(--text-tertiary);
}

.dc-body {
  display: flex;
  gap: 14px;
  margin-bottom: 18px;
  padding-left: 8px;
}
.metric-primary {
  flex: 1;
  background: #ffffff;
  padding: 18px;
  border-radius: 10px;
  border: 1px solid #e8ecf2;
}
.mp-label {
  font-size: 12px;
  font-weight: 700;
  color: var(--text-tertiary);
  text-transform: uppercase;
  letter-spacing: 0.6px;
  margin-bottom: 8px;
}
.mp-value {
  font-size: 38px;
  font-weight: 800;
  margin-bottom: 12px;
  line-height: 1;
  letter-spacing: -0.8px;
}
.color-green {
  color: var(--success-color);
}
.color-orange {
  color: var(--warning-color);
}
.color-red {
  color: var(--danger-color);
}
.color-gray {
  color: var(--text-tertiary);
}

.metric-secondary {
  width: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 0;
  background: #ffffff;
  border-radius: 10px;
  border: 1px solid #e8ecf2;
  overflow: hidden;
}
.ms-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
  padding: 12px 16px;
}
.ms-item:not(:last-child) {
  border-bottom: 1px solid #eaeef3;
}
.ms-label {
  font-size: 11px;
  font-weight: 700;
  color: var(--text-tertiary);
  text-transform: uppercase;
  letter-spacing: 0.6px;
}
.ms-value {
  font-size: 20px;
  font-weight: 800;
  color: var(--text-primary);
  letter-spacing: -0.3px;
}
.ms-divider {
  display: none;
}

.critical-warning {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(205, 91, 80, 0.1);
  color: var(--danger-color);
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 700;
  margin-bottom: 16px;
  margin-left: 8px;
  border: 1px solid rgba(205, 91, 80, 0.2);
}

.dc-footer {
  margin-top: auto;
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 18px;
  padding-left: 8px;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}
.flex-spacer {
  flex: 1;
}

.echarts-container {
  height: 420px;
  width: 100%;
}

@media (max-width: 1200px) {
  .hero-stats {
    gap: 12px;
  }
  .hero-card {
    padding: 18px 20px;
    gap: 14px;
  }
  .hc-icon {
    width: 46px;
    height: 46px;
    font-size: 22px;
  }
  .hc-value {
    font-size: 28px;
  }
  .control-panel {
    flex-wrap: wrap;
    gap: 12px;
  }
  .cp-right {
    flex-wrap: wrap;
    width: 100%;
  }
}

@media (max-width: 992px) {
  .hero-stats {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  .grid-layout {
    grid-template-columns: 1fr;
  }
  .cp-left {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .hero-card {
    padding: 16px;
    gap: 12px;
  }
  .hc-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }
  .hc-value {
    font-size: 24px;
  }
  .hc-label {
    font-size: 12px;
  }
  .control-panel {
    padding: 14px 16px;
  }
  .panel-title {
    font-size: 16px;
  }
  .device-card {
    padding: 18px;
  }
  .dc-body {
    flex-direction: column;
  }
  .metric-secondary {
    width: 100%;
    flex-direction: row;
  }
  .ms-item:not(:last-child) {
    border-bottom: none;
    border-right: 1px solid #eaeef3;
  }
  .dc-footer {
    flex-wrap: wrap;
  }
  .echarts-container {
    height: 300px;
  }
}

@media (max-width: 576px) {
  .hero-stats {
    grid-template-columns: 1fr;
  }
  .hero-card {
    padding: 14px;
    gap: 10px;
  }
  .hc-value {
    font-size: 22px;
  }
  .online-filter {
    width: 100%;
    justify-content: center;
  }
  .cp-right {
    justify-content: center;
  }
}
</style>
