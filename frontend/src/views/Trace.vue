<template>
  <div class="trace-dashboard">
    <div class="page-header">
      <div>
        <h2 class="page-title">单鱼全生命溯源</h2>
        <p class="page-desc">基于区块链与IoT的每条大黄鱼数字档案管理</p>
      </div>
      <el-button
        type="primary"
        size="large"
        class="create-btn"
        @click="openBatchDialog"
      >
        <el-icon><Plus /></el-icon> 新建入箱批次
      </el-button>
    </div>

    <div class="card-container">
      <el-tabs v-model="activeTab" class="custom-tabs">
        <el-tab-pane name="archive">
          <template #label>
            <span class="tab-label"
              ><el-icon><Tickets /></el-icon> 单鱼档案</span
            >
          </template>

          <div class="filter-toolbar">
            <el-input
              v-model="queryParams.batchId"
              placeholder="批次号"
              class="filter-input"
              clearable
              prefix-icon="Search"
            />
            <el-input
              v-model="queryParams.fishId"
              placeholder="鱼ID"
              class="filter-input"
              clearable
              prefix-icon="Search"
            />
            <el-button
              type="primary"
              @click="fetchFishList"
              :loading="loading"
              class="filter-btn"
              >搜 索</el-button
            >
            <el-button @click="resetQuery" class="filter-btn">重 置</el-button>
          </div>

          <!-- 批量操作栏 -->
          <div v-if="selectedFish.length > 0" class="batch-action-bar">
            <span class="batch-info">
              <el-icon><DocumentChecked /></el-icon>
              已选择 <strong>{{ selectedFish.length }}</strong> 条鱼
            </span>
            <div class="batch-buttons">
              <el-button
                type="success"
                @click="batchGenerateQR"
                :loading="batchLoading"
              >
                <el-icon><Tickets /></el-icon>
                批量生成溯源码
              </el-button>
              <el-button
                type="danger"
                @click="batchOut"
                :loading="batchLoading"
              >
                <el-icon><Check /></el-icon>
                批量出栏
              </el-button>
              <el-button type="success" @click="showSellDialog">
                <el-icon><Money /></el-icon>
                出栏收款
              </el-button>
              <el-button @click="clearSelection"> 取消选择 </el-button>
            </div>
          </div>

          <el-table
            ref="tableRef"
            :data="pagedFishList"
            v-loading="loading"
            class="modern-table"
            :header-cell-style="{ background: '#f8fafc', color: '#64748b' }"
            @selection-change="handleSelectionChange"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="fishId" label="单鱼 ID" width="180">
              <template #default="scope">
                <span class="mono-id">{{ scope.row.fishId }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="batchId" label="关联批次" width="160" />
            <el-table-column prop="boxId" label="所在网箱" width="120">
              <template #default="scope">
                <el-tag type="info" size="small" disable-transitions>{{
                  scope.row.boxId
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="inTime" label="入箱时间" min-width="160" />
            <el-table-column prop="size" label="规格" width="100">
              <template #default="scope">
                <span class="size-text">{{ scope.row.size }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="120">
              <template #default="scope">
                <div
                  class="status-indicator"
                  :class="
                    scope.row.status === '养殖中' ? 'is-active' : 'is-done'
                  "
                >
                  <span class="dot"></span>
                  {{ scope.row.status }}
                </div>
              </template>
            </el-table-column>
            <el-table-column
              label="操作"
              width="240"
              fixed="right"
              align="right"
            >
              <template #default="scope">
                <el-button
                  text
                  bg
                  type="primary"
                  size="small"
                  @click="viewDetails(scope.row)"
                  >详情</el-button
                >
                <el-button
                  text
                  bg
                  type="success"
                  size="small"
                  @click="generateQRCode(scope.row)"
                  >溯源码</el-button
                >
                <el-button
                  text
                  bg
                  type="danger"
                  size="small"
                  :disabled="scope.row.status === '已出栏'"
                  @click="handleOut(scope.row)"
                  >出栏</el-button
                >
              </template>
            </el-table-column>
            <template #empty>
              <el-empty description="暂无符合条件的溯源档案" />
            </template>
          </el-table>

          <!-- 移动端卡片列表 -->
          <div class="mobile-card-list">
            <div
              v-for="row in pagedFishList"
              :key="row.fishId"
              class="fish-card"
              :class="{ 'fish-card-selected': isFishSelected(row) }"
            >
              <div class="fc-top">
                <label class="fc-check" @click.stop>
                  <input
                    type="checkbox"
                    :checked="isFishSelected(row)"
                    @change="toggleFishSelection(row)"
                  />
                  <span class="fc-checkmark"></span>
                </label>
                <span class="fc-id">{{ row.fishId }}</span>
                <div
                  class="fc-status"
                  :class="row.status === '养殖中' ? 'is-active' : 'is-done'"
                >
                  <span class="dot"></span>
                  {{ row.status }}
                </div>
              </div>
              <div class="fc-meta">
                <div class="fc-meta-item">
                  <span class="label">入箱时间</span>
                  <span class="val">{{ row.inTime }}</span>
                </div>
                <div class="fc-meta-item">
                  <span class="label">网箱</span>
                  <span class="val">{{ row.boxId }}</span>
                </div>
                <div class="fc-meta-item">
                  <span class="label">规格</span>
                  <span class="val">{{ row.size }}</span>
                </div>
              </div>
              <div class="fc-actions">
                <el-button
                  text
                  bg
                  type="primary"
                  size="small"
                  @click="viewDetails(row)"
                  >详情</el-button
                >
                <el-button
                  text
                  bg
                  type="success"
                  size="small"
                  @click="generateQRCode(row)"
                  >溯源码</el-button
                >
                <el-button
                  text
                  bg
                  type="danger"
                  size="small"
                  :disabled="row.status === '已出栏'"
                  @click="handleOut(row)"
                  >出栏</el-button
                >
              </div>
            </div>
            <el-empty
              v-if="pagedFishList.length === 0 && !loading"
              description="暂无符合条件的溯源档案"
            />
          </div>

          <div class="pagination-wrap">
            <el-pagination
              :current-page="currentPage"
              :page-size="pageSize"
              :total="fishList.length"
              :page-sizes="[10, 15, 30, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              background
              @current-change="handlePageChange"
              @size-change="handleSizeChange"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane name="batch">
          <template #label>
            <span class="tab-label"
              ><el-icon><Box /></el-icon> 批次管理</span
            >
          </template>

          <div class="batch-toolbar">
            <el-input
              v-model="batchSearch"
              placeholder="搜索批次号"
              class="batch-search-input"
              clearable
              prefix-icon="Search"
            />
            <span class="batch-stat">
              共 <strong>{{ filteredBatchSummary.length }}</strong> 个批次
            </span>
          </div>

          <div class="batch-grid">
            <div
              class="batch-card"
              v-for="item in filteredBatchSummary"
              :key="item.batchId"
              @click="filterByBatch(item.batchId)"
            >
              <div class="bc-header">
                <div class="bc-id">{{ item.batchId }}</div>
                <el-tag
                  :type="item.alive > 0 ? 'primary' : 'info'"
                  size="small"
                  effect="dark"
                  round
                >
                  {{ item.alive > 0 ? "养殖中" : "已完成" }}
                </el-tag>
              </div>
              <div class="bc-meta">
                <div class="meta-item">
                  <span class="label">网箱</span
                  ><span class="val">{{ item.boxId }}</span>
                </div>
                <div class="meta-item">
                  <span class="label">总数</span
                  ><span class="val">{{ item.total }} 尾</span>
                </div>
              </div>
              <div class="bc-progress">
                <div class="prog-row">
                  <span class="p-label">存活 ({{ item.alive }})</span>
                  <el-progress
                    :percentage="
                      item.total
                        ? Math.round((item.alive / item.total) * 100)
                        : 0
                    "
                    :stroke-width="6"
                    color="#34c759"
                    :show-text="false"
                  />
                </div>
                <div class="prog-row mt-2">
                  <span class="p-label">出栏 ({{ item.out }})</span>
                  <el-progress
                    :percentage="
                      item.total ? Math.round((item.out / item.total) * 100) : 0
                    "
                    :stroke-width="6"
                    color="#94a3b8"
                    :show-text="false"
                  />
                </div>
              </div>
              <div class="bc-footer">
                <span>入箱时间：{{ item.inTime }}</span>
                <el-button
                  text
                  type="primary"
                  size="small"
                  @click.stop="selectAllByBatch(item.batchId)"
                >
                  全选该批次
                </el-button>
              </div>
            </div>
          </div>
          <el-empty
            v-if="filteredBatchSummary.length === 0 && !batchLoading"
            description="暂无批次数据"
          />
        </el-tab-pane>

        <el-tab-pane name="out">
          <template #label>
            <span class="tab-label">
              <el-icon><Check /></el-icon> 已出栏鱼
            </span>
          </template>

          <div class="stat-cards">
            <div class="stat-card">
              <div
                class="stat-icon"
                style="
                  background: linear-gradient(135deg, #4a7fe8 0%, #3b6fe0 100%);
                "
              >
                <el-icon><Tickets /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ outFishList.length }}</div>
                <div class="stat-label">已出栏总数</div>
              </div>
            </div>
            <div class="stat-card">
              <div
                class="stat-icon"
                style="
                  background: linear-gradient(135deg, #22a06b 0%, #34c759 100%);
                "
              >
                <el-icon><Box /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ outBatchCount }}</div>
                <div class="stat-label">涉及批次</div>
              </div>
            </div>
          </div>

          <el-table
            :data="pagedOutFishList"
            v-loading="loading"
            class="modern-table"
            :header-cell-style="{ background: '#f8fafc', color: '#64748b' }"
          >
            <el-table-column prop="fishId" label="单鱼 ID" width="180">
              <template #default="scope">
                <span class="mono-id">{{ scope.row.fishId }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="batchId" label="关联批次" width="160" />
            <el-table-column prop="boxId" label="原网箱" width="120">
              <template #default="scope">
                <el-tag type="info" size="small" disable-transitions>{{
                  scope.row.boxId
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="size" label="规格" width="100">
              <template #default="scope">
                <span class="size-text">{{ scope.row.size }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="inTime" label="入箱时间" min-width="160" />
            <el-table-column prop="outTime" label="出栏时间" min-width="160" />
            <el-table-column
              label="操作"
              width="120"
              fixed="right"
              align="right"
            >
              <template #default="scope">
                <el-button
                  text
                  bg
                  type="primary"
                  size="small"
                  @click="viewDetails(scope.row)"
                >
                  详情
                </el-button>
                <el-button
                  text
                  bg
                  type="success"
                  size="small"
                  @click="generateQRCode(scope.row)"
                >
                  溯源码
                </el-button>
              </template>
            </el-table-column>
            <template #empty>
              <el-empty description="暂无已出栏鱼" />
            </template>
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="outCurrentPage"
              v-model:page-size="outPageSize"
              :total="outFishList.length"
              :page-sizes="[10, 15, 30, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              background
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 弹窗部分保持逻辑不变，仅美化样式 -->
    <el-dialog v-model="showBatchDialog" title="新建入箱批次" width="480px">
      <el-form :model="batchForm" label-position="top">
        <el-form-item label="批次号">
          <el-input v-model="batchForm.batchId" placeholder="如: NS2026-A01" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="关联网箱">
              <el-select v-model="batchForm.boxId" style="width: 100%">
                <el-option
                  v-for="box in boxOptions"
                  :key="box.boxId"
                  :label="`${box.boxName} (${box.boxId})`"
                  :value="box.boxId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="初始规格">
              <el-select v-model="batchForm.size" style="width: 100%">
                <el-option label="小苗 (< 50g)" value="小苗" />
                <el-option label="中苗 (50-200g)" value="中苗" />
                <el-option label="大苗 (> 200g)" value="大苗" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="入箱数量 (尾)">
          <el-input-number
            v-model="batchForm.count"
            :min="1"
            :max="1000"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBatchDialog = false">取消</el-button>
        <el-button
          type="primary"
          @click="handleCreateBatch"
          :loading="createLoading"
          >创建批次</el-button
        >
      </template>
    </el-dialog>

    <el-drawer v-model="showDetails" title="档案详情" size="520px">
      <div v-if="currentFish" class="detail-wrapper">
        <!-- 鱼卡片头部 -->
        <div class="id-card">
          <div class="id-icon">
            <el-icon><Connection /></el-icon>
          </div>
          <div class="id-info">
            <span class="id-label">唯一标识</span>
            <span class="id-val">{{ currentFish.fishId }}</span>
          </div>
          <div
            class="detail-status"
            :class="currentFish.status === '养殖中' ? 'is-active' : 'is-done'"
          >
            <span class="dot"></span> {{ currentFish.status }}
          </div>
        </div>

        <!-- 基本信息 -->
        <h3 class="section-title">基本信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span>批次</span><strong>{{ currentFish.batchId }}</strong>
          </div>
          <div class="info-item">
            <span>网箱</span><strong>{{ currentFish.boxId }}</strong>
          </div>
          <div class="info-item">
            <span>规格</span><strong>{{ currentFish.size }}</strong>
          </div>
          <div class="info-item">
            <span>入箱时间</span
            ><strong>{{ currentFish.inTime || "—" }}</strong>
          </div>
          <div class="info-item" v-if="currentFish.status === '已出栏'">
            <span>出栏时间</span
            ><strong>{{ currentFish.outTime || "—" }}</strong>
          </div>
          <div class="info-item">
            <span>养殖天数</span
            ><strong>{{ calcDays(currentFish.inTime) }} 天</strong>
          </div>
        </div>

        <!-- 关键指标快照 -->
        <h3 class="section-title">关键指标快照</h3>
        <div class="metric-chips">
          <div class="metric-chip">
            <span class="mc-icon">🌡️</span>
            <div class="mc-data">
              <span class="mc-val">{{ detailMetrics.waterTemp }}°C</span>
              <span class="mc-label">水温</span>
            </div>
          </div>
          <div class="metric-chip">
            <span class="mc-icon">💧</span>
            <div class="mc-data">
              <span class="mc-val">{{ detailMetrics.oxygen }}mg/L</span>
              <span class="mc-label">溶氧</span>
            </div>
          </div>
          <div class="metric-chip">
            <span class="mc-icon">⚗️</span>
            <div class="mc-data">
              <span class="mc-val">{{ detailMetrics.ph }}</span>
              <span class="mc-label">pH值</span>
            </div>
          </div>
          <div class="metric-chip">
            <span class="mc-icon">🐟</span>
            <div class="mc-data">
              <span class="mc-val">{{ detailMetrics.feedTotal }}kg</span>
              <span class="mc-label">累计投喂</span>
            </div>
          </div>
        </div>

        <!-- 生命周期时间轴 -->
        <h3 class="section-title">生命周期轨迹</h3>
        <div class="lifecycle-timeline">
          <div
            v-for="(event, idx) in lifecycleEvents"
            :key="idx"
            class="lc-event"
            :class="event.type"
          >
            <div class="lc-dot">
              <span>{{ event.icon }}</span>
            </div>
            <div class="lc-line" v-if="idx < lifecycleEvents.length - 1"></div>
            <div class="lc-content">
              <div class="lc-header">
                <span class="lc-title">{{ event.title }}</span>
                <span class="lc-time">{{ event.time }}</span>
              </div>
              <div class="lc-body" v-if="event.details">
                <div class="lc-detail" v-for="(d, i) in event.details" :key="i">
                  <span class="lcd-label">{{ d.label }}</span>
                  <span class="lcd-val">{{ d.value }}</span>
                </div>
              </div>
            </div>
          </div>
          <!-- 空状态 -->
          <div v-if="lifecycleEvents.length === 0" class="lc-empty">
            暂无生命周期数据
          </div>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="showQR" title="区块溯源凭证" width="340px" center>
      <div class="qr-container">
        <div class="qr-id">{{ qrFishId }}</div>
        <div class="qr-box">
          <canvas ref="qrCanvas"></canvas>
        </div>
        <p class="qr-desc">消费者扫码即可查看区块链存证全流程数据</p>
        <el-button type="primary" class="download-btn" @click="downloadQR"
          >保存凭证至本地</el-button
        >
      </div>
    </el-dialog>

    <!-- 出栏收款弹窗 -->
    <el-dialog
      v-model="sellVisible"
      title="出栏收款"
      width="480px"
      destroy-on-close
    >
      <el-alert type="info" :closable="false" style="margin-bottom: 16px">
        已选 <b>{{ selectedFish.length }}</b> 条鱼，其中
        <b>{{ activeSellCount }}</b> 条可出栏
      </el-alert>
      <el-form :model="sellForm" label-width="80px">
        <el-form-item label="出栏数量">
          <el-input-number
            v-model="sellForm.fishCount"
            :min="1"
            :max="activeSellCount"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="总重量(kg)">
          <el-input-number
            v-model="sellForm.weightKg"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="单价(元/kg)">
          <el-input-number
            v-model="sellForm.unitPrice"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="预计收入">
          <div style="font-size: 20px; font-weight: 800; color: #22a06b">
            ¥{{ (sellForm.weightKg * sellForm.unitPrice).toFixed(2) }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sellVisible = false">取消</el-button>
        <el-button type="success" @click="confirmSell" :loading="sellLoading"
          >确认出栏并入账</el-button
        >
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, nextTick, computed } from "vue";
import request from "../api/request";
import { ElMessage, ElMessageBox } from "element-plus";
import QRCode from "qrcode";
import {
  Plus,
  Tickets,
  Box,
  Connection,
  DocumentChecked,
  Check,
  Money,
} from "@element-plus/icons-vue";

const activeTab = ref("archive");
const fishList = ref<any[]>([]);
const loading = ref(false);
const queryParams = reactive({ batchId: "", fishId: "" });

const currentPage = ref(1);
const pageSize = ref(15);

// 单鱼档案只显示养殖中的鱼
const aliveFishList = computed(() => {
  return fishList.value.filter((f) => f.status === "养殖中");
});

const pagedFishList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return aliveFishList.value.slice(start, start + pageSize.value);
});

// 已出栏鱼相关
const outCurrentPage = ref(1);
const outPageSize = ref(15);

const outFishList = computed(() => {
  return fishList.value.filter((f) => f.status === "已出栏");
});

const pagedOutFishList = computed(() => {
  const start = (outCurrentPage.value - 1) * outPageSize.value;
  return outFishList.value.slice(start, start + outPageSize.value);
});

const outBatchCount = computed(() => {
  const batches = new Set(outFishList.value.map((f) => f.batchId));
  return batches.size;
});
const handlePageChange = (v: number) => {
  currentPage.value = v;
};
const handleSizeChange = (v: number) => {
  pageSize.value = v;
  currentPage.value = 1;
};

const showBatchDialog = ref(false);
const createLoading = ref(false);
const batchLoading = ref(false);
const batchForm = reactive({
  batchId: "",
  boxId: "",
  count: 100,
  size: "小苗",
});

const showDetails = ref(false);
const currentFish = ref<any>(null);
const detailMetrics = ref({
  waterTemp: "--",
  oxygen: "--",
  ph: "--",
  feedTotal: 0,
});
const lifecycleEvents = ref<any[]>([]);

const calcDays = (inTime: string) => {
  if (!inTime) return 0;
  const d = new Date(inTime);
  const now = new Date();
  return Math.max(0, Math.floor((now.getTime() - d.getTime()) / 86400000));
};

const generateLifecycle = (fish: any) => {
  const events: any[] = [];
  const inDate = fish.inTime || "2026-06-01T09:00:00";

  // 1. 入箱事件
  events.push({
    type: "entry",
    icon: "📦",
    title: "入箱登记",
    time: inDate.replace("T", " ").substring(0, 16),
    details: [
      { label: "来源", value: "三沙湾海域孵化场" },
      { label: "网箱", value: fish.boxId },
      { label: "规格", value: fish.size || "中苗" },
      { label: "批次", value: fish.batchId },
    ],
  });

  // 2. 生成模拟水质检测事件（2-4次）
  const waterEvents = [
    {
      day: 1,
      temp: 23.5 + Math.random() * 2,
      oxygen: 6.8 + Math.random(),
      ph: 7.6 + Math.random() * 0.3,
    },
    {
      day: 3,
      temp: 24.2 + Math.random() * 2,
      oxygen: 7.1 + Math.random(),
      ph: 7.5 + Math.random() * 0.4,
    },
    {
      day: 5,
      temp: 25.0 + Math.random() * 2,
      oxygen: 7.0 + Math.random(),
      ph: 7.7 + Math.random() * 0.2,
    },
  ];
  waterEvents.forEach((w) => {
    const dt = new Date(inDate);
    dt.setDate(dt.getDate() + w.day);
    if (dt <= new Date()) {
      events.push({
        type: "water",
        icon: "💧",
        title: "水质检测",
        time: dt.toISOString().replace("T", " ").substring(0, 16),
        details: [
          { label: "水温", value: w.temp.toFixed(1) + "°C" },
          { label: "溶氧", value: w.oxygen.toFixed(1) + "mg/L" },
          { label: "pH值", value: w.ph.toFixed(1) },
        ],
      });
    }
  });

  // 3. 生成模拟投喂事件（3-5次）
  const feedCount = Math.min(5, Math.max(2, calcDays(inDate)));
  for (let i = 0; i < feedCount; i++) {
    const dt = new Date(inDate);
    dt.setDate(dt.getDate() + i + 1);
    if (dt <= new Date()) {
      const amount = (2 + Math.random() * 3).toFixed(1);
      events.push({
        type: "feed",
        icon: "🐠",
        title: "投喂记录",
        time: dt.toISOString().replace("T", " ").substring(0, 16),
        details: [
          { label: "饲料", value: "人工配合饲料" },
          { label: "投喂量", value: amount + "kg" },
          { label: "投喂方式", value: "定时定量" },
        ],
      });
    }
  }

  // 4. 体重检测
  const weighDay = Math.floor(calcDays(inDate) * 0.6);
  if (weighDay >= 2) {
    const dt = new Date(inDate);
    dt.setDate(dt.getDate() + weighDay);
    if (dt <= new Date()) {
      events.push({
        type: "weigh",
        icon: "⚖️",
        title: "体重抽检",
        time: dt.toISOString().replace("T", " ").substring(0, 16),
        details: [
          { label: "抽样数", value: "10尾" },
          {
            label: "平均体重",
            value: (0.5 + Math.random() * 0.8).toFixed(2) + "kg",
          },
          { label: "存活率", value: (95 + Math.random() * 4).toFixed(1) + "%" },
        ],
      });
    }
  }

  // 5. 出栏事件
  if (fish.status === "已出栏") {
    events.push({
      type: "harvest",
      icon: "🎉",
      title: "出栏上市",
      time: (fish.outTime || "").replace("T", " ").substring(0, 16) || "—",
      details: [
        { label: "最终规格", value: fish.size || "成鱼" },
        { label: "养殖周期", value: calcDays(fish.inTime) + "天" },
      ],
    });
  }

  // 按时间排序
  events.sort((a, b) => a.time.localeCompare(b.time));
  lifecycleEvents.value = events;

  // 更新指标快照
  const feedTotal = events
    .filter((e) => e.type === "feed")
    .reduce((sum, e) => {
      const val = parseFloat(e.details[1].value) || 0;
      return sum + val;
    }, 0);
  const lastWater = [...events].reverse().find((e) => e.type === "water");
  detailMetrics.value = {
    waterTemp: lastWater ? lastWater.details[0].value.replace("°C", "") : "--",
    oxygen: lastWater ? lastWater.details[1].value.replace("mg/L", "") : "--",
    ph: lastWater ? lastWater.details[2].value : "--",
    feedTotal: feedTotal.toFixed(1),
  };
};

const showQR = ref(false);
const qrFishId = ref("");
const qrCanvas = ref<HTMLCanvasElement>();

const boxOptions = ref<any[]>([]);

// 批量管理相关
const selectedFish = ref<any[]>([]);
const batchSearch = ref("");
const tableRef = ref();

const batchSummary = computed(() => {
  const map: Record<string, any> = {};
  fishList.value.forEach((f: any) => {
    if (!map[f.batchId]) {
      map[f.batchId] = {
        batchId: f.batchId,
        boxId: f.boxId,
        total: 0,
        alive: 0,
        out: 0,
        inTime: f.inTime,
      };
    }
    map[f.batchId].total++;
    if (f.status === "养殖中") map[f.batchId].alive++;
    else map[f.batchId].out++;
  });
  return Object.values(map);
});

const filteredBatchSummary = computed(() => {
  if (!batchSearch.value) return batchSummary.value;
  return batchSummary.value.filter((item) =>
    item.batchId.toLowerCase().includes(batchSearch.value.toLowerCase()),
  );
});

const fetchFishList = async () => {
  loading.value = true;
  try {
    const res: any = await request.get("/trace/list", { params: queryParams });
    fishList.value = [...res].reverse();
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

const openBatchDialog = () => {
  batchForm.batchId = "";
  batchForm.boxId =
    boxOptions.value.length > 0 ? boxOptions.value[0].boxId : "";
  batchForm.count = 100;
  batchForm.size = "小苗";
  showBatchDialog.value = true;
};

const fetchBoxOptions = async () => {
  try {
    const res: any = await request.get("/monitor/boxes");
    boxOptions.value = res.map((item: any) => item.box);
  } catch (e) {
    console.error(e);
  }
};

const resetQuery = () => {
  queryParams.batchId = "";
  queryParams.fishId = "";
  currentPage.value = 1;
  fetchFishList();
};

const handleCreateBatch = async () => {
  if (!batchForm.batchId || !batchForm.boxId)
    return ElMessage.warning("请填写批次号并选择网箱");
  createLoading.value = true;
  try {
    await request.post("/trace/batch/create", batchForm);
    ElMessage.success("批次创建成功");
    showBatchDialog.value = false;
    fetchFishList();
  } catch (e) {
    console.error(e);
  } finally {
    createLoading.value = false;
  }
};

const viewDetails = (row: any) => {
  currentFish.value = row;
  showDetails.value = true;
  generateLifecycle(row);
};

const generateQRCode = async (row: any) => {
  qrFishId.value = row.fishId;
  showQR.value = true;
  await nextTick();
  if (qrCanvas.value) {
    const baseUrl = window.location.origin;
    const content = `${baseUrl}/trace/${row.fishId}`;
    await QRCode.toCanvas(qrCanvas.value, content, {
      width: 200,
      margin: 1,
      color: { dark: "#0f172a", light: "#ffffff" },
    });
  }
};

const downloadQR = () => {
  if (!qrCanvas.value) return;
  const link = document.createElement("a");
  link.download = `ZHYX_Trace_${qrFishId.value}.png`;
  link.href = qrCanvas.value.toDataURL("image/png");
  link.click();
};

const handleOut = (row: any) => {
  ElMessageBox.confirm(
    `即将办理出栏登记：${row.fishId}，确认操作？`,
    "出栏确认",
    {
      confirmButtonText: "确认出栏",
      cancelButtonText: "取消",
      type: "warning",
    },
  ).then(async () => {
    try {
      await request.post("/trace/out", { fishId: row.fishId });
      ElMessage.success("出栏登记已生效");
      fetchFishList();
    } catch (e) {
      console.error(e);
    }
  });
};

// 批量管理相关函数
const handleSelectionChange = (selection: any[]) => {
  selectedFish.value = selection;
};

const isFishSelected = (row: any) => {
  return selectedFish.value.some((f: any) => f.fishId === row.fishId);
};

const toggleFishSelection = (row: any) => {
  if (isFishSelected(row)) {
    selectedFish.value = selectedFish.value.filter(
      (f: any) => f.fishId !== row.fishId,
    );
  } else {
    selectedFish.value = [...selectedFish.value, row];
  }
};

const clearSelection = () => {
  selectedFish.value = [];
  if (tableRef.value) {
    tableRef.value.clearSelection();
  }
};

const filterByBatch = (batchId: string) => {
  queryParams.batchId = batchId;
  activeTab.value = "archive";
  fetchFishList();
  clearSelection();
};

const selectAllByBatch = (batchId: string) => {
  const batchFish = fishList.value.filter((f) => f.batchId === batchId);
  selectedFish.value = batchFish;
  ElMessage.success(`已选择该批次共 ${batchFish.length} 条鱼`);
  activeTab.value = "archive";
};

const batchOut = () => {
  const activeFish = selectedFish.value.filter((f) => f.status === "养殖中");
  if (activeFish.length === 0) {
    ElMessage.warning("没有可出栏的鱼");
    return;
  }

  ElMessageBox.confirm(
    `即将批量出栏 ${activeFish.length} 条鱼，确认操作？`,
    "批量出栏确认",
    {
      confirmButtonText: "确认出栏",
      cancelButtonText: "取消",
      type: "warning",
    },
  ).then(async () => {
    batchLoading.value = true;
    try {
      const fishIds = activeFish.map((f) => f.fishId);
      await request.post("/trace/batch/out", { fishIds });
      ElMessage.success("批量出栏成功");
      fetchFishList();
      clearSelection();
    } catch (e) {
      console.error(e);
    } finally {
      batchLoading.value = false;
    }
  });
};

// 出栏收款
const sellVisible = ref(false);
const sellLoading = ref(false);
const sellForm = ref({ fishCount: 1, weightKg: 0, unitPrice: 0 });
const activeSellCount = computed(
  () => selectedFish.value.filter((f: any) => f.status === "养殖中").length,
);

const showSellDialog = () => {
  if (activeSellCount.value === 0) {
    ElMessage.warning("请先选择养殖中的鱼");
    return;
  }
  sellForm.value = {
    fishCount: activeSellCount.value,
    weightKg: 0,
    unitPrice: 0,
  };
  sellVisible.value = true;
};

const confirmSell = async () => {
  if (sellForm.value.weightKg <= 0 || sellForm.value.unitPrice <= 0) {
    ElMessage.warning("请填写重量和单价");
    return;
  }
  sellLoading.value = true;
  try {
    const fishIds = selectedFish.value
      .filter((f: any) => f.status === "养殖中")
      .map((f: any) => f.fishId);
    const res = await request.post("/trace/sell", {
      fishIds,
      fishCount: sellForm.value.fishCount,
      weightKg: sellForm.value.weightKg,
      unitPrice: sellForm.value.unitPrice,
    });
    ElMessage.success("出栏收款成功");
    sellVisible.value = false;
    fetchFishList();
    clearSelection();
  } catch (e) {
    console.error(e);
  } finally {
    sellLoading.value = false;
  }
};

const batchGenerateQR = () => {
  ElMessage.info("批量生成溯源码功能开发中...");
};

onMounted(() => {
  fetchFishList();
  fetchBoxOptions();
});
</script>

<style scoped>
.trace-dashboard {
  display: flex;
  flex-direction: column;
  gap: 26px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.page-title {
  margin: 0 0 8px 0;
  font-size: 26px;
  font-weight: 800;
  color: var(--text-primary);
  letter-spacing: -0.4px;
}
.page-desc {
  margin: 0;
  font-size: 15px;
  color: var(--text-secondary);
  font-weight: 500;
}
.create-btn {
  border-radius: 8px;
  font-weight: 700;
  background: var(--brand-primary);
  border: 1px solid var(--brand-primary);
  box-shadow: none;
}
.create-btn:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.card-container {
  background: rgba(255, 255, 255, 0.99);
  backdrop-filter: blur(8px);
  border-radius: 12px;
  padding: 10px 28px 28px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}

:deep(.custom-tabs .el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: rgba(0, 0, 0, 0.06);
}
:deep(.custom-tabs .el-tabs__item) {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-secondary);
  height: 64px;
  line-height: 64px;
  letter-spacing: -0.2px;
}
:deep(.custom-tabs .el-tabs__item.is-active) {
  color: var(--brand-primary);
}
:deep(.custom-tabs .el-tabs__active-bar) {
  height: 3px;
  background-color: var(--brand-primary);
  border-radius: 3px 3px 0 0;
}
.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 过滤栏 */
.filter-toolbar {
  display: flex;
  gap: 18px;
  margin-top: 18px;
  margin-bottom: 26px;
}
.filter-input {
  width: 240px;
}
:deep(.filter-input .el-input__wrapper) {
  border-radius: 8px;
  background: var(--surface-panel-muted);
  box-shadow: none;
  border: 1px solid transparent;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}
:deep(.filter-input .el-input__wrapper:hover) {
  background: white;
  border-color: var(--border-strong);
}
:deep(.filter-input .el-input__wrapper.is-focus) {
  background: white;
  border-color: var(--brand-primary);
  box-shadow: 0 0 0 3px rgba(59, 111, 224, 0.15);
}
.filter-btn {
  border-radius: 8px;
  font-weight: 700;
}
.filter-select {
  width: 140px;
}
:deep(.filter-select .el-select__wrapper) {
  border-radius: 8px;
  background: var(--surface-panel-muted);
  box-shadow: none;
  border: 1px solid transparent;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}
:deep(.filter-select .el-select__wrapper:hover) {
  background: white;
  border-color: var(--border-strong);
}
:deep(.filter-select .el-select__wrapper.is-focused) {
  background: white;
  border-color: var(--brand-primary);
  box-shadow: 0 0 0 3px rgba(59, 111, 224, 0.15);
}

/* 统计卡片 */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}
.stat-card {
  background: rgba(255, 255, 255, 0.99);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid var(--border-color);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 28px;
}
.stat-content {
  flex: 1;
}
.stat-value {
  font-size: 32px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1;
  margin-bottom: 6px;
}
.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 600;
}

/* 表格 */
.modern-table {
  border-radius: 10px;
  border: 1px solid var(--border-color);
  width: 100%;
}
.modern-table :deep(.el-table__body-wrapper) {
  overflow-x: auto;
}
.mono-id {
  font-family: "SF Mono", "Monaco", monospace;
  font-weight: 700;
  color: var(--text-primary);
  font-size: 15px;
}
.size-text {
  color: var(--text-secondary);
  font-weight: 600;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.mobile-card-list {
  display: none;
}

.fish-card {
  background: #ffffff;
  border: 1px solid var(--border-color);
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 12px;
  transition: all 0.25s ease;
}
.fish-card-selected {
  border-color: var(--brand-primary);
  background: var(--brand-primary-soft);
}
.fc-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}
.fc-check {
  position: relative;
  cursor: pointer;
  flex-shrink: 0;
}
.fc-check input[type="checkbox"] {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
}
.fc-checkmark {
  display: block;
  width: 20px;
  height: 20px;
  border: 2px solid var(--border-strong);
  border-radius: 4px;
  background: #ffffff;
  transition: all 0.2s ease;
}
.fc-check input[type="checkbox"]:checked + .fc-checkmark {
  background: var(--brand-primary);
  border-color: var(--brand-primary);
}
.fc-check input[type="checkbox"]:checked + .fc-checkmark::after {
  content: "";
  position: absolute;
  top: 3px;
  left: 6px;
  width: 5px;
  height: 9px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}
.fc-id {
  font-family: "SF Mono", "Monaco", monospace;
  font-size: 15px;
  font-weight: 700;
  color: var(--text-primary);
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.fc-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}
.fc-status .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}
.fc-status.is-active {
  color: var(--success-color);
}
.fc-status.is-active .dot {
  background: var(--success-color);
  box-shadow: 0 0 0 3px rgba(34, 160, 107, 0.12);
}
.fc-status.is-done {
  color: var(--text-tertiary);
}
.fc-status.is-done .dot {
  background: var(--text-tertiary);
}
.fc-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}
.fc-meta-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.fc-meta-item .label {
  font-size: 11px;
  color: var(--text-tertiary);
  font-weight: 600;
}
.fc-meta-item .val {
  font-size: 13px;
  color: var(--text-primary);
  font-weight: 600;
}
.fc-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color);
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 700;
}
.status-indicator .dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
.status-indicator.is-active {
  color: var(--success-color);
}
.status-indicator.is-active .dot {
  background: var(--success-color);
  box-shadow: 0 0 0 4px rgba(34, 160, 107, 0.12);
}
.status-indicator.is-done {
  color: var(--text-tertiary);
}
.status-indicator.is-done .dot {
  background: var(--text-tertiary);
}

