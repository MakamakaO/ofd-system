// 轻量确认工具。
// 当前项目统一复用浏览器原生确认框，后续如需替换成自定义弹窗，只需要调整这里。

/**
 * 弹出确认框并返回用户是否确认。
 *
 * @param {string} message 确认提示文案
 * @returns {boolean} 用户是否点击确认
 */
export function confirmAction(message) {
  return window.confirm(message)
}
