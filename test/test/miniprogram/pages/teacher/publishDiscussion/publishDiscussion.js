const { post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    scheduleId: '',
    scheduleType: '',
    title: '',
    content: '',
    publishing: false
  },

  onLoad(options) {
    this.setData({
      scheduleId: options.scheduleId || '',
      scheduleType: decodeURIComponent(options.scheduleType || 'centralized')
    })
  },

  onTitleInput(e) {
    this.setData({ title: e.detail.value })
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },

  publish() {
    const { scheduleId, title, content, publishing } = this.data
    if (publishing) return

    if (!title.trim()) {
      wx.showToast({ title: '请输入标题', icon: 'none' })
      return
    }

    if (!scheduleId) {
      wx.showToast({ title: '课程信息缺失', icon: 'none' })
      return
    }

    const userInfo = getUserInfo()
    if (!userInfo) return

    this.setData({ publishing: true })

    post('/courseActivity/discussion/create', {
      scheduleId: parseInt(scheduleId),
      scheduleType: this.data.scheduleType,
      teacherId: userInfo.id,
      title: title.trim(),
      content: content.trim()
    }).then(() => {
      wx.showToast({ title: '发布成功', icon: 'success' })
      setTimeout(() => { wx.navigateBack() }, 1500)
    }).catch(() => {
      wx.showToast({ title: '发布失败', icon: 'none' })
      this.setData({ publishing: false })
    })
  }
})
