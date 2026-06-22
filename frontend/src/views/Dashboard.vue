<template>
  <div class="dashboard-page">
    <!-- 顶部标题 -->
    <div class="dash-header">
      <div>
        <h2 class="dash-title">数据大盘</h2>
        <p class="dash-desc">全场运营数据概览 · 实时更新</p>
      </div>
      <div class="dash-refresh">
        <el-button
          type="default"
          plain
          size="small"
          @click="fetchAll"
          :loading="loading"
        >
          <el-icon><Refresh /></el-icon> 刷新数据
        </el-button>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <div class="stats-grid">
      <div class="stat-card sc-blue">
        <div class="sc-icon">
          <el-icon><Menu /></el-icon>
        </div>
        <div class="sc-info">
          <div class="sc-value">{{ boxTotal }}</div>
          <div class="sc-label">网箱总数</div>
        </div>
        <div class="sc-extra">
          <span class="sc-tag online">{{ boxOnline }} 在线</span>
        </div>
      </div>
      <div class="stat-card sc-cyan">
        <div class="sc-icon">
          <el-icon><Odometer /></el-icon>
        </div>
        <div class="sc-info">
          <div class="sc-value">{{ avgOxygen }}<small> mg/L</small></div>
          <div class="sc-label">平均溶氧</div>
        </div>
        <div class="sc-extra">
          <span class="sc-tag" :class="avgOxygenStatus">{{
            avgOxygenText
          }}</span>
        </div>
      </div>
      <div class="stat-card sc-green">
        <div class="sc-icon">
          <el-icon><Tickets /></el-icon>
        </div>
        <div class="sc-info">
          <div class="sc-value">{{ fishAlive }}</div>
          <div class="sc-label">养殖中鱼数</div>
        </div>
        <div class="sc-extra">
          <span class="sc-tag">总计 {{ fishTotal }} 尾</span>
        </div>
      </div>
      <div class="stat-card sc-purple">
        <div class="sc-icon">
          <el-icon><Cpu /></el-icon>
        </div>
        <div class="sc-info">
          <div class="sc-value">{{ totalFeed }}<small> kg</small></div>
          <div class="sc-label">累计投喂量</div>
        </div>
        <div class="sc-extra">
          <span class="sc-tag">{{ feedRecords.length }} 条记录</span>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="charts-grid">
      <!-- 投喂趋势 -->
      <div class="chart-card">
        <div class="cc-header">
          <h3 class="cc-title">
            <el-icon><TrendCharts /></el-icon> 近期投喂趋势
          </h3>
        </div>
        <div ref="feedTrendRef" class="cc-body"></div>
      </div>

      <!-- 区域分布 -->
      <div class="chart-card">
        <div class="cc-header">
          <h3 class="cc-title">
            <el-icon><PieChart /></el-icon> 网箱区域分布
          </h3>
        </div>
        <div ref="areaPieRef" class="cc-body"></div>
      </div>

      <!-- 水质概览 -->
      <div class="chart-card">
        <div class="cc-header">
          <h3 class="cc-title">
            <el-icon><DataLine /></el-icon> 各网箱溶氧对比
          </h3>
        </div>
        <div ref="oxygenBarRef" class="cc-body"></div>
      </div>

      <!-- 告警与存活率 -->
      <div class="chart-card">
        <div class="cc-header">
          <h3 class="cc-title">
            <el-icon><Warning /></el-icon> 告警与存活率
          </h3>
        </div>
        <div class="cc-body alert-body">
          <div class="alert-summary">
            <div class="alert-item danger" v-if="alertCount > 0">
              <div class="ai-num">{{ alertCount }}</div>
              <div class="ai-text">紧急告警</div>
              <div class="ai-desc">溶氧低于 3.0 mg/L</div>
            </div>
            <div class="alert-item safe" v-else>
              <div class="ai-num">0</div>
              <div class="ai-text">运行正常</div>
              <div class="ai-desc">所有网箱水质达标</div>
            </div>
            <div class="alert-item info">
              <div class="ai-num">{{ survivalRate }}%</div>
              <div class="ai-text">存活率</div>
              <div class="ai-desc">{{ fishAlive }} / {{ fishTotal }} 尾</div>
            </div>
            <div class="alert-item warn" v-if="outCount > 0">
              <div class="ai-num">{{ outCount }}</div>
              <div class="ai-text">已出栏</div>
              <div class="ai-desc">累计出栏鱼数</div>
            </div>
          </div>
          <!-- 网箱状态列表 -->
          <div class="box-status-list">
            <div class="bsl-title">网箱实时状态</div>
            <div class="bsl-item" v-for="item in boxes" :key="item.box.boxId">
              <span
                class="bsl-dot"
                :class="
                  item.box.online
                    ? item.latestWaterQuality?.oxygen < 3
                      ? 'danger'
                      : 'online'
                    : 'offline'
                "
              ></span>
              <span class="bsl-name">{{ item.box.boxName }}</span>
              <span class="bsl-val"
                >{{ item.latestWaterQuality?.oxygen ?? "--" }} mg/L</span
              >
              <span class="bsl-area">{{ item.box.area }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick, onUnmounted } from "vue";
