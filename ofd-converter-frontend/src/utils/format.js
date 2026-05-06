// 文件中心、任务页、历史页等多个页面共用的轻量格式化工具。

// 将字节数格式化为适合界面展示的体积文本。
export function formatFileSize(size) {
  if (!size && size !== 0) {
    return '-'
  }

  const units = ['B', 'KB', 'MB', 'GB']
  let value = size
  let index = 0

  while (value >= 1024 && index < units.length - 1) {
    value /= 1024
    index += 1
  }

  return `${value.toFixed(value >= 100 || index === 0 ? 0 : 1)} ${units[index]}`
}

// 将后端返回的时间值格式化为统一的 yyyy-MM-dd HH:mm 文本。
export function formatDateTime(value) {
  if (!value) {
    return '-'
  }

  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }

  const year = date.getFullYear()
  const month = `${date.getMonth() + 1}`.padStart(2, '0')
  const day = `${date.getDate()}`.padStart(2, '0')
  const hour = `${date.getHours()}`.padStart(2, '0')
  const minute = `${date.getMinutes()}`.padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

// 将数值格式化为带一位小数的百分比文案。
export function formatPercentage(value) {
  return `${Number(value || 0).toFixed(1)}%`
}

// 将文件扩展名转成界面标签使用的大写文案。
export function getFileTypeLabel(ext) {
  return (ext || '').toUpperCase() || 'FILE'
}
