<template>
  <div class="weather-page">
    <!-- 预警横幅 -->
    <div v-if="weatherAlerts.length > 0" class="alert-banner">
      <div class="ab-icon"><el-icon :size="20"><WarningFilled /></el-icon></div>
      <div class="ab-content">
        <span class="ab-title">气象预警</span>
        <span v-for="(a, i) in weatherAlerts" :key="i" class="ab-msg">{{ a }}</span>
      </div>
    </div>

    <!-- 主体三列 -->
    <div class="w-main-row">
      <!-- 左：实时天气大卡 -->
      <div class="w-card w-now">
        <div class="wn-header">
          <div class="wn-loc"><el-icon><Location /></el-icon> 宁德 · 三沙湾</div>
          <div class="wn-time">{{ weatherTime }}</div>
        </div>
        <div class="wn-hero">
          <div class="wn-emoji">{{ weatherEmoji }}</div>
          <div class="wn-temp-big">{{ weather.temp ?? "--" }}°</div>
        </div>
        <div class="wn-desc-big">{{ weatherDesc }} · 体感 {{ weather.feelsLike ?? "--" }}°C</div>
        <div class="wn-details">
          <div class="wn-d">
            <div class="wn-d-icon">🌡️</div>
            <div class="wn-d-info"><div class="wn-d-val">{{ weather.temp ?? "--" }}°C</div><div class="wn-d-label">温度</div></div>
          </div>
          <div class="wn-d">
            <div class="wn-d-icon">💧</div>
            <div class="wn-d-info"><div class="wn-d-val">{{ weather.humidity ?? "--" }}%</div><div class="wn-d-label">湿度</div></div>
          </div>
          <div class="wn-d">
            <div class="wn-d-icon">💨</div>
            <div class="wn-d-info"><div class="wn-d-val">{{ weather.windSpeed ?? "--" }} km/h</div><div class="wn-d-label">风速 · {{ weather.windDir ?? "" }}</div></div>
          </div>
          <div class="wn-d">
            <div class="wn-d-icon">🌧️</div>
            <div class="wn-d-info"><div class="wn-d-val">{{ weather.precip ?? "0" }} mm</div><div class="wn-d-label">降水量</div></div>
          </div>
          <div class="wn-d">
            <div class="wn-d-icon">🔽</div>
            <div class="wn-d-info"><div class="wn-d-val">{{ weather.pressure ?? "--" }} hPa</div><div class="wn-d-label">气压</div></div>
          </div>
          <div class="wn-d">
            <div class="wn-d-icon">👁️</div>
            <div class="wn-d-info"><div class="wn-d-val">{{ weather.visibility ?? "--" }} km</div><div class="wn-d-label">能见度</div></div>
          </div>
        </div>
      </div>

      <!-- 右上：三日预报 -->
      <div class="w-card w-forecast">
        <h3 class="wc-title">未来三日预报</h3>
        <div class="wf-list">
          <div v-for="(day, i) in forecast" :key="i" class="wf-item">
            <div class="wf-left">
              <div class="wf-day-name">{{ day.date }}</div>
              <div class="wf-day-emoji">{{ day.emoji }}</div>
              <div class="wf-day-desc">{{ day.desc }}</div>
            </div>
            <div class="wf-center">
              <span class="wf-lo">{{ day.min }}°</span>
              <div class="wf-bar"><div class="wf-fill" :style="{ left: barLeft(day.min) + '%', width: barWidth(day.min, day.max) + '%' }"></div></div>
              <span class="wf-hi">{{ day.max }}°</span>
            </div>
            <div class="wf-extra">
              <span>💧{{ day.precip }}mm</span>
              <span>💨{{ day.windMax }}km/h</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右下：养殖建议 -->
      <div class="w-card w-tips">
        <h3 class="wc-title"><el-icon><InfoFilled /></el-icon> 养殖天气建议</h3>
        <div class="tips-grid">
          <div v-for="(tip, i) in weatherTips" :key="i" class="tip-item">
            <div class="tip-icon">{{ tip.icon }}</div>
            <div class="tip-body">
              <div class="tip-title">{{ tip.title }}</div>
              <div class="tip-desc">{{ tip.desc }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 鱼类生存适宜度 -->
    <div class="w-card w-suitability">
      <h3 class="wc-title">大黄鱼养殖环境适宜度</h3>
      <div class="suit-grid">
        <div class="suit-item" v-for="item in suitItems" :key="item.label">
          <div class="suit-label">{{ item.label }}</div>
          <div class="suit-bar-wrap">
            <div class="suit-bar" :style="{ width: item.pct + '%', background: item.color }"></div>
          </div>
          <div class="suit-val" :style="{ color: item.color }">{{ item.value }}</div>
          <div class="suit-status">{{ item.status }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from "vue";
import { Location, WarningFilled, InfoFilled } from "@element-plus/icons-vue";

const weatherTime = ref("");
const weather = ref<any>({});
const forecast = ref<any[]>([]);
const weatherAlerts = ref<string[]>([]);
const weatherTips = ref<{ icon: string; title: string; desc: string }[]>([]);

const WMO: Record<number, { desc: string; emoji: string }> = {
  0: { desc: "晴", emoji: "☀️" }, 1: { desc: "大部晴", emoji: "🌤️" },
  2: { desc: "多云", emoji: "⛅" }, 3: { desc: "阴天", emoji: "☁️" },
  45: { desc: "雾", emoji: "🌫️" }, 48: { desc: "冻雾", emoji: "🌫️" },
  51: { desc: "小毛雨", emoji: "🌦️" }, 53: { desc: "毛雨", emoji: "🌦️" },
  55: { desc: "大毛雨", emoji: "🌧️" }, 61: { desc: "小雨", emoji: "🌧️" },
  63: { desc: "中雨", emoji: "🌧️" }, 65: { desc: "大雨", emoji: "🌧️" },
  71: { desc: "小雪", emoji: "🌨️" }, 73: { desc: "中雪", emoji: "🌨️" },
  75: { desc: "大雪", emoji: "❄️" }, 80: { desc: "阵雨", emoji: "🌦️" },
  81: { desc: "中阵雨", emoji: "🌧️" }, 82: { desc: "暴雨", emoji: "⛈️" },
  95: { desc: "雷暴", emoji: "⛈️" }, 96: { desc: "雷暴+冰雹", emoji: "⛈️" },
  99: { desc: "强雷暴", emoji: "⛈️" },
};
const windDirs = ["北", "东北", "东", "东南", "南", "西南", "西", "西北"];

const weatherDesc = computed(() => WMO[weather.value.weatherCode]?.desc ?? "未知");
const weatherEmoji = computed(() => WMO[weather.value.weatherCode]?.emoji ?? "🌡️");

const barLeft = (min: number) => {
  const all = forecast.value.flatMap((d: any) => [d.min, d.max]);
  if (!all.length) return 0;
  const range = Math.max(...all) - Math.min(...all) || 1;
  return ((min - Math.min(...all)) / range) * 100;
};
const barWidth = (min: number, max: number) => {
  const all = forecast.value.flatMap((d: any) => [d.min, d.max]);
  if (!all.length) return 30;
  const range = Math.max(...all) - Math.min(...all) || 1;
  return Math.max(((max - min) / range) * 100, 10);
};

const genAlerts = (w: any, dailyPrecip: number[]) => {
  const a: string[] = [];
  if (w.temp >= 35) a.push("高温预警：水温过高，注意增氧和减少投喂量");
  if (w.temp <= 10) a.push("低温预警：水温偏低，注意鱼苗保暖");
  if (w.windSpeed >= 40) a.push("大风预警：风力较强，检查网箱固定");
  if (w.windSpeed >= 60) a.push("强风红色预警：建议暂停户外作业");
  if (dailyPrecip?.some(p => p >= 50)) a.push("暴雨预警：预计有强降雨，注意排水防涝");
  else if (dailyPrecip?.some(p => p >= 25)) a.push("大雨提示：未来有较明显降水");
  if (w.humidity >= 95) a.push("高湿提醒：空气湿度极高，注意设备防护");
  weatherAlerts.value = a;
};

const genTips = (w: any) => {
  const t: { icon: string; title: string; desc: string }[] = [];
  if (w.temp >= 30) t.push({ icon: "🌡️", title: "高温投喂调整", desc: "水温偏高，建议在清晨或傍晚投喂，减少投喂量 20%" });
  else if (w.temp >= 20 && w.temp <= 28) t.push({ icon: "✅", title: "适宜投喂", desc: "水温适宜，鱼类食欲旺盛，可按正常量投喂" });
  else if (w.temp < 15) t.push({ icon: "❄️", title: "低温减量", desc: "水温较低，鱼类代谢减缓，建议减少投喂量 50% 以上" });
  else t.push({ icon: "🐟", title: "正常投喂", desc: "水温适中，按常规计划投喂即可" });
  if (w.windSpeed >= 30) t.push({ icon: "💨", title: "大风注意", desc: "风力较大，建议检查网箱缆绳和桩基固定情况" });
  if (w.precip > 5) t.push({ icon: "🌧️", title: "降雨管理", desc: "正在降雨，注意水质变化，适当减少投喂" });
  if (w.humidity > 85) t.push({ icon: "💧", title: "湿度偏高", desc: "空气湿度大，注意仓库饲料防潮存储" });
  if (t.length <= 1) t.push({ icon: "🌤️", title: "天气良好", desc: "当前天气条件适合正常养殖作业" });
  weatherTips.value = t;
};

const suitItems = computed(() => {
  const temp = weather.value.temp ?? 25;
  const oxy = 5.5 + Math.random() * 2;
  const ph = 7.0 + Math.random() * 0.4 - 0.2;
  const hum = weather.value.humidity ?? 75;
  const wind = weather.value.windSpeed ?? 10;
  const suitTemp = Math.max(0, Math.min(100, 100 - Math.abs(temp - 24) * 5));
  const suitOxy = Math.max(0, Math.min(100, oxy < 3 ? oxy * 15 : oxy < 5 ? oxy * 18 : 90 + Math.random() * 10));
  const suitPh = Math.max(0, Math.min(100, 100 - Math.abs(ph - 7.2) * 30));
  const suitWind = Math.max(0, Math.min(100, 100 - wind * 1.5));

  const st = (pct: number) => pct >= 80 ? "适宜" : pct >= 50 ? "一般" : "不适宜";
  const sc = (pct: number) => pct >= 80 ? "#22a06b" : pct >= 50 ? "#d4853b" : "#cd5b50";

  return [
    { label: "水温", pct: suitTemp, value: `${temp}°C`, status: st(suitTemp), color: sc(suitTemp) },
    { label: "溶氧", pct: suitOxy, value: `${oxy.toFixed(1)}mg/L`, status: st(suitOxy), color: sc(suitOxy) },
    { label: "pH值", pct: suitPh, value: ph.toFixed(1), status: st(suitPh), color: sc(suitPh) },
    { label: "风力", pct: suitWind, value: `${wind}km/h`, status: st(suitWind), color: sc(suitWind) },
  ];
});

const initWeather = () => {
  const now = new Date();
  const hour = now.getHours();
  const baseTemp = hour >= 6 && hour <= 18 ? 27 : 24;
  const temp = baseTemp + Math.round(Math.random() * 4 - 2);
  const humidity = 75 + Math.round(Math.random() * 15);
  const windSpeed = 8 + Math.round(Math.random() * 15);
  const isRainy = Math.random() > 0.6;

  weather.value = {
    temp, feelsLike: temp + 2, humidity,
    precip: isRainy ? +(Math.random() * 8).toFixed(1) : 0,
    weatherCode: isRainy ? 61 : 2,
    windSpeed, windDir: windDirs[Math.floor(Math.random() * 4) + 2],
    pressure: 1010 + Math.round(Math.random() * 6),
    visibility: isRainy ? 6 : 12,
  };
  weatherTime.value = now.toTimeString().slice(0, 5);

  const weekdays = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];
  const dayNames = ["今天", "明天", "后天"];
  const fData = [
    { code: 2, maxT: 30, minT: 23, precip: 0, wind: 12 },
    { code: isRainy ? 63 : 61, maxT: 28, minT: 22, precip: isRainy ? 12 : 3, wind: 18 },
    { code: 2, maxT: 31, minT: 24, precip: 0, wind: 10 },
  ];
  forecast.value = fData.map((f, i) => {
    const dt = new Date(now); dt.setDate(dt.getDate() + i);
    return {
      date: dayNames[i] || `${dt.getMonth() + 1}/${dt.getDate()} ${weekdays[dt.getDay()]}`,
      max: f.maxT, min: f.minT, precip: f.precip, windMax: f.wind,
      weatherCode: f.code, emoji: WMO[f.code]?.emoji ?? "🌡️", desc: WMO[f.code]?.desc ?? "多云",
    };
  });

  genAlerts(weather.value, fData.map(f => f.precip));
  genTips(weather.value);
};

onMounted(initWeather);
</script>

<style scoped>
.weather-page { display: flex; flex-direction: column; gap: 16px; }

/* 预警横幅 */
.alert-banner {
  display: flex; align-items: center; gap: 12px;
  background: linear-gradient(135deg, rgba(205,91,80,0.06), rgba(212,133,59,0.06));
  border: 1px solid rgba(205,91,80,0.2); border-radius: 10px; padding: 12px 18px;
}
.ab-icon { color: #cd5b50; flex-shrink: 0; }
.ab-content { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.ab-title { font-size: 13px; font-weight: 700; color: #cd5b50; }
.ab-msg { font-size: 13px; color: var(--text-primary); font-weight: 500; }
.ab-msg::before { content: "•"; color: #cd5b50; margin-right: 6px; }

/* 通用卡片 */
.w-card {
  background: rgba(255,255,255,0.96); border-radius: 12px; padding: 20px;
  box-shadow: var(--shadow-sm); border: 1px solid var(--border-color);
}
.wc-title {
  margin: 0 0 16px; font-size: 16px; font-weight: 700; color: var(--text-primary);
  display: flex; align-items: center; gap: 8px;
}

/* 主体网格 */
.w-main-row {
  display: grid; grid-template-columns: 1fr 1fr; grid-template-rows: auto auto; gap: 16px;
}
.w-now { grid-row: 1 / 3; }

/* 实时天气 */
.wn-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.wn-loc { display: flex; align-items: center; gap: 6px; font-size: 15px; font-weight: 700; color: var(--text-primary); }
.wn-time { font-size: 13px; color: var(--text-tertiary); font-family: "SF Mono","Monaco",monospace; }
.wn-hero { display: flex; align-items: center; justify-content: center; gap: 20px; margin-bottom: 12px; }
.wn-emoji { font-size: 64px; }
.wn-temp-big { font-size: 72px; font-weight: 800; color: var(--text-primary); line-height: 1; letter-spacing: -3px; }
.wn-desc-big { text-align: center; font-size: 16px; color: var(--text-secondary); font-weight: 600; margin-bottom: 24px; }
.wn-details {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px;
  border-top: 1px solid var(--border-color); padding-top: 18px;
}
.wn-d { display: flex; align-items: center; gap: 10px; }
.wn-d-icon { font-size: 22px; }
.wn-d-val { font-size: 15px; font-weight: 700; color: var(--text-primary); font-family: "SF Mono","Monaco",monospace; }
.wn-d-label { font-size: 11px; color: var(--text-tertiary); font-weight: 600; margin-top: 2px; }

/* 三日预报 */
.wf-list { display: flex; flex-direction: column; gap: 14px; }
.wf-item { display: flex; align-items: center; gap: 14px; padding-bottom: 14px; border-bottom: 1px solid rgba(0,0,0,0.04); }
.wf-item:last-child { border-bottom: none; padding-bottom: 0; }
.wf-left { display: flex; align-items: center; gap: 10px; width: 140px; flex-shrink: 0; }
.wf-day-name { font-size: 14px; font-weight: 700; color: var(--text-primary); width: 50px; }
.wf-day-emoji { font-size: 24px; }
.wf-day-desc { font-size: 13px; color: var(--text-secondary); }
.wf-center { flex: 1; display: flex; align-items: center; gap: 10px; }
.wf-lo, .wf-hi { font-size: 14px; font-weight: 700; min-width: 32px; }
.wf-lo { color: var(--text-tertiary); }
.wf-hi { color: var(--text-primary); }
.wf-bar { flex: 1; height: 5px; background: #e2e8f0; border-radius: 999px; position: relative; overflow: hidden; }
.wf-fill { position: absolute; top: 0; height: 100%; background: linear-gradient(90deg, #3b6fe0, #5a8fef); border-radius: 999px; }
.wf-extra { display: flex; gap: 10px; font-size: 12px; color: var(--text-tertiary); flex-shrink: 0; }

/* 养殖建议 */
.tips-grid { display: grid; grid-template-columns: 1fr; gap: 12px; }
.tip-item { display: flex; gap: 12px; align-items: flex-start; }
.tip-icon { font-size: 22px; flex-shrink: 0; margin-top: 1px; }
.tip-title { font-size: 14px; font-weight: 700; color: var(--text-primary); }
.tip-desc { font-size: 13px; color: var(--text-secondary); margin-top: 3px; line-height: 1.5; }

/* 适宜度 */
.suit-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; }
.suit-item { display: flex; flex-direction: column; gap: 6px; }
.suit-label { font-size: 13px; font-weight: 700; color: var(--text-secondary); }
.suit-bar-wrap { height: 8px; background: #e2e8f0; border-radius: 999px; overflow: hidden; }
.suit-bar { height: 100%; border-radius: 999px; transition: width 1s ease; }
.suit-val { font-size: 16px; font-weight: 800; font-family: "SF Mono","Monaco",monospace; }
.suit-status { font-size: 12px; font-weight: 600; color: var(--text-tertiary); }

/* 响应式 */
@media (max-width: 992px) {
  .w-main-row { grid-template-columns: 1fr; }
  .w-now { grid-row: auto; }
  .suit-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 768px) {
  .weather-page { gap: 12px; }
  .w-card { padding: 16px; }
  .wn-hero { gap: 14px; margin-bottom: 10px; }
  .wn-temp-big { font-size: 52px; }
  .wn-emoji { font-size: 44px; }
  .wn-desc-big { font-size: 14px; margin-bottom: 16px; }
  .wn-details { grid-template-columns: repeat(2, 1fr); gap: 10px; padding-top: 14px; }
  .wn-d-val { font-size: 13px; }
  .wf-left { width: auto; }
  .wf-extra { flex-direction: column; gap: 4px; }
  .tip-item { gap: 8px; }
  .tip-icon { font-size: 18px; }
  .suit-grid { grid-template-columns: 1fr 1fr; gap: 14px; }
  .alert-banner { padding: 10px 14px; }
  .ab-msg { font-size: 12px; }
}
@media (max-width: 480px) {
  .wn-details { grid-template-columns: 1fr 1fr; }
  .wf-left { flex-wrap: wrap; gap: 6px; }
  .suit-grid { grid-template-columns: 1fr; }
}
</style>
