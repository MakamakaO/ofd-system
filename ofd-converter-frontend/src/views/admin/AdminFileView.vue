<template>
  <div class="flex flex-col gap-6 xl:h-[calc(100vh-8.5rem)]">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-75"></div>
      <div
        class="relative flex flex-col gap-4 xl:flex-row xl:items-end xl:justify-between">
        <div>
          <div class="glass-chip">
            <span class="h-2 w-2 rounded-full bg-brand-500"></span>
            管理后台
          </div>
          <h1 class="page-title">文件管理</h1>
          <p class="page-subtitle mt-2">
            查看全站文件，按用户、分类和格式筛选。
          </p>
        </div>

        <div class="grid gap-3 sm:grid-cols-4">
          <input
            v-model.trim="filters.userId"
            class="field-input"
            placeholder="用户ID" />
          <select v-model="filters.fileCategory" class="field-input">
            <option value="">全部分类</option>
            <option value="SOURCE">源文件</option>
            <option value="RESULT">结果文件</option>
          </select>
          <input
            v-model.trim="filters.fileExt"
            class="field-input"
            placeholder="格式，如 ofd" />
          <button class="btn-secondary" type="button" @click="loadFiles">
            查询
          </button>
        </div>
      </div>
    </section>

    <section class="table-panel flex min-h-0 flex-1 flex-col">
      <div class="mb-5 flex items-center justify-between">
        <div>
          <div class="table-header-chip">File Table</div>
          <p class="mt-2 text-sm text-slate-500">当前列表共 {{ files.length }} 个文件。</p>
        </div>
      </div>
      <div class="table-shell min-h-0 flex-1">
        <div class="scroll-soft h-full overflow-auto">
          <table class="data-table">
          <thead>
            <tr>
              <th>文件名</th>
              <th>用户ID</th>
              <th>分类</th>
              <th>格式</th>
              <th>大小</th>
              <th>上传时间</th>
              <th>过期时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in files" :key="item.id">
              <td class="max-w-[260px]">
                <div class="truncate">{{ item.originalName }}</div>
              </td>
              <td>{{ item.userId }}</td>
              <td>{{ item.fileCategory }}</td>
              <td>{{ item.fileExt }}</td>
              <td>{{ formatFileSize(item.fileSize) }}</td>
              <td>{{ formatDateTime(item.uploadTime) }}</td>
              <td>{{ formatDateTime(item.expireTime) }}</td>
              <td>
                <button
                  class="btn-danger"
                  type="button"
                  @click="deleteFile(item.id)">
                  删除
                </button>
              </td>
            </tr>
          </tbody>
          </table>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { deleteAdminFileApi, listAdminFilesApi } from "../../api/admin";
import { confirmAction } from "../../utils/confirm";
import { formatDateTime, formatFileSize } from "../../utils/format";

const files = ref([]);
const filters = reactive({
  userId: "",
  fileCategory: "",
  fileExt: "",
});

const loadFiles = async () => {
  // 管理端的用户 ID 筛选允许为空，空值时不向后端传该条件。
  const res = await listAdminFilesApi({
    pageNum: 1,
    pageSize: 50,
    userId: filters.userId || undefined,
    fileCategory: filters.fileCategory,
    fileExt: filters.fileExt,
  });

  files.value = res.data?.records || [];
};

const deleteFile = async (id) => {
  const confirmed = confirmAction("确认删除该文件吗？");
  if (!confirmed) {
    return;
  }

  // 删除后直接刷新列表，保持管理员看到的文件状态与后端一致。
  const res = await deleteAdminFileApi(id);
  if (res.code === 200) {
    loadFiles();
  }
};

onMounted(() => {
  loadFiles();
});
</script>
