<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { sendCode } from '../../api/auth'
import { useAuthStore } from '../../store/auth'

const authStore = useAuthStore()
const router = useRouter()
const loading = ref(false)
const codeLoading = ref(false)
const loginMode = ref<'code' | 'password'>('code')

const form = reactive({
  phone: '',
  code: '123456',
  password: '',
})

async function handleSendCode() {
  if (!form.phone) {
    ElMessage.warning('请先输入手机号')
    return
  }
  codeLoading.value = true
  try {
    await sendCode(form.phone)
    ElMessage.success('已发送 mock 验证码 123456')
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    codeLoading.value = false
  }
}

async function handleLogin() {
  loading.value = true
  try {
    let result
    if (loginMode.value === 'password') {
      result = await authStore.loginByPassword(form.phone, form.password)
    } else {
      result = await authStore.login(form.phone, form.code)
    }
    ElMessage.success('登录成功')
    if (result.role === 'BOSS') router.push('/showcase')
    else if (result.role === 'PLAYER') router.push('/player/profile')
    else if (result.role === 'ADMIN') router.push('/admin/review-hub')
    else if (result.role === 'CUSTOMER_SERVICE') router.push('/admin/review-hub')
    else router.push('/showcase')
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="login-screen">
    <div class="login-screen__mesh"></div>

    <div class="login-marks">
      <span class="login-marks__brand">PLAYMATE · OPS</span>
      <span class="login-marks__ver">v3.0 · 2026</span>
    </div>

    <div class="login-card panel">
      <div class="login-card__intro">
        <p class="eyebrow">Playmate · Ops Terminal</p>
        <h1>陪玩<em>管理</em><br />终端系统</h1>
        <p class="muted intro-body">
          面向客户、服务者、客服与管理员的通用陪玩业务平台。<br />
          人工履约 · 报单结算 · 全链路留痕。
        </p>

        <div class="intro-marks">
          <div class="intro-mark">
            <span class="intro-mark__num">01</span>
            <span class="intro-mark__label">发单 &amp; 履约</span>
          </div>
          <div class="intro-mark">
            <span class="intro-mark__num">02</span>
            <span class="intro-mark__label">审核 &amp; 结算</span>
          </div>
          <div class="intro-mark">
            <span class="intro-mark__num">03</span>
            <span class="intro-mark__label">财务 &amp; 提现</span>
          </div>
        </div>
      </div>

      <div class="login-card__form">
        <p class="eyebrow">Sign In</p>
        <h2 class="login-form__title">进入系统</h2>

        <div class="login-mode-tabs">
          <button :class="{ active: loginMode === 'code' }" @click="loginMode = 'code'">验证码登录</button>
          <button :class="{ active: loginMode === 'password' }" @click="loginMode = 'password'">密码登录</button>
        </div>

        <label class="field">
          <span>手机号</span>
          <el-input v-model="form.phone" placeholder="例如 13800000000" />
        </label>

        <label v-if="loginMode === 'code'" class="field">
          <span>验证码</span>
          <div class="code-row">
            <el-input v-model="form.code" placeholder="输入验证码" />
            <el-button :loading="codeLoading" @click="handleSendCode">发送验证码</el-button>
          </div>
        </label>

        <label v-else class="field">
          <span>密码</span>
          <el-input v-model="form.password" type="password" placeholder="输入密码" show-password />
        </label>

        <el-button class="primary-btn" type="primary" :loading="loading" @click="handleLogin">
          进入系统 →
        </el-button>

        <div class="login-card__tips">
          <span>默认管理员手机号 · 13800000000</span>
          <span>MOCK 验证码 · 123456</span>
          <span>未设置密码请先使用验证码登录</span>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.login-marks {
  position: absolute;
  top: 24px; left: 0; right: 0;
  padding: 0 32px;
  display: flex;
  justify-content: space-between;
  z-index: 2;
  pointer-events: none;
  font-family: 'JetBrains Mono', ui-monospace, monospace;
  font-size: 10.5px;
  letter-spacing: 0.28em;
  color: rgba(20, 24, 40, 0.4);
  text-transform: uppercase;
}
.login-marks__brand::before {
  content: '● ';
  color: var(--vermilion);
}

.intro-body {
  font-size: 14px;
  line-height: 1.7;
  max-width: 380px;
}

.intro-marks {
  margin-top: auto;
  display: flex;
  gap: 22px;
  padding-top: 8px;
}
.intro-mark {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.intro-mark__num {
  font-family: var(--font-display);
  font-size: 34px;
  font-weight: 400;
  font-style: italic;
  color: var(--vermilion);
  font-variation-settings: 'opsz' 144, 'SOFT' 60, 'WONK' 1;
  line-height: 1;
}
.intro-mark__label {
  font-family: 'JetBrains Mono', ui-monospace, monospace;
  font-size: 10px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--text-3);
}

.login-form__title {
  font-family: var(--font-display);
  font-size: 2.4rem;
  font-weight: 400;
  font-variation-settings: 'opsz' 144, 'SOFT' 30;
  color: var(--ink-900);
  margin: 4px 0 12px;
}
.login-form__title::after {
  content: '.';
  color: var(--vermilion);
}
</style>
