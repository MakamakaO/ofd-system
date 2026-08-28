<template>
  <div class="space-y-6">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-75"></div>
      <div
        class="relative flex flex-col gap-4 xl:flex-row xl:items-end xl:justify-between">
        <div>
          <div class="glass-chip">
            <span class="h-2 w-2 rounded-full bg-emerald-500"></span>
            后台控制台
          </div>
          <h1 class="page-title">站点运行总览</h1>
          <p class="page-subtitle mt-2">
            在一个页面里快速查看用户、文件、任务与系统策略状态，直接进入高频管理操作。
          </p>
        </div>

        <div class="flex w-full flex-col gap-3 sm:flex-row xl:w-[520px] xl:justify-end">
          <button
            class="btn-secondary"
            type="button"
            :disabled="loading"
            @click="reloadCurrentPage">
            {{ loading ? "刷新中..." : "刷新数据" }}
          </button>
        </div>
      </div>
    </section>

    <section class="grid gap-5 xl:grid-cols-3">
      <article
        v-for="item in adminStatusCards"
        :key="item.label"
        class="data-card">
        <div class="flex items-center justify-between">
          <div>
            <div class="section-kicker">{{ item.label }}</div>
            <div
              class="mt-4 text-4xl font-semibold tracking-[-0.04em] text-slate-900">
              {{ item.value }}
            </div>
            <div class="mt-3 text-sm text-slate-500">
              {{ item.description }}
            </div>
          </div>
          <div
            :class="item.color"
            class="flex h-14 w-14 items-center justify-center rounded-3xl text-lg font-semibold">
            {{ item.icon }}
          </div>
        </div>
      </article>
    </section>

    <section class="grid gap-5 lg:grid-cols-12">
      <div class="space-y-5 lg:col-span-8">
        <section class="grid gap-5 md:grid-cols-2">
          <article
            v-for="item in statCards"
            :key="item.label"
            class="data-card">
            <div class="section-kicker">{{ item.label }}</div>
            <div class="mt-4 flex items-end justify-between gap-3">
              <div class="text-3xl font-semibold text-slate-900">
                {{ item.value }}
              </div>
              <span class="badge-soft">{{ item.trailing }}</span>
            </div>
            <div class="mt-3 text-sm text-slate-500">
              {{ item.description }}
            </div>
          </article>
        </section>

        <section class="workspace-panel">
          <div class="flex items-center justify-between gap-4">
            <div>
              <div class="section-kicker">快捷入口</div>
              <h2 class="mt-2 text-xl font-semibold text-slate-900">
                常用管理操作
              </h2>
            </div>
            <div class="glass-chip hidden sm:flex">无需切换页面层级</div>
          </div>

          <div class="mt-5 grid gap-4 md:grid-cols-2 xl:grid-cols-4">
            <RouterLink
              v-for="item in quickActions"
              :key="item.to"
              :to="item.to"
              class="interactive-card group px-5 py-5">
              <div
                class="inline-flex h-11 w-11 items-center justify-center rounded-[18px] bg-gradient-to-br from-brand-100 to-brand-200 text-sm font-semibold text-brand-600 shadow-[inset_0_1px_0_rgba(255,255,255,0.8)]">
                {{ item.short }}
              </div>
              <div
                class="mt-4 text-base font-semibold text-slate-900 transition group-hover:text-brand-600">
                {{ item.label }}
              </div>
              <div class="mt-2 text-sm leading-6 text-slate-500">
                {{ item.description }}
              </div>
            </RouterLink>
          </div>
        </section>

        <section class="workspace-panel">
          <div class="flex items-center justify-between gap-4">
            <div>
              <div class="section-kicker">运行摘要</div>
              <h2 class="mt-2 text-xl font-semibold text-slate-900">
                关键指标拆解
              </h2>
            </div>
            <div class="badge-soft">{{ systemTone.label }}</div>
          </div>

          <div class="mt-5 grid gap-4 md:grid-cols-2">
            <div
              v-for="item in summaryMetrics"
              :key="item.label"
              class="rounded-[24px] border border-slate-200/75 bg-slate-50/80 px-5 py-4">
              <div class="text-sm font-semibold text-slate-500">
                {{ item.label }}
              </div>
              <div class="mt-2 text-2xl font-semibold text-slate-900">
                {{ item.value }}
              </div>
              <div class="mt-2 text-sm leading-6 text-slate-500">
                {{ item.description }}
              </div>
            </div>
          </div>
        </section>
      </div>

      <aside class="space-y-5 lg:col-span-4">
        <section class="workspace-panel">
          <div class="section-kicker">系统洞察</div>
          <h2 class="mt-2 text-xl font-semibold text-slate-900">
            当前状态判断
          </h2>

          <div
            class="mt-5 rounded-[24px] border px-5 py-5"
            :class="systemTone.cardClass">
            <div class="flex items-center justify-between gap-3">
              <div class="text-lg font-semibold">{{ systemTone.label }}</div>
              <div class="glass-chip !bg-white/75">{{ systemTone.badge }}</div>
            </div>
            <p class="mt-3 text-sm leading-6 text-slate-600">
              {{ systemTone.message }}
            </p>
          </div>

          <div class="mt-5 space-y-3">
            <div
              v-for="item in insightList"
              :key="item.label"
              class="rounded-[22px] border border-slate-200/70 bg-white/90 px-4 py-3.5">
              <div class="text-sm font-semibold text-slate-900">
                {{ item.label }}
              </div>
              <div class="mt-1 text-sm leading-6 text-slate-500">
                {{ item.text }}
              </div>
            </div>
          </div>
        </section>

        <section class="workspace-panel">
          <div class="section-kicker">管理建议</div>
          <h2 class="mt-2 text-xl font-semibold text-slate-900">
            下一步可以处理
          </h2>

          <div class="mt-5 space-y-3">
            <div
              v-for="item in actionNotes"
              :key="item.title"
              class="rounded-[22px] border border-slate-200/70 bg-slate-50/85 px-4 py-4">
              <div class="text-sm font-semibold text-slate-900">
                {{ item.title }}
              </div>
              <div class="mt-1 text-sm leading-6 text-slate-500">
                {{ item.description }}
              </div>
            </div>
          </div>
        </section>
      </aside>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { RouterLink } from "vue-router";
