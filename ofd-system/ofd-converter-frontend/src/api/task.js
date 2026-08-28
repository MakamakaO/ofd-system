import request from "../utils/request";

// 转换任务接口封装。
// 对应后端 /task 下的任务列表、详情、提交和失败重试接口。

// 分页查询当前用户任务列表。
export function listTasksApi(params) {
  return request({
    url: "/task/list",
    method: "get",
    params,
  });
}

// 查询任务详情。
export function getTaskDetailApi(id) {
  return request({
    url: `/task/${id}`,
    method: "get",
  });
}

// 提交新的转换任务。
export function submitTaskApi(data) {
  return request({
    url: "/task/submit",
    method: "post",
    data,
  });
}

// 重试失败任务，会返回一个新任务 ID。
export function retryTaskApi(id) {
  return request({
    url: `/task/${id}/retry`,
    method: "post",
  });
}
