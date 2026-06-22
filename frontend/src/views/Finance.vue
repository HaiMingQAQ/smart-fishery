<template>
  <div class="finance-page">
    <!-- 核心指标 -->
    <div class="stats-row">
      <div class="stat-card cost">
        <div class="sc-icon-wrap">
          <el-icon><Coin /></el-icon>
        </div>
        <div class="sc-body">
          <div class="sc-val">¥{{ formatNum(summary.totalCost) }}</div>
          <div class="sc-label">总成本</div>
        </div>
      </div>
      <div class="stat-card revenue">
        <div class="sc-icon-wrap">
          <el-icon><Money /></el-icon>
        </div>
        <div class="sc-body">
          <div class="sc-val">¥{{ formatNum(summary.totalRevenue) }}</div>
          <div class="sc-label">总收入</div>
        </div>
      </div>
      <div
        class="stat-card profit"
        :class="summary.profit >= 0 ? 'positive' : 'negative'"
      >
        <div class="sc-icon-wrap">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="sc-body">
          <div class="sc-val">¥{{ formatNum(summary.profit) }}</div>
          <div class="sc-label">净利润</div>
        </div>
      </div>
      <div class="stat-card rate">
        <div class="sc-icon-wrap">
          <el-icon><DataAnalysis /></el-icon>
        </div>
        <div class="sc-body">
          <div class="sc-val">{{ summary.profitRate }}%</div>
          <div class="sc-label">利润率</div>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-row">
      <div class="chart-card">
        <h3 class="cc-title">
          <el-icon><PieChart /></el-icon> 成本构成
        </h3>
        <div ref="pieRef" class="cc-body"></div>
      </div>
      <div class="chart-card">
        <h3 class="cc-title">
          <el-icon><DataLine /></el-icon> 月度收支趋势
        </h3>
        <div ref="lineRef" class="cc-body"></div>
      </div>
    </div>

    <!-- 操作区 -->
    <div class="tab-row">
      <el-tabs v-model="activeTab" class="fin-tabs">
        <!-- 成本明细 -->
        <el-tab-pane label="成本明细" name="cost">
          <div class="table-toolbar">
            <div class="tb-filters">
              <el-select
                v-model="costFilter.category"
                placeholder="费用类型"
                clearable
                size="small"
                style="width: 120px"
              >
                <el-option
                  v-for="c in categories"
                  :key="c"
                  :label="c"
                  :value="c"
                />
              </el-select>
              <el-date-picker
                v-model="costFilter.dateRange"
                type="daterange"
                range-separator="~"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                size="small"
                value-format="YYYY-MM-DD"
              />
            </div>
            <el-button
              type="primary"
              size="small"
              @click="showCostDialog = true"
            >
              <el-icon><Plus /></el-icon> 新增成本
            </el-button>
          </div>
          <el-table :data="filteredCosts" class="fin-table" stripe>
            <el-table-column prop="recordDate" label="日期" width="120" />
            <el-table-column prop="boxId" label="网箱" width="100">
              <template #default="{ row }">{{ row.boxId || "—" }}</template>
            </el-table-column>
            <el-table-column prop="category" label="类型" width="100">
              <template #default="{ row }">
                <el-tag
                  :type="catTagType(row.category)"
                  size="small"
                  disable-transitions
                  >{{ row.category }}</el-tag
                >
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" width="130">
              <template #default="{ row }">
                <span class="money-text cost-color"
                  >¥{{ Number(row.amount).toLocaleString() }}</span
                >
              </template>
            </el-table-column>
            <el-table-column
              prop="remark"
              label="备注"
              min-width="160"
              show-overflow-tooltip
            />
            <el-table-column label="操作" width="70" align="center">
              <template #default="{ row }">
                <el-button
                  text
                  type="danger"
                  size="small"
                  @click="deleteCost(row.costId)"
                  >删除</el-button
                >
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 出栏收入 -->
        <el-tab-pane label="出栏收入" name="revenue">
          <div class="table-toolbar">
            <div class="tb-filters">
              <el-date-picker
                v-model="revenueFilter.dateRange"
                type="daterange"
                range-separator="~"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                size="small"
                value-format="YYYY-MM-DD"
              />
            </div>
            <el-button
              type="primary"
              size="small"
              @click="showRevenueDialog = true"
            >
              <el-icon><Plus /></el-icon> 新增收入
            </el-button>
          </div>
          <el-table :data="filteredRevenues" class="fin-table" stripe>
            <el-table-column prop="recordDate" label="日期" width="120" />
            <el-table-column prop="boxId" label="网箱" width="100" />
            <el-table-column prop="fishCount" label="数量(尾)" width="100" />
            <el-table-column prop="weightKg" label="重量(kg)" width="100" />
            <el-table-column prop="unitPrice" label="单价(元/kg)" width="120" />
            <el-table-column prop="totalAmount" label="总收入" width="130">
              <template #default="{ row }">
                <span class="money-text revenue-color"
                  >¥{{ Number(row.totalAmount).toLocaleString() }}</span
                >
              </template>
            </el-table-column>
            <el-table-column label="操作" width="70" align="center">
              <template #default="{ row }">
                <el-button
                  text
                  type="danger"
                  size="small"
                  @click="deleteRevenue(row.revenueId)"
                  >删除</el-button
                >
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 新增成本弹窗 -->
    <el-dialog
      v-model="showCostDialog"
      title="新增成本记录"
      width="480px"
      destroy-on-close
    >
      <el-form :model="costForm" label-width="80px">
        <el-form-item label="网箱">
          <el-select
            v-model="costForm.boxId"
            placeholder="选择网箱（可留空）"
            clearable
          >
            <el-option v-for="b in boxes" :key="b" :label="b" :value="b" />
          </el-select>
        </el-form-item>
        <el-form-item label="费用类型">
          <el-select v-model="costForm.category" placeholder="选择类型">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="金额(元)">
          <el-input-number
            v-model="costForm.amount"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="costForm.recordDate"
            type="date"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="costForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCostDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCost">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增收入弹窗 -->
    <el-dialog
      v-model="showRevenueDialog"
      title="新增出栏收入"
      width="480px"
      destroy-on-close
    >
      <el-form :model="revenueForm" label-width="80px">
        <el-form-item label="网箱">
          <el-select v-model="revenueForm.boxId" placeholder="选择网箱">
            <el-option v-for="b in boxes" :key="b" :label="b" :value="b" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量(尾)">
          <el-input-number
            v-model="revenueForm.fishCount"
            :min="0"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="重量(kg)">
          <el-input-number
            v-model="revenueForm.weightKg"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="单价(元/kg)">
          <el-input-number
            v-model="revenueForm.unitPrice"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="总金额">
          <el-input-number
            :model-value="revenueTotal"
            disabled
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="revenueForm.recordDate"
            type="date"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRevenueDialog = false">取消</el-button>
        <el-button type="primary" @click="submitRevenue">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, watch, onUnmounted } from "vue";
