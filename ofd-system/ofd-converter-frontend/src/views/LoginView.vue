<template>
  <div class="page-shell">
    <header class="fixed left-1/2 top-4 z-30 w-[calc(100%-2rem)] max-w-6xl -translate-x-1/2 sm:w-[calc(100%-3rem)] lg:w-[calc(100%-4rem)]">
      <div class="panel flex items-center justify-between px-6 py-4 backdrop-blur">
        <AppLogo to="/login" />

        <div class="flex items-center gap-3">
          <button
            class="btn-secondary px-4 py-2 text-sm"
            type="button"
            @click="switchMode('admin')">
            管理员入口
          </button>
          <button
            class="btn-secondary px-4 py-2 text-sm"
            type="button"
            @click="goRegister">
            注册账号
          </button>
        </div>
      </div>
    </header>

    <div class="mx-auto grid min-h-[calc(100vh-4rem)] max-w-6xl gap-6 lg:grid-cols-[1.08fr_0.92fr]">
      <section class="panel relative overflow-hidden px-8 py-10 sm:px-10">
        <div class="hero-orb -left-16 top-0 h-36 w-36"></div>
        <div class="hero-orb right-12 top-20 h-44 w-44"></div>
        <div class="hero-orb bottom-8 left-10 h-32 w-32 opacity-70"></div>
        <div class="relative flex h-full flex-col justify-between">
          <div class="h-11"></div>

          <div class="max-w-xl space-y-8 py-14">
            <div class="glass-chip">
              <span class="h-2 w-2 rounded-full bg-brand-500"></span>
              现代、轻量、专注转换效率
            </div>
            <div class="space-y-4">
              <h1 class="text-4xl font-semibold tracking-[-0.05em] text-slate-900 sm:text-[54px] sm:leading-[1.02]">
                OFD 文档转换，回到简单清爽的工作流。
              </h1>
              <p class="max-w-lg text-base leading-7 text-slate-500 sm:text-[15px]">
                登录后即可上传源文件、发起转换任务、查看历史记录，并在统一工作台中管理全部结果文件。
              </p>
            </div>

            <div class="grid gap-4 sm:grid-cols-3">
              <div class="metric-card">
                <div class="text-2xl font-semibold tracking-[-0.04em] text-slate-900">100MB</div>
                <div class="mt-2 text-sm text-slate-500">单文件上传上限</div>
              </div>
              <div class="metric-card">
                <div class="text-2xl font-semibold tracking-[-0.04em] text-slate-900">4 类</div>
                <div class="mt-2 text-sm text-slate-500">统一业务模块</div>
              </div>
              <div class="metric-card">
                <div class="text-2xl font-semibold tracking-[-0.04em] text-slate-900">30 天</div>
                <div class="mt-2 text-sm text-slate-500">结果文件保留期</div>
              </div>
            </div>

            <div class="grid gap-4 sm:grid-cols-2">
              <div class="info-tile">
                <div class="text-xs font-semibold uppercase tracking-[0.14em] text-brand-500">任务流</div>
                <div class="mt-3 text-sm leading-6 text-slate-600">上传、转换、归档三步在同一工作台闭环完成。</div>
              </div>
              <div class="info-tile">
                <div class="text-xs font-semibold uppercase tracking-[0.14em] text-brand-500">管理端</div>
                <div class="mt-3 text-sm leading-6 text-slate-600">管理员可直接切换后台查看用户、文件与任务全貌。</div>
              </div>
            </div>
          </div>

          <div class="space-y-4">
            <div class="soft-divider"></div>
            <p class="text-sm text-slate-400">适配现有后端接口，登录后可继续发起转换、查看任务状态与结果文件。</p>
          </div>
        </div>
      </section>

      <section class="panel relative flex items-center overflow-hidden px-6 py-8 sm:px-10">
        <div class="hero-orb -right-10 top-12 h-32 w-32 opacity-80"></div>
        <div class="mx-auto w-full max-w-md">
          <div class="mb-8">
            <div class="glass-chip text-brand-600">
              <span class="h-2 w-2 rounded-full bg-emerald-500"></span>
              欢迎回来
            </div>
            <h2 class="mt-4 text-3xl font-semibold tracking-[-0.04em] text-slate-900">
              {{ loginMode === 'admin' ? '管理员登录入口' : '登录你的工作台' }}
            </h2>
            <p class="mt-3 text-sm leading-6 text-slate-500">
              {{ loginMode === 'admin'
                ? '使用管理员账号进入后台，管理用户、文件、任务与系统配置。'
                : '输入账号信息后即可继续处理 OFD 转换任务。' }}
            </p>
          </div>

          <div class="mb-6 rounded-[22px] border border-slate-200/80 bg-slate-50/80 p-1.5">
            <button
              class="w-1/2 rounded-[18px] px-4 py-2.5 text-sm font-semibold transition"
              :class="loginMode === 'user' ? 'bg-white text-brand-600 shadow-[0_10px_20px_rgba(79,91,213,0.08)]' : 'text-slate-500'"
              type="button"
              @click="switchMode('user')">
              普通登录
            </button>
            <button
              class="w-1/2 rounded-[18px] px-4 py-2.5 text-sm font-semibold transition"
              :class="loginMode === 'admin' ? 'bg-white text-brand-600 shadow-[0_10px_20px_rgba(79,91,213,0.08)]' : 'text-slate-500'"
              type="button"
              @click="switchMode('admin')">
              管理员登录
            </button>
          </div>

          <form class="space-y-5" @submit.prevent="handleLogin">
            <div>
              <label class="field-label" for="username">用户名</label>
              <input
                id="username"
                v-model.trim="loginForm.username"
                class="field-input"
                :placeholder="loginMode === 'admin' ? '请输入管理员用户名' : '请输入用户名'" />
            </div>

            <div>
              <label class="field-label" for="password">密码</label>
              <input
                id="password"
                v-model="loginForm.password"
                class="field-input"
                type="password"
                :placeholder="loginMode === 'admin' ? '请输入管理员密码' : '请输入密码'" />
            </div>

            <div v-if="feedback.message" :class="feedback.type === 'error' ? 'border-red-100 bg-red-50 text-red-500' : 'border-emerald-100 bg-emerald-50 text-emerald-600'" class="rounded-2xl border px-4 py-3 text-sm">
              {{ feedback.message }}
            </div>

            <button class="btn-primary w-full" type="submit" :disabled="loading">
              {{ loading ? '登录中...' : '登录' }}
            </button>

            <button class="btn-secondary w-full" type="button" @click="goRegister">
              创建新账号
            </button>

            <div v-if="loginMode === 'admin'" class="rounded-[22px] border border-dashed border-brand-200 bg-brand-50/60 px-4 py-4">
              <div class="flex items-center justify-between gap-4">
                <div>
                  <div class="text-sm font-semibold text-slate-900">快速填充管理员测试账号</div>
                  <div class="mt-1 text-xs text-slate-500">仅用于本地演示环境快速进入后台。</div>
                </div>
                <button
                  class="btn-secondary shrink-0 px-4 py-2"
                  type="button"
                  @click="fillAdminDemo">
                  一键填充
                </button>
              </div>
            </div>
          </form>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppLogo from '../components/AppLogo.vue'
