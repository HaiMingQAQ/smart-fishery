<template>
  <div class="login-container">
    <!-- 左侧视觉区 -->
    <div class="login-left">
      <div class="bg-overlay"></div>
      <div class="bg-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
      <div class="left-content">
        <div class="logo-wrapper">
          <span class="logo-icon">🌊</span>
          <span class="logo-text">ZHYX Ocean</span>
        </div>
        <div class="hero-section">
          <h1 class="title">智慧渔业<br />管理信息系统</h1>
          <p class="subtitle">宁德·三沙湾大黄鱼养殖数字化平台</p>
          <ul class="feature-list">
            <li>
              <el-icon><Monitor /></el-icon> 实时水质在线监测预警
            </li>
            <li>
              <el-icon><Connection /></el-icon> 单鱼全生命周期可信溯源
            </li>
            <li>
              <el-icon><Cpu /></el-icon> AI驱动智能投喂算法推荐
            </li>
          </ul>
        </div>
      </div>
    </div>

    <!-- 右侧登录区 -->
    <div class="login-right">
      <div class="login-box">
        <div class="box-header">
          <h2>系统登录</h2>
          <p>欢迎回来，请登录您的账号</p>
        </div>

        <el-form
          ref="formRef"
          :model="loginForm"
          :rules="rules"
          size="large"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="account">
            <el-input
              v-model="loginForm.account"
              placeholder="请输入账号 (admin/user1)"
              :prefix-icon="User"
              clearable
              class="custom-input"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码 (123456)"
              :prefix-icon="Lock"
              show-password
              class="custom-input"
            />
          </el-form-item>

          <el-form-item prop="role">
            <el-select
              v-model="loginForm.role"
              placeholder="请选择角色"
              class="custom-input"
              style="width: 100%"
            >
              <template #prefix
                ><el-icon><Avatar /></el-icon
              ></template>
              <el-option label="管理员" value="管理员" />
              <el-option label="场长" value="场长" />
              <el-option label="养殖员" value="养殖员" />
            </el-select>
          </el-form-item>

          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="handleLogin"
          >
            {{ loading ? "正在登录..." : "登 录" }}
          </el-button>
        </el-form>

        <div class="quick-login">
          <div class="divider">
            <span>演示账号一键填充</span>
          </div>
          <div class="account-tags">
            <div
              class="account-tag"
              @click="fillAccount('admin', '123456', '管理员')"
            >
              <span class="tag-role">管理员</span>
              <span class="tag-user">admin</span>
            </div>
            <div
              class="account-tag"
              @click="fillAccount('user1', '123456', '养殖员')"
            >
              <span class="tag-role">养殖员</span>
              <span class="tag-user">user1</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import { useRouter } from "vue-router";
import request from "../api/request";
import { ElMessage } from "element-plus";
import {
  User,
  Lock,
  Avatar,
  Monitor,
  Connection,
  Cpu,
} from "@element-plus/icons-vue";

const router = useRouter();
const loading = ref(false);
const formRef = ref();

const loginForm = reactive({
  account: "",
  password: "",
  role: "管理员",
});

