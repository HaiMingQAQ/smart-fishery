<template>
  <div class="trace-public">
    <!-- 顶部头部 -->
    <div class="tp-header">
      <div class="tp-logo">
        <span class="tp-logo-icon">🐟</span>
        <span class="tp-logo-text">智慧渔业溯源</span>
      </div>
      <div class="tp-verified">
        <span class="verified-dot"></span> 已验证
      </div>
    </div>

    <!-- 加载中 -->
    <div v-if="loading" class="tp-loading">
      <div class="spinner"></div>
      <p>正在查询溯源信息...</p>
    </div>

    <!-- 溯源内容 -->
    <div v-else-if="fish" class="tp-body">
      <!-- 鱼卡片 -->
      <div class="tp-fish-card">
        <div class="tp-fish-icon">🐟</div>
        <div class="tp-fish-id">{{ fish.fishId }}</div>
        <div class="tp-fish-status" :class="fish.status === '养殖中' ? 'active' : 'done'">
          {{ fish.status === '养殖中' ? '养殖中 · 品质监控中' : '已出栏 · 可溯源' }}
        </div>
      </div>

      <!-- 基本信息 -->
      <div class="tp-section">
        <div class="tp-section-title">
          <span class="tp-st-icon">📋</span> 基本信息
        </div>
        <div class="tp-info-list">
          <div class="tp-info-row">
            <span class="tp-il">品种</span>
            <span class="tp-iv">三沙湾大黄鱼</span>
          </div>
          <div class="tp-info-row">
            <span class="tp-il">批次号</span>
            <span class="tp-iv mono">{{ fish.batchId }}</span>
          </div>
          <div class="tp-info-row">
            <span class="tp-il">网箱编号</span>
            <span class="tp-iv">{{ fish.boxId }}</span>
          </div>
          <div class="tp-info-row">
            <span class="tp-il">规格</span>
            <span class="tp-iv">{{ fish.size }}</span>
          </div>
          <div class="tp-info-row">
            <span class="tp-il">入箱时间</span>
            <span class="tp-iv">{{ fish.inTime }}</span>
          </div>
          <div class="tp-info-row" v-if="fish.status === '已出栏'">
            <span class="tp-il">出栏时间</span>
            <span class="tp-iv">{{ fish.outTime || '—' }}</span>
          </div>
          <div class="tp-info-row">
            <span class="tp-il">养殖天数</span>
            <span class="tp-iv highlight">{{ calcDays(fish.inTime) }} 天</span>
          </div>
        </div>
      </div>

      <!-- 养殖过程 -->
      <div class="tp-section">
        <div class="tp-section-title">
          <span class="tp-st-icon">🔄</span> 养殖过程追溯
        </div>
        <div class="tp-section-desc">以下为该鱼所在网箱的记录数据</div>

        <!-- 水质记录 -->
        <div v-if="waterRecords.length > 0" class="tp-sub-section">
          <div class="tp-sub-title">水质检测记录（所属网箱）</div>
          <div class="tp-timeline">
            <div
              v-for="(event, idx) in waterRecords"
              :key="'wq-' + idx"
              class="tp-tl-item"
            >
              <div class="tp-tl-dot water">
                <span>💧</span>
              </div>
              <div class="tp-tl-line" v-if="idx < waterRecords.length - 1"></div>
              <div class="tp-tl-content">
                <div class="tp-tl-header">
                  <span class="tp-tl-title">水质检测</span>
                  <span class="tp-tl-time">{{ formatTime(event.time) }}</span>
                </div>
                <div class="tp-tl-body">
                  <div class="tp-tl-detail">
                    <span class="tp-tl-dk">水温</span>
                    <span class="tp-tl-dv">{{ event.temp ?? '--' }}°C</span>
                  </div>
                  <div class="tp-tl-detail">
                    <span class="tp-tl-dk">溶氧</span>
                    <span class="tp-tl-dv">{{ event.oxygen ?? '--' }}mg/L</span>
                  </div>
                  <div class="tp-tl-detail">
                    <span class="tp-tl-dk">pH值</span>
                    <span class="tp-tl-dv">{{ event.ph ?? '--' }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 投喂记录 -->
        <div v-if="feedRecords.length > 0" class="tp-sub-section">
          <div class="tp-sub-title">投喂记录（所属网箱）</div>
          <div class="tp-timeline">
            <div
              v-for="(event, idx) in feedRecords"
              :key="'feed-' + idx"
              class="tp-tl-item"
            >
              <div class="tp-tl-dot feed">
                <span>🐠</span>
              </div>
              <div class="tp-tl-line" v-if="idx < feedRecords.length - 1"></div>
              <div class="tp-tl-content">
                <div class="tp-tl-header">
                  <span class="tp-tl-title">投喂记录</span>
                  <span class="tp-tl-time">{{ formatTime(event.time) }}</span>
                </div>
                <div class="tp-tl-body">
                  <div class="tp-tl-detail">
                    <span class="tp-tl-dk">实际投喂量</span>
                    <span class="tp-tl-dv">{{ event.feedNum ?? '--' }}kg</span>
                  </div>
                  <div class="tp-tl-detail" v-if="event.suggestNum">
                    <span class="tp-tl-dk">推荐投喂量</span>
                    <span class="tp-tl-dv">{{ event.suggestNum }}kg</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 暂无记录 -->
        <div v-if="waterRecords.length === 0 && feedRecords.length === 0" class="tp-empty-data">
          <p>暂无水质和投喂记录数据</p>
        </div>
      </div>

      <!-- 企业信息 -->
      <div class="tp-section tp-company">
        <div class="tp-section-title">
          <span class="tp-st-icon">🏭</span> 养殖企业
        </div>
        <div class="tp-company-info">
          <div class="tp-ci-name">宁德三沙湾智慧渔业有限公司</div>
          <div class="tp-ci-detail">📍 福建省宁德市霞浦县三沙镇</div>
          <div class="tp-ci-detail">📞 400-888-9999</div>
          <div class="tp-ci-detail">🕐 服务时间: 08:00 - 18:00</div>
        </div>
      </div>

      <!-- 底部 -->
      <div class="tp-footer">
        <div class="tp-f-badge">区块链存证</div>
        <p>本溯源数据由智慧渔业管理系统提供</p>
        <p>数据一经上链，不可篡改</p>
      </div>
    </div>

    <!-- 未找到 -->
    <div v-else class="tp-not-found">
      <div class="tp-nf-icon">🔍</div>
      <h3>未找到溯源信息</h3>
      <p>该鱼档案不存在，或后端服务暂不可用</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRoute } from "vue-router";

