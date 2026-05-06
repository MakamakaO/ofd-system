<template>
  <div class="flex flex-col gap-6 xl:h-[calc(100vh-8.5rem)]">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-75"></div>
      <div class="hero-orb right-10 top-10 h-28 w-28 opacity-65"></div>
      <div
        class="relative flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div>
          <div class="glass-chip">
            <span class="h-2 w-2 rounded-full bg-brand-500"></span>
            转换工作台
          </div>
          <h1 class="page-title">文件转换</h1>
          <p class="page-subtitle mt-2">
            从源文件中选择待转换文档，设置目标格式后直接提交任务。
          </p>
        </div>

        <button
          class="btn-secondary"
          type="button"
          :disabled="loading"
          @click="reloadCurrentPage">
          {{ loading ? "刷新中..." : "刷新文件与任务" }}
        </button>
      </div>
    </section>

    <section class="workspace-grid min-h-0 flex-1">
      <article class="workspace-panel flex h-full min-h-0 flex-col">
        <div class="flex h-full min-h-0 flex-col gap-6">
          <div>
            <div class="section-kicker">Create Task</div>
            <h2 class="text-xl font-semibold text-slate-900">创建转换任务</h2>
            <p class="mt-2 text-sm text-slate-500">
              浏览器端不再配置本地保存路径，转换完成后可直接前往结果文件下载。
            </p>
          </div>

          <div class="min-h-0 flex-1">
            <label class="field-label">选择源文件</label>
            <div class="scroll-soft max-h-full space-y-3 overflow-y-auto pr-2">
              <label
                v-for="item in sourceFiles"
                :key="item.id"
                class="interactive-card flex cursor-pointer items-center justify-between px-4 py-4"
                :class="
                  selectedFileId === item.id
                    ? 'border-brand-300 bg-brand-50/60 shadow-[0_16px_32px_rgba(79,91,213,0.08)]'
                    : ''
                ">
                <div class="flex min-w-0 items-center gap-4">
                  <input
                    class="h-4 w-4 accent-brand-500"
                    type="radio"
                    :value="item.id"
                    :checked="selectedFileId === item.id"
                    :disabled="
                      submitting || !sourceFiles.length || !targetFormat
                    "
                    @change="handleSelectFile(item.id)" />
                  <div class="min-w-0">
                    <div class="truncate text-sm font-semibold text-slate-900">
                      {{ item.originalName }}
                    </div>
                    <div class="mt-2 flex flex-wrap gap-2 text-xs text-slate-500">
                      <span class="badge-soft">{{ item.fileExt?.toUpperCase() }}</span>
                      <span class="badge-soft">{{ formatFileSize(item.fileSize) }}</span>
                    </div>
                  </div>
                </div>
                <div
                  class="badge-soft">
                  {{ item.fileExt?.toUpperCase() }}
                </div>
              </label>

              <div
                v-if="!sourceFiles.length"
                class="rounded-[24px] border border-dashed border-slate-200 px-5 py-10 text-center text-sm text-slate-500">
                暂无源文件，请先前往文件中心上传。
              </div>
            </div>
          </div>

          <div class="metric-card">
            <label class="field-label" for="targetFormat">目标格式</label>
            <select
              id="targetFormat"
              v-model="targetFormat"
              class="field-input">
              <option v-for="item in targetFormats" :key="item" :value="item">
                {{ item.toUpperCase() }}
              </option>
            </select>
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

          <button
            class="btn-primary w-full"
            type="button"
            :disabled="submitting || !sourceFiles.length || !targetFormat"
            @click="handleSubmit">
            {{ submitting ? "提交中..." : "开始转换" }}
          </button>
        </div>
      </article>

      <article class="workspace-panel flex h-full min-h-0 flex-col">
        <div
          class="mb-5 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <div class="section-kicker">Recent Jobs</div>
            <h2 class="text-xl font-semibold text-slate-900">最近任务</h2>
            <p class="mt-2 text-sm text-slate-500">
              展示最近提交的转换任务，并同步当前状态与进度。
            </p>
          </div>

          <select
            v-model="statusFilter"
            class="field-input min-w-[180px]"
            @change="loadTasks">
            <option value="">全部状态</option>
            <option v-for="item in statusOptions" :key="item" :value="item">
              {{ item }}
            </option>
          </select>
        </div>

        <div class="scroll-soft flex-1 space-y-4 overflow-y-auto pr-2">
          <article
            v-for="item in tasks"
            :key="item.id"
            class="interactive-card px-5 py-5">
            <div
              class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <div class="text-base font-semibold text-slate-900">
                  {{ item.taskNo }}
                </div>
                <div class="mt-2 flex flex-wrap gap-2 text-xs text-slate-500">
                  <span class="badge-soft"
                    >{{ item.sourceFormat?.toUpperCase() }} ->
                    {{ item.targetFormat?.toUpperCase() }}</span
                  >
                  <span class="badge-soft">{{ formatDateTime(item.submitTime) }}</span>
                  <span class="badge-soft">进度 {{ item.progress || 0 }}%</span>
                </div>
              </div>

              <div class="flex items-center gap-3">
                <div class="flex items-center gap-3">
                  <StatusBadge :status="item.status" />

                  <button
                    class="btn-secondary px-4 py-2.5"
                    type="button"
                    @click="goDetail(item.id)">
                    详情
                  </button>

                  <button
                    v-if="item.status === 'FAILED'"
                    class="btn-secondary px-4 py-2.5"
                    type="button"
                    @click="handleRetry(item.id)">
                    重试
                  </button>
                </div>
              </div>
            </div>

            <div class="mt-4 h-2 rounded-full bg-slate-100">
              <div
                class="h-2 rounded-full bg-brand-500 transition-all"
                :style="{ width: `${item.progress || 0}%` }"></div>
            </div>

            <p v-if="item.failReason" class="mt-3 text-sm text-red-500">
              失败原因：{{ item.failReason }}
            </p>
          </article>

          <div
            v-if="!tasks.length"
            class="rounded-[24px] border border-dashed border-slate-200 px-5 py-12 text-center text-sm text-slate-500">
            还没有任务记录。
          </div>
        </div>
      </article>
    </section>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { listFilesApi } from "../api/file";
import { listTasksApi, retryTaskApi, submitTaskApi } from "../api/task";
import StatusBadge from "../components/StatusBadge.vue";
import { formatDateTime, formatFileSize } from "../utils/format";
import { reloadCurrentPage } from "../utils/page";

const sourceFiles = ref([]);
const tasks = ref([]);
const loading = ref(false);
const submitting = ref(false);
const selectedFileId = ref(null);
let pollingTimer = null;
const targetFormat = ref("pdf");
const statusFilter = ref("");
const targetFormatsMap = {
  ofd: ["pdf", "png", "jpg", "txt"],
  pdf: ["ofd", "png", "jpg", "txt"],
  doc: [],
  docx: [],
  ppt: [],
  pptx: [],
  xls: [],
  xlsx: [],
};
const targetFormats = ref(["pdf"]);
const statusOptions = ["WAITING", "PROCESSING", "SUCCESS", "FAILED", "EXPIRED"];
const router = useRouter();

const feedback = ref({
  type: "",
  message: "",
});

const loadSourceFiles = async () => {
  const res = await listFilesApi({
    pageNum: 1,
    pageSize: 20,
    fileCategory: "SOURCE",
  });

  // 转换页只关心源文件列表，结果文件不参与任务创建。
  sourceFiles.value = res.data?.records || [];
  if (!selectedFileId.value && sourceFiles.value.length) {
    selectedFileId.value = sourceFiles.value[0].id;
  }

  syncTargetFormats();
};

const syncTargetFormats = () => {
  // 目标格式跟随当前选中的源文件动态切换，避免前端展示后端并不支持的组合。
  const currentFile = sourceFiles.value.find(
    (item) => item.id === selectedFileId.value,
  );

  const fileExt = currentFile?.fileExt?.toLowerCase() || "";
  targetFormats.value = targetFormatsMap[fileExt] || [];

  if (!targetFormats.value.includes(targetFormat.value)) {
    targetFormat.value = targetFormats.value[0] || "";
  }
};

const handleSelectFile = (fileId) => {
  selectedFileId.value = fileId;
  syncTargetFormats();
};

const loadTasks = async () => {
  const res = await listTasksApi({
    pageNum: 1,
    pageSize: 20,
    status: statusFilter.value,
  });

  tasks.value = res.data?.records || [];

  // 只要列表里还有等待中/处理中任务，就继续轮询；否则主动停掉轮询，减少无效请求。
  if (hasRunningTasks()) {
    startPolling();
  } else {
    stopPolling();
  }
};

const hasRunningTasks = () => {
  return tasks.value.some((item) =>
    ["WAITING", "PROCESSING"].includes(item.status),
  );
};

const startPolling = () => {
  if (pollingTimer) {
    return;
  }

  // 任务页只做轻量轮询，不追求实时推送，避免把实现复杂度压到前后端两边。
  pollingTimer = window.setInterval(async () => {
    await loadTasks();

    if (!hasRunningTasks()) {
      stopPolling();
    }
  }, 2000);
};

const stopPolling = () => {
  if (pollingTimer) {
    window.clearInterval(pollingTimer);
    pollingTimer = null;
  }
};

const refreshPage = async () => {
  try {
    loading.value = true;
    // 初始化和局部刷新都复用这套并行加载，保证源文件区和任务区状态同步。
    await Promise.all([loadSourceFiles(), loadTasks()]);
  } finally {
    loading.value = false;
  }
};

const handleSubmit = async () => {
  if (!selectedFileId.value) {
    feedback.value = {
      type: "error",
      message: "请先选择一个源文件",
    };
    return;
  }

  try {
    submitting.value = true;
    feedback.value = {
      type: "",
      message: "",
    };

    const res = await submitTaskApi({
      sourceFileId: selectedFileId.value,
      targetFormat: targetFormat.value,
    });

    if (res.code !== 200) {
      throw new Error(res.message || "提交失败");
    }

    feedback.value = {
      type: "success",
      message: "转换任务已提交，可在历史页查看最终结果",
    };

    // 任务一旦提交成功，先刷新列表，再开启轮询，让用户立刻看到新任务进入队列。
    await loadTasks();
    startPolling();
  } catch (error) {
    feedback.value = {
      type: "error",
      message: error.response?.data?.message || error.message || "提交失败",
    };
  } finally {
    submitting.value = false;
  }
};

const handleRetry = async (id) => {
  try {
    feedback.value = {
      type: "",
      message: "",
    };

    const res = await retryTaskApi(id);
    if (res.code !== 200) {
      throw new Error(res.message || "重试失败");
    }

    feedback.value = {
      type: "success",
      message: "重试任务已提交",
    };

    // 重试会创建一条新任务，所以这里仍然走“刷新任务列表 + 继续轮询”的流程。
    await loadTasks();
    startPolling();
  } catch (error) {
    feedback.value = {
      type: "error",
      message: error.response?.data?.message || error.message || "重试失败",
    };
  }
};

const goDetail = (id) => {
  router.push(`/task/${id}`);
};

onMounted(() => {
  refreshPage();
});

onBeforeUnmount(() => {
  stopPolling();
});
</script>