import request from "../api/request";
import * as echarts from "echarts";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Coin,
  Money,
  TrendCharts,
  DataAnalysis,
  PieChart,
  DataLine,
  Plus,
} from "@element-plus/icons-vue";

const activeTab = ref("cost");
const costList = ref<any[]>([]);
const revenueList = ref<any[]>([]);
const summary = ref<any>({
  totalCost: 0,
  totalRevenue: 0,
  profit: 0,
  profitRate: 0,
  costByCategory: {},
  monthlyData: {},
});
const boxes = ref<string[]>([]);
const categories = ["饲料", "鱼苗", "水电", "人工", "设备", "其他"];

// 筛选
const costFilter = ref<any>({ category: "", dateRange: null });
const revenueFilter = ref<any>({ dateRange: null });

const filteredCosts = computed(() => {
  let list = costList.value;
  if (costFilter.value.category)
    list = list.filter((r: any) => r.category === costFilter.value.category);
  if (costFilter.value.dateRange?.length === 2) {
    list = list.filter(
      (r: any) =>
        r.recordDate >= costFilter.value.dateRange[0] &&
        r.recordDate <= costFilter.value.dateRange[1],
    );
  }
  return list;
});
const filteredRevenues = computed(() => {
  let list = revenueList.value;
  if (revenueFilter.value.dateRange?.length === 2) {
    list = list.filter(
      (r: any) =>
        r.recordDate >= revenueFilter.value.dateRange[0] &&
        r.recordDate <= revenueFilter.value.dateRange[1],
    );
  }
  return list;
});

// 弹窗
const showCostDialog = ref(false);
const showRevenueDialog = ref(false);
const costForm = ref<any>({
  boxId: "",
  category: "",
  amount: 0,
  recordDate: "",
  remark: "",
});
const revenueForm = ref<any>({
  boxId: "",
  fishCount: 0,
  weightKg: 0,
  unitPrice: 0,
  recordDate: "",
});
const revenueTotal = computed(() =>
  (
    (revenueForm.value.weightKg || 0) * (revenueForm.value.unitPrice || 0)
  ).toFixed(2),
);

const formatNum = (n: number) =>
  Number(n || 0).toLocaleString("zh-CN", {
    minimumFractionDigits: 0,
    maximumFractionDigits: 0,
  });
const catTagType = (cat: string) => {
  const map: Record<string, string> = {
    饲料: "primary",
    鱼苗: "success",
    水电: "warning",
    人工: "info",
    设备: "danger",
    其他: "",
  };
  return (map[cat] || "") as any;
};

// ECharts
const pieRef = ref<HTMLElement>();
const lineRef = ref<HTMLElement>();
const charts: echarts.ECharts[] = [];

const catColors: Record<string, string> = {
  饲料: "#3b6fe0",
  鱼苗: "#22a06b",
  水电: "#d4853b",
  人工: "#8b5cf6",
  设备: "#cd5b50",
  其他: "#64748b",
};

const initCharts = () => {
  charts.forEach((c) => {
    try {
      c.dispose();
    } catch {}
  });
  charts.length = 0;

  try {
    if (pieRef.value && pieRef.value.offsetWidth > 0) {
      const c1 = echarts.init(pieRef.value);
      charts.push(c1);
      const catData = Object.entries(summary.value.costByCategory || {}).map(
        ([name, val]) => ({
          name,
          value: Number(val) || 0,
        }),
      );
      c1.setOption({
        tooltip: { trigger: "item", formatter: "{b}: ¥{c} ({d}%)" },
        legend: { bottom: 0, textStyle: { fontSize: 12 } },
        color: Object.values(catColors),
        series: [
          {
            type: "pie",
            radius: ["40%", "68%"],
            center: ["50%", "44%"],
            label: { show: true, formatter: "{b}\n¥{c}", fontSize: 12 },
            data: catData,
          },
        ],
      });
    }
  } catch (e) {
    console.warn("pie chart init error:", e);
  }

  try {
    if (lineRef.value && lineRef.value.offsetWidth > 0) {
      const c2 = echarts.init(lineRef.value);
      charts.push(c2);
      const months = Object.keys(summary.value.monthlyData || {}).sort();
      const costData = months.map((m) =>
        Number(summary.value.monthlyData[m]?.cost || 0),
      );
      const revData = months.map((m) =>
        Number(summary.value.monthlyData[m]?.revenue || 0),
      );
      const profitData = months.map((m, i) => revData[i] - costData[i]);
      c2.setOption({
        tooltip: { trigger: "axis" },
        legend: { bottom: 0, textStyle: { fontSize: 12 } },
        grid: { left: 60, right: 20, top: 20, bottom: 40 },
        xAxis: { type: "category", data: months },
        yAxis: {
          type: "value",
          name: "元",
          splitLine: { lineStyle: { type: "dashed", color: "#f1f5f9" } },
        },
        series: [
          {
            name: "收入",
            type: "bar",
            data: revData,
            itemStyle: { color: "#22a06b", borderRadius: [4, 4, 0, 0] },
            barMaxWidth: 32,
          },
          {
            name: "成本",
            type: "bar",
            data: costData,
            itemStyle: { color: "#cd5b50", borderRadius: [4, 4, 0, 0] },
            barMaxWidth: 32,
          },
          {
            name: "利润",
            type: "line",
            data: profitData,
            smooth: true,
            itemStyle: { color: "#3b6fe0" },
            areaStyle: { color: "rgba(59,111,224,0.1)" },
          },
        ],
      });
    }
  } catch (e) {
    console.warn("line chart init error:", e);
  }
};

