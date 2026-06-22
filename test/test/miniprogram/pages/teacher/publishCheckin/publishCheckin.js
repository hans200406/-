const { post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    scheduleId: '',
    scheduleType: 'centralized',
    title: '',
    checkinType: 'code',
    durationMinutes: '',
    allowMakeup: false,
    publishing: false,
    checkinTypes: [
      { value: 'code', label: '签到码' },
      { value: 'qrcode', label: '二维码' },
      { value: 'photo', label: '拍照' },
      { value: 'gesture', label: '手势' }
    ]
  },

  onLoad(options) {
    const sid = options.scheduleId || ''
    const st = decodeURIComponent(options.scheduleType || 'centralized')
    console.log('[publishCheckin] 收到 scheduleId:', sid, 'scheduleType:', st)
    this.setData({ scheduleId: sid, scheduleType: st })
  },

  onTitleInput(e) {
    this.setData({ title: e.detail.value })
  },

  selectType(e) {
    this.setData({ checkinType: e.currentTarget.dataset.value })
  },

  onDurationInput(e) {
    this.setData({ durationMinutes: e.detail.value })
  },

  onMakeupChange(e) {
    this.setData({ allowMakeup: e.detail.value })
  },

  publish() {
    const { scheduleId, title, checkinType, durationMinutes, allowMakeup, publishing } = this.data
    if (publishing) return

    if (!scheduleId) {
      wx.showToast({ title: '课程信息缺失', icon: 'none' })
      return
    }

    const userInfo = getUserInfo()
    if (!userInfo) return

    this.setData({ publishing: true })

    const params = {
      scheduleId: parseInt(scheduleId),
      scheduleType: this.data.scheduleType,
      teacherId: userInfo.id,
      checkinType,
      title: title || '签到',
      allowMakeup: allowMakeup ? 1 : 0
    }

    console.log('[publishCheckin] 发布参数:', JSON.stringify(params))

    if (durationMinutes) {
      params.durationMinutes = parseInt(durationMinutes)
    }

    post('/courseActivity/checkin/create', params).then(res => {
      wx.showToast({ title: '发布成功', icon: 'success' })
      setTimeout(() => { wx.navigateBack() }, 1500)
    }).catch(() => {
      wx.showToast({ title: '发布失败', icon: 'none' })
      this.setData({ publishing: false })
    })
  }
})
