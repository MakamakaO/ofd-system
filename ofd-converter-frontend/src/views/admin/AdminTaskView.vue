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
          <h1 class="page-title">任务管理</h1>
          <p class="page-subtitle mt-2">
            查看全站转换任务，并支持失败任务重试。
          </p>
        </div>

        <div class="grid gap-3 sm:grid-cols-3">
          <input
            v-model.trim="filters.userId"
            class="field-input"
            placeholder="用户ID" />
          <select v-model="filters.status" class="field-input">
            <option value="">全部状态</option>
            <option value="WAITING">排队中</option>
            <option value="PROCESSING">转换中</option>
            <option value="SUCCESS">成功</option>
            <option value="FAILED">失败</option>
            <option value="EXPIRED">已过期</option>
          </select>
          <button class="btn-secondary" type="button" @click="loadTasks">
            查询
          </button>
        </div>
      </div>
    </section>

    <section class="table-panel flex min-h-0 flex-1 flex-col">
      <div class="mb-5 flex items-center justify-between">
        <div>
          <div class="table-header-chip">Task Table</div>
          <p class="mt-2 text-sm text-slate-500">当前列表共 {{ tasks.length }} 个任务。</p>
        </div>
      </div>
      <div class="table-shell min-h-0 flex-1">
        <div class="scroll-soft h-full overflow-auto">
          <table class="data-table">
          <thead>
            <tr>
              <th>任务编号</th>
              <th>用户ID</th>
              <th>格式</th>
              <th>状态</th>
              <th>进度</th>
              <th>提交时间</th>
              <th>失败原因</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in tasks" :key="item.id">
              <td>{{ item.taskNo }}</td>
              <td>{{ item.userId }}</td>
              <td>
                {{ item.sourceFormat?.toUpperCase() }} ->
                {{ item.targetFormat?.toUpperCase() }}
              </td>
              <td><StatusBadge :status="item.status" /></td>
              <td>{{ item.progress || 0 }}%</td>
              <td>{{ formatDateTime(item.submitTime) }}</td>
              <td class="max-w-[220px]">
                <div class="truncate">{{ item.failReason || "-" }}</div>
              </td>
              <td>
                <div class="flex gap-3">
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
                    @click="retryTask(item.id)">
                    重试
                  </button>
                </div>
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
import { listAdminTasksApi, retryAdminTaskApi } from "../../api/admin";
import StatusBadge from "../../components/StatusBadge.vue";
import { formatDateTime } from "../../utils/format";
import { useRouter } from "vue-router";

const router = useRouter();
const tasks = ref([]);
const filters = reactive({
  userId: "",
  status: "",
});

const loadTasks = async () => {
  // 后台任务页支持按用户与状态双筛选，空 userId 时同样不传值。
  const res = await listAdminTasksApi({
    pageNum: 1,
    pageSize: 50,
    userId: filters.userId || undefined,
    status: filters.status,
  });

  tasks.value = res.data?.records || [];
};

const retryTask = async (id) => {
  // 管理员重试本质上也是新建任务，因此成功后只需要重新拉取任务列表。
  const res = await retryAdminTaskApi(id);
  if (res.code === 200) {
    loadTasks();
  }
};

const goDetail = (id) => {
  // 详情页单独承载失败原因、结果文件等信息，列表页只保留快速入口。
  router.push(`/admin/tasks/${id}`);
};

onMounted(() => {
  loadTasks();
});
</script>