const route = useRoute();
const loading = ref(true);
const fish = ref<any>(null);
const waterRecords = ref<any[]>([]);
const feedRecords = ref<any[]>([]);

const calcDays = (inTime: string) => {
  if (!inTime) return 0;
  const d = new Date(inTime);
  const now = new Date();
  return Math.max(0, Math.floor((now.getTime() - d.getTime()) / 86400000));
};

const formatTime = (t: string) => {
  if (!t) return "--";
  return t.replace("T", " ").substring(0, 16);
};

onMounted(async () => {
  const fishId = route.params.fishId as string;
  loading.value = true;

  try {
    const res = await fetch(`/api/trace/public/${fishId}`);
    if (res.ok) {
      const result = await res.json();
      if (result.code === 200 && result.data) {
        const data = result.data;
        fish.value = data;
        waterRecords.value = data.waterQualityRecords || [];
        feedRecords.value = data.feedRecords || [];
        loading.value = false;
        return;
      }
    }
  } catch (e) {
    console.error("Failed to fetch trace data", e);
  }

  // Backend unavailable: show error instead of mock data
  loading.value = false;
  fish.value = null;
});
</script>

<style scoped>
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

.trace-public {
  min-height: 100vh;
  background: linear-gradient(180deg, #f0f5ff 0%, #f8fafc 30%);
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
}

/* 头部 */
.tp-header {
  background: linear-gradient(135deg, #3b6fe0 0%, #2563eb 100%);
  color: white;
  padding: 20px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 10;
  box-shadow: 0 2px 12px rgba(59, 111, 224, 0.3);
}
.tp-logo {
  display: flex;
  align-items: center;
  gap: 10px;
}
.tp-logo-icon {
  font-size: 28px;
}
.tp-logo-text {
  font-size: 18px;
  font-weight: 700;
}
.tp-verified {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.2);
  padding: 6px 14px;
  border-radius: 20px;
}
.verified-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #4ade80;
  animation: pulse-dot 2s infinite;
}

@keyframes pulse-dot {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.4; }
}

/* 加载中 */
.tp-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 0;
  gap: 20px;
}
.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e2e8f0;
  border-top-color: #3b6fe0;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
.tp-loading p {
  color: #94a3b8;
  font-size: 15px;
}

/* 内容区 */
.tp-body {
  max-width: 600px;
  margin: 0 auto;
  padding: 16px;
}

