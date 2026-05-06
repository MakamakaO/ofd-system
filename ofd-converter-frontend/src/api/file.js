import request from '../utils/request'

// 文件中心接口封装。
// 对应后端 /file 下的查询、上传、删除和下载接口。

// 分页查询文件列表。
export function listFilesApi(params) {
  return request({
    url: '/file/list',
    method: 'get',
    params
  })
}

// 上传单个文件，内部统一组装 multipart/form-data。
export function uploadFileApi(file) {
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 删除指定文件。
export function deleteFileApi(id) {
  return request({
    url: `/file/${id}`,
    method: 'delete'
  })
}

// 下载指定文件，返回二进制流供页面侧触发浏览器下载。
export function downloadFileApi(id) {
  return request({
    url: `/file/download/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}
