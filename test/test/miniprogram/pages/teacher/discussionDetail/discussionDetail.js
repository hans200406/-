const { get, post } = require('../../../utils/request')
const COLORS = ['#4A90E2', '#52c41a', '#fa8c16', '#7b68ee', '#eb2f96', '#13c2c2']

Page({
  data: { discussionId: '', detail: {}, students: [], loading: false },

  onLoad(options) { this.setData({ discussionId: options.discussionId || '' }) },
  onShow() { if (this.data.discussionId) this.loadDetail() },
  onPullDownRefresh() { this.loadDetail().then(() => wx.stopPullDownRefresh()) },

  loadDetail() {
    const { discussionId } = this.data
    if (!discussionId) return Promise.resolve()
    this.setData({ loading: true })
    return get('/courseActivity/discussion/detail', { discussionId: parseInt(discussionId) }).then(res => {
      // request.js 已解包，res 就是 { code, msg, students, detail }
      const data = res
      const detail = data.detail || {}
      let students = Array.isArray(data.students) ? data.students : []
      students = students.map((s, i) => ({ ...s, _color: COLORS[i % COLORS.length], _avatar: (s.name || '?').substring(0, 1) }))
      this.setData({ detail, students, loading: false })
    }).catch(() => this.setData({ students: [], loading: false }))
  },

  closeDiscussion() {
    const { discussionId } = this.data
    wx.showModal({ title: '确认关闭', content: '关闭后学生无法回复', confirmColor: '#F5222D', success: (res) => {
      if (res.confirm) post('/courseActivity/discussion/close', { discussionId: parseInt(discussionId) }).then(() => { wx.showToast({ title: '已关闭' }); this.loadDetail() })
    }})
  }
})
