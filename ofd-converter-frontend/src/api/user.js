import request from "../utils/request";

export function getProfileApi() {
  return request({
    url: "/user/info",
    method: "get",
  });
}

export function updateProfileApi(data) {
  return request({
    url: "/user/profile",
    method: "put",
    data,
  });
}
