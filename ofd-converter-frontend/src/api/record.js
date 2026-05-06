import request from '../utils/request'

export function listRecordsApi(params) {
  return request({
    url: '/record/list',
    method: 'get',
    params
  })
}

export function deleteRecordApi(id) {
  return request({
    url: `/record/${id}`,
    method: 'delete'
  })
}