/* 批次卡片 */
.batch-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 22px;
  margin-top: 18px;
}
.batch-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 28px;
  border: 1px solid var(--border-color);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}
.batch-card:hover {
  transform: translateY(-5px) scale(1.01);
  box-shadow: var(--shadow-md);
  border-color: rgba(59, 111, 224, 0.18);
  background: white;
}
.bc-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}
.bc-id {
  font-size: 20px;
  font-weight: 800;
  color: var(--text-primary);
  font-family: "SF Mono", "Monaco", monospace;
  letter-spacing: -0.3px;
}
.bc-meta {
  display: flex;
  gap: 28px;
  margin-bottom: 22px;
}
.meta-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.meta-item .label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 600;
}
.meta-item .val {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}
.bc-progress {
  margin-bottom: 22px;
}
.prog-row {
  display: flex;
  align-items: center;
  gap: 14px;
}
.p-label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 600;
  width: 70px;
}
.mt-2 {
  margin-top: 10px;
}
.bc-footer {
  font-size: 13px;
  color: var(--text-tertiary);
  border-top: 1px dashed rgba(0, 0, 0, 0.08);
  padding-top: 18px;
  font-weight: 500;
}

/* 详情侧边栏 */
.detail-wrapper {
  padding: 0 12px;
}
.id-card {
  display: flex;
  align-items: center;
  gap: 18px;
  background: linear-gradient(
    135deg,
    rgba(59, 111, 224, 0.08) 0%,
    rgba(59, 111, 224, 0.03) 100%
  );
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 36px;
  border: 1px solid rgba(102, 181, 139, 0.16);
}
.id-icon {
  width: 56px;
  height: 56px;
  background: white;
  border-radius: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 28px;
  color: var(--brand-primary);
  box-shadow: 0 6px 16px rgba(102, 181, 139, 0.12);
}
.id-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.id-label {
  font-size: 13px;
  font-weight: 700;
  color: var(--brand-primary);
}
.id-val {
  font-size: 22px;
  font-weight: 800;
  color: var(--text-primary);
  font-family: "SF Mono", "Monaco", monospace;
  letter-spacing: -0.3px;
}

