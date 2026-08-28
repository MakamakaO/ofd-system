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
          <h1 class="page-title">用户管理</h1>
          <p class="page-subtitle mt-2">查看用户列表，启用或禁用普通用户。</p>
        </div>

        <div class="flex w-full flex-col gap-3 sm:flex-row xl:w-[520px] xl:justify-end">
          <input
            v-model.trim="filters.keyword"
            class="field-input min-w-[220px] xl:flex-1"
            placeholder="搜索用户名或昵称" />
          <select v-model="filters.status" class="field-input min-w-[160px]">
            <option value="">全部状态</option>
            <option value="1">启用</option>
            <option value="0">禁用</option>
          </select>
          <button class="btn-secondary" type="button" @click="loadUsers">
            查询
          </button>
        </div>
      </div>
    </section>

    <section class="table-panel flex min-h-0 flex-1 flex-col">
      <div class="mb-5 flex items-center justify-between">
        <div>
          <div class="table-header-chip">User Table</div>
          <p class="mt-2 text-sm text-slate-500">当前列表共 {{ users.length }} 位用户。</p>
        </div>
      </div>
      <div class="table-shell min-h-0 flex-1">
        <div class="scroll-soft h-full overflow-auto">
          <table class="data-table">
          <thead>
            <tr>
              <th>用户名</th>
              <th>昵称</th>
              <th>邮箱</th>
              <th>角色</th>
              <th>状态</th>
              <th>注册时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in users" :key="item.id">
              <td>{{ item.username }}</td>
              <td>{{ item.nickname || "-" }}</td>
              <td>{{ item.email || "-" }}</td>
              <td>{{ item.role }}</td>
              <td>{{ item.status === 1 ? "启用" : "禁用" }}</td>
              <td>{{ formatDateTime(item.createTime) }}</td>
              <td>
                <button
                  v-if="item.status === 1 && item.role !== 'ADMIN'"
                  class="btn-danger"
                  type="button"
                  @click="disableUser(item.id)">
                  禁用
                </button>
                <button
                  v-if="item.status === 0"
                  class="btn-secondary px-4 py-2.5"
                  type="button"
                  @click="enableUser(item.id)">
                  启用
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
import {
  disableAdminUserApi,
  enableAdminUserApi,
  listAdminUsersApi,
} from "../../api/admin";
import { confirmAction } from "../../utils/confirm";
import { formatDateTime } from "../../utils/format";

const users = ref([]);
const filters = reactive({
  keyword: "",
  status: "",
});

const loadUsers = async () => {
  // 用户管理页只做查询条件透传，避免前端和后端各自维护一套筛选规则。
  const res = await listAdminUsersApi({
    pageNum: 1,
    pageSize: 50,
    keyword: filters.keyword,
    status: filters.status,
  });
  users.value = res.data?.records || [];
};

const disableUser = async (id) => {
  const confirmed = confirmAction("确认禁用该用户吗？");
  if (!confirmed) {
    return;
  }

  // 状态变更完成后重新拉列表，避免直接在前端手改行状态导致和后端不一致。
  const res = await disableAdminUserApi(id);
  if (res.code === 200) {
    loadUsers();
  }
};

const enableUser = async (id) => {
  const res = await enableAdminUserApi(id);
  if (res.code === 200) {
    loadUsers();
  }
};

onMounted(() => {
  loadUsers();
});
</script>
