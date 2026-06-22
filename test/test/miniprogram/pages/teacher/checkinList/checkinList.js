const { get, post } = require('../../../utils/request')

const TYPE_MAP = {
  qrcode: '二维码',
  code: '签到码',
  photo: '拍照',
  gesture: '手势'
}

Page({
  data: {
    scheduleId: '',
    scheduleType: '',
    list: [],
    loading: false,
    typeMap: TYPE_MAP
  },

  onLoad(options) {
    const sid = options.scheduleId || ''
    const st = decodeURIComponent(options.scheduleType || 'centralized')
    console.log('[checkinList] 收到 scheduleId:', sid, 'scheduleType:', st)
    this.setData({ scheduleId: sid, scheduleType: st })
  },

  onShow() {
    if (this.data.scheduleId) {
      this.loadList()
    }
  },

  onPullDownRefresh() {
    this.loadList().then(() => { wx.stopPullDownRefresh() })
  },

  loadList() {
    const { scheduleId } = this.data
    if (!scheduleId) return Promise.resolve()

    this.setData({ loading: true })

    return get('/courseActivity/checkin/list', { scheduleId: parseInt(scheduleId), scheduleType: this.data.scheduleType }).then(res => {
      const data = res.data || res
      const list = Array.isArray(data) ? data : []
      this.setData({ list, loading: false })
    }).catch(() => {
      this.setData({ list: [], loading: false })
    })
  },

  goToPublish() {
    const { scheduleId, scheduleType } = this.data
    wx.navigateTo({
      url: '/pages/teacher/publishCheckin/publishCheckin?scheduleId=' + scheduleId + '&scheduleType=' + encodeURIComponent(scheduleType)
    })
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: '/pages/teacher/checkinDetail/checkinDetail?checkinId=' + id
    })
  },

  endCheckin(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '确认结束',
      content: '确定要结束该签到吗？结束后学生将无法再签到。',
      confirmColor: '#F5222D',
      success: (res) => {
        if (res.confirm) {
          post('/courseActivity/checkin/close', { checkinId: id }).then(() => {
            wx.showToast({ title: '已结束', icon: 'success' })
            this.loadList()
          }).catch(() => {
            wx.showToast({ title: '操作失败', icon: 'none' })
          })
        }
      }
    })
  }
})
