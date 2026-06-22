const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    currentTab: 3,
    userInfo: null,
    menus: [
      { icon: '🏢', title: '实验室管理', desc: '管理实验室/教室信息', url: '/pages/admin/labManage/labManage' },
      { icon: '🔧', title: '设备管理', desc: '管理实验设备信息', url: '/pages/admin/equipmentManage/equipmentManage' },
      { icon: '📦', title: '耗材管理', desc: '管理实验耗材信息', url: '/pages/admin/consumableManage/consumableManage' }
    ]
  },

  onLoad() {
    this.setData({ userInfo: getUserInfo() })
  },

  onMenuTap(e) {
    const url = e.currentTarget.dataset.url
    wx.navigateTo({ url })
  },

  switchTab(e) {
    const tab = parseInt(e.currentTarget.dataset.tab)
    this.setData({ currentTab: tab })
    if (tab === 0) wx.redirectTo({ url: '/pages/admin/home/home' })
    else if (tab === 1) wx.redirectTo({ url: '/pages/admin/approval/approval' })
    else if (tab === 2) wx.redirectTo({ url: '/pages/admin/statistics/statistics' })
  }
})