let resizeHandler: any = null;

// 模拟数据
const useMock = ref(false);
const mockCosts = [
  {
    costId: "mc1",
    boxId: "box001",
    category: "饲料",
    amount: 3100,
    remark: "网箱001饲料",
    recordDate: "2026-06-01",
  },
  {
    costId: "mc2",
    boxId: "box001",
    category: "设备",
    amount: 1500,
    remark: "增氧机维修",
    recordDate: "2026-06-03",
  },
  {
    costId: "mc3",
    boxId: "box001",
    category: "鱼苗",
    amount: 3000,
    remark: "A02批次鱼苗采购",
    recordDate: "2026-03-20",
  },
  {
    costId: "mc4",
    boxId: "box002",
    category: "饲料",
    amount: 2800,
    remark: "网箱002饲料",
    recordDate: "2026-06-02",
  },
  {
    costId: "mc5",
    boxId: "box003",
    category: "饲料",
    amount: 1800,
    remark: "网箱003饲料",
    recordDate: "2026-06-01",
  },
  {
    costId: "mc6",
    boxId: "box003",
    category: "水电",
    amount: 500,
    remark: "6月电费",
    recordDate: "2026-06-01",
  },
  {
    costId: "mc7",
    boxId: "box1",
    category: "饲料",
    amount: 2500,
    remark: "6月上旬饲料",
    recordDate: "2026-06-01",
  },
  {
    costId: "mc8",
    boxId: "box1",
    category: "水电",
    amount: 800,
    remark: "6月电费",
    recordDate: "2026-06-01",
  },
  {
    costId: "mc9",
    boxId: "box1",
    category: "人工",
    amount: 3000,
    remark: "6月养殖员工资",
    recordDate: "2026-06-01",
  },
  {
    costId: "mc10",
    boxId: null,
    category: "人工",
    amount: 5000,
    remark: "6月全场人工总成本",
    recordDate: "2026-06-01",
  },
  {
    costId: "mc11",
    boxId: null,
    category: "其他",
    amount: 1500,
    remark: "网箱日常维护耗材",
    recordDate: "2026-06-02",
  },
  {
    costId: "mc12",
    boxId: "box4",
    category: "饲料",
    amount: 1600,
    remark: "4号鱼缸饲料",
    recordDate: "2026-06-03",
  },
  {
    costId: "mc13",
    boxId: "box5",
    category: "饲料",
    amount: 1900,
    remark: "5号鱼缸饲料",
    recordDate: "2026-06-03",
  },
  {
    costId: "mc14",
    boxId: "box5",
    category: "水电",
    amount: 700,
    remark: "6月电费",
    recordDate: "2026-06-01",
  },
  {
    costId: "mc15",
    boxId: "box001",
    category: "饲料",
    amount: 3000,
    remark: "网箱001饲料",
    recordDate: "2026-05-15",
  },
  {
    costId: "mc16",
    boxId: "box002",
    category: "饲料",
    amount: 2600,
    remark: "网箱002饲料",
    recordDate: "2026-05-15",
  },
  {
    costId: "mc17",
    boxId: "box1",
    category: "饲料",
    amount: 2400,
    remark: "5月饲料",
    recordDate: "2026-05-10",
  },
  {
    costId: "mc18",
    boxId: "box1",
    category: "水电",
    amount: 750,
    remark: "5月电费",
    recordDate: "2026-05-31",
  },
];
const mockRevenues = [
  {
    revenueId: "mr1",
    boxId: "box2",
    fishCount: 80,
    weightKg: 350,
    unitPrice: 36,
    totalAmount: 12600,
    recordDate: "2026-05-28",
  },
  {
    revenueId: "mr2",
    boxId: "box3",
    fishCount: 50,
    weightKg: 220,
    unitPrice: 35,
    totalAmount: 7700,
    recordDate: "2026-05-28",
  },
  {
    revenueId: "mr3",
    boxId: "box002",
    fishCount: 40,
    weightKg: 180,
    unitPrice: 36,
    totalAmount: 6480,
    recordDate: "2026-06-01",
  },
  {
    revenueId: "mr4",
    boxId: "box003",
    fishCount: 40,
    weightKg: 180,
    unitPrice: 34,
    totalAmount: 6120,
    recordDate: "2026-06-03",
  },
  {
    revenueId: "mr5",
    boxId: "box1",
    fishCount: 60,
    weightKg: 260,
    unitPrice: 35.5,
    totalAmount: 9230,
    recordDate: "2026-06-05",
  },
];

