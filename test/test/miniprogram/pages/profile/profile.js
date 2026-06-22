const { getUserInfo, clearUserInfo } = require('../../utils/storage')

Page({
  data: {
    userInfo: {}
  },

  onLoad() {
    this.setData({ userInfo: getUserInfo() })
  },

  goToMyReservations() {
    wx.switchTab({ url: '/pages/reservation/reservation' })
  },

  goToMyGrades() {
    wx.navigateTo({ url: '/pages/student/myGrades/myGrades' })
  },

  goToAdmin() {
    wx.navigateTo({ url: '/pages/admin/home/home' })
  },

  goToSettings() {
    wx.showToast({ title: '设置功能开发中', icon: 'none' })
  },

  handleLogout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          clearUserInfo()
          wx.redirectTo({ url: '/pages/login/login' })
        }
      }
    })
  }
})