.section-title {
  font-size: 18px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 18px;
  letter-spacing: -0.3px;
}
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
  margin-bottom: 36px;
}
.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
  background: #ffffff;
  padding: 20px;
  border-radius: 10px;
  border: 1px solid var(--border-color);
}
.info-item span {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 600;
}
.info-item strong {
  font-size: 16px;
  color: var(--text-primary);
  font-weight: 700;
  letter-spacing: -0.2px;
}
.text-blue {
  color: var(--brand-primary) !important;
}
.text-gray {
  color: var(--text-tertiary) !important;
}

.custom-timeline {
  margin-top: 18px;
}
.custom-timeline h4 {
  margin: 0 0 8px 0;
  font-size: 15px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.2px;
}
.custom-timeline p {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  font-weight: 500;
}

/* 详情头部状态标签 */
.detail-status {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 700;
}
.detail-status.is-active {
  background: rgba(59, 111, 224, 0.1);
  color: var(--brand-primary);
}
.detail-status.is-done {
  background: rgba(100, 116, 139, 0.1);
  color: #64748b;
}

/* 关键指标芯片 */
.metric-chips {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 36px;
}
.metric-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #ffffff;
  padding: 14px 16px;
  border-radius: 10px;
  border: 1px solid var(--border-color);
}
.mc-icon {
  font-size: 24px;
}
.mc-data {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.mc-val {
  font-size: 17px;
  font-weight: 800;
  color: var(--text-primary);
  font-family: "SF Mono", "Monaco", monospace;
}
.mc-label {
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: 600;
}

/* 生命周期时间轴 */
.lifecycle-timeline {
  position: relative;
}
.lc-event {
  position: relative;
  display: flex;
  gap: 16px;
  padding-bottom: 24px;
}
.lc-dot {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}
.lc-event.entry .lc-dot {
  background: rgba(59, 111, 224, 0.12);
}
.lc-event.water .lc-dot {
  background: rgba(6, 182, 212, 0.12);
}
.lc-event.feed .lc-dot {
  background: rgba(245, 158, 11, 0.12);
}
.lc-event.weigh .lc-dot {
  background: rgba(168, 85, 247, 0.12);
}
.lc-event.harvest .lc-dot {
  background: rgba(16, 185, 129, 0.12);
}
.lc-line {
  position: absolute;
  left: 19px;
  top: 40px;
  bottom: 0;
  width: 2px;
  background: #e2e8f0;
}
.lc-content {
  flex: 1;
  min-width: 0;
}
.lc-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.lc-title {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
}
.lc-time {
  font-size: 12px;
  color: var(--text-tertiary);
  font-family: "SF Mono", "Monaco", monospace;
}
.lc-body {
  background: #f8fafc;
  border-radius: 8px;
  padding: 12px 14px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}
.lc-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.lcd-label {
  font-size: 11px;
  color: var(--text-tertiary);
  font-weight: 600;
}
.lcd-val {
  font-size: 13px;
  color: var(--text-primary);
  font-weight: 600;
}
.lc-empty {
  text-align: center;
  padding: 40px;
  color: var(--text-tertiary);
  font-size: 14px;
}

/* 二维码 */
.qr-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}
.qr-id {
  font-size: 15px;
  font-weight: 800;
  color: var(--brand-primary);
  background: rgba(102, 181, 139, 0.08);
  padding: 8px 20px;
  border-radius: 999px;
  margin-bottom: 26px;
  font-family: "SF Mono", "Monaco", monospace;
  border: 1px solid rgba(102, 181, 139, 0.14);
}
.qr-box {
  padding: 16px;
  background: white;
  border-radius: 12px;
  box-shadow: var(--shadow-md);
  margin-bottom: 22px;
}
.qr-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 28px;
  padding: 0 24px;
  font-weight: 500;
}
.download-btn {
  width: 100%;
  border-radius: 8px;
  height: 48px;
  font-weight: 700;
}

