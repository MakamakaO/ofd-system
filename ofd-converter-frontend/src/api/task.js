import request from "../utils/request";

export function listTasksApi(params) {
  return request({
    url: "/task/list",
    method: "get",
    params,
  });
}

export function getTaskDetailApi(id) {
  return request({
    url: `/task/${id}`,
    method: "get",
  });
}

export function submitTaskApi(data) {
  return request({
    url: "/task/submit",
    method: "post",
    data,
  });
}

export function retryTaskApi(id) {
  return request({
    url: `/task/${id}/retry`,
    method: "post",
  });
}
