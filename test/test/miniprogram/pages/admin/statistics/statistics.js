const { get } = require('../../../utils/request')

Page({
  data: {
    currentTab: 2,
    subTab: 0,
    subTabs: ['实验室使用', '耗材统计', '设备统计'],
    stats: [],
    loading: false
  },

  onLoad() {
    this.loadStats()
  },

  switchSubTab(e) {
    const idx = e.currentTarget.dataset.idx
    this.setData({ subTab: idx, stats: [] })
    this.loadStats()
  },

  loadStats() {
    this.setData({ loading: true })
    const { subTab } = this.data

    let promise
    if (subTab === 0) {
      // 实验室使用统计
      promise = get('/statistics/roomUsageByBuilding')
    } else if (subTab === 1) {
      // 耗材统计
      promise = get('/consumableStatistics/summary')
    } else {
      // 设备统计
      promise = get('/equipmentStatistics/categorySummary')
    }

    return promise.then(res => {
      const data = res.data || res
      const list = Array.isArray(data) ? data : (data.records || data.list || [data])
      this.setData({ stats: list, loading: false })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  switchTab(e) {
    const tab = parseInt(e.currentTarget.dataset.tab)
    this.setData({ currentTab: tab })
    if (tab === 0) wx.redirectTo({ url: '/pages/admin/home/home' })
    else if (tab === 1) wx.redirectTo({ url: '/pages/admin/approval/approval' })
    else if (tab === 3) wx.redirectTo({ url: '/pages/admin/my/my' })
  }
})