const rules = {
  account: [{ required: true, message: "请输入账号", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
  role: [{ required: true, message: "请选择角色", trigger: "change" }],
};

const fillAccount = (account: string, password: string, role: string) => {
  loginForm.account = account;
  loginForm.password = password;
  loginForm.role = role;
};

const handleLogin = async () => {
  await formRef.value?.validate(async (valid: boolean) => {
    if (!valid) return;
    loading.value = true;
    try {
      const res: any = await request.post("/auth/login", loginForm);
      localStorage.setItem("token", res.token);
      localStorage.setItem("user", JSON.stringify(res.user));
      ElMessage.success({
        message: "登录成功",
        type: "success",
        customClass: "custom-message",
      });
      router.push("/home/dashboard");
    } catch (error) {
      console.error(error);
    } finally {
      loading.value = false;
    }
  });
};
</script>

<style scoped>
.login-container {
  display: flex;
  min-height: 100vh;
  background-color: #ffffff;
}

/* 左侧区域 - 苹果风格 */
.login-left {
  position: relative;
  width: 48%;
  background: linear-gradient(180deg, #000000 0%, #1a1a2e 50%, #0d0d1a 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  color: white;
  padding: 48px;
}

.bg-overlay {
  position: absolute;
  inset: 0;
  background: url("data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI3MCIgaGVpZ2h0PSI3MCI+CgkJPGNpcmNsZSBjeD0iMzUiIGN5PSIzNSIgcj0iMSIgZmlsbD0icmdiYSgyNTUsIDI1NSwgMjU1LCAwLjA2KSIvPgoJPC9zdmc+")
    repeat;
  z-index: 1;
  opacity: 0.6;
}

.bg-shapes {
  position: absolute;
  inset: 0;
  overflow: hidden;
  z-index: 0;
}

.shape {
  position: absolute;
  filter: blur(100px);
  border-radius: 50%;
  opacity: 0.55;
  mix-blend-mode: screen;
}
.shape-1 {
  width: 500px;
  height: 500px;
  background: #3b6fe0;
  top: -150px;
  left: -120px;
  animation: float 14s ease-in-out infinite alternate;
}
.shape-2 {
  width: 400px;
  height: 400px;
  background: #5a8fef;
  bottom: -80px;
  right: -100px;
  animation: float 18s ease-in-out infinite alternate-reverse;
}
.shape-3 {
  width: 320px;
  height: 320px;
  background: #6366f1;
  top: 45%;
  left: 25%;
  animation: float 22s ease-in-out infinite alternate;
}

@keyframes float {
  0% {
    transform: translate(0, 0) scale(1);
  }
  100% {
    transform: translate(40px, 40px) scale(1.1);
  }
}

.left-content {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 24px;
  font-weight: 800;
  letter-spacing: 0.5px;
}
.logo-icon {
  font-size: 36px;
  filter: drop-shadow(0 4px 12px rgba(59, 111, 224, 0.35));
}

.hero-section {
  margin-top: auto;
  margin-bottom: 16vh;
}

.title {
  font-size: 52px;
  font-weight: 800;
  line-height: 1.15;
  margin-bottom: 20px;
  letter-spacing: -1.5px;
  background: linear-gradient(135deg, #ffffff 0%, #d1d5db 50%, #9ca3af 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.subtitle {
  font-size: 17px;
  color: #9ca3af;
  margin-bottom: 48px;
  letter-spacing: 1.5px;
  font-weight: 500;
}

.feature-list {
  list-style: none;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 18px;
  font-size: 16px;
  color: #e5e7eb;
  background: rgba(255, 255, 255, 0.06);
  padding: 18px 26px;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(20px);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 500;
  letter-spacing: -0.2px;
}
.feature-list li:hover {
  transform: translateX(12px) scale(1.02);
  background: rgba(255, 255, 255, 0.12);
  border-color: rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}
.feature-list .el-icon {
  font-size: 22px;
  color: #8baedf;
  filter: drop-shadow(0 2px 8px rgba(59, 111, 224, 0.35));
}

/* 右侧区域 */
.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #fafbfc 0%, #f5f7fa 100%);
}

.login-box {
  width: 100%;
  max-width: 460px;
  padding: 56px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 28px;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.04);
  backdrop-filter: blur(20px);
  transition: all 0.4s ease;
}
.login-box:hover {
  transform: translateY(-4px);
  box-shadow: 0 32px 80px rgba(0, 0, 0, 0.1);
}

.box-header {
  margin-bottom: 44px;
  text-align: center;
}
.box-header h2 {
  font-size: 30px;
  font-weight: 800;
  color: #1a1a1a;
  margin-bottom: 10px;
  letter-spacing: -0.8px;
}
.box-header p {
  font-size: 15px;
  color: #6b7280;
  font-weight: 500;
}

.login-form {
  margin-bottom: 36px;
}

:deep(.custom-input .el-input__wrapper) {
  background-color: rgba(0, 0, 0, 0.03);
  border-radius: 16px;
  box-shadow: none !important;
  padding: 0 18px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(0, 0, 0, 0.06);
}
:deep(.custom-input .el-input__wrapper:hover) {
  background-color: rgba(255, 255, 255, 0.8);
  border-color: rgba(0, 0, 0, 0.1);
}
:deep(.custom-input .el-input__wrapper.is-focus) {
  background-color: #ffffff;
  border-color: var(--brand-primary);
  box-shadow:
    0 0 0 3px rgba(59, 111, 224, 0.15),
    0 4px 12px rgba(59, 111, 224, 0.08) !important;
}

.submit-btn {
  width: 100%;
  height: 52px;
  border-radius: 16px;
  font-size: 16px;
  font-weight: 700;
  background: var(--brand-primary) !important;
  border: 1px solid var(--brand-primary) !important;
  margin-top: 20px;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 8px 24px rgba(59, 111, 224, 0.2) !important;
  letter-spacing: 0.3px;
}
.submit-btn:hover {
  transform: translateY(-3px) scale(1.02);
  box-shadow: 0 12px 36px rgba(59, 111, 224, 0.28) !important;
}
.submit-btn:active {
  transform: translateY(0) scale(0.98);
}

.quick-login {
  margin-top: 32px;
}

.divider {
  display: flex;
  align-items: center;
  text-align: center;
  color: #9ca3af;
  font-size: 13px;
  margin-bottom: 22px;
  font-weight: 600;
}
.divider::before,
.divider::after {
  content: "";
  flex: 1;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}
.divider span {
  padding: 0 16px;
}

.account-tags {
  display: flex;
  gap: 14px;
  justify-content: center;
}
.account-tag {
  display: flex;
  align-items: center;
  background: rgba(0, 0, 0, 0.03);
  border-radius: 24px;
  padding: 8px 18px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(0, 0, 0, 0.05);
}
.account-tag:hover {
  background: rgba(59, 111, 224, 0.06);
  border-color: rgba(59, 111, 224, 0.2);
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(59, 111, 224, 0.12);
}
.tag-role {
  font-size: 12px;
  font-weight: 700;
  color: #374151;
  margin-right: 10px;
}
.tag-user {
  font-size: 13px;
  color: var(--brand-primary);
  font-family: "SF Mono", "Monaco", monospace;
  font-weight: 600;
}

@media (max-width: 1024px) {
  .login-left {
    width: 42%;
    padding: 36px;
  }
  .title {
    font-size: 42px;
  }
}

@media (max-width: 900px) {
  .login-left {
    display: none;
  }
  .login-right {
    background: linear-gradient(180deg, #fafbfc 0%, #f5f7fa 100%);
  }
  .login-box {
    margin: 20px;
    padding: 40px;
  }
}

@media (max-width: 576px) {
  .login-box {
    margin: 16px;
    padding: 28px 24px;
    border-radius: 20px;
  }
  .box-header h2 {
    font-size: 24px;
  }
  .submit-btn {
    height: 48px;
    border-radius: 12px;
  }
  .account-tags {
    flex-direction: column;
  }
  .account-tag {
    width: 100%;
    justify-content: center;
  }
}
</style>
