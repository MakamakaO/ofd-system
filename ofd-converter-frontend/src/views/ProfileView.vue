<template>
  <div class="space-y-6">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-75"></div>
      <div class="hero-orb right-12 top-10 h-28 w-28 opacity-65"></div>
      <div class="relative flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div>
          <div class="glass-chip">
            <span class="h-2 w-2 rounded-full bg-brand-500"></span>
            账号中心
          </div>
          <h1 class="page-title">个人信息</h1>
          <p class="page-subtitle mt-2">查看当前账号资料，并修改昵称、邮箱和手机号。</p>
        </div>

        <button class="btn-secondary" type="button" :disabled="loading" @click="reloadCurrentPage">
          {{ loading ? "刷新中..." : "刷新资料" }}
        </button>
      </div>
    </section>

    <section class="workspace-grid">
      <article class="workspace-panel">
        <div class="hero-orb -right-8 top-10 h-28 w-28 opacity-75"></div>
        <div class="relative flex items-center gap-4">
          <div class="flex h-16 w-16 items-center justify-center rounded-3xl bg-gradient-to-br from-brand-100 to-brand-200 text-xl font-semibold text-brand-600 shadow-[0_14px_28px_rgba(79,91,213,0.14)]">
            {{ userInitial }}
          </div>
          <div>
            <div class="text-xl font-semibold text-slate-900">{{ profile.nickname || profile.username || "当前用户" }}</div>
            <div class="mt-1 text-sm text-slate-500">{{ profile.role || "USER" }}</div>
          </div>
        </div>

        <div class="relative mt-6 grid gap-4">
          <div class="info-tile">
            <div class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-400">用户名</div>
            <div class="mt-2 text-sm font-medium text-slate-900">{{ profile.username || "-" }}</div>
          </div>

          <div class="info-tile">
            <div class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-400">邮箱</div>
            <div class="mt-2 text-sm font-medium text-slate-900">{{ profile.email || "未填写" }}</div>
          </div>

          <div class="info-tile">
            <div class="text-xs font-semibold uppercase tracking-[0.08em] text-slate-400">手机号</div>
            <div class="mt-2 text-sm font-medium text-slate-900">{{ profile.phone || "未填写" }}</div>
          </div>
        </div>
      </article>

      <article class="workspace-panel">
        <div class="hero-orb left-10 top-0 h-24 w-24 opacity-60"></div>
        <div class="mb-6">
          <div class="glass-chip text-brand-600">
            <span class="h-2 w-2 rounded-full bg-brand-500"></span>
            账号设置
          </div>
          <h2 class="mt-4 text-xl font-semibold text-slate-900">编辑资料</h2>
          <p class="mt-2 text-sm text-slate-500">保存后会同步更新当前登录用户信息。</p>
        </div>

        <form class="relative space-y-5" @submit.prevent="handleSubmit">
          <div class="grid gap-5 md:grid-cols-2">
            <div class="metric-card">
              <label class="field-label">用户名</label>
              <input :value="profile.username || ''" class="field-input bg-slate-50" disabled />
            </div>

            <div class="metric-card">
              <label class="field-label">角色</label>
              <input :value="profile.role || ''" class="field-input bg-slate-50" disabled />
            </div>
          </div>

          <div class="metric-card">
            <label class="field-label" for="nickname">昵称</label>
            <input id="nickname" v-model.trim="form.nickname" class="field-input" placeholder="请输入昵称" />
          </div>

          <div class="grid gap-5 md:grid-cols-2">
            <div class="metric-card">
              <label class="field-label" for="email">邮箱</label>
              <input id="email" v-model.trim="form.email" class="field-input" placeholder="请输入邮箱" />
            </div>

            <div class="metric-card">
              <label class="field-label" for="phone">手机号</label>
              <input id="phone" v-model.trim="form.phone" class="field-input" placeholder="请输入手机号" />
            </div>
          </div>

          <div
            v-if="feedback.message"
            :class="
              feedback.type === 'error'
                ? 'border-red-100 bg-red-50 text-red-500'
                : 'border-emerald-100 bg-emerald-50 text-emerald-600'
            "
            class="rounded-2xl border px-4 py-3 text-sm">
            {{ feedback.message }}
          </div>

          <button class="btn-primary" type="submit" :disabled="saving">
            {{ saving ? "保存中..." : "保存修改" }}
          </button>
        </form>
      </article>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { getProfileApi, updateProfileApi } from "../api/user";
import { useUserStore } from "../store/user";
import { reloadCurrentPage } from "../utils/page";

const userStore = useUserStore();
const loading = ref(false);
const saving = ref(false);

const profile = ref({});
const feedback = ref({
  type: "",
  message: "",
});

const form = reactive({
  nickname: "",
  email: "",
  phone: "",
});

const userInitial = computed(() =>
  (profile.value.nickname || profile.value.username || "U").slice(0, 1).toUpperCase(),
);

const syncForm = () => {
  // 表单编辑态和只读展示态分开维护，避免输入中直接污染 profile 原始对象。
  form.nickname = profile.value.nickname || "";
  form.email = profile.value.email || "";
  form.phone = profile.value.phone || "";
};

const loadProfile = async () => {
  try {
    loading.value = true;
    const res = await getProfileApi();
    profile.value = res.data || {};
    syncForm();
  } finally {
    loading.value = false;
  }
};

const handleSubmit = async () => {
  try {
    saving.value = true;
    feedback.value = { type: "", message: "" };

    // 提交时只上传允许用户修改的字段，用户名和角色保持后端只读。
    const res = await updateProfileApi({
      nickname: form.nickname,
      email: form.email,
      phone: form.phone,
    });

    profile.value = res.data || {};
    syncForm();
    // 更新成功后同步刷新 Pinia 和 localStorage，确保导航栏里的昵称立即生效。
    userStore.userInfo = res.data || {};
    localStorage.setItem("userInfo", JSON.stringify(res.data || {}));
    feedback.value = {
      type: "success",
      message: "个人信息已更新",
    };
  } catch (error) {
    feedback.value = {
      type: "error",
      message: error.response?.data?.message || error.message || "保存失败",
    };
  } finally {
    saving.value = false;
  }
};

onMounted(() => {
  loadProfile();
});
</script>
