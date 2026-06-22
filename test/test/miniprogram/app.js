const { isLoggedIn, getUserInfo } = require('./utils/storage')

App({
  globalData: {
    userInfo: null
  },

  onLaunch() {
    this.initUserInfo()
  },

  onShow() {
    this.checkLoginStatus()
    this.setupTabBar()
  },

  // 根据用户角色动态配置 tabBar（教师端显示"课程"tab）
  setupTabBar() {
    const userInfo = getUserInfo()
    if (!userInfo) return

    // roleId=2 为教师，动态设置 tabBar 第2项（index=1）
    if (userInfo.roleId === 2 || userInfo.roleId === '2') {
      try {
        wx.setTabBarItem({
          index: 1,
          text: '课程'
        })
      } catch (e) { /* ignore */ }
    }
  },

  initUserInfo() {
    const userInfo = getUserInfo()
    if (userInfo) {
      this.globalData.userInfo = userInfo
    }
  },

  checkLoginStatus() {
    if (!isLoggedIn() && this.getCurrentPage() !== '/pages/login/login') {
      wx.redirectTo({ url: '/pages/login/login' })
    }
  },

  getCurrentPage() {
    const pages = getCurrentPages()
    if (pages.length > 0) {
      return '/' + pages[pages.length - 1].route
    }
    return ''
  },

  setUserInfo(userInfo) {
    this.globalData.userInfo = userInfo
  },

  getUserInfo() {
    return this.globalData.userInfo
  },

  logout() {
    this.globalData.userInfo = null
    wx.redirectTo({ url: '/pages/login/login' })
  }
})