import { getAdminDashboardStatsApi } from "../../api/admin";
import { formatFileSize, formatPercentage } from "../../utils/format";
import { reloadCurrentPage } from "../../utils/page";

const loading = ref(false);
const stats = ref({});

// 后台首页的几个摘要指标大多是由同一份 stats 再次派生出来，避免前端维护多份状态。
const totalTasks = computed(() => Number(stats.value.totalTaskCount || 0));
const successTaskCount = computed(() =>
  Number(stats.value.successTaskCount || 0),
);
const failedTaskCount = computed(() =>
  Number(stats.value.failedTaskCount || 0),
);
const totalUsers = computed(() => Number(stats.value.totalUserCount || 0));
const disabledUsers = computed(() =>
  Number(stats.value.disabledUserCount || 0),
);
const totalFiles = computed(() => Number(stats.value.totalFileCount || 0));
const totalFileSize = computed(() => Number(stats.value.totalFileSize || 0));
const successRateValue = computed(() => Number(stats.value.successRate || 0));
const activeTaskCount = computed(() =>
  Math.max(
    totalTasks.value - successTaskCount.value - failedTaskCount.value,
    0,
  ),
);
const failureRate = computed(() =>
  totalTasks.value
    ? formatPercentage(failedTaskCount.value / totalTasks.value)
    : "0%",
);
const averageFileSize = computed(() =>
  totalFiles.value
    ? formatFileSize(totalFileSize.value / totalFiles.value)
    : "0 B",
);

const adminStatusCards = computed(() => [
  {
    label: "活跃任务",
    value: activeTaskCount.value,
    description: "处理中与等待中的任务总数",
    icon: "任",
    color: "bg-brand-50 text-brand-600",
  },
  {
    label: "异常占比",
    value: failureRate.value,
    description: "失败任务在总站任务中的占比",
    icon: "异",
    color: "bg-amber-50 text-amber-600",
  },
  {
    label: "平均文件体积",
    value: averageFileSize.value,
    description: "按当前文件总量计算的单文件平均大小",
    icon: "储",
    color: "bg-emerald-50 text-emerald-600",
  },
]);

const statCards = computed(() => [
  {
    label: "总用户数",
    value: totalUsers.value,
    trailing: `禁用 ${disabledUsers.value}`,
    description: "注册用户与被禁用账号的整体规模。",
  },
  {
    label: "总任务数",
    value: totalTasks.value,
    trailing: `处理中 ${activeTaskCount.value}`,
    description: "全站累计提交的转换任务数量。",
  },
  {
    label: "成功率",
    value: formatPercentage(successRateValue.value),
    trailing: `失败 ${failedTaskCount.value}`,
    description: "当前全站转换结果的总体稳定度。",
  },
  {
    label: "存储用量",
    value: formatFileSize(totalFileSize.value),
    trailing: `文件 ${totalFiles.value}`,
    description: "源文件与结果文件当前占用的总空间。",
  },
]);

