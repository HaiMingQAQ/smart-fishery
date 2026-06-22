<template>
  <el-container class="layout-container">
    <div
      v-if="sidebarOpen"
      class="sidebar-overlay"
      @click="sidebarOpen = false"
    ></div>
    <el-aside
      :width="sidebarOpen ? '240px' : '0'"
      class="sidebar"
      :class="{ 'sidebar-mobile-open': sidebarOpen }"
    >
      <div class="sidebar-brand">
        <div class="brand-logo-wrap">
          <span class="brand-logo">渔</span>
        </div>
        <div class="brand-text">
          <div class="brand-name">智慧渔业管理系统</div>
          <div class="brand-version">闸坡海域基地 · 三沙湾</div>
        </div>
      </div>

      <div class="menu-section-label">主要功能</div>

      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        router
        background-color="transparent"
        :text-color="'var(--text-secondary)'"
        active-text-color="var(--brand-primary-strong)"
      >
        <el-menu-item index="/home/dashboard" @click="onMenuClick">
          <div class="menu-icon-wrap">
            <el-icon><Odometer /></el-icon>
          </div>
          <span>数据大盘</span>
        </el-menu-item>
        <el-menu-item index="/home/monitor" @click="onMenuClick">
          <div class="menu-icon-wrap">
            <el-icon><Monitor /></el-icon>
          </div>
          <span>实时监控大屏</span>
          <span class="menu-badge live">LIVE</span>
        </el-menu-item>
        <el-menu-item index="/home/feed" @click="onMenuClick">
          <div class="menu-icon-wrap">
            <el-icon><Cpu /></el-icon>
          </div>
          <span>AI 投喂推荐</span>
        </el-menu-item>
        <el-menu-item index="/home/surveillance" @click="onMenuClick">
          <div class="menu-icon-wrap">
            <el-icon><VideoCamera /></el-icon>
          </div>
          <span>视频监控</span>
        </el-menu-item>
        <el-menu-item index="/home/weather" @click="onMenuClick">
          <div class="menu-icon-wrap">
            <el-icon><Sunny /></el-icon>
          </div>
          <span>天气预警</span>
        </el-menu-item>
      </el-menu>

      <template v-if="adminMode">
        <div class="menu-section-label">管理后台</div>
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu sidebar-menu-admin"
          router
          background-color="transparent"
          :text-color="'var(--text-secondary)'"
          active-text-color="var(--brand-primary-strong)"
        >
          <el-menu-item index="/home/trace" @click="onMenuClick">
            <div class="menu-icon-wrap">
              <el-icon><Connection /></el-icon>
            </div>
            <span>单鱼全生命周期</span>
          </el-menu-item>
          <el-menu-item index="/home/finance" @click="onMenuClick">
            <div class="menu-icon-wrap">
              <el-icon><Coin /></el-icon>
            </div>
            <span>财务成本管理</span>
          </el-menu-item>
          <el-menu-item index="/home/users" @click="onMenuClick">
            <div class="menu-icon-wrap">
              <el-icon><User /></el-icon>
            </div>
            <span>用户管理</span>
            <span class="menu-badge admin">管理</span>
          </el-menu-item>
        </el-menu>
      </template>

      <div class="sidebar-footer">
        <div class="footer-user">
          <div class="footer-avatar">
            {{ userName.charAt(0).toUpperCase() }}
          </div>
          <div class="footer-info">
            <div class="footer-name">{{ userName }}</div>
            <div class="footer-role">{{ userRole }}</div>
          </div>
        </div>
        <div class="system-status">
          <span class="status-dot"></span>
          <span>系统运行正常</span>
        </div>
      </div>
    </el-aside>

    <el-container class="main-wrapper">
      <el-header class="main-header">
        <div class="header-left">
          <button class="hamburger-btn" @click="sidebarOpen = !sidebarOpen">
            <el-icon :size="20"
              ><Fold v-if="sidebarOpen" /><Expand v-else
            /></el-icon>
          </button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home/dashboard' }">
              总控中心
            </el-breadcrumb-item>
            <el-breadcrumb-item>
              <span class="current-route">{{ currentRouteName }}</span>
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <div class="header-time">{{ currentTime }}</div>
          <div class="divider-v"></div>
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-info-bar">
              <el-avatar :size="36" class="user-avatar">
                {{ userName.charAt(0).toUpperCase() }}
              </el-avatar>
              <div class="user-text">
                <span class="user-name">{{ userName }}</span>
                <span class="user-role">{{ userRole }}</span>
              </div>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout" class="logout-item">
                  <el-icon><SwitchButton /></el-icon> 退出系统
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  Monitor,
  Connection,
  Cpu,
  ArrowDown,
  User,
  SwitchButton,
  Fold,
  Expand,
  Odometer,
  VideoCamera,
  Sunny,
  Coin,
} from "@element-plus/icons-vue";
import { isAdmin } from "../utils/auth";

const route = useRoute();
const router = useRouter();
const sidebarOpen = ref(window.innerWidth > 992);

const adminMode = computed(() => isAdmin());
const activeMenu = computed(() => route.path);
const currentRouteName = computed(() => {
  const map: Record<string, string> = {
    "/home/dashboard": "数据大盘",
    "/home/monitor": "实时监控大屏",
    "/home/surveillance": "视频监控",
    "/home/weather": "天气预警",
    "/home/feed": "AI 投喂推荐",
    "/home/trace": "单鱼全生命周期",
    "/home/finance": "财务成本管理",
    "/home/users": "用户管理",
  };
  return map[route.path] || "控制台";
});

const userInfo = computed(() => {
  const s = localStorage.getItem("user");
  return s ? JSON.parse(s) : {};
});
const userName = computed(() => userInfo.value.account || "Guest");
const userRole = computed(() => userInfo.value.role || "Visitor");

const currentTime = ref("");
let timer: any = null;
const updateTime = () => {
  const now = new Date();
  currentTime.value = now.toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
  });
};

const onMenuClick = () => {
  if (window.innerWidth <= 992) {
    sidebarOpen.value = false;
  }
};

const handleResize = () => {
  if (window.innerWidth > 992) {
    sidebarOpen.value = true;
  }
};

onMounted(() => {
  updateTime();
  timer = setInterval(updateTime, 1000);
  window.addEventListener("resize", handleResize);
});

onUnmounted(() => {
  clearInterval(timer);
  window.removeEventListener("resize", handleResize);
});

const handleCommand = (command: string) => {
  if (command === "logout") {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    router.push("/login");
  }
};
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background: linear-gradient(180deg, #ffffff 0%, #f5f7fb 100%);
}

.sidebar-overlay {
  display: none;
}

.sidebar {
  background: linear-gradient(180deg, #f0f3f8 0%, #e5eaf3 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 12px 0 28px rgba(40, 60, 120, 0.06);
  z-index: 10;
  position: relative;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.sidebar::before {
  content: "";
  position: absolute;
  top: 0;
  right: 0;
  width: 1px;
  height: 100%;
  background: linear-gradient(
    180deg,
    rgba(196, 202, 214, 0.5) 0%,
    rgba(196, 202, 214, 0.18) 50%,
    rgba(196, 202, 214, 0) 100%
  );
  z-index: 1;
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 32px 24px 24px;
  border-bottom: 1px solid var(--border-color);
}

.brand-logo-wrap {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #5a8fef 0%, #3b6fe0 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  box-shadow: 0 8px 20px rgba(59, 111, 224, 0.24);
  flex-shrink: 0;
}

.brand-name {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.3px;
  white-space: nowrap;
}

.brand-version {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
  font-weight: 500;
}

.menu-section-label {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1.2px;
  text-transform: uppercase;
  color: var(--text-tertiary);
  padding: 20px 24px 8px;
}

.sidebar-menu {
  padding: 0 12px;
  border-right: none !important;
}

.sidebar-menu-admin {
  padding-bottom: 4px;
}

.menu-icon-wrap {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 8px;
  flex-shrink: 0;
  background: #ffffff;
  border: 1px solid var(--border-color);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

:deep(.el-menu-item) {
  border-radius: 8px !important;
  height: 52px;
  margin-bottom: 6px;
  display: flex !important;
  align-items: center;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  padding: 0 14px !important;
  width: 100%;
  letter-spacing: -0.2px;
}

:deep(.el-menu-item:hover) {
  background: #ffffff !important;
  color: var(--text-primary) !important;
  box-shadow: var(--shadow-sm);
}

:deep(.el-menu-item:hover) .menu-icon-wrap {
  background: rgba(59, 111, 224, 0.1);
  border-color: rgba(59, 111, 224, 0.18);
}

:deep(.el-menu-item.is-active) {
  background: #ffffff !important;
  color: var(--brand-primary-strong) !important;
  box-shadow:
    inset 3px 0 0 var(--brand-primary),
    var(--shadow-sm);
}

:deep(.el-menu-item.is-active) .menu-icon-wrap {
  background: rgba(59, 111, 224, 0.12);
  border-color: rgba(59, 111, 224, 0.22);
}

.menu-badge {
  margin-left: auto;
  flex-shrink: 0;
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 0.5px;
  padding: 3px 10px;
  border-radius: 999px;
  line-height: 1.4;
}

.menu-badge.live {
  background: rgba(196, 109, 97, 0.18);
  color: var(--danger-color);
  border: 1px solid rgba(196, 109, 97, 0.28);
}

.menu-badge.admin {
  background: rgba(59, 111, 224, 0.1);
  color: var(--brand-primary-strong);
}

.sidebar-footer {
  margin-top: auto;
  padding: 20px 16px 24px;
  border-top: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.footer-user {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  background: #ffffff;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  transition: all 0.3s ease;
}

.footer-user:hover {
  background: #ffffff;
  box-shadow: var(--shadow-sm);
}

.footer-avatar {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: linear-gradient(135deg, #5a8fef, #3b6fe0);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  font-weight: 700;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(59, 111, 224, 0.26);
}

.footer-name {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
  letter-spacing: -0.2px;
}

.footer-role {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 3px;
  font-weight: 500;
}

.system-status {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--text-secondary);
  padding: 0 4px;
  font-weight: 500;
}

.status-dot {
  width: 8px;
  height: 8px;
  background: var(--success-color);
  border-radius: 50%;
  flex-shrink: 0;
  box-shadow: 0 0 0 4px rgba(34, 160, 107, 0.12);
}

.main-wrapper {
  display: flex;
  flex-direction: column;
  background: transparent;
  overflow: hidden;
  min-width: 0;
}

.main-header {
  height: 64px;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 32px;
  z-index: 9;
  flex-shrink: 0;
}

.hamburger-btn {
  display: none;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background: #ffffff;
  color: var(--text-primary);
  cursor: pointer;
  margin-right: 12px;
  flex-shrink: 0;
  transition: all 0.25s ease;
}
.hamburger-btn:hover {
  background: var(--surface-hover);
  border-color: var(--brand-primary-border);
}

.header-left {
  display: flex;
  align-items: center;
}

.current-route {
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.3px;
}

:deep(.el-breadcrumb__separator) {
  color: var(--border-strong) !important;
}

:deep(.el-breadcrumb__item:first-child) .el-breadcrumb__inner {
  color: var(--text-secondary) !important;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.header-time {
  font-size: 13px;
  color: var(--text-secondary);
  font-family: "SF Mono", "Fira Code", "Monaco", monospace;
  font-weight: 600;
  background: #ffffff;
  padding: 6px 14px;
  border-radius: 8px;
  border: 1px solid var(--border-color);
}

.divider-v {
  width: 1px;
  height: 24px;
  background: var(--border-color);
}

.user-info-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.user-info-bar:hover {
  background: #ffffff;
  border-color: var(--brand-primary-border);
  box-shadow: var(--shadow-sm);
}

.user-avatar {
  background: linear-gradient(135deg, #5a8fef, #3b6fe0) !important;
  font-size: 15px;
  font-weight: 700;
  box-shadow: none !important;
}

.user-text {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
  letter-spacing: -0.2px;
}

.user-role {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-top: 2px;
  font-weight: 500;
}

.dropdown-arrow {
  color: var(--text-tertiary);
  font-size: 12px;
}

.logout-item {
  color: var(--danger-color) !important;
}

.main-content {
  padding: 28px 32px;
  overflow-y: auto;
  flex: 1;
  background: transparent;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition:
    opacity 0.35s cubic-bezier(0.4, 0, 0.2, 1),
    transform 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

@media (max-width: 992px) {
  .sidebar-overlay {
    display: block;
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.3);
    z-index: 99;
    backdrop-filter: blur(2px);
  }

  .sidebar {
    position: fixed;
    top: 0;
    left: 0;
    height: 100vh;
    width: 260px;
    z-index: 100;
    transform: translateX(-100%);
    transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  }
  .sidebar.sidebar-mobile-open {
    transform: translateX(0);
    width: 260px;
  }
  .sidebar::before {
    display: none;
  }

  .hamburger-btn {
    display: flex;
  }

  .main-header {
    padding: 0 16px;
  }

  .main-content {
    padding: 20px 16px;
  }

  .header-time {
    display: none;
  }
  .divider-v {
    display: none;
  }
  .user-text {
    display: none;
  }
  .dropdown-arrow {
    display: none;
  }
}

@media (max-width: 576px) {
  .main-content {
    padding: 16px 12px;
  }

  .main-header {
    padding: 0 12px;
    height: 56px;
  }

  :deep(.el-breadcrumb) {
    font-size: 13px;
  }
}
</style>