const buildSummary = (costs: any[], revenues: any[]) => {
  const totalCost = costs.reduce((s, c) => s + Number(c.amount), 0);
  const totalRevenue = revenues.reduce((s, r) => s + Number(r.totalAmount), 0);
  const profit = totalRevenue - totalCost;
  const profitRate =
    totalCost > 0 ? Math.round((profit / totalCost) * 1000) / 10 : 0;
  const catMap: Record<string, number> = {};
  costs.forEach((c) => {
    catMap[c.category] = (catMap[c.category] || 0) + Number(c.amount);
  });
  const monthMap: Record<string, any> = {};
  costs.forEach((c) => {
    const m = c.recordDate.slice(0, 7);
    if (!monthMap[m]) monthMap[m] = {};
    monthMap[m].cost = (monthMap[m].cost || 0) + Number(c.amount);
  });
  revenues.forEach((r) => {
    const m = r.recordDate.slice(0, 7);
    if (!monthMap[m]) monthMap[m] = {};
    monthMap[m].revenue = (monthMap[m].revenue || 0) + Number(r.totalAmount);
  });
  return {
    totalCost,
    totalRevenue,
    profit,
    profitRate,
    costByCategory: catMap,
    monthlyData: monthMap,
  };
};

// 数据获取
const fetchAll = async () => {
  try {
    const costs: any = await request.get("/finance/cost/list");
    costList.value = Array.isArray(costs) ? costs : [];
  } catch {
    costList.value = [...mockCosts];
  }

  try {
    const revenues: any = await request.get("/finance/revenue/list");
    revenueList.value = Array.isArray(revenues) ? revenues : [];
  } catch {
    revenueList.value = [...mockRevenues];
  }

  try {
    const sum: any = await request.get("/finance/summary");
    summary.value = sum || {};
    useMock.value = false;
  } catch {
    summary.value = buildSummary(costList.value, revenueList.value);
    useMock.value = true;
  }

  // 提取网箱列表
  const boxSet = new Set<string>();
  [...costList.value, ...revenueList.value].forEach((r: any) => {
    if (r.boxId) boxSet.add(r.boxId);
  });
  boxes.value = Array.from(boxSet).sort();

  await nextTick();
  initCharts();
};

const submitCost = async () => {
  if (
    !costForm.value.category ||
    !costForm.value.amount ||
    !costForm.value.recordDate
  ) {
    ElMessage.warning("请填写完整信息");
    return;
  }
  if (useMock.value) {
    mockCosts.unshift({ ...costForm.value, costId: "mc" + Date.now() });
    costList.value = [...mockCosts];
    summary.value = buildSummary(mockCosts, mockRevenues);
  } else {
    await request.post("/finance/cost/add", costForm.value);
    await fetchAll();
  }
  ElMessage.success("添加成功");
  showCostDialog.value = false;
  costForm.value = {
    boxId: "",
    category: "",
    amount: 0,
    recordDate: "",
    remark: "",
  };
};

const submitRevenue = async () => {
  if (!revenueForm.value.boxId || !revenueForm.value.recordDate) {
    ElMessage.warning("请填写完整信息");
    return;
  }
  const form = { ...revenueForm.value, totalAmount: revenueTotal.value };
  if (useMock.value) {
    mockRevenues.unshift({ ...form, revenueId: "mr" + Date.now() });
    revenueList.value = [...mockRevenues];
    summary.value = buildSummary(mockCosts, mockRevenues);
  } else {
    await request.post("/finance/revenue/add", form);
    await fetchAll();
  }
  ElMessage.success("添加成功");
  showRevenueDialog.value = false;
  revenueForm.value = {
    boxId: "",
    fishCount: 0,
    weightKg: 0,
    unitPrice: 0,
    recordDate: "",
  };
};

const deleteCost = async (id: string) => {
  await ElMessageBox.confirm("确定删除该成本记录？", "提示", {
    type: "warning",
  });
  if (useMock.value) {
    const idx = mockCosts.findIndex((c) => c.costId === id);
    if (idx >= 0) mockCosts.splice(idx, 1);
    costList.value = [...mockCosts];
    summary.value = buildSummary(mockCosts, mockRevenues);
  } else {
    await request.delete(`/finance/cost/${id}`);
    await fetchAll();
  }
  ElMessage.success("已删除");
};

const deleteRevenue = async (id: string) => {
  await ElMessageBox.confirm("确定删除该收入记录？", "提示", {
    type: "warning",
  });
  if (useMock.value) {
    const idx = mockRevenues.findIndex((r) => r.revenueId === id);
    if (idx >= 0) mockRevenues.splice(idx, 1);
    revenueList.value = [...mockRevenues];
    summary.value = buildSummary(mockCosts, mockRevenues);
  } else {
    await request.delete(`/finance/revenue/${id}`);
    await fetchAll();
  }
  ElMessage.success("已删除");
};

onMounted(() => {
  fetchAll();
  resizeHandler = () => charts.forEach((c) => c.resize());
  window.addEventListener("resize", resizeHandler);
});
onUnmounted(() => {
  window.removeEventListener("resize", resizeHandler);
  charts.forEach((c) => c.dispose());
});
</script>

<style scoped>
.finance-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 核心指标 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.stat-card {
  background: rgba(255, 255, 255, 0.96);
  border-radius: 12px;
  padding: 20px 22px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  transition: transform 0.3s;
}
.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
}
.sc-icon-wrap {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  flex-shrink: 0;
}
.stat-card.cost .sc-icon-wrap {
  background: rgba(205, 91, 80, 0.1);
  color: #cd5b50;
}
.stat-card.revenue .sc-icon-wrap {
  background: rgba(34, 160, 107, 0.1);
  color: #22a06b;
}
.stat-card.profit.positive .sc-icon-wrap {
  background: rgba(59, 111, 224, 0.1);
  color: #3b6fe0;
}
.stat-card.profit.negative .sc-icon-wrap {
  background: rgba(205, 91, 80, 0.1);
  color: #cd5b50;
}
.stat-card.rate .sc-icon-wrap {
  background: rgba(139, 92, 246, 0.1);
  color: #8b5cf6;
}
.sc-val {
  font-size: 26px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1;
}
.sc-label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 600;
  margin-top: 4px;
}

/* 图表 */
.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.chart-card {
  background: rgba(255, 255, 255, 0.96);
  border-radius: 12px;
  padding: 20px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}
.cc-title {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
}
.cc-body {
  height: 280px;
}

/* 表格区 */
.tab-row {
  background: rgba(255, 255, 255, 0.96);
  border-radius: 12px;
  padding: 20px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}
.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}
.tb-filters {
  display: flex;
  gap: 10px;
  align-items: center;
}
.money-text {
  font-weight: 700;
  font-family: "SF Mono", "Monaco", monospace;
}
.cost-color {
  color: #cd5b50;
}
.revenue-color {
  color: #22a06b;
}

/* 响应式 */
@media (max-width: 992px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  .chart-row {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 768px) {
  .finance-page { gap: 12px; }
  .stats-row { grid-template-columns: 1fr 1fr; gap: 10px; }
  .stat-card { padding: 14px 16px; gap: 10px; }
  .sc-icon-wrap { width: 40px; height: 40px; font-size: 18px; }
  .sc-val { font-size: 20px; }
  .chart-card { padding: 14px; }
  .cc-body { height: 220px; }
  .tab-row { padding: 14px; }
  .table-toolbar { flex-direction: column; gap: 10px; align-items: stretch; }
  .tb-filters { flex-wrap: wrap; }
  .fin-table { font-size: 13px; }
  :deep(.el-dialog) { width: 92% !important; margin: 0 auto; }
  :deep(.el-table) { font-size: 12px; }
}
@media (max-width: 480px) {
  .stats-row { grid-template-columns: 1fr; }
  .sc-val { font-size: 22px; }
}
</style>
