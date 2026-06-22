const { get, post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    notifications: [],
    loading: false,
    userInfo: null,
    currentTab: 0
  },

  onLoad() {
    this.setData({ userInfo: getUserInfo() })
    this.loadNotifications()
  },

  onPullDownRefresh() {
    this.loadNotifications().then(() => wx.stopPullDownRefresh())
  },

  loadNotifications() {
    const userInfo = this.data.userInfo || getUserInfo()
    if (!userInfo) return Promise.resolve()

    this.setData({ loading: true })
    return get('/notification/list', { userId: userInfo.id, pageNum: 1, pageSize: 20 }).then(res => {
      const list = res.data || []
      this.setData({ notifications: list, loading: false })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  markAsRead(e) {
    const id = e.currentTarget.dataset.id
    post('/notification/read/' + id).then(() => {
      this.loadNotifications()
    })
  },

  switchTab(e) {
    const tab = parseInt(e.currentTarget.dataset.tab)
    this.setData({ currentTab: tab })
    if (tab === 0) {
      this.loadNotifications()
    } else if (tab === 1) {
      wx.redirectTo({ url: '/pages/admin/approval/approval' })
    } else if (tab === 2) {
      wx.redirectTo({ url: '/pages/admin/statistics/statistics' })
    } else if (tab === 3) {
      wx.redirectTo({ url: '/pages/admin/my/my' })
    }
  }
})