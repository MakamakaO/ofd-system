<template>
  <div class="flex flex-col gap-6 xl:h-[calc(100vh-8.5rem)]">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-75"></div>
      <div class="hero-orb right-16 top-12 h-28 w-28 opacity-65"></div>
      <div
        class="relative flex flex-col gap-6 xl:flex-row xl:items-end xl:justify-between">
        <div>
          <div class="glass-chip">
            <span class="h-2 w-2 rounded-full bg-brand-500"></span>
            历史记录中心
          </div>
          <h1 class="page-title">转换历史</h1>
          <p class="page-subtitle mt-2">
            按状态和格式筛选历史记录，支持继续下载结果文件或清理无用数据。
          </p>
        </div>

        <div class="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
          <select
            v-model="filters.convertStatus"
            class="field-input"
            @change="loadRecords">
            <option value="">全部状态</option>
            <option v-for="item in statusOptions" :key="item" :value="item">
              {{ item }}
            </option>
          </select>

          <select
            v-model="filters.sourceFormat"
            class="field-input"
            @change="loadRecords">
            <option value="">全部源格式</option>
            <option
              v-for="item in sourceFormatOptions"
              :key="item"
              :value="item">
              {{ item.toUpperCase() }}
            </option>
          </select>

          <select
            v-model="filters.targetFormat"
            class="field-input"
            @change="loadRecords">
            <option value="">全部目标格式</option>
            <option
              v-for="item in targetFormatOptions"
              :key="item"
              :value="item">
              {{ item.toUpperCase() }}
            </option>
          </select>

          <button
            class="btn-secondary"
            type="button"
            :disabled="loading"
            @click="reloadCurrentPage">
            {{ loading ? "刷新中..." : "刷新列表" }}
          </button>
        </div>
      </div>
    </section>

    <section class="table-panel flex min-h-0 flex-1 flex-col">
      <div class="mb-5 flex items-center justify-between">
        <div>
          <div class="table-header-chip">History Table</div>
          <p class="mt-2 text-sm text-slate-500">当前筛选结果共 {{ records.length }} 条记录。</p>
        </div>
      </div>
      <div class="table-shell min-h-0 flex-1">
        <div class="scroll-soft h-full overflow-auto">
          <table class="data-table">
            <thead>
              <tr>
                <th>文件名</th>
                <th>转换类型</th>
                <th>状态</th>
                <th>文件大小</th>
                <th>下载次数</th>
                <th>时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in records" :key="item.id">
                <td class="max-w-[260px]">
                  <div class="truncate font-semibold text-slate-900">
                    {{ item.sourceName }}
                  </div>
                </td>
                <td>
                  {{ item.sourceFormat?.toUpperCase() }} ->
                  {{ item.targetFormat?.toUpperCase() }}
                </td>
                <td><StatusBadge :status="item.convertStatus" /></td>
                <td>{{ formatFileSize(item.fileSize) }}</td>
                <td>{{ item.downloadCount || 0 }}</td>
                <td>{{ formatDateTime(item.createTime) }}</td>
                <td>
                  <div class="flex gap-3">
                    <button
                      v-if="item.resultFileId"
                      class="btn-secondary px-4 py-2.5"
                      type="button"
                      @click="handleDownload(item)">
                      下载
                    </button>

                    <button
                      class="btn-secondary px-4 py-2.5"
                      type="button"
                      @click="openResultFiles">
                      查看结果
                    </button>

                    <button
                      class="btn-danger"
                      type="button"
                      @click="handleDelete(item.id)">
                      删除
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div
        v-if="!records.length"
        class="mt-6 rounded-[24px] border border-dashed border-slate-200 px-6 py-14 text-center text-sm text-slate-500">
        当前筛选条件下没有历史记录。
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { deleteRecordApi, listRecordsApi } from "../api/record";
import { downloadFileApi } from "../api/file";
import StatusBadge from "../components/StatusBadge.vue";
import { confirmAction } from "../utils/confirm";
import { formatDateTime, formatFileSize } from "../utils/format";
import { reloadCurrentPage } from "../utils/page";

const router = useRouter();
const records = ref([]);
const loading = ref(false);
const statusOptions = ["SUCCESS", "PROCESSING", "WAITING", "FAILED", "EXPIRED"];

const filters = reactive({
  convertStatus: "",
  sourceFormat: "",
  targetFormat: "",
});

const sourceFormatOptions = computed(() => [
  // 历史页筛选项直接从当前列表提取，避免前端额外维护一份静态格式枚举。
  ...new Set(records.value.map((item) => item.sourceFormat).filter(Boolean)),
]);
const targetFormatOptions = computed(() => [
  ...new Set(records.value.map((item) => item.targetFormat).filter(Boolean)),
]);

const loadRecords = async () => {
  try {
    loading.value = true;

    // 历史页筛选直接透传给后端，保持和数据库查询条件一一对应。
    const res = await listRecordsApi({
      pageNum: 1,
      pageSize: 50,
      ...filters,
    });

    records.value = res.data?.records || [];
  } finally {
    loading.value = false;
  }
};

const handleDownload = async (item) => {
  if (!item.resultFileId) {
    return;
  }

  try {
    // 历史页下载的是“结果文件”，因此这里直接使用 resultFileId，而不是历史记录 ID。
    const blob = await downloadFileApi(item.resultFileId);
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = item.sourceName || "download";
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  } catch (error) {
    console.error(error);
  }
};

const handleDelete = async (id) => {
  const confirmed = confirmAction(
    "删除历史记录会同时删除对应结果文件，是否继续？",
  );
  if (!confirmed) {
    return;
  }

  const res = await deleteRecordApi(id);
  if (res.code === 200) {
    loadRecords();
  }
};

const openResultFiles = () => {
  // 这里直接跳文件中心，而不是在历史页里内嵌文件详情，保持页面职责简单。
  router.push("/file");
};

onMounted(() => {
  loadRecords();
});
</script>
