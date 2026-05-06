import request from "../utils/request";

// 管理后台接口封装。
// 覆盖后台概览、用户、文件、任务、系统配置与运维操作。

// 获取后台概览统计。
export function getAdminDashboardStatsApi() {
  return request({
    url: "/admin/dashboard/stats",
    method: "get",
  });
}

// 分页查询后台用户列表。
export function listAdminUsersApi(params) {
  return request({
    url: "/admin/users",
    method: "get",
    params,
  });
}

// 启用指定用户。
export function enableAdminUserApi(id) {
  return request({
    url: `/admin/users/${id}/enable`,
    method: "put",
  });
}

// 禁用指定用户。
export function disableAdminUserApi(id) {
  return request({
    url: `/admin/users/${id}/disable`,
    method: "put",
  });
}

// 分页查询后台文件列表。
export function listAdminFilesApi(params) {
  return request({
    url: "/admin/files",
    method: "get",
    params,
  });
}

// 删除后台文件。
export function deleteAdminFileApi(id) {
  return request({
    url: `/admin/files/${id}`,
    method: "delete",
  });
}

// 分页查询后台任务列表。
export function listAdminTasksApi(params) {
  return request({
    url: "/admin/tasks",
    method: "get",
    params,
  });
}

// 查询后台任务详情。
export function getAdminTaskDetailApi(id) {
  return request({
    url: `/admin/tasks/${id}`,
    method: "get",
  });
}

// 重试后台失败任务。
export function retryAdminTaskApi(id) {
  return request({
    url: `/admin/tasks/${id}/retry`,
    method: "post",
  });
}

// 获取全局文件保留天数。
export function getFileExpireDaysApi() {
  return request({
    url: "/admin/config/file-expire-days",
    method: "get",
  });
}

// 更新全局文件保留天数。
export function updateFileExpireDaysApi(days) {
  return request({
    url: "/admin/config/file-expire-days",
    method: "put",
    data: {
      days,
    },
  });
}

// 手动触发一次过期文件清理。
export function cleanExpiredFilesApi() {
  return request({
    url: "/admin/maintenance/clean-expired-files",
    method: "post",
  });
}
