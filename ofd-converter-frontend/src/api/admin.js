import request from "../utils/request";

export function getAdminDashboardStatsApi() {
  return request({
    url: "/admin/dashboard/stats",
    method: "get",
  });
}

export function listAdminUsersApi(params) {
  return request({
    url: "/admin/users",
    method: "get",
    params,
  });
}

export function enableAdminUserApi(id) {
  return request({
    url: `/admin/users/${id}/enable`,
    method: "put",
  });
}

export function disableAdminUserApi(id) {
  return request({
    url: `/admin/users/${id}/disable`,
    method: "put",
  });
}

export function listAdminFilesApi(params) {
  return request({
    url: "/admin/files",
    method: "get",
    params,
  });
}

export function deleteAdminFileApi(id) {
  return request({
    url: `/admin/files/${id}`,
    method: "delete",
  });
}

export function listAdminTasksApi(params) {
  return request({
    url: "/admin/tasks",
    method: "get",
    params,
  });
}

export function getAdminTaskDetailApi(id) {
  return request({
    url: `/admin/tasks/${id}`,
    method: "get",
  });
}

export function retryAdminTaskApi(id) {
  return request({
    url: `/admin/tasks/${id}/retry`,
    method: "post",
  });
}

export function getFileExpireDaysApi() {
  return request({
    url: "/admin/config/file-expire-days",
    method: "get",
  });
}

export function updateFileExpireDaysApi(days) {
  return request({
    url: "/admin/config/file-expire-days",
    method: "put",
    data: {
      days,
    },
  });
}

export function cleanExpiredFilesApi() {
  return request({
    url: "/admin/maintenance/clean-expired-files",
    method: "post",
  });
}