import request from "../api/request";
import * as echarts from "echarts";
import {
  Refresh,
  Menu,
  Odometer,
  Tickets,
  Cpu,
  TrendCharts,
  PieChart,
  DataLine,
  Warning,
  Location,
  WarningFilled,
  InfoFilled,
} from "@element-plus/icons-vue";

const loading = ref(false);
const boxes = ref<any[]>([]);
const fishList = ref<any[]>([]);
const feedRecords = ref<any[]>([]);

// --- 统计计算 ---
const boxTotal = computed(() => boxes.value.length);
const boxOnline = computed(
  () => boxes.value.filter((b: any) => b.box.online).length,
);

const avgOxygen = computed(() => {
  const vals = boxes.value
    .map((b: any) => b.latestWaterQuality?.oxygen as number | undefined)
    .filter((v): v is number => v != null);
  if (!vals.length) return "--";
  return (vals.reduce((a, b) => a + b, 0) / vals.length).toFixed(1);
});

const avgOxygenStatus = computed(() => {
  const v = parseFloat(avgOxygen.value as string);
  if (isNaN(v)) return "safe";
  if (v < 3) return "danger";
  if (v < 5) return "warn";
  return "safe";
});

const avgOxygenText = computed(() => {
  const v = parseFloat(avgOxygen.value as string);
  if (isNaN(v)) return "无数据";
  if (v < 3) return "偏低";
  if (v < 5) return "正常";
  return "良好";
});

const fishTotal = computed(() => fishList.value.length);
const fishAlive = computed(
  () => fishList.value.filter((f: any) => f.status === "养殖中").length,
);
const outCount = computed(
  () => fishList.value.filter((f: any) => f.status === "已出栏").length,
);
const survivalRate = computed(() => {
  if (!fishTotal.value) return 0;
  return ((fishAlive.value / fishTotal.value) * 100).toFixed(1);
});

const alertCount = computed(() => {
  return boxes.value.filter(
    (b: any) =>
      b.latestWaterQuality?.oxygen != null && b.latestWaterQuality.oxygen < 3,
  ).length;
});

const totalFeed = computed(() => {
  const sum = feedRecords.value.reduce(
    (acc: number, r: any) => acc + (r.feedNum ?? 0),
    0,
  );
  return sum.toFixed(1);
});

// --- 天气数据 ---
const weather = ref<any>({});
const forecast = ref<any[]>([]);
const weatherAlerts = ref<string[]>([]);
const weatherTips = ref<{ icon: string; title: string; desc: string }[]>([]);
const weatherTime = ref("");

const WMO: Record<number, { desc: string; emoji: string }> = {
  0: { desc: "晴", emoji: "☀️" },
  1: { desc: "大部晴", emoji: "🌤️" },
  2: { desc: "多云", emoji: "⛅" },
  3: { desc: "阴天", emoji: "☁️" },
  45: { desc: "雾", emoji: "🌫️" },
  48: { desc: "冻雾", emoji: "🌫️" },
  51: { desc: "小毛雨", emoji: "🌦️" },
  53: { desc: "毛雨", emoji: "🌦️" },
  55: { desc: "大毛雨", emoji: "🌧️" },
  61: { desc: "小雨", emoji: "🌧️" },
  63: { desc: "中雨", emoji: "🌧️" },
  65: { desc: "大雨", emoji: "🌧️" },
  71: { desc: "小雪", emoji: "🌨️" },
  73: { desc: "中雪", emoji: "🌨️" },
  75: { desc: "大雪", emoji: "❄️" },
  80: { desc: "阵雨", emoji: "🌦️" },
  81: { desc: "中阵雨", emoji: "🌧️" },
  82: { desc: "暴雨", emoji: "⛈️" },
  95: { desc: "雷暴", emoji: "⛈️" },
  96: { desc: "雷暴+冰雹", emoji: "⛈️" },
  99: { desc: "强雷暴+冰雹", emoji: "⛈️" },
};

