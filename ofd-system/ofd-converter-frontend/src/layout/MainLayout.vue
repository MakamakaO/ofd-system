<template>
  <div class="min-h-screen px-4 py-4 sm:px-6 lg:px-8">
    <header class="fixed inset-x-0 top-4 z-30 px-4 sm:px-6 lg:px-8">
      <div class="mx-auto max-w-7xl">
      <div class="topbar-shell px-5 py-3.5 lg:px-6">
        <div
          class="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div class="flex items-center justify-between gap-5">
            <AppLogo :to="homePath" />

            <button
              class="btn-secondary px-3 py-2 lg:hidden"
              type="button"
              @click="navOpen = !navOpen">
              菜单
            </button>
          </div>

          <div
            :class="navOpen ? 'flex' : 'hidden'"
            class="flex-col gap-4 lg:flex lg:flex-row lg:items-center lg:justify-between lg:flex-1 lg:pl-10">
            <div class="flex flex-col gap-3 lg:flex-1">
              <nav
                class="toolbar-shell flex flex-col gap-1 lg:flex-row lg:items-center lg:gap-1.5 lg:bg-transparent lg:p-0">
                <RouterLink
                  v-for="item in visibleNavItems"
                  :key="item.to"
                  :to="item.to"
                  class="nav-link rounded-[16px] px-3.5 py-2.5 text-sm"
                  :class="{ 'nav-link-active': isRouteActive(item) }"
                  @click="navOpen = false">
                  {{ item.label }}
                </RouterLink>
              </nav>
            </div>

            <div class="flex items-center gap-2.5">
              <button
                v-if="isAdmin"
                type="button"
                class="inline-flex items-center gap-2 rounded-[18px] border border-slate-200/80 bg-white/92 px-3.5 py-2.5 text-sm font-semibold text-slate-500 shadow-[0_12px_24px_rgba(31,41,55,0.04)] transition hover:border-brand-200 hover:text-brand-600 hover:shadow-[0_14px_28px_rgba(79,91,213,0.08)]"
                @click="isAdminArea ? goUserHome() : goAdminHome()">
                <span
                  class="inline-flex h-6 w-6 items-center justify-center rounded-full bg-brand-50 text-xs font-semibold text-brand-600">
                  {{ isAdminArea ? "返" : "进" }}
                </span>
                {{ isAdminArea ? "用户工作台" : "管理后台" }}
              </button>

              <button
                type="button"
                class="group flex items-center gap-3 rounded-[20px] border border-slate-200/80 bg-white/92 px-3 py-2 text-left shadow-[0_12px_24px_rgba(31,41,55,0.04)] transition hover:border-brand-200 hover:shadow-[0_14px_28px_rgba(79,91,213,0.08)]"
                @click="router.push('/profile')">
                <div
                  class="flex h-10 w-10 items-center justify-center rounded-[16px] bg-gradient-to-br from-brand-100 to-brand-200 text-sm font-semibold text-brand-600 shadow-[inset_0_1px_0_rgba(255,255,255,0.85)]">
                  {{ userInitial }}
                </div>
                <div class="hidden min-w-0 sm:block">
                  <div class="max-w-[120px] truncate text-sm font-semibold text-slate-900 transition group-hover:text-brand-600">
                    {{ userName }}
                  </div>
                  <div class="mt-0.5 text-[11px] uppercase tracking-[0.12em] text-slate-400">{{ userRole }}</div>
                </div>
              </button>

              <button
                type="button"
                class="btn-secondary px-4 py-2.5"
                @click="logout">
                退出
              </button>
            </div>
          </div>
        </div>
      </div>
      </div>
    </header>

    <div class="mx-auto flex min-h-[calc(100vh-2rem)] max-w-7xl flex-col gap-6 pt-28 lg:pt-32">
      <main class="flex-1">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { RouterLink, useRoute, useRouter } from "vue-router";
import AppLogo from "../components/AppLogo.vue";
import { useUserStore } from "../store/user";

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();
const navOpen = ref(false);

// 用户区与管理区共用一个主布局，只根据当前路由前缀切换导航集。
const navItems = [
  { label: "概览", to: "/dashboard" },
  { label: "文件", to: "/file" },
  { label: "转换", to: "/task" },
  { label: "历史", to: "/record" },
  { label: "个人信息", to: "/profile" },
];

const adminNavItems = [
  { label: "概览", to: "/admin/dashboard" },
  { label: "用户", to: "/admin/users" },
  { label: "文件", to: "/admin/files" },
  { label: "任务", to: "/admin/tasks" },
  { label: "配置", to: "/admin/settings" },
];

const isAdmin = computed(() => userStore.userInfo.role === "ADMIN");
const isAdminArea = computed(() => route.path.startsWith("/admin"));
const visibleNavItems = computed(() =>
  isAdminArea.value ? adminNavItems : navItems,
);
const homePath = computed(() =>
  isAdmin.value && isAdminArea.value ? "/admin/dashboard" : "/dashboard",
);
const currentTitle = computed(() => route.meta?.title || "工作台");
const userName = computed(
  () =>
    userStore.userInfo.nickname || userStore.userInfo.username || "当前用户",
);
const userInitial = computed(() => userName.value.slice(0, 1).toUpperCase());
const userRole = computed(() => userStore.userInfo.role || "标准账号");

const isRouteActive = (item) => {
  // 除了精确命中，也兼容详情页这类“/xxx/:id”子路由高亮。
  if (route.path === item.to) {
    return true;
  }
  return route.path.startsWith(item.to + "/");
};

const goUserHome = () => {
  navOpen.value = false;
  router.push("/dashboard");
};

const goAdminHome = () => {
  navOpen.value = false;
  router.push("/admin/dashboard");
};

const logout = () => {
  userStore.logout();
  router.push("/login");
};

onMounted(async () => {
  // 刷新页面后 Pinia 内存态会丢失，这里主动补一次用户信息，保证导航区能正确显示身份。
  if (!userStore.userInfo.username) {
    try {
      await userStore.getUserInfo();
    } catch (error) {
      userStore.logout();
      router.push("/login");
    }
  }
});
</script>
