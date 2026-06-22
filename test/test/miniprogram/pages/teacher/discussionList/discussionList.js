const { get, post } = require('../../../utils/request')

Page({
  data: {
    scheduleId: '',
    scheduleType: '',
    list: [],
    loading: false
  },

  onLoad(options) {
    this.setData({ scheduleId: options.scheduleId || '', scheduleType: decodeURIComponent(options.scheduleType || 'centralized') })
  },

  onShow() { if (this.data.scheduleId) this.loadList() },
  onPullDownRefresh() { this.loadList().then(() => wx.stopPullDownRefresh()) },

  loadList() {
    const { scheduleId, scheduleType } = this.data
    if (!scheduleId) return Promise.resolve()
    this.setData({ loading: true })
    return get('/courseActivity/discussion/list', { scheduleId: parseInt(scheduleId), scheduleType }).then(res => {
      const data = res.data || res
      this.setData({ list: Array.isArray(data) ? data : [], loading: false })
    }).catch(() => this.setData({ list: [], loading: false }))
  },

  goToPublish() {
    const { scheduleId, scheduleType } = this.data
    wx.navigateTo({ url: '/pages/teacher/publishDiscussion/publishDiscussion?scheduleId=' + scheduleId + '&scheduleType=' + encodeURIComponent(scheduleType) })
  },

  goToDetail(e) {
    wx.navigateTo({ url: '/pages/teacher/discussionDetail/discussionDetail?discussionId=' + e.currentTarget.dataset.id })
  },

  closeDiscussion(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({ title: '确认关闭', content: '关闭后学生无法回复，确定？', confirmColor: '#F5222D', success: (res) => {
      if (res.confirm) post('/courseActivity/discussion/close', { discussionId: id }).then(() => { wx.showToast({ title: '已关闭' }); this.loadList() }).catch(() => wx.showToast({ title: '失败', icon: 'none' }))
    }})
  },

  deleteDiscussion(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({ title: '确认删除', content: '删除后不可恢复，确定？', confirmColor: '#F5222D', success: (res) => {
      if (res.confirm) post('/courseActivity/discussion/delete', { id }).then(() => { wx.showToast({ title: '已删除' }); this.loadList() }).catch(() => wx.showToast({ title: '失败', icon: 'none' }))
    }})
  }
})
