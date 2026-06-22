<template>
  <div class="feed-dashboard">
    <div class="page-header">
      <div>
        <h2 class="page-title">AI 智能投喂推荐</h2>
        <p class="page-desc">基于环境感知数据的精准投喂模型</p>
      </div>
    </div>

    <!-- 顶部核心数据区 -->
    <div class="stats-row">
      <div class="stat-box primary">
        <div class="sb-icon">
          <el-icon><Cpu /></el-icon>
        </div>
        <div class="sb-info">
          <div class="sb-label">当前设备AI推荐量</div>
          <div class="sb-val">
            <span class="number">{{ feedForm.suggestNum || "--" }}</span>
            <span class="unit">kg</span>
          </div>
        </div>
      </div>
      <div class="stat-box">
        <div class="sb-icon bg-green">
          <el-icon><Box /></el-icon>
        </div>
        <div class="sb-info">
          <div class="sb-label">历史累计投喂</div>
          <div class="sb-val">
            <span class="number">{{ totalFeed }}</span>
            <span class="unit">kg</span>
          </div>
        </div>
      </div>
      <div class="stat-box">
        <div class="sb-icon bg-blue">
          <el-icon><Tickets /></el-icon>
        </div>
        <div class="sb-info">
          <div class="sb-label">投喂执行记录数</div>
          <div class="sb-val">
            <span class="number">{{ feedRecords.length }}</span>
            <span class="unit">次</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 主体两栏布局 -->
    <div class="main-grid">
      <!-- 左栏：历史执行流 -->
      <div class="panel-card history-panel">
        <div class="panel-header">
          <h3 class="panel-title">
            <el-icon><Calendar /></el-icon> 投喂执行流水
          </h3>
          <div class="header-actions">
            <el-select
              v-model="selectedBoxId"
              placeholder="选择网箱查询"
              class="box-select"
              @change="fetchRecords"
            >
              <el-option
                v-for="box in boxOptions"
                :key="box.boxId"
                :label="`${box.boxName} (${box.boxId})`"
                :value="box.boxId"
              />
            </el-select>
            <el-button @click="fetchRecords" :loading="loading" circle
              ><el-icon><RefreshRight /></el-icon
            ></el-button>
          </div>
        </div>

        <el-table
          :data="feedRecords"
          v-loading="loading"
          class="clean-table"
          :header-cell-style="{
            background: '#f8fafc',
            color: '#64748b',
            fontWeight: '600',
          }"
        >
          <el-table-column prop="boxId" label="设备" width="100" />
          <el-table-column label="AI 推荐 (kg)" width="130">
            <template #default="scope">
              <span class="text-suggest">{{
                scope.row.suggestNum ?? "--"
              }}</span>
            </template>
          </el-table-column>
          <el-table-column label="实际投喂 (kg)" width="140">
            <template #default="scope">
              <span class="text-actual" :class="getFeedClass(scope.row)">{{
                scope.row.feedNum
              }}</span>
            </template>
          </el-table-column>
          <el-table-column label="执行偏差" width="100">
            <template #default="scope">
              <span
                v-if="scope.row.suggestNum"
                class="diff-badge"
                :class="getDiffClass(scope.row)"
              >
                {{ getDiff(scope.row) }}
              </span>
              <span v-else class="text-gray">—</span>
            </template>
          </el-table-column>
          <el-table-column prop="feedTime" label="执行时间" min-width="180" />
          <template #empty>
            <el-empty description="当前网箱暂无投喂记录" :image-size="80" />
          </template>
        </el-table>
      </div>

      <!-- 右栏：执行投喂 -->
      <div class="panel-card action-panel">
        <div class="panel-header">
          <h3 class="panel-title">
            <el-icon><Monitor /></el-icon> 投喂配置下发
          </h3>
        </div>

        <div class="form-content">
          <div class="form-group">
            <label>目标网箱节点</label>
            <el-select
              v-model="feedForm.boxId"
              placeholder="请选择网箱"
              style="width: 100%"
              size="large"
              @change="onBoxChange"
            >
              <el-option
                v-for="box in boxOptions"
                :key="box.boxId"
                :label="`${box.boxName} (${box.boxId})`"
                :value="box.boxId"
              >
                <span style="float: left">{{ box.boxName }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px">{{
                  box.online ? "在线" : "离线"
                }}</span>
              </el-option>
            </el-select>
          </div>

          <div class="ai-recommend-box" v-if="feedForm.suggestNum">
            <div class="ai-header">
              <el-icon><Cpu /></el-icon> 算法计算完成
            </div>
            <div class="ai-val">
              <span class="num">{{ feedForm.suggestNum }}</span>
              <span class="unit">kg</span>
            </div>
            <div class="ai-desc">根据实时水温、溶氧及鱼群阶段综合计算</div>
          </div>
          <div class="ai-empty" v-else>等待获取 AI 推荐数据...</div>

          <div class="form-group mt-6">
            <label>确认投喂量 (kg)</label>
            <el-input-number
              v-model="feedForm.feedNum"
              :precision="2"
              :step="0.5"
              :min="0"
              :max="999"
              size="large"
              class="full-width-num"
            />
            <p class="help-text">可根据现场实际情况对AI推荐量进行微调</p>
          </div>

          <div class="action-buttons">
            <el-button
              size="large"
              plain
              class="btn-calc"
              @click="getRecommend"
              :disabled="!feedForm.boxId"
            >
              <el-icon><Cpu /></el-icon> 请求计算
            </el-button>
            <el-button
              type="primary"
              size="large"
              class="btn-exec"
              @click="handleFeed"
              :loading="feedLoading"
              :disabled="!feedForm.boxId"
            >
              <el-icon><VideoPlay /></el-icon> 立即执行投喂
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, computed } from "vue";
import request from "../api/request";
import { ElMessage } from "element-plus";
import { isFarmer, myBoxId } from "../utils/auth";
import {
  Cpu,
  Box,
  Tickets,
  Calendar,
  RefreshRight,
  Monitor,
  VideoPlay,
} from "@element-plus/icons-vue";

const feedRecords = ref<any[]>([]);
const loading = ref(false);
const feedLoading = ref(false);
const boxOptions = ref<any[]>([]);
const selectedBoxId = ref("");

const feedForm = reactive({
  boxId: "",
  feedNum: 0,
  suggestNum: 0 as number | string,
});

const totalFeed = computed(() => {
  const sum = feedRecords.value.reduce(
    (acc: number, r: any) => acc + (r.feedNum ?? 0),
    0,
  );
  return sum.toFixed(1);
});

const getDiff = (row: any) => {
  const diff = (row.feedNum - row.suggestNum).toFixed(1);
  return Number(diff) >= 0 ? `+${diff}` : diff;
};
const getDiffClass = (row: any) => {
  const d = row.feedNum - row.suggestNum;
  if (Math.abs(d) < 0.1) return "bg-success";
  return d > 0 ? "bg-warning" : "bg-info";
};
const getFeedClass = (row: any) => {
  if (!row.suggestNum) return "";
  const d = row.feedNum - row.suggestNum;
  if (Math.abs(d) < 0.1) return "text-success";
  return d > 1 ? "text-warning" : "";
};

const fetchBoxOptions = async () => {
  try {
    const res: any = await request.get("/monitor/boxes");
    let all = res.map((item: any) => item.box);
    // 养殖员只能看到自己负责的网箱
    if (isFarmer() && myBoxId()) {
      all = all.filter((b: any) => b.boxId === myBoxId());
    }
    boxOptions.value = all;
    if (boxOptions.value.length > 0) {
      selectedBoxId.value = boxOptions.value[0].boxId;
      feedForm.boxId = boxOptions.value[0].boxId;
    }
  } catch (e) {
    console.error(e);
  }
};

const fetchRecords = async () => {
  const boxId = selectedBoxId.value || feedForm.boxId;
  if (!boxId) return;
  loading.value = true;
  try {
    const res: any = await request.get(`/feed/list/${boxId}`);
    feedRecords.value = res;
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

const onBoxChange = (boxId: string) => {
  selectedBoxId.value = boxId;
  feedForm.suggestNum = 0;
  fetchRecords();
};

const getRecommend = async () => {
  if (!feedForm.boxId) return;
  try {
    const res: any = await request.get(`/feed/recommend/${feedForm.boxId}`);
    feedForm.suggestNum = res;
    feedForm.feedNum = res;
    ElMessage.success("AI推荐数据已更新");
  } catch (e) {
    console.error(e);
  }
};

const handleFeed = async () => {
  if (!feedForm.boxId) return ElMessage.warning("请选择目标网箱");
  if (feedForm.feedNum <= 0) return ElMessage.warning("投喂量需大于0");
  feedLoading.value = true;
  try {
    await request.post("/feed/record", feedForm);
    ElMessage.success("投喂指令执行成功");
    feedForm.feedNum = 0;
    feedForm.suggestNum = 0;
    fetchRecords();
  } catch (e) {
    console.error(e);
  } finally {
    feedLoading.value = false;
  }
};

onMounted(async () => {
  await fetchBoxOptions();
  fetchRecords();
});
</script>

<style scoped>
.feed-dashboard {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.page-title {
  margin: 0 0 6px;
  font-size: 24px;
  font-weight: 800;
  color: var(--text-primary);
  letter-spacing: -0.4px;
}
.page-desc {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 500;
}

/* ── 顶部统计 ── 苹果风格 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}
.stat-box {
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 24px 26px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}
.stat-box:hover {
  transform: translateY(-5px) scale(1.01);
  box-shadow: var(--shadow-md);
}
.stat-box.primary {
  background: linear-gradient(135deg, #4a7fe8 0%, #3b6fe0 100%);
  border: none;
  box-shadow: 0 12px 36px rgba(59, 111, 224, 0.24);
}
.stat-box.primary .sb-label {
  color: rgba(255, 255, 255, 0.8);
}
.stat-box.primary .sb-val .number,
.stat-box.primary .sb-val .unit {
  color: white;
}

.sb-icon {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 26px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}
.stat-box.primary .sb-icon {
  background: rgba(255, 255, 255, 0.25);
  color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
.bg-green {
  background: rgba(34, 160, 107, 0.12);
  color: var(--success-color);
}
.bg-blue {
  background: rgba(102, 181, 139, 0.1);
  color: var(--brand-primary);
}

.sb-info {
  flex: 1;
  min-width: 0;
}
.sb-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 8px;
}
.sb-val .number {
  font-size: 32px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1;
  letter-spacing: -0.5px;
}
.sb-val .unit {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-left: 6px;
}

/* ── 主体两栏 ── */
.main-grid {
  display: grid;
  grid-template-columns: 1fr 400px;
  gap: 18px;
  align-items: start;
}
.panel-card {
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  overflow: hidden;
}
.panel-header {
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.panel-title {
  margin: 0;
  font-size: 17px;
  font-weight: 700;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 10px;
  letter-spacing: -0.3px;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.box-select {
  width: 165px;
}

/* ── 表格 ── */
.clean-table {
  border-radius: 0;
  border: none;
}
.text-suggest {
  color: var(--text-secondary);
  font-weight: 600;
  font-size: 14px;
}
.text-actual {
  font-weight: 700;
  color: var(--text-primary);
}
.text-success {
  color: var(--success-color);
}
.text-warning {
  color: var(--warning-color);
}
.text-gray {
  color: var(--text-tertiary);
}

.diff-badge {
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 700;
  font-family: "SF Mono", "Monaco", monospace;
}
.bg-success {
  background: rgba(34, 160, 107, 0.1);
  color: var(--success-color);
}
.bg-warning {
  background: rgba(212, 133, 59, 0.12);
  color: var(--warning-color);
}
.bg-info {
  background: rgba(102, 181, 139, 0.1);
  color: var(--brand-primary);
}

/* ── 右侧表单 ── */
.form-content {
  padding: 24px;
}
.form-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.form-group label {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.2px;
}
.mt-6 {
  margin-top: 24px;
}
.full-width-num {
  width: 100%;
}
.help-text {
  margin: 6px 0 0;
  font-size: 13px;
  color: var(--text-tertiary);
  font-weight: 500;
}

.ai-recommend-box {
  margin-top: 24px;
  background: linear-gradient(
    135deg,
    rgba(102, 181, 139, 0.08) 0%,
    rgba(102, 181, 139, 0.03) 100%
  );
  border: 1px solid rgba(102, 181, 139, 0.16);
  border-radius: 12px;
  padding: 22px;
  text-align: center;
}
.ai-header {
  font-size: 13px;
  font-weight: 700;
  color: var(--brand-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-bottom: 10px;
  letter-spacing: 0.3px;
}
.ai-val .num {
  font-size: 44px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1;
  letter-spacing: -1px;
}
.ai-val .unit {
  font-size: 16px;
  font-weight: 700;
  color: var(--brand-primary);
}
.ai-desc {
  font-size: 12px;
  color: var(--brand-primary);
  margin-top: 8px;
  font-weight: 500;
}

.ai-empty {
  margin-top: 24px;
  background: var(--surface-panel-muted);
  border: 2px dashed rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  padding: 32px 24px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-tertiary);
}

.action-buttons {
  display: flex;
  gap: 12px;
  margin-top: 28px;
}
.btn-calc {
  flex: 1;
  font-weight: 700;
  border-radius: 8px !important;
  height: 50px;
}
.btn-exec {
  flex: 2;
  font-weight: 700;
  background: var(--brand-primary) !important;
  border: 1px solid var(--brand-primary) !important;
  border-radius: 8px !important;
  height: 50px;
}
.btn-exec:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm) !important;
}

@media (max-width: 1200px) {
  .main-grid {
    grid-template-columns: 1fr 340px;
  }
}

@media (max-width: 992px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  .main-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  .stat-box {
    padding: 18px 20px;
    gap: 14px;
  }
  .sb-icon {
    width: 46px;
    height: 46px;
    font-size: 22px;
  }
  .sb-val .number {
    font-size: 26px;
  }
  .panel-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    padding: 16px 18px;
  }
  .header-actions {
    width: 100%;
  }
  .box-select {
    width: 100%;
  }
  .form-content {
    padding: 18px;
  }
  .action-buttons {
    flex-direction: column;
    gap: 10px;
  }
  .btn-exec,
  .btn-calc {
    flex: none;
    width: 100%;
  }
  .page-title {
    font-size: 20px;
  }
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}

@media (max-width: 576px) {
  .stat-box {
    padding: 14px 16px;
    gap: 12px;
  }
  .sb-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }
  .sb-val .number {
    font-size: 22px;
  }
  .sb-label {
    font-size: 12px;
  }
  .ai-val .num {
    font-size: 36px;
  }
}
</style>