const windDirs = ["北", "东北", "东", "东南", "南", "西南", "西", "西北"];
const getWindDir = (deg: number) => windDirs[Math.round(deg / 45) % 8];

const weatherDesc = computed(() => {
  const code = weather.value.weatherCode;
  return WMO[code]?.desc ?? "未知";
});
const weatherEmoji = computed(() => {
  const code = weather.value.weatherCode;
  return WMO[code]?.emoji ?? "🌡️";
});

const barLeft = (min: number) => {
  const allTemps = forecast.value.flatMap((d: any) => [d.min, d.max]);
  if (!allTemps.length) return 0;
  const globalMin = Math.min(...allTemps);
  const globalMax = Math.max(...allTemps);
  const range = globalMax - globalMin || 1;
  return ((min - globalMin) / range) * 100;
};
const barWidth = (min: number, max: number) => {
  const allTemps = forecast.value.flatMap((d: any) => [d.min, d.max]);
  if (!allTemps.length) return 30;
  const globalMin = Math.min(...allTemps);
  const globalMax = Math.max(...allTemps);
  const range = globalMax - globalMin || 1;
  return Math.max(((max - min) / range) * 100, 10);
};

const genWeatherAlerts = (w: any, daily: any) => {
  const alerts: string[] = [];
  if (w.temp != null && w.temp >= 35)
    alerts.push("高温预警：水温过高，注意增氧和减少投喂量");
  if (w.temp != null && w.temp <= 10)
    alerts.push("低温预警：水温偏低，注意鱼苗保暖");
  if (w.windSpeed != null && w.windSpeed >= 40)
    alerts.push("大风预警：风力较强，检查网箱固定");
  if (w.windSpeed != null && w.windSpeed >= 60)
    alerts.push("强风红色预警：建议暂停户外作业");
  if (daily?.precipitation_sum) {
    const maxPrecip = Math.max(...daily.precipitation_sum);
    if (maxPrecip >= 50) alerts.push("暴雨预警：预计有强降雨，注意排水防涝");
    else if (maxPrecip >= 25) alerts.push("大雨提示：未来有较明显降水");
  }
  if (w.humidity != null && w.humidity >= 95)
    alerts.push("高湿提醒：空气湿度极高，注意设备防护");
  weatherAlerts.value = alerts;
};

const genWeatherTips = (w: any, daily: any) => {
  const tips: { icon: string; title: string; desc: string }[] = [];
  const temp = w.temp ?? 25;
  if (temp >= 30) {
    tips.push({
      icon: "🌡️",
      title: "高温投喂调整",
      desc: "水温偏高，建议在清晨或傍晚投喂，减少投喂量 20%",
    });
  } else if (temp >= 20 && temp <= 28) {
    tips.push({
      icon: "✅",
      title: "适宜投喂",
      desc: "水温适宜，鱼类食欲旺盛，可按正常量投喂",
    });
  } else if (temp < 15) {
    tips.push({
      icon: "❄️",
      title: "低温减量",
      desc: "水温较低，鱼类代谢减缓，建议减少投喂量 50%以上",
    });
  }
  if (w.windSpeed >= 30) {
    tips.push({
      icon: "💨",
      title: "大风注意",
      desc: "风力较大，建议检查网箱缆绳和桩基固定情况",
    });
  }
  if (w.precip > 5) {
    tips.push({
      icon: "🌧️",
      title: "降雨管理",
      desc: "正在降雨，注意水质变化，适当减少投喂",
    });
  }
  if (daily?.precipitation_sum?.some((p: number) => p > 20)) {
    tips.push({
      icon: "⛈️",
      title: "预防暴雨",
      desc: "未来有强降雨预报，提前做好排水和网箱检查",
    });
  }
  if (w.humidity > 85) {
    tips.push({
      icon: "💧",
      title: "湿度偏高",
      desc: "空气湿度大，注意仓库饲料防潮存储",
    });
  }
  if (tips.length === 0) {
    tips.push({
      icon: "🐟",
      title: "天气良好",
      desc: "当前天气条件适合正常养殖作业",
    });
  }
  weatherTips.value = tips;
};

