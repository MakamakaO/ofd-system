<template>
  <div class="page-shell">
    <header class="fixed left-1/2 top-4 z-30 w-[calc(100%-2rem)] max-w-6xl -translate-x-1/2 sm:w-[calc(100%-3rem)] lg:w-[calc(100%-4rem)]">
      <div class="panel flex items-center justify-between px-6 py-4 backdrop-blur">
        <AppLogo to="/login" />

        <button class="btn-secondary px-4 py-2 text-sm" type="button" @click="goLogin">
          返回登录
        </button>
      </div>
    </header>

    <div class="mx-auto grid min-h-[calc(100vh-4rem)] max-w-6xl gap-6 lg:grid-cols-[0.94fr_1.06fr]">
      <section class="panel relative flex items-center overflow-hidden px-6 py-8 sm:px-10">
        <div class="hero-orb left-0 top-12 h-28 w-28 opacity-70"></div>
        <div class="mx-auto w-full max-w-lg">
          <div class="mb-8">
            <div class="glass-chip text-brand-600">
              <span class="h-2 w-2 rounded-full bg-brand-500"></span>
              新账号注册
            </div>
            <h1 class="mt-4 text-3xl font-semibold tracking-[-0.04em] text-slate-900">创建 OFD Pro 账号</h1>
            <p class="mt-3 text-sm leading-6 text-slate-500">填写基本信息后即可体验新版转换工作台。</p>
          </div>

          <form class="grid gap-5 sm:grid-cols-2" @submit.prevent="handleRegister">
            <div class="sm:col-span-2">
              <label class="field-label" for="username">用户名</label>
              <input id="username" v-model.trim="registerForm.username" class="field-input" placeholder="请输入用户名" />
            </div>

            <div class="sm:col-span-2">
              <label class="field-label" for="password">密码</label>
              <input id="password" v-model="registerForm.password" class="field-input" type="password" placeholder="请输入密码" />
            </div>

            <div>
              <label class="field-label" for="nickname">昵称</label>
              <input id="nickname" v-model.trim="registerForm.nickname" class="field-input" placeholder="请输入昵称" />
            </div>

            <div>
              <label class="field-label" for="phone">手机号</label>
              <input id="phone" v-model.trim="registerForm.phone" class="field-input" placeholder="请输入手机号" />
            </div>

            <div class="sm:col-span-2">
              <label class="field-label" for="email">邮箱</label>
              <input id="email" v-model.trim="registerForm.email" class="field-input" placeholder="请输入邮箱" />
            </div>

            <div v-if="feedback.message" :class="feedback.type === 'error' ? 'border-red-100 bg-red-50 text-red-500' : 'border-emerald-100 bg-emerald-50 text-emerald-600'" class="sm:col-span-2 rounded-2xl border px-4 py-3 text-sm">
              {{ feedback.message }}
            </div>

            <button class="btn-primary sm:col-span-2" type="submit" :disabled="loading">
              {{ loading ? '注册中...' : '完成注册' }}
            </button>

            <button class="btn-secondary sm:col-span-2" type="button" @click="goLogin">
              返回登录
            </button>
          </form>
        </div>
      </section>

      <section class="panel relative overflow-hidden px-8 py-10 sm:px-10">
        <div class="hero-orb -right-10 top-8 h-40 w-40"></div>
        <div class="hero-orb left-8 bottom-10 h-32 w-32 opacity-75"></div>
        <div class="relative flex h-full flex-col justify-between">
          <div class="h-11"></div>

          <div class="space-y-8 py-10">
            <div class="space-y-4">
              <div class="glass-chip">
                统一文件中心 + 转换历史
              </div>
              <h2 class="text-4xl font-semibold tracking-[-0.04em] text-slate-900">
                用一套更轻的界面，承载更完整的转换流程。
              </h2>
            </div>

            <div class="grid gap-4">
              <div class="metric-card flex items-start justify-between">
                <div>
                  <div class="text-base font-semibold text-slate-900">文件上传</div>
                  <div class="mt-2 text-sm text-slate-500">支持源文件统一管理与结果下载。</div>
                </div>
                <div class="rounded-2xl bg-brand-50 px-3 py-2 text-sm font-semibold text-brand-600">01</div>
              </div>
              <div class="metric-card flex items-start justify-between">
                <div>
                  <div class="text-base font-semibold text-slate-900">任务追踪</div>
                  <div class="mt-2 text-sm text-slate-500">查看排队、处理中、成功和失败状态。</div>
                </div>
                <div class="rounded-2xl bg-brand-50 px-3 py-2 text-sm font-semibold text-brand-600">02</div>
              </div>
              <div class="metric-card flex items-start justify-between">
                <div>
                  <div class="text-base font-semibold text-slate-900">历史归档</div>
                  <div class="mt-2 text-sm text-slate-500">筛选记录、回看结果、继续下载。</div>
                </div>
                <div class="rounded-2xl bg-brand-50 px-3 py-2 text-sm font-semibold text-brand-600">03</div>
              </div>
            </div>
          </div>

          <div class="space-y-4">
            <div class="soft-divider"></div>
            <p class="text-sm text-slate-400">注册完成后即可进入同一套用户工作台，无需切换不同系统入口。</p>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { registerApi } from '../api/auth'
import AppLogo from '../components/AppLogo.vue'

const router = useRouter()
const loading = ref(false)
const feedback = ref({
  type: '',
  message: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  phone: ''
})

const handleRegister = async () => {
  if (!registerForm.username || !registerForm.password) {
    feedback.value = {
      type: 'error',
      message: '用户名和密码不能为空'
    }
    return
  }

  try {
    loading.value = true
    feedback.value = {
      type: '',
      message: ''
    }

    const res = await registerApi(registerForm)

    if (res.code !== 200) {
      throw new Error(res.message || '注册失败')
    }

    feedback.value = {
      type: 'success',
      message: '注册成功，请使用新账号登录'
    }
    router.push('/login')
  } catch (error) {
    feedback.value = {
      type: 'error',
      message: error.response?.data?.message || error.message || '注册失败'
    }
  } finally {
    loading.value = false
  }
}

const goLogin = () => {
  router.push('/login')
}
</script>
