const { getUserInfo, clearUserInfo } = require('../../../utils/storage')

Page({
  data: {
    userInfo: {}
  },

  onLoad() {
    const userInfo = getUserInfo()
    this.setData({ userInfo })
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