/* 批量操作栏 */
.batch-action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(
    135deg,
    rgba(102, 181, 139, 0.08) 0%,
    rgba(102, 181, 139, 0.03) 100%
  );
  border: 1px solid rgba(102, 181, 139, 0.16);
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 20px;
  animation: slideDown 0.3s ease-out;
}
@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.batch-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  color: var(--brand-primary);
  font-weight: 600;
}
.batch-info strong {
  font-size: 18px;
  font-weight: 800;
}
.batch-buttons {
  display: flex;
  gap: 12px;
}
.batch-buttons .el-button {
  border-radius: 8px;
  font-weight: 700;
}

/* 批次管理工具栏 */
.batch-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 18px;
  margin-bottom: 20px;
}
.batch-search-input {
  width: 320px;
}
.batch-stat {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 600;
}
.batch-stat strong {
  color: var(--brand-primary);
  font-size: 18px;
}

/* 批次卡片点击效果 */
.batch-card {
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}
.batch-card:hover {
  transform: translateY(-6px) scale(1.01);
  box-shadow: var(--shadow-md);
  border-color: rgba(59, 111, 224, 0.22);
  background: linear-gradient(
    135deg,
    rgba(255, 255, 255, 0.98) 0%,
    rgba(242, 245, 252, 0.98) 100%
  );
}
.batch-card .bc-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

@media (max-width: 992px) {
  .batch-grid {
    grid-template-columns: 1fr;
  }
  .filter-toolbar {
    flex-wrap: wrap;
    gap: 12px;
  }
  .filter-input {
    width: 100%;
  }
  .card-container {
    padding: 10px 16px 16px;
  }
  .batch-action-bar {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
  .batch-buttons {
    width: 100%;
    flex-wrap: wrap;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .page-title {
    font-size: 20px;
  }
  .stat-cards {
    grid-template-columns: 1fr;
  }
  .info-grid {
    grid-template-columns: 1fr;
  }
  .batch-search-input {
    width: 100%;
  }
  .batch-toolbar {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .card-container :deep(.el-tabs__header) {
    margin: 0;
  }
  .card-container :deep(.el-tabs__item) {
    font-size: 14px;
    height: 52px;
    line-height: 52px;
    padding: 0 12px;
  }
  .tab-label {
    gap: 4px;
  }
  .modern-table {
    display: none !important;
  }
  .mobile-card-list {
    display: flex;
    flex-direction: column;
  }
  .pagination-wrap :deep(.el-pagination) {
    flex-wrap: wrap;
    justify-content: center;
    gap: 8px;
  }
  .pagination-wrap :deep(.el-pagination .el-pagination__jump) {
    display: none;
  }
}

@media (max-width: 576px) {
  .trace-dashboard {
    gap: 16px;
  }
  .filter-toolbar {
    flex-direction: column;
  }
  .filter-input {
    width: 100%;
  }
  .filter-btn {
    width: 100%;
  }
  .id-card {
    flex-direction: column;
    text-align: center;
  }
  .card-container {
    padding: 10px 12px 12px;
    border-radius: 8px;
  }
  .pagination-wrap :deep(.el-pagination .el-pagination__sizes) {
    display: none;
  }
  .batch-card {
    padding: 18px;
  }
  .bc-meta {
    gap: 16px;
  }
}
</style>
