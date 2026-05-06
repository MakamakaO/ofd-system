<template>
  <div class="flex flex-col gap-6 xl:h-[calc(100vh-8.5rem)]">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-75"></div>
      <div class="hero-orb right-14 top-12 h-28 w-28 opacity-70"></div>
      <div
        class="relative flex flex-col gap-6 xl:flex-row xl:items-end xl:justify-between">
        <div>
          <div class="glass-chip">
            <span class="h-2 w-2 rounded-full bg-brand-500"></span>
            文件工作台
          </div>
          <h1 class="page-title">文件中心</h1>
          <p class="page-subtitle mt-2">
            统一管理源文件和结果文件，支持上传、筛选、下载与删除。
          </p>
        </div>

        <div class="flex w-full flex-col gap-3 lg:w-auto lg:min-w-[620px] lg:flex-row lg:items-center lg:justify-end">
          <div class="rounded-[20px] border border-slate-200/80 bg-slate-50/85 p-1.5 shadow-[inset_0_1px_0_rgba(255,255,255,0.7)]">
            <button
              v-for="item in categoryTabs"
              :key="item.value"
              class="rounded-[16px] px-5 py-2.5 text-sm font-semibold transition"
              :class="
                activeCategory === item.value
                  ? 'bg-white text-brand-600 shadow-[0_10px_20px_rgba(79,91,213,0.08)]'
                  : 'text-slate-500'
              "
              type="button"
              @click="switchCategory(item.value)">
              {{ item.label }}
            </button>
          </div>

          <select
            v-model="filters.fileExt"
            class="field-input h-[54px] w-full min-w-0 lg:w-[220px] xl:w-[240px]"
            @change="loadFiles">
            <option value="">全部格式</option>
            <option v-for="item in extOptions" :key="item" :value="item">
              {{ item.toUpperCase() }}
            </option>
          </select>

          <button
            class="btn-primary h-[54px] shrink-0 px-6"
            type="button"
            @click="triggerUpload">
            上传文件
          </button>
          <input
            ref="fileInputRef"
            class="hidden"
            type="file"
            @change="handleNativeUpload" />
        </div>
      </div>
    </section>

    <section class="workspace-grid min-h-0 flex-1">
      <article class="workspace-panel flex h-full min-h-0 flex-col">
        <div class="flex items-center justify-between">
          <div>
            <div class="section-kicker">Upload</div>
            <h2 class="text-xl font-semibold text-slate-900">上传入口</h2>
            <p class="mt-2 text-sm text-slate-500">
              拖拽或点击上传源文件，系统会自动归档到文件中心。
            </p>
          </div>
        </div>

        <div
          class="upload-shell mt-5 flex flex-1 items-center justify-center px-6 py-8 text-center"
          @dragover.prevent
          @drop.prevent="handleDrop">
          <div class="mx-auto max-w-md">
            <div
              class="mx-auto flex h-16 w-16 items-center justify-center rounded-[26px] bg-white text-brand-600 shadow-[0_18px_40px_rgba(79,91,213,0.15)]">
              <svg
                viewBox="0 0 24 24"
                class="h-8 w-8 fill-current"
                aria-hidden="true">
                <path
                  d="M12 3.5a5.5 5.5 0 0 0-5.45 4.76A4.75 4.75 0 1 0 7.25 18h3.5v-4.88H8.88L12 9.5l3.12 3.62h-1.87V18h2.75a4.75 4.75 0 1 0 .45-9.48A5.5 5.5 0 0 0 12 3.5Z" />
              </svg>
            </div>
            <h3 class="mt-6 text-xl font-semibold text-slate-900">
              把文件拖到这里，或者点击上传
            </h3>
            <p class="mt-3 text-sm text-slate-500">
              支持 OFD、PDF、DOCX、PPTX、XLSX 等常见文档格式，单文件最大 100MB。
            </p>
            <button
              class="btn-primary mt-8"
              type="button"
              :disabled="uploading"
              @click="triggerUpload">
              {{ uploading ? "上传中..." : "选择文件" }}
            </button>
          </div>
        </div>

        <div
          v-if="feedback.message"
          :class="
            feedback.type === 'error'
              ? 'border-red-100 bg-red-50 text-red-500'
              : 'border-emerald-100 bg-emerald-50 text-emerald-600'
          "
          class="mt-5 rounded-2xl border px-4 py-3 text-sm">
          {{ feedback.message }}
        </div>
      </article>

      <article class="workspace-panel flex h-full min-h-0 flex-col">
        <div class="mb-4 flex items-center justify-between">
          <div>
            <div class="section-kicker">Assets</div>
            <h2 class="text-xl font-semibold text-slate-900">
              {{ currentCategoryLabel }}
            </h2>
            <p class="mt-2 text-sm text-slate-500">
              共 {{ pagination.total }} 条记录，按上传时间倒序展示。
            </p>
          </div>
          <button
            class="btn-secondary"
            type="button"
            :disabled="loading"
            @click="reloadCurrentPage">
            {{ loading ? "刷新中..." : "刷新列表" }}
          </button>
        </div>

        <div class="scroll-soft flex-1 space-y-3 overflow-y-auto pr-2">
          <article
            v-for="item in files"
            :key="item.id"
            class="interactive-card flex flex-col gap-3 px-5 py-4 sm:flex-row sm:items-center sm:justify-between">
            <div class="flex min-w-0 items-center gap-4">
              <div
                class="flex h-12 w-12 items-center justify-center rounded-2xl bg-gradient-to-br from-brand-50 to-brand-100 text-sm font-semibold text-brand-600">
                {{ (item.fileExt || "file").slice(0, 3).toUpperCase() }}
              </div>
              <div class="min-w-0 flex-1">
                <div
                  class="truncate text-base font-semibold text-slate-900"
                  :title="item.originalName">
                  {{ item.originalName }}
                </div>
                <div class="mt-2 flex flex-wrap gap-2 text-xs text-slate-500">
                  <span class="badge-soft">{{ item.fileExt?.toUpperCase() || "未知格式" }}</span>
                  <span class="badge-soft">{{ formatFileSize(item.fileSize) }}</span>
                  <span class="badge-soft">{{ formatDateTime(item.uploadTime) }}</span>
                </div>
              </div>
            </div>

            <div class="flex shrink-0 gap-3">
              <button
                v-if="activeCategory === 'RESULT'"
                class="btn-secondary px-4 py-2.5"
                type="button"
                @click="handleDownload(item)">
                下载
              </button>
              <button
                class="btn-danger"
                type="button"
                @click="handleDelete(item.id)">
                删除
              </button>
            </div>
          </article>

          <div
            v-if="!files.length"
            class="rounded-[28px] border border-dashed border-slate-200 px-6 py-16 text-center text-sm text-slate-500">
            当前分类下还没有文件。
          </div>
        </div>
      </article>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import {
  deleteFileApi,
  downloadFileApi,
  listFilesApi,
  uploadFileApi,
} from "../api/file";
import { formatDateTime, formatFileSize } from "../utils/format";
import { reloadCurrentPage } from "../utils/page";

const categoryTabs = [
  { label: "源文件", value: "SOURCE" },
  { label: "结果文件", value: "RESULT" },
];

const activeCategory = ref("SOURCE");
const files = ref([]);
const extOptions = ref([]);
const loading = ref(false);
const uploading = ref(false);
const fileInputRef = ref(null);

const pagination = reactive({
  total: 0,
});

const feedback = ref({
  type: "",
  message: "",
});

const filters = reactive({
  fileExt: "",
});

const currentCategoryLabel = computed(
  () =>
    categoryTabs.find((item) => item.value === activeCategory.value)?.label ||
    "文件列表",
);

const loadFiles = async () => {
  try {
    loading.value = true;

    // 文件中心的筛选条件和后端查询参数保持一一对应，避免前端做额外二次过滤。
    const res = await listFilesApi({
      pageNum: 1,
      pageSize: 50,
      fileCategory: activeCategory.value,
      fileExt: filters.fileExt,
    });

    files.value = res.data?.records || [];
    pagination.total = res.data?.total || 0;
    // 格式筛选项直接取当前返回结果里的 fileExt，能自动适配用户已有文件类型。
    extOptions.value = [
      ...new Set(
        (res.data?.records || []).map((item) => item.fileExt).filter(Boolean),
      ),
    ];
  } finally {
    loading.value = false;
  }
};

const switchCategory = (value) => {
  // 切换源文件 / 结果文件时重置格式过滤，避免把上一个分类的条件带过来。
  activeCategory.value = value;
  filters.fileExt = "";
  loadFiles();
};

const triggerUpload = () => {
  fileInputRef.value?.click();
};

const uploadFile = async (file) => {
  if (!file) {
    return;
  }

  try {
    uploading.value = true;
    feedback.value = {
      type: "",
      message: "",
    };

    const res = await uploadFileApi(file);
    if (res.code !== 200) {
      throw new Error(res.message || "上传失败");
    }

    // 上传完成后默认切回源文件页签，让用户第一时间看到刚上传的源文件。
    activeCategory.value = "SOURCE";
    feedback.value = {
      type: "success",
      message: `${file.name} 上传成功`,
    };
    loadFiles();
  } catch (error) {
    feedback.value = {
      type: "error",
      message: error.response?.data?.message || error.message || "上传失败",
    };
  } finally {
    uploading.value = false;
    if (fileInputRef.value) {
      fileInputRef.value.value = "";
    }
  }
};

const handleNativeUpload = (event) => {
  const [file] = event.target.files || [];
  uploadFile(file);
};

const handleDrop = (event) => {
  // 拖拽上传与原生文件选择最终都复用同一个 uploadFile 入口。
  const [file] = event.dataTransfer?.files || [];
  uploadFile(file);
};

const handleDelete = async (id) => {
  try {
    const res = await deleteFileApi(id);
    if (res.code !== 200) {
      throw new Error(res.message || "删除失败");
    }

    feedback.value = {
      type: "success",
      message: "文件已删除",
    };
    loadFiles();
  } catch (error) {
    feedback.value = {
      type: "error",
      message: error.response?.data?.message || error.message || "删除失败",
    };
  }
};

const handleDownload = async (item) => {
  try {
    const blob = await downloadFileApi(item.id);
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = item.originalName || item.storedName || "download";
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  } catch (error) {
    feedback.value = {
      type: "error",
      message: error.response?.data?.message || error.message || "下载失败",
    };
  }
};

onMounted(() => {
  loadFiles();
});
</script>
