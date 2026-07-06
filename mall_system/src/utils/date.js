/**
 * 格式化日期
 * @param {string|Date} date - 日期字符串或日期对象
 * @param {string} [fmt='yyyy-MM-dd HH:mm:ss'] - 日期格式
 * @returns {string} - 格式化后的日期字符串
 */
export function formatDate(date, fmt = 'yyyy-MM-dd HH:mm:ss') {
  if (!date) return '';
  
  if (typeof date === 'string') {
    date = new Date(date);
  }
  
  if (date instanceof Date && isNaN(date)) return '';
  
  // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
  const correctedDate = new Date(date.getTime() - 8 * 60 * 60 * 1000);
  
  const o = {
    'M+': correctedDate.getMonth() + 1, // 月份
    'd+': correctedDate.getDate(), // 日
    'H+': correctedDate.getHours(), // 小时
    'h+': correctedDate.getHours() % 12 === 0 ? 12 : correctedDate.getHours() % 12, // 12小时制
    'm+': correctedDate.getMinutes(), // 分
    's+': correctedDate.getSeconds(), // 秒
    'q+': Math.floor((correctedDate.getMonth() + 3) / 3), // 季度
    'S': correctedDate.getMilliseconds() // 毫秒
  };
  
  if (/(y+)/.test(fmt)) {
    fmt = fmt.replace(RegExp.$1, (correctedDate.getFullYear() + '').substr(4 - RegExp.$1.length));
  }
  
  for (const k in o) {
    if (new RegExp('(' + k + ')').test(fmt)) {
      fmt = fmt.replace(
        RegExp.$1,
        RegExp.$1.length === 1 ? o[k] : ('00' + o[k]).substr(('' + o[k]).length)
      );
    }
  }
  
  return fmt;
}

/**
 * 获取相对时间描述
 * @param {string|Date} date - 日期字符串或日期对象
 * @returns {string} - 相对时间描述
 */
export function getRelativeTime(date) {
  if (!date) return '';
  
  if (typeof date === 'string') {
    date = new Date(date);
  }
  
  // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
  const correctedDate = new Date(date.getTime() - 8 * 60 * 60 * 1000);
  
  const now = new Date();
  const diff = now.getTime() - correctedDate.getTime();
  
  // 小于1分钟
  if (diff < 60 * 1000) {
    return '刚刚';
  }
  
  // 小于1小时
  if (diff < 60 * 60 * 1000) {
    return Math.floor(diff / (60 * 1000)) + '分钟前';
  }
  
  // 小于1天
  if (diff < 24 * 60 * 60 * 1000) {
    return Math.floor(diff / (60 * 60 * 1000)) + '小时前';
  }
  
  // 小于30天
  if (diff < 30 * 24 * 60 * 60 * 1000) {
    return Math.floor(diff / (24 * 60 * 60 * 1000)) + '天前';
  }
  
  // 其他情况返回标准格式日期
  return formatDate(correctedDate, 'yyyy-MM-dd');
} 