function getStatusText(status) {
  const statusMap = {
    'pending': '待审批',
    'approved': '已通过',
    'rejected': '已拒绝',
    'completed': '已完成',
    'cancelled': '已取消'
  }
  return statusMap[status] || status
}

function getStatusIcon(status) {
  const iconMap = {
    'pending': '⏳',
    'approved': '✓',
    'rejected': '✗',
    'completed': '✓',
    'cancelled': '✕'
  }
  return iconMap[status] || '●'
}

function getStatusColor(status) {
  const colorMap = {
    'pending': '#FF9500',
    'approved': '#07C160',
    'rejected': '#FF4D4F',
    'completed': '#999999',
    'cancelled': '#CCCCCC'
  }
  return colorMap[status] || '#999999'
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return dateStr.split('T')[0]
}

function formatDateTime(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

function getWeekdayText(weekday) {
  const weekdayMap = {
    1: '星期一',
    2: '星期二',
    3: '星期三',
    4: '星期四',
    5: '星期五',
    6: '星期六',
    7: '星期日'
  }
  return weekdayMap[weekday] || ''
}

function debounce(func, wait) {
  let timeout = null
  return function() {
    const context = this
    const args = arguments
    clearTimeout(timeout)
    timeout = setTimeout(() => {
      func.apply(context, args)
    }, wait)
  }
}

module.exports = {
  getStatusText,
  getStatusIcon,
  getStatusColor,
  formatDate,
  formatDateTime,
  getWeekdayText,
  debounce
}