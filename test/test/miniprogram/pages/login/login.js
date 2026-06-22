const { post } = require('../../utils/request')
const { setUserInfo } = require('../../utils/storage')

const app = getApp()

Page({
  data: {
    no: '',
    password: '',
    loading: false
  },

  onNoInput(e) {
    this.setData({ no: e.detail.value })
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value })
  },

  handleLogin() {
    const { no, password } = this.data

    if (!no || !password) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    post('/user/login', { no, password })
      .then(res => {
        this.setData({ loading: false })
        
        const user = res.data.user
        
        // 允许学生(roleId=3)、教师(roleId=2)、管理员(roleId=1)登录
        if (user.roleId !== 3 && user.roleId !== 2 && user.roleId !== 1) {
          wx.showToast({ title: '此小程序仅限教师、学生和管理员使用', icon: 'none' })
          return
        }

        setUserInfo(user)
        app.setUserInfo(user)
        
        // 根据角色跳转到不同的首页
        if (user.roleId === 1) {
          // 管理员端：直接进入管理后台
          wx.redirectTo({ url: '/pages/admin/home/home' })
        } else if (user.roleId === 2) {
          // 教师端：通过 tabBar 进入，experiment.js 会自动识别角色并跳转到教师课程列表
          wx.switchTab({ url: '/pages/experiment/experiment' })
        } else {
          // 学生端
          wx.switchTab({ url: '/pages/index/index' })
        }
      })
      .catch(err => {
        this.setData({ loading: false })
        wx.showToast({ title: '登录失败，请检查账号密码', icon: 'none' })
      })
  }
})