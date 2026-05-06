import request from '../utils/request'

export function listFilesApi(params) {
  return request({
    url: '/file/list',
    method: 'get',
    params
  })
}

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

export function deleteFileApi(id) {
  return request({
    url: `/file/${id}`,
    method: 'delete'
  })
}

export function downloadFileApi(id) {
  return request({
    url: `/file/download/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}
