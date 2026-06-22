<template>
  <div class="surveillance-page">
    <!-- 顶部控制栏 -->
    <div class="sv-header">
      <div class="sv-title-area">
        <h2 class="sv-title">视频监控中心</h2>
        <div class="sv-live-badge"><span class="live-dot"></span> 实时</div>
      </div>
      <div class="sv-controls">
        <div class="sv-view-switch">
          <button :class="{ active: gridLayout === 4 }" @click="gridLayout = 4" title="2×2">
            <el-icon><Grid /></el-icon>
          </button>
          <button :class="{ active: gridLayout === 6 }" @click="gridLayout = 6" title="3×2">
            <el-icon><Menu /></el-icon>
          </button>
          <button :class="{ active: gridLayout === 9 }" @click="gridLayout = 9" title="3×3">
            <el-icon><MoreFilled /></el-icon>
          </button>
        </div>
        <div class="sv-time">{{ currentTime }}</div>
      </div>
    </div>

    <!-- 监控网格 -->
    <div class="sv-grid" :class="'sv-grid-' + gridLayout">
      <div
        v-for="cam in visibleCameras"
        :key="cam.id"
        class="sv-camera"
        :class="{ 'sv-offline': !cam.online, 'sv-selected': selectedCam === cam.id }"
        @click="selectedCam = cam.id"
      >
        <!-- 视频区域 -->
        <div class="sv-video-area">
          <!-- 模拟视频画面 -->
          <div class="sv-feed" :style="{ background: cam.bg }">
            <div class="sv-scanline"></div>
            <div class="sv-noise"></div>
            <div class="sv-wave">
              <svg viewBox="0 0 200 40" preserveAspectRatio="none">
                <path d="M0,20 Q25,5 50,20 T100,20 T150,20 T200,20 V40 H0Z" fill="rgba(34,160,107,0.15)" />
                <path d="M0,22 Q25,8 50,22 T100,22 T150,22 T200,22 V40 H0Z" fill="rgba(34,160,107,0.1)" />
              </svg>
            </div>
            <!-- 相机图标（无信号时） -->
            <div v-if="!cam.online" class="sv-no-signal">
              <el-icon :size="48"><VideoCameraFilled /></el-icon>
              <span>信号中断</span>
            </div>
            <!-- 水面模拟 -->
            <div v-else class="sv-water-overlay"></div>
          </div>

          <!-- 信息叠加层 -->
          <div class="sv-overlay-top">
            <span class="sv-cam-name">{{ cam.name }}</span>
            <span class="sv-rec" v-if="cam.online"><span class="rec-dot"></span>REC</span>
          </div>
          <div class="sv-overlay-bottom">
            <span class="sv-cam-time">{{ currentTime }}</span>
            <span class="sv-cam-area">{{ cam.area }}</span>
          </div>

          <!-- 全屏按钮 -->
          <button class="sv-fullscreen" @click.stop="toggleFullscreen(cam)" title="放大">
            <el-icon><FullScreen /></el-icon>
          </button>
        </div>

        <!-- 相机信息 -->
        <div class="sv-cam-info">
          <div class="sv-cam-status">
            <span class="sv-status-dot" :class="cam.online ? 'online' : 'offline'"></span>
            {{ cam.online ? '在线' : '离线' }}
          </div>
          <div class="sv-cam-meta">
            <span v-if="cam.oxygen != null">溶氧 {{ cam.oxygen }}mg/L</span>
            <span v-if="cam.temp != null">水温 {{ cam.temp }}°C</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部状态栏 -->
    <div class="sv-footer">
      <div class="sv-footer-left">
        <span class="sv-stat">
          <el-icon><VideoCamera /></el-icon>
          共 {{ cameras.length }} 路
        </span>
        <span class="sv-stat online-count">
          <span class="sv-status-dot online"></span>
          {{ cameras.filter(c => c.online).length }} 在线
        </span>
        <span class="sv-stat offline-count" v-if="cameras.filter(c => !c.online).length > 0">
          <span class="sv-status-dot offline"></span>
          {{ cameras.filter(c => !c.online).length }} 离线
        </span>
      </div>
      <div class="sv-footer-right">
        <span class="sv-stat">清晰度: 1080P</span>
        <span class="sv-stat">帧率: 25fps</span>
        <span class="sv-stat">编码: H.264</span>
      </div>
    </div>

    <!-- 放大弹窗 -->
    <el-dialog
      v-model="fullscreenVisible"
      :title="fullscreenCam?.name + ' - 详细画面'"
      width="80%"
      top="5vh"
      class="sv-dialog"
    >
      <div class="sv-fullscreen-feed" v-if="fullscreenCam">
        <div class="sv-feed sv-feed-large" :style="{ background: fullscreenCam.bg }">
          <div class="sv-scanline"></div>
          <div class="sv-noise"></div>
          <div class="sv-wave">
            <svg viewBox="0 0 200 40" preserveAspectRatio="none">
              <path d="M0,20 Q25,5 50,20 T100,20 T150,20 T200,20 V40 H0Z" fill="rgba(34,160,107,0.15)" />
            </svg>
          </div>
          <div class="sv-water-overlay"></div>
        </div>
        <div class="sv-fullscreen-info">
          <div class="sv-fi-item">
            <span class="sv-fi-label">摄像头</span>
            <span class="sv-fi-val">{{ fullscreenCam.name }}</span>
          </div>
          <div class="sv-fi-item">
            <span class="sv-fi-label">区域</span>
            <span class="sv-fi-val">{{ fullscreenCam.area }}</span>
          </div>
          <div class="sv-fi-item">
            <span class="sv-fi-label">溶氧</span>
            <span class="sv-fi-val">{{ fullscreenCam.oxygen ?? '--' }} mg/L</span>
          </div>
          <div class="sv-fi-item">
            <span class="sv-fi-label">水温</span>
            <span class="sv-fi-val">{{ fullscreenCam.temp ?? '--' }} °C</span>
          </div>
          <div class="sv-fi-item">
            <span class="sv-fi-label">状态</span>
            <span class="sv-fi-val" :class="fullscreenCam.online ? 'is-online' : 'is-offline'">
              {{ fullscreenCam.online ? '在线' : '离线' }}
            </span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from "vue";
