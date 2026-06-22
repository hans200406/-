const { get } = require('../../utils/request')

Page({
  data: {
    notifications: []
  },

  onLoad() {
    this.loadNotifications()
  },

  loadNotifications() {
    get('/notification/list', { pageNum: 1, pageSize: 20 })
      .then(res => {
        const data = res.data || res
        this.setData({
          notifications: data.records || data
        })
      })
  },

  formatDate(dateStr) {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  }
})