const fetchWeather = () => {
  // 三沙湾6月模拟天气数据（基于真实气候特征）
  const now = new Date();
  const hour = now.getHours();
  const baseTemp = hour >= 6 && hour <= 18 ? 27 : 24;
  const temp = baseTemp + Math.round(Math.random() * 4 - 2);
  const humidity = 75 + Math.round(Math.random() * 15);
  const windSpeed = 8 + Math.round(Math.random() * 15);
  const isRainy = Math.random() > 0.6;

  weather.value = {
    temp,
    feelsLike: temp + 2,
    humidity,
    precip: isRainy ? +(Math.random() * 8).toFixed(1) : 0,
    weatherCode: isRainy ? 61 : 2,
    windSpeed,
    windDir: windDirs[Math.floor(Math.random() * 4) + 2],
    pressure: 1010 + Math.round(Math.random() * 6),
    visibility: isRainy ? 6 : 12,
  };
  weatherTime.value = now.toTimeString().slice(0, 5);

  const weekdays = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];
  const dayNames = ["今天", "明天", "后天"];
  const forecasts = [
    { code: 2, maxT: 30, minT: 23, precip: 0, wind: 12 },
    {
      code: isRainy ? 63 : 61,
      maxT: 28,
      minT: 22,
      precip: isRainy ? 12 : 3,
      wind: 18,
    },
    { code: 2, maxT: 31, minT: 24, precip: 0, wind: 10 },
  ];
  forecast.value = forecasts.map((f, i) => {
    const dt = new Date(now);
    dt.setDate(dt.getDate() + i);
    return {
      date:
        dayNames[i] ||
        `${dt.getMonth() + 1}/${dt.getDate()} ${weekdays[dt.getDay()]}`,
      max: f.maxT,
      min: f.minT,
      precip: f.precip,
      windMax: f.wind,
      weatherCode: f.code,
      emoji: WMO[f.code]?.emoji ?? "🌡️",
      desc: WMO[f.code]?.desc ?? "多云",
    };
  });

  genWeatherAlerts(weather.value, {
    precipitation_sum: forecasts.map((f) => f.precip),
  });
  genWeatherTips(weather.value, {
    precipitation_sum: forecasts.map((f) => f.precip),
  });
};

// --- ECharts ---
const feedTrendRef = ref<HTMLElement>();
const areaPieRef = ref<HTMLElement>();
const oxygenBarRef = ref<HTMLElement>();
const charts: echarts.ECharts[] = [];