import request from "../api/request";
import {
  Grid, Menu, MoreFilled, VideoCamera, VideoCameraFilled, FullScreen,
} from "@element-plus/icons-vue";

interface Camera {
  id: string;
  name: string;
  area: string;
  online: boolean;
  oxygen: number | null;
  temp: number | null;
  bg: string;
}

const gridLayout = ref(6);
const selectedCam = ref("");
const currentTime = ref("");
const cameras = ref<Camera[]>([]);
const fullscreenVisible = ref(false);
const fullscreenCam = ref<Camera | null>(null);

// 根据网箱数据生成摄像头列表
const visibleCameras = computed(() => cameras.value);

const colors = [
  "linear-gradient(135deg, #0a1628 0%, #0d2818 40%, #0f3018 100%)",
  "linear-gradient(135deg, #0a1628 0%, #0a1e30 40%, #0c2535 100%)",
  "linear-gradient(135deg, #0f1a2e 0%, #0a2518 40%, #0d2d20 100%)",
  "linear-gradient(135deg, #0a1628 0%, #12201a 40%, #0a2818 100%)",
  "linear-gradient(135deg, #0d1a28 0%, #0a2020 40%, #0c2d1a 100%)",
  "linear-gradient(135deg, #0a1420 0%, #0d2518 40%, #0f2a1c 100%)",
  "linear-gradient(135deg, #0c1828 0%, #0a2218 40%, #0e2d20 100%)",
  "linear-gradient(135deg, #0a1628 0%, #0d1e1a 40%, #0c2518 100%)",
  "linear-gradient(135deg, #0d1628 0%, #0a201c 40%, #0c2a20 100%)",
];

const updateTime = () => {
  const now = new Date();
  currentTime.value = now.toLocaleString("zh-CN", {
    year: "numeric", month: "2-digit", day: "2-digit",
    hour: "2-digit", minute: "2-digit", second: "2-digit",
  });
};

const toggleFullscreen = (cam: Camera) => {
  fullscreenCam.value = cam;
  fullscreenVisible.value = true;
};

const fetchCameras = async () => {
  try {
    const res: any[] = await request.get("/monitor/boxes");
    cameras.value = (res || []).map((item: any, idx: number) => ({
      id: item.box.boxId,
      name: item.box.boxName,
      area: item.box.area || "未分区",
      online: item.box.online,
      oxygen: item.latestWaterQuality?.oxygen ?? null,
      temp: item.latestWaterQuality?.temp ?? null,
      bg: colors[idx % colors.length],
    }));
  } catch {
    // 如果API失败，用模拟数据
    cameras.value = [
      { id: "box1", name: "摄像头-1号鱼缸", area: "A区", online: true, oxygen: 6.5, temp: 25.4, bg: colors[0] },
      { id: "box2", name: "摄像头-2号鱼缸", area: "A区", online: true, oxygen: 4.2, temp: 26.1, bg: colors[1] },
      { id: "box3", name: "摄像头-3号鱼缸", area: "B区", online: false, oxygen: null, temp: null, bg: colors[2] },
      { id: "box001", name: "摄像头-网箱001", area: "三沙湾A区", online: true, oxygen: 5.8, temp: 24.5, bg: colors[3] },
      { id: "box002", name: "摄像头-网箱002", area: "三沙湾A区", online: true, oxygen: 3.1, temp: 25.0, bg: colors[4] },
      { id: "box003", name: "摄像头-网箱003", area: "三沙湾B区", online: false, oxygen: null, temp: null, bg: colors[5] },
      { id: "box4", name: "摄像头-4号鱼缸", area: "B区", online: true, oxygen: 4.8, temp: 24.0, bg: colors[6] },
      { id: "box5", name: "摄像头-5号鱼缸", area: "C区", online: true, oxygen: 2.5, temp: 26.3, bg: colors[7] },
    ];
  }
};

let timer: any = null;
onMounted(() => {
  updateTime();
  timer = setInterval(updateTime, 1000);
  fetchCameras();
});
onUnmounted(() => {
  clearInterval(timer);
});
</script>

<style scoped>
.surveillance-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: calc(100vh - 140px);
}

/* ── 顶部控制栏 ── */
.sv-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(255, 255, 255, 0.96);
  border-radius: 12px;
  padding: 14px 22px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}
.sv-title-area {
  display: flex;
  align-items: center;
  gap: 12px;
}
.sv-title {
  margin: 0;
  font-size: 20px;
  font-weight: 800;
  color: var(--text-primary);
}
.sv-live-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  background: rgba(205, 91, 80, 0.08);
  color: #cd5b50;
  font-size: 12px;
  font-weight: 700;
  padding: 4px 10px;
  border-radius: 999px;
}
.live-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #cd5b50;
  animation: pulse-live 1.5s ease-in-out infinite;
}
@keyframes pulse-live {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}
.sv-controls {
  display: flex;
  align-items: center;
  gap: 16px;
}
.sv-view-switch {
  display: flex;
  background: #f1f5f9;
  border-radius: 8px;
  padding: 2px;
}
.sv-view-switch button {
  width: 36px;
  height: 32px;
  border: none;
  background: transparent;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
  transition: all 0.2s;
}
.sv-view-switch button.active {
  background: #ffffff;
  color: var(--brand-primary);
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
.sv-time {
  font-family: "SF Mono", "Monaco", monospace;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  background: #f8fafc;
  padding: 6px 12px;
  border-radius: 6px;
}

/* ── 监控网格 ── */
.sv-grid {
  display: grid;
  gap: 12px;
  flex: 1;
}
.sv-grid-4 { grid-template-columns: repeat(2, 1fr); }
.sv-grid-6 { grid-template-columns: repeat(3, 1fr); }
.sv-grid-9 { grid-template-columns: repeat(3, 1fr); }

/* ── 单个摄像头 ── */
.sv-camera {
  background: #0c1420;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}
.sv-camera:hover {
  border-color: rgba(59, 111, 224, 0.5);
  transform: scale(1.01);
}
.sv-camera.sv-selected {
  border-color: var(--brand-primary);
  box-shadow: 0 0 0 3px rgba(59, 111, 224, 0.2);
}
.sv-camera.sv-offline {
  opacity: 0.7;
}

.sv-video-area {
  position: relative;
  aspect-ratio: 16 / 9;
  overflow: hidden;
}
.sv-feed {
  width: 100%;
  height: 100%;
  position: relative;
}

/* 扫描线效果 */
.sv-scanline {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: rgba(255, 255, 255, 0.06);
  animation: scanline 4s linear infinite;
  z-index: 2;
  pointer-events: none;
}
@keyframes scanline {
  0% { top: 0; }
  100% { top: 100%; }
}

/* 噪点效果 */
.sv-noise {
  position: absolute;
  inset: 0;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.85' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)' opacity='0.03'/%3E%3C/svg%3E");
  opacity: 0.4;
  z-index: 1;
  pointer-events: none;
}

/* 水波纹动画 */
.sv-wave {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 35%;
  z-index: 2;
  pointer-events: none;
  animation: wave-drift 6s ease-in-out infinite;
}
.sv-wave svg {
  width: 100%;
  height: 100%;
}
@keyframes wave-drift {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(-8px); }
}

.sv-water-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 30%;
  background: linear-gradient(to top, rgba(34, 160, 107, 0.12), transparent);
  z-index: 1;
  pointer-events: none;
}

