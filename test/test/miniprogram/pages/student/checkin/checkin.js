const { get, post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    checkinId: null,
    detail: {},
    loading: true,
    inputCode: '',
    inputGesture: '',
    submitting: false,
    typeMap: {
      code: '数字码签到',
      qrcode: '二维码签到',
      photo: '拍照签到',
      gesture: '手势签到'
    }
  },

  onLoad(options) {
    const checkinId = options.checkinId
    if (!checkinId) {
      wx.showToast({ title: '参数错误', icon: 'none' })
      return
    }
    this.setData({ checkinId })
    this.loadDetail()
  },

  loadDetail() {
    const { checkinId } = this.data
    get('/courseActivity/checkin/records', {
      checkinId: parseInt(checkinId),
      scheduleType: 'centralized',
      pageNum: 1,
      pageSize: 1
    }).then(res => {
      const detail = res.detail || res.data || {}
      this.setData({ detail, loading: false })
      // 检查是否已签到
      this.checkAlreadySigned(detail)
    }).catch(() => {
      this.setData({ loading: false })
      wx.showToast({ title: '加载失败', icon: 'none' })
    })
  },

  checkAlreadySigned(detail) {
    const userInfo = getUserInfo()
    if (!userInfo || !detail) return
    get('/courseActivity/checkin/studentStatus', {
      checkinId: parseInt(detail.id),
      studentId: userInfo.id
    }).then(res => {
      if (res.data && res.data.checkedIn) {
        this.setData({ alreadySigned: true, signedStatus: res.data.record.status || 'present' })
      }
    }).catch(() => {})
  },

  onCodeInput(e) {
    this.setData({ inputCode: e.detail.value })
  },

  onGestureInput(e) {
    this.setData({ inputGesture: e.detail.value })
  },

  submitCheckin() {
    const { checkinId, detail, inputCode, inputGesture, submitting } = this.data
    if (submitting) return

    const userInfo = getUserInfo()
    if (!userInfo || !userInfo.id) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }

    const checkinType = detail.checkin_type || 'code'

    // 验证输入
    if (checkinType === 'code' && !inputCode.trim()) {
      wx.showToast({ title: '请输入签到码', icon: 'none' })
      return
    }
    if (checkinType === 'gesture' && !inputGesture.trim()) {
      wx.showToast({ title: '请输入手势图案', icon: 'none' })
      return
    }

    this.setData({ submitting: true })

    const params = {
      checkinId: parseInt(checkinId),
      studentId: userInfo.id
    }
    if (checkinType === 'code') params.codeInput = inputCode.trim()
    if (checkinType === 'gesture') params.gestureInput = inputGesture.trim()
    if (checkinType === 'photo') params.photoUrl = ''

    post('/courseActivity/checkin/participate', params).then(res => {
      wx.showToast({ title: res.msg || '签到成功', icon: 'success' })
      this.setData({ alreadySigned: true, signedStatus: 'present', submitting: false })
      // 返回上一页
      setTimeout(() => wx.navigateBack(), 1500)
    }).catch((err) => {
      this.setData({ submitting: false })
      wx.showToast({ title: err.msg || '签到失败', icon: 'none' })
    })
  },

  goBack() {
    wx.navigateBack()
  }
})