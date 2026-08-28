import request from '../utils/request'

// 转换历史接口封装。
// 对应后端 /record 下的历史查询和历史删除接口。

// 分页查询转换历史。
export function listRecordsApi(params) {
  return request({
    url: '/record/list',
    method: 'get',
    params
  })
}

// 删除指定历史记录。
export function deleteRecordApi(id) {
  return request({
    url: `/record/${id}`,
    method: 'delete'
  })
}