/* 无信号 */
.sv-no-signal {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
  font-weight: 600;
  z-index: 3;
  background: rgba(0, 0, 0, 0.3);
}

/* 叠加信息 */
.sv-overlay-top {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: linear-gradient(to bottom, rgba(0,0,0,0.5), transparent);
  z-index: 4;
}
.sv-cam-name {
  font-size: 13px;
  font-weight: 700;
  color: #ffffff;
  text-shadow: 0 1px 2px rgba(0,0,0,0.5);
}
.sv-rec {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 11px;
  font-weight: 700;
  color: #ef4444;
}
.rec-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #ef4444;
  animation: pulse-live 1.5s ease-in-out infinite;
}

.sv-overlay-bottom {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  padding: 8px 12px;
  background: linear-gradient(to top, rgba(0,0,0,0.5), transparent);
  z-index: 4;
}
.sv-cam-time, .sv-cam-area {
  font-size: 11px;
  font-family: "SF Mono", "Monaco", monospace;
  color: rgba(255, 255, 255, 0.8);
  text-shadow: 0 1px 2px rgba(0,0,0,0.5);
}

/* 全屏按钮 */
.sv-fullscreen {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 30px;
  height: 30px;
  border: none;
  background: rgba(0, 0, 0, 0.4);
  color: rgba(255, 255, 255, 0.7);
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 5;
  opacity: 0;
  transition: all 0.2s;
}
.sv-camera:hover .sv-fullscreen {
  opacity: 1;
}
.sv-fullscreen:hover {
  background: rgba(0, 0, 0, 0.7);
  color: #ffffff;
}

/* 相机信息 */
.sv-cam-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #0f1a28;
}
.sv-cam-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.7);
}
.sv-status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
}
.sv-status-dot.online { background: #22a06b; box-shadow: 0 0 6px rgba(34, 160, 107, 0.5); }
.sv-status-dot.offline { background: #64748b; }
.sv-cam-meta {
  display: flex;
  gap: 12px;
  font-size: 11px;
  font-family: "SF Mono", "Monaco", monospace;
  color: rgba(255, 255, 255, 0.5);
}

/* ── 底部状态栏 ── */
.sv-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(255, 255, 255, 0.96);
  border-radius: 10px;
  padding: 10px 20px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}
.sv-footer-left, .sv-footer-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.sv-stat {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
}

/* ── 放大弹窗 ── */
.sv-fullscreen-feed {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.sv-feed-large {
  aspect-ratio: 16 / 9;
  border-radius: 8px;
}
.sv-fullscreen-info {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}
.sv-fi-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.sv-fi-label {
  font-size: 12px;
  color: var(--text-tertiary);
  font-weight: 600;
}
.sv-fi-val {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}
.is-online { color: #22a06b; }
.is-offline { color: #cd5b50; }

/* ── 响应式 ── */
@media (max-width: 992px) {
  .sv-grid-6 { grid-template-columns: repeat(2, 1fr); }
  .sv-grid-9 { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 768px) {
  .sv-header { flex-direction: column; gap: 12px; align-items: flex-start; }
  .sv-controls { width: 100%; justify-content: space-between; }
  .sv-grid-4, .sv-grid-6, .sv-grid-9 { grid-template-columns: 1fr; }
  .sv-footer { flex-direction: column; gap: 8px; }
  .sv-footer-right { display: none; }
  .sv-cam-meta { display: none; }
}
</style>