const initCharts = () => {
  // 清理旧实例
  charts.forEach((c) => c.dispose());
  charts.length = 0;

  // 1. 投喂趋势折线图
  if (feedTrendRef.value) {
    const chart1 = echarts.init(feedTrendRef.value);
    charts.push(chart1);

    // 按日期聚合投喂数据
    const dateMap: Record<string, number> = {};
    feedRecords.value.forEach((r: any) => {
      if (r.feedTime) {
        const day = r.feedTime.slice(0, 10);
        dateMap[day] = (dateMap[day] || 0) + (r.feedNum ?? 0);
      }
    });
    // 如果没有数据，生成模拟7天数据
    let dates = Object.keys(dateMap).sort();
    let values = dates.map((d) => +dateMap[d].toFixed(1));
    if (dates.length === 0) {
      const now = new Date();
      for (let i = 6; i >= 0; i--) {
        const d = new Date(now);
        d.setDate(d.getDate() - i);
        dates.push(d.toISOString().slice(0, 10));
        values.push(+(30 + Math.random() * 60).toFixed(1));
      }
    }

    chart1.setOption({
      tooltip: {
        trigger: "axis",
        backgroundColor: "#0f172a",
        textStyle: { color: "#fff" },
      },
      grid: { left: 50, right: 20, top: 20, bottom: 30 },
      xAxis: {
        type: "category",
        data: dates,
        axisLine: { lineStyle: { color: "#cbd5e1" } },
        axisLabel: { fontSize: 11 },
      },
      yAxis: {
        type: "value",
        name: "kg",
        splitLine: { lineStyle: { type: "dashed", color: "#f1f5f9" } },
      },
      series: [
        {
          type: "line",
          data: values,
          smooth: true,
          itemStyle: { color: "#3b6fe0" },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: "rgba(59, 111, 224, 0.25)" },
              { offset: 1, color: "rgba(59, 111, 224, 0)" },
            ]),
          },
        },
      ],
    });
  }

  // 2. 区域分布饼图
  if (areaPieRef.value) {
    const chart2 = echarts.init(areaPieRef.value);
    charts.push(chart2);

    const areaMap: Record<string, number> = {};
    boxes.value.forEach((b: any) => {
      const area = b.box.area || "未分区";
      areaMap[area] = (areaMap[area] || 0) + 1;
    });
    const pieData = Object.entries(areaMap).map(([name, value]) => ({
      name,
      value,
    }));

    chart2.setOption({
      tooltip: { trigger: "item", formatter: "{b}: {c} 个 ({d}%)" },
      legend: { bottom: 0, textStyle: { fontSize: 12 } },
      color: ["#3b6fe0", "#5a8fef", "#8baedf", "#b0cce8"],
      series: [
        {
          type: "pie",
          radius: ["42%", "70%"],
          center: ["50%", "45%"],
          label: { show: true, formatter: "{b}\n{c} 个", fontSize: 12 },
          data: pieData,
          emphasis: {
            itemStyle: { shadowBlur: 10, shadowColor: "rgba(0,0,0,0.15)" },
          },
        },
      ],
    });
  }

  // 3. 溶氧柱状图
  if (oxygenBarRef.value) {
    const chart3 = echarts.init(oxygenBarRef.value);
    charts.push(chart3);

    const names = boxes.value.map((b: any) => b.box.boxName);
    const oxyValues = boxes.value.map(
      (b: any) => b.latestWaterQuality?.oxygen ?? 0,
    );
    const barColors = oxyValues.map((v: number) =>
      v < 3 ? "#ef4444" : v < 5 ? "#f59e0b" : "#22a06b",
    );

    chart3.setOption({
      tooltip: {
        trigger: "axis",
        backgroundColor: "#0f172a",
        textStyle: { color: "#fff" },
      },
      grid: { left: 50, right: 20, top: 20, bottom: 40 },
      xAxis: {
        type: "category",
        data: names,
        axisLabel: { fontSize: 11, rotate: names.length > 6 ? 30 : 0 },
      },
      yAxis: {
        type: "value",
        name: "mg/L",
        splitLine: { lineStyle: { type: "dashed", color: "#f1f5f9" } },
      },
      series: [
        {
          type: "bar",
          data: oxyValues.map((v: number, i: number) => ({
            value: v,
            itemStyle: { color: barColors[i], borderRadius: [4, 4, 0, 0] },
          })),
          barMaxWidth: 40,
        },
      ],
      visualMap: {
        show: false,
        pieces: [
          { lte: 3, color: "#ef4444" },
          { gt: 3, lte: 5, color: "#f59e0b" },
          { gt: 5, color: "#22a06b" },
        ],
      },
    });
  }
};