import { useUserStore } from '../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const loginMode = ref('user')
const feedback = ref({
  type: '',
  message: ''
})

const loginForm = reactive({
  username: '',
  password: ''
})

const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    feedback.value = {
      type: 'error',
      message: '请输入用户名和密码'
    }
    return
  }

  try {
    loading.value = true
    feedback.value = {
      type: '',
      message: ''
    }

    await userStore.login(loginForm)
    const userInfo = await userStore.getUserInfo()

    if (loginMode.value === 'admin' && userInfo.role !== 'ADMIN') {
      userStore.logout()
      throw new Error('当前账号不是管理员，无法从管理员入口登录')
    }

    feedback.value = {
      type: 'success',
      message: '登录成功，正在进入工作台'
    }
    router.push(userInfo.role === 'ADMIN' && loginMode.value === 'admin' ? '/admin/dashboard' : '/dashboard')
  } catch (error) {
    feedback.value = {
      type: 'error',
      message: error.response?.data?.message || error.message || '登录失败'
    }
  } finally {
    loading.value = false
  }
}

const goRegister = () => {
  router.push('/register')
}

const switchMode = mode => {
  loginMode.value = mode
  feedback.value = {
    type: '',
    message: ''
  }
}

const fillAdminDemo = () => {
  loginForm.username = 'admin'
  loginForm.password = 'admin123456'
}

onMounted(() => {
  if (route.query.mode === 'admin') {
    loginMode.value = 'admin'
  }
})
</script>