const quickActions = [
  // 快捷入口只做后台最常见的管理跳转，不承担权限判断逻辑。
  {
    short: "用",
    label: "用户管理",
    to: "/admin/users",
    description: "查看账号状态、处理禁用用户与身份信息。",
  },
  {
    short: "文",
    label: "文件管理",
    to: "/admin/files",
    description: "集中查看源文件与结果文件，处理存储清理。",
  },
  {
    short: "任",
    label: "任务管理",
    to: "/admin/tasks",
    description: "跟踪失败任务、重试情况和全站处理状态。",
  },
  {
    short: "配",
    label: "系统配置",
    to: "/admin/settings",
    description: "统一调整保留策略等全局后台参数。",
  },
];

const summaryMetrics = computed(() => [
  {
    label: "成功任务量",
    value: successTaskCount.value,
    description: "已经顺利完成并产出结果文件的任务总数。",
  },
  {
    label: "失败任务量",
    value: failedTaskCount.value,
    description: "需要重点排查和重试的失败任务数量。",
  },
  {
    label: "平均文件体积",
    value: averageFileSize.value,
    description: "按现有文件总数计算的平均单文件大小。",
  },
  {
    label: "禁用用户占比",
    value: totalUsers.value
      ? formatPercentage(disabledUsers.value / totalUsers.value)
      : "0%",
    description: "当前被禁用账号在全体用户中的比例。",
  },
]);

const systemTone = computed(() => {
  // 后台首页的“状态判断”是一个纯展示型提示，用成功率区间来给管理员一个直观结论。
  if (successRateValue.value >= 0.9) {
    return {
      label: "运行稳定",
      badge: "健康",
      message:
        "当前转换成功率较高，系统整体运行平稳，可以重点关注容量与新增任务趋势。",
      cardClass: "border-emerald-200/80 bg-emerald-50/90 text-emerald-900",
    };
  }

  if (successRateValue.value >= 0.7) {
    return {
      label: "需要留意",
      badge: "观察",
      message:
        "成功率处于中间区间，建议优先检查失败任务明细与最近上传文件类型。",
      cardClass: "border-amber-200/80 bg-amber-50/90 text-amber-900",
    };
  }

  return {
    label: "优先排查",
    badge: "告警",
    message:
      "当前失败任务占比较高，建议先进入任务管理页检查错误原因并处理重试。",
    cardClass: "border-rose-200/80 bg-rose-50/90 text-rose-900",
  };
});

const insightList = computed(() => [
  {
    label: "任务队列状态",
    text:
      activeTaskCount.value > 0
        ? `当前仍有 ${activeTaskCount.value} 个任务未结束，适合先关注任务页。`
        : "当前没有积压中的任务，任务队列较为顺畅。",
  },
  {
    label: "存储趋势",
    text: `当前共保存 ${totalFiles.value} 个文件，总容量 ${formatFileSize(totalFileSize.value)}。`,
  },
  {
    label: "账号风险",
    text:
      disabledUsers.value > 0
        ? `已有 ${disabledUsers.value} 个账号被禁用，可进入用户管理查看原因。`
        : "当前没有禁用账号，用户状态较为整洁。",
  },
]);

const actionNotes = computed(() => [
  {
    title: "优先清理失败任务",
    description: failedTaskCount.value
      ? `当前有 ${failedTaskCount.value} 个失败任务，建议先进入任务管理页查看错误原因。`
      : "当前没有失败任务，任务结果状态比较健康。",
  },
  {
    title: "关注存储保留策略",
    description: `现有文件总数 ${totalFiles.value}，如果近期增长较快，可以检查系统配置中的保留天数。`,
  },
  {
    title: "检查异常账号",
    description: disabledUsers.value
      ? `已禁用 ${disabledUsers.value} 个用户，建议确认是否仍需保持禁用状态。`
      : "当前用户状态正常，可重点关注新用户增长与任务使用情况。",
  },
]);

const loadStats = async () => {
  try {
    loading.value = true;
    // 后台首页所有展示都依赖同一个统计接口，刷新一次即可同步整页。
    const res = await getAdminDashboardStatsApi();
    stats.value = res.data || {};
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadStats();
});
</script>
