/**
 * 消息提示工具函数
 */

import { ElMessage, ElMessageBox } from 'element-plus'

/**
 * 显示成功消息
 * @param {string} message 消息内容
 * @param {number} duration 显示时长，默认2000ms
 */
export function showSuccess(message, duration = 2000) {
  ElMessage({
    type: 'success',
    message,
    duration
  })
}

/**
 * 显示错误消息
 * @param {string} message 消息内容
 * @param {number} duration 显示时长，默认3000ms
 */
export function showError(message, duration = 3000) {
  ElMessage({
    type: 'error',
    message,
    duration
  })
}

/**
 * 显示信息消息
 * @param {string} message 消息内容
 * @param {number} duration 显示时长，默认2000ms
 */
export function showInfo(message, duration = 2000) {
  ElMessage({
    type: 'info',
    message,
    duration
  })
}

/**
 * 显示警告消息
 * @param {string} message 消息内容
 * @param {number} duration 显示时长，默认3000ms
 */
export function showWarning(message, duration = 3000) {
  ElMessage({
    type: 'warning',
    message,
    duration
  })
}

/**
 * 显示确认对话框
 * @param {string} message 消息内容
 * @param {string} title 标题
 * @param {Object} options 配置选项
 * @returns {Promise} 用户操作的Promise
 */
export function showConfirm(message, title = '确认', options = {}) {
  return ElMessageBox.confirm(
    message,
    title,
    {
      confirmButtonText: options.confirmButtonText || '确定',
      cancelButtonText: options.cancelButtonText || '取消',
      type: options.type || 'warning',
      ...options
    }
  )
}

/**
 * 显示提示对话框
 * @param {string} message 消息内容
 * @param {string} title 标题
 * @returns {Promise} 用户操作的Promise
 */
export function showAlert(message, title = '提示') {
  return ElMessageBox.alert(message, title)
}

/**
 * 显示输入对话框
 * @param {string} message 消息内容
 * @param {string} title 标题
 * @param {Object} options 配置选项
 * @returns {Promise} 用户输入的Promise
 */
export function showPrompt(message, title = '请输入', options = {}) {
  return ElMessageBox.prompt(message, title, {
    confirmButtonText: options.confirmButtonText || '确定',
    cancelButtonText: options.cancelButtonText || '取消',
    ...options
  })
} 