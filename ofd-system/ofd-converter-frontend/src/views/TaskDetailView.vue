<template>
  <div class="space-y-6">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-75"></div>
      <div
        class="relative flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div>
          <div class="glass-chip">
            <span class="h-2 w-2 rounded-full bg-brand-500"></span>
            任务中心
          </div>
          <h1 class="page-title">任务详情</h1>
          <p class="page-subtitle mt-2">
            查看转换任务的执行状态、进度和结果信息。
          </p>
        </div>

        <button class="btn-secondary" type="button" @click="router.back()">
          返回
        </button>
      </div>
    </section>

    <section class="workspace-panel">
      <div v-if="task" class="space-y-6">
        <div
          class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <div class="text-sm text-slate-500">任务编号</div>
            <div class="mt-2 text-xl font-semibold text-slate-900">
              {{ task.taskNo }}
            </div>
          </div>

          <StatusBadge :status="task.status" />
        </div>

        <div>
          <div class="mb-2 flex justify-between text-sm text-slate-500">
            <span>转换进度</span>
            <span>{{ task.progress || 0 }}%</span>
          </div>
          <div class="h-2 rounded-full bg-slate-100">
            <div
              class="h-2 rounded-full bg-brand-500"
              :style="{ width: `${task.progress || 0}%` }"></div>
          </div>
        </div>

        <div class="grid gap-4 sm:grid-cols-2">
          <div class="metric-card">
            <div class="text-sm text-slate-500">源文件 ID</div>
            <div class="mt-2 break-all font-semibold text-slate-900">
              {{ task.sourceFileId }}
            </div>
          </div>

          <div class="metric-card">
            <div class="text-sm text-slate-500">结果文件 ID</div>
            <div class="mt-2 break-all font-semibold text-slate-900">
              {{ task.resultFileId || "-" }}
            </div>
          </div>

          <div class="metric-card">
            <div class="text-sm text-slate-500">转换格式</div>
            <div class="mt-2 font-semibold text-slate-900">
              {{ task.sourceFormat?.toUpperCase() }} ->
              {{ task.targetFormat?.toUpperCase() }}
            </div>
          </div>

          <div class="metric-card">
            <div class="text-sm text-slate-500">重试次数</div>
            <div class="mt-2 font-semibold text-slate-900">
              {{ task.retryCount || 0 }}
            </div>
          </div>

          <div class="metric-card">
            <div class="text-sm text-slate-500">提交时间</div>
            <div class="mt-2 font-semibold text-slate-900">
              {{ formatDateTime(task.submitTime) }}
            </div>
          </div>

          <div class="metric-card">
            <div class="text-sm text-slate-500">开始时间</div>
            <div class="mt-2 font-semibold text-slate-900">
              {{ formatDateTime(task.startTime) }}
            </div>
          </div>

          <div class="metric-card">
            <div class="text-sm text-slate-500">完成时间</div>
            <div class="mt-2 font-semibold text-slate-900">
              {{ formatDateTime(task.finishTime) }}
            </div>
          </div>

          <div class="metric-card">
            <div class="text-sm text-slate-500">失败原因</div>
            <div class="mt-2 font-semibold text-red-500">
              {{ task.failReason || "-" }}
            </div>
          </div>
        </div>

        <div class="flex gap-3">
          <button
            v-if="task.status === 'FAILED'"
            class="btn-secondary"
            type="button"
            @click="retryTask">
            重试任务
          </button>
        </div>
      </div>

      <div v-else class="py-16 text-center text-sm text-slate-500">
        正在加载任务详情...
      </div>
    </section>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { getTaskDetailApi, retryTaskApi } from "../api/task";
import StatusBadge from "../components/StatusBadge.vue";
import { formatDateTime } from "../utils/format";

const route = useRoute();
const router = useRouter();
const task = ref(null);
let pollingTimer = null;

const loadTask = async () => {
  const res = await getTaskDetailApi(route.params.id);
  task.value = res.data;

  if (["WAITING", "PROCESSING"].includes(task.value?.status)) {
    startPolling();
  } else {
    stopPolling();
  }
};

const startPolling = () => {
  if (pollingTimer) {
    return;
  }

  pollingTimer = window.setInterval(() => {
    loadTask();
  }, 2000);
};

const stopPolling = () => {
  if (pollingTimer) {
    window.clearInterval(pollingTimer);
    pollingTimer = null;
  }
};

const retryTask = async () => {
  const res = await retryTaskApi(route.params.id);
  if (res.code === 200) {
    router.push("/task");
  }
};

onMounted(() => {
  loadTask();
});

onBeforeUnmount(() => {
  stopPolling();
});
</script>