/* 鱼卡片 */
.tp-fish-card {
  background: white;
  border-radius: 16px;
  padding: 32px 24px;
  text-align: center;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: 1px solid rgba(59, 111, 224, 0.1);
}
.tp-fish-icon {
  font-size: 48px;
  margin-bottom: 12px;
}
.tp-fish-id {
  font-size: 20px;
  font-weight: 800;
  color: #1e293b;
  font-family: "SF Mono", "Monaco", monospace;
  margin-bottom: 8px;
}
.tp-fish-status {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}
.tp-fish-status.active {
  background: rgba(59, 111, 224, 0.1);
  color: #3b6fe0;
}
.tp-fish-status.done {
  background: rgba(16, 185, 129, 0.1);
  color: #10b981;
}

/* 段落 */
.tp-section {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.tp-section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}
.tp-st-icon {
  font-size: 18px;
}

/* 信息列表 */
.tp-info-list {
  display: flex;
  flex-direction: column;
}
.tp-info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f8fafc;
}
.tp-info-row:last-child {
  border-bottom: none;
}
.tp-il {
  font-size: 14px;
  color: #94a3b8;
  font-weight: 500;
}
.tp-iv {
  font-size: 14px;
  color: #1e293b;
  font-weight: 600;
}
.tp-iv.mono {
  font-family: "SF Mono", "Monaco", monospace;
  font-size: 13px;
}
.tp-iv.highlight {
  color: #3b6fe0;
  font-weight: 700;
}

/* 时间轴 */
.tp-timeline {
  position: relative;
}
.tp-tl-item {
  position: relative;
  display: flex;
  gap: 14px;
  padding-bottom: 20px;
}
.tp-tl-dot {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}
.tp-tl-dot.entry { background: rgba(59, 111, 224, 0.12); }
.tp-tl-dot.water { background: rgba(6, 182, 212, 0.12); }
.tp-tl-dot.feed { background: rgba(245, 158, 11, 0.12); }
.tp-tl-dot.harvest { background: rgba(16, 185, 129, 0.12); }
.tp-tl-line {
  position: absolute;
  left: 17px;
  top: 36px;
  bottom: 0;
  width: 2px;
  background: #e2e8f0;
}
.tp-tl-content {
  flex: 1;
  min-width: 0;
}
.tp-tl-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.tp-tl-title {
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
}
.tp-tl-time {
  font-size: 11px;
  color: #94a3b8;
  font-family: "SF Mono", "Monaco", monospace;
}
.tp-tl-body {
  background: #f8fafc;
  border-radius: 8px;
  padding: 10px 12px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
}
.tp-tl-detail {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.tp-tl-dk {
  font-size: 11px;
  color: #94a3b8;
}
.tp-tl-dv {
  font-size: 12px;
  color: #1e293b;
  font-weight: 600;
}

/* 企业信息 */
.tp-company-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.tp-ci-name {
  font-size: 16px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 4px;
}
.tp-ci-detail {
  font-size: 13px;
  color: #64748b;
  line-height: 1.6;
}

/* 底部 */
.tp-footer {
  text-align: center;
  padding: 32px 0 48px;
}
.tp-f-badge {
  display: inline-block;
  background: linear-gradient(135deg, #3b6fe0, #2563eb);
  color: white;
  font-size: 12px;
  font-weight: 700;
  padding: 6px 16px;
  border-radius: 20px;
  margin-bottom: 12px;
}
.tp-footer p {
  font-size: 12px;
  color: #94a3b8;
  margin: 4px 0;
}

/* 未找到 */
.tp-not-found {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 24px;
  text-align: center;
}
.tp-nf-icon {
  font-size: 64px;
  margin-bottom: 20px;
}
.tp-not-found h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 8px;
}
.tp-not-found p {
  font-size: 14px;
  color: #94a3b8;
}

/* 暂无数据 */
.tp-empty-data {
  text-align: center;
  padding: 40px 0;
  color: #94a3b8;
  font-size: 14px;
}
.tp-section-desc {
  font-size: 12px;
  color: #94a3b8;
  margin-top: -10px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}
.tp-sub-section {
  margin-bottom: 20px;
}
.tp-sub-title {
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  margin-bottom: 12px;
  padding-left: 4px;
}

/* 移动端适配 */
@media (max-width: 480px) {
  .tp-header { padding: 16px; }
  .tp-logo-text { font-size: 16px; }
  .tp-body { padding: 12px; }
  .tp-fish-card { padding: 24px 16px; }
  .tp-fish-icon { font-size: 40px; }
  .tp-fish-id { font-size: 17px; }
  .tp-section { padding: 16px; }
  .tp-tl-body { grid-template-columns: 1fr; }
}
</style>
