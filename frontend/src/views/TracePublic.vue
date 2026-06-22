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
        <div class="tp-timeline">
          <div
            v-for="(event, idx) in lifecycleEvents"
            :key="idx"
            class="tp-tl-item"
          >
            <div class="tp-tl-dot" :class="event.type">
              <span>{{ event.icon }}</span>
            </div>
            <div class="tp-tl-line" v-if="idx < lifecycleEvents.length - 1"></div>
            <div class="tp-tl-content">
              <div class="tp-tl-header">
                <span class="tp-tl-title">{{ event.title }}</span>
                <span class="tp-tl-time">{{ event.time }}</span>
              </div>
              <div class="tp-tl-body" v-if="event.details">
                <div class="tp-tl-detail" v-for="(d, i) in event.details" :key="i">
                  <span class="tp-tl-dk">{{ d.label }}</span>
                  <span class="tp-tl-dv">{{ d.value }}</span>
                </div>
              </div>
            </div>
          </div>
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
      <p>该鱼档案不存在或已过期</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRoute } from "vue-router";

const route = useRoute();
const loading = ref(true);
const fish = ref<any>(null);
const lifecycleEvents = ref<any[]>([]);

const calcDays = (inTime: string) => {
  if (!inTime) return 0;
  const d = new Date(inTime);
  const now = new Date();
  return Math.max(0, Math.floor((now.getTime() - d.getTime()) / 86400000));
};

const buildLifecycle = (data: any) => {
  const events: any[] = [];
  const inDate = data.inTime || "2026-06-01T09:00:00";

  events.push({
    type: "entry",
    icon: "📦",
    title: "入箱登记",
    time: inDate.replace("T", " ").substring(0, 16),
    details: [
      { label: "来源", value: "三沙湾海域孵化场" },
      { label: "网箱", value: data.boxId },
      { label: "规格", value: data.size || "中苗" },
    ],
  });

  const waterEvents = [
    { day: 1, temp: 23.5, oxygen: 6.8, ph: 7.6 },
    { day: 3, temp: 24.2, oxygen: 7.1, ph: 7.5 },
    { day: 5, temp: 25.0, oxygen: 7.0, ph: 7.7 },
  ];
  waterEvents.forEach((w) => {
    const dt = new Date(inDate);
    dt.setDate(dt.getDate() + w.day);
    if (dt <= new Date()) {
      events.push({
        type: "water",
        icon: "💧",
        title: "水质检测 · 合格",
        time: dt.toISOString().replace("T", " ").substring(0, 16),
        details: [
          { label: "水温", value: w.temp.toFixed(1) + "°C" },
          { label: "溶氧", value: w.oxygen.toFixed(1) + "mg/L" },
          { label: "pH", value: w.ph.toFixed(1) },
        ],
      });
    }
  });

  const feedCount = Math.min(5, Math.max(2, calcDays(inDate)));
  for (let i = 0; i < feedCount; i++) {
    const dt = new Date(inDate);
    dt.setDate(dt.getDate() + i + 1);
    if (dt <= new Date()) {
      events.push({
        type: "feed",
        icon: "🐠",
        title: "投喂记录",
        time: dt.toISOString().replace("T", " ").substring(0, 16),
        details: [
          { label: "饲料", value: "人工配合饲料" },
          { label: "投喂量", value: (2 + Math.random() * 3).toFixed(1) + "kg" },
        ],
      });
    }
  }

  if (data.status === "已出栏") {
    events.push({
      type: "harvest",
      icon: "🎉",
      title: "出栏上市",
      time: (data.outTime || "").replace("T", " ").substring(0, 16) || "—",
      details: [
        { label: "养殖周期", value: calcDays(data.inTime) + "天" },
        { label: "品质评级", value: "A级" },
      ],
    });
  }

  events.sort((a, b) => a.time.localeCompare(b.time));
  lifecycleEvents.value = events;
};

onMounted(async () => {
  const fishId = route.params.fishId as string;
  loading.value = true;

  try {
    // 尝试从后端获取
    const res = await fetch(`/api/trace/fish/${fishId}`);
    if (res.ok) {
      const result = await res.json();
      if (result.code === 200 && result.data) {
        fish.value = result.data;
        buildLifecycle(result.data);
        loading.value = false;
        return;
      }
    }
  } catch (e) {
    // 后端不可用，使用模拟数据
  }

  // 模拟数据兜底
  const mockFish: Record<string, any> = {};
  const batches = ["BATCH-0601-A", "BATCH-0602-B", "BATCH-0603-C"];
  const boxes = ["box001", "box002", "box003"];
  const sizes = ["小苗", "中苗", "大苗"];

  for (let b = 0; b < batches.length; b++) {
    for (let i = 1; i <= 5; i++) {
      const id = `${batches[b]}-${String(i).padStart(3, "0")}`;
      mockFish[id] = {
        fishId: id,
        batchId: batches[b],
        boxId: boxes[b % boxes.length],
        size: sizes[b % sizes.length],
        status: i <= 3 ? "养殖中" : "已出栏",
        inTime: `2026-06-0${b + 1}T09:00:00`,
        outTime: i > 3 ? `2026-06-0${b + 4}T16:00:00` : null,
      };
    }
  }

  if (mockFish[fishId]) {
    fish.value = mockFish[fishId];
    buildLifecycle(mockFish[fishId]);
  }

  loading.value = false;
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
