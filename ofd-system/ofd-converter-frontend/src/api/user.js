import request from "../utils/request";

// 当前登录用户资料接口封装。
// 对应后端 /user/info 与 /user/profile。

// 获取当前用户资料。
export function getProfileApi() {
  return request({
    url: "/user/info",
    method: "get",
  });
}

// 更新当前用户资料。
export function updateProfileApi(data) {
  return request({
    url: "/user/profile",
    method: "put",
    data,
  });
}