// --- 数据获取 ---
const fetchAll = async () => {
  loading.value = true;
  try {
    const [boxRes, fishRes]: any[] = await Promise.all([
      request.get("/monitor/boxes"),
      request.get("/trace/list"),
    ]);
    boxes.value = boxRes || [];
    fishList.value = fishRes || [];

    // 获取所有网箱的投喂记录
    const feedPromises = boxes.value.map((b: any) =>
      request.get(`/feed/list/${b.box.boxId}`).catch(() => []),
    );
    const feedResults: any[] = await Promise.all(feedPromises);
    feedRecords.value = feedResults.flat();

    await nextTick();
    initCharts();
    fetchWeather();
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

let resizeHandler: any = null;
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
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.dash-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.dash-title {
  margin: 0 0 6px;
  font-size: 24px;
  font-weight: 800;
  color: var(--text-primary);
  letter-spacing: -0.4px;
}
.dash-desc {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 500;
}

/* ── 核心指标卡片 ── */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}
.stat-card {
  background: rgba(255, 255, 255, 0.96);
  border-radius: 12px;
  padding: 22px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}
.sc-icon {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}
.sc-blue .sc-icon {
  background: rgba(59, 111, 224, 0.1);
  color: #3b6fe0;
}
.sc-cyan .sc-icon {
  background: rgba(6, 182, 212, 0.1);
  color: #0891b2;
}
.sc-green .sc-icon {
  background: rgba(34, 160, 107, 0.1);
  color: #22a06b;
}
.sc-purple .sc-icon {
  background: rgba(139, 92, 246, 0.1);
  color: #8b5cf6;
}

.sc-info {
  flex: 1;
  min-width: 0;
}
.sc-value {
  font-size: 30px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1;
  letter-spacing: -0.5px;
}
.sc-value small {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
}
.sc-label {
  font-size: 13px;
  color: var(--text-secondary);
  font-weight: 600;
  margin-top: 6px;
}
.sc-extra {
  flex-shrink: 0;
}
.sc-tag {
  font-size: 11px;
  font-weight: 700;
  padding: 3px 10px;
  border-radius: 999px;
  background: var(--surface-panel-muted);
  color: var(--text-secondary);
  white-space: nowrap;
}
.sc-tag.online {
  background: rgba(34, 160, 107, 0.1);
  color: #22a06b;
}
.sc-tag.danger {
  background: rgba(205, 91, 80, 0.1);
  color: #cd5b50;
}
.sc-tag.warn {
  background: rgba(212, 133, 59, 0.1);
  color: #d4853b;
}
.sc-tag.safe {
  background: rgba(34, 160, 107, 0.1);
  color: #22a06b;
}

/* ── 天气预警条 ── */
.weather-alert-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(
    135deg,
    rgba(205, 91, 80, 0.06),
    rgba(212, 133, 59, 0.06)
  );
  border: 1px solid rgba(205, 91, 80, 0.2);
  border-radius: 10px;
  padding: 12px 18px;
}
.wa-icon {
  color: #cd5b50;
  flex-shrink: 0;
}
.wa-content {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.wa-title {
  font-size: 13px;
  font-weight: 700;
  color: #cd5b50;
}
.wa-msg {
  font-size: 13px;
  color: var(--text-primary);
  font-weight: 500;
}
.wa-msg::before {
  content: "•";
  color: #cd5b50;
  margin-right: 6px;
}

/* ── 天气行 ── */
.weather-row {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 14px;
}
.weather-card {
  background: rgba(255, 255, 255, 0.96);
  border-radius: 12px;
  padding: 16px 18px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
}

/* 实时天气 */
.wn-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.wn-location {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 700;
  color: var(--text-primary);
}
.wn-time {
  font-size: 11px;
  color: var(--text-tertiary);
  font-family: "SF Mono", "Monaco", monospace;
}
.wn-main {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}
.wn-icon-big {
  font-size: 36px;
  line-height: 1;
}
.wn-temp {
  font-size: 38px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1;
  letter-spacing: -2px;
}
.wn-detail {
  flex: 1;
}
.wn-desc {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}
.wn-range {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}
.wn-icon {
  font-size: 36px;
  line-height: 1;
}
.wn-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.wn-chip {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  background: #f1f5f9;
  padding: 4px 10px;
  border-radius: 999px;
}

/* 三日预报 */
.wf-title {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12px;
}
.wf-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.wf-day {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
}
.wf-day:last-child {
  border-bottom: none;
  padding-bottom: 0;
}
.wf-date {
  width: 70px;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-primary);
  flex-shrink: 0;
}
.wf-emoji {
  font-size: 18px;
  flex-shrink: 0;
}
.wf-desc {
  width: 40px;
  font-size: 12px;
  color: var(--text-secondary);
  flex-shrink: 0;
}
.wf-temp {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 700;
}
.hi {
  color: var(--text-primary);
}
.lo {
  color: var(--text-tertiary);
}
.wf-bar {
  flex: 1;
  height: 4px;
  background: #e2e8f0;
  border-radius: 999px;
  position: relative;
  overflow: hidden;
}
.wf-bar-fill {
  position: absolute;
  top: 0;
  height: 100%;
  background: linear-gradient(90deg, #3b6fe0, #5a8fef);
  border-radius: 999px;
}
.wf-extra {
  display: flex;
  gap: 8px;
  font-size: 11px;
  color: var(--text-tertiary);
  flex-shrink: 0;
}

/* 养殖建议 */
.wa-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12px;
}
.wa-advice-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.wa-tip {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}
.wa-tip-icon {
  font-size: 18px;
  flex-shrink: 0;
  line-height: 1;
  margin-top: 1px;
}
.wa-tip-text {
  flex: 1;
}
.wa-tip-title {
  font-size: 13px;
  font-weight: 700;
  color: var(--text-primary);
}
.wa-tip-desc {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 3px;
  line-height: 1.5;
}

/* ── 图表区 ── */
.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18px;
}
.chart-card {
  background: rgba(255, 255, 255, 0.96);
  border-radius: 12px;
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  overflow: hidden;
}
.cc-header {
  padding: 18px 22px 0;
}
.cc-title {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
  letter-spacing: -0.2px;
}
.cc-body {
  height: 280px;
  padding: 10px;
}

/* 告警区域 */
.alert-body {
  height: auto;
  padding: 16px 20px;
}
.alert-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(130px, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}
.alert-item {
  text-align: center;
  padding: 16px 12px;
  border-radius: 10px;
}
.alert-item.danger {
  background: rgba(205, 91, 80, 0.08);
}
.alert-item.safe {
  background: rgba(34, 160, 107, 0.08);
}
.alert-item.info {
  background: rgba(59, 111, 224, 0.08);
}
.alert-item.warn {
  background: rgba(212, 133, 59, 0.08);
}
.ai-num {
  font-size: 32px;
  font-weight: 800;
  line-height: 1;
  letter-spacing: -0.5px;
}
.danger .ai-num {
  color: #cd5b50;
}
.safe .ai-num {
  color: #22a06b;
}
.info .ai-num {
  color: #3b6fe0;
}
.warn .ai-num {
  color: #d4853b;
}
.ai-text {
  font-size: 13px;
  font-weight: 700;
  color: var(--text-primary);
  margin-top: 6px;
}
.ai-desc {
  font-size: 11px;
  color: var(--text-tertiary);
  margin-top: 3px;
}

/* 网箱状态列表 */
.box-status-list {
  border-top: 1px solid var(--border-color);
  padding-top: 14px;
}
.bsl-title {
  font-size: 13px;
  font-weight: 700;
  color: var(--text-secondary);
  margin-bottom: 10px;
}
.bsl-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
  font-size: 13px;
}
.bsl-item:last-child {
  border-bottom: none;
}
.bsl-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}
.bsl-dot.online {
  background: #22a06b;
}
.bsl-dot.offline {
  background: #c4cad6;
}
.bsl-dot.danger {
  background: #cd5b50;
  box-shadow: 0 0 0 3px rgba(205, 91, 80, 0.15);
}
.bsl-name {
  flex: 1;
  font-weight: 600;
  color: var(--text-primary);
}
.bsl-val {
  font-family: "SF Mono", "Monaco", monospace;
  font-weight: 700;
  color: var(--text-primary);
}
.bsl-area {
  font-size: 11px;
  color: var(--text-tertiary);
  font-weight: 600;
}

/* ── 响应式 ── */
@media (max-width: 1200px) {
  .stats-grid {
    gap: 12px;
  }
  .stat-card {
    padding: 18px 20px;
  }
  .sc-icon {
    width: 44px;
    height: 44px;
    font-size: 20px;
  }
  .sc-value {
    font-size: 26px;
  }
}
@media (max-width: 992px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .charts-grid {
    grid-template-columns: 1fr;
  }
  .weather-row {
    grid-template-columns: 1fr;
  }
}
@media (max-width: 768px) {
  .dash-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  .dash-title {
    font-size: 20px;
  }
  .stats-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  .stat-card {
    padding: 16px;
    gap: 12px;
  }
  .sc-icon {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }
  .sc-value {
    font-size: 24px;
  }
  .cc-body {
    height: 240px;
  }
  .alert-summary {
    grid-template-columns: repeat(3, 1fr);
  }
}
@media (max-width: 576px) {
  .alert-summary {
    grid-template-columns: 1fr;
  }
  .cc-body {
    height: 220px;
  }
}
</style>
