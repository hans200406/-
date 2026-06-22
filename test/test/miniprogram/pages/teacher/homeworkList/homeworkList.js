const { get, post } = require('../../../utils/request')

Page({
  data: {
    scheduleId: '',
    scheduleType: '',
    subTab: 'all',
    allList: [],
    filtered: [],
    loading: false
  },

  onLoad(options) {
    this.setData({ scheduleId: options.scheduleId || '', scheduleType: decodeURIComponent(options.scheduleType || 'centralized') })
  },

  onShow() { if (this.data.scheduleId) this.loadAll() },
  onPullDownRefresh() { this.loadAll().then(() => wx.stopPullDownRefresh()) },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ subTab: tab })
    this.filterList()
  },

  loadAll() {
    const { scheduleId, scheduleType } = this.data
    if (!scheduleId) return Promise.resolve()
    this.setData({ loading: true })

    const params = { scheduleId: parseInt(scheduleId), scheduleType }
    Promise.all([
      get('/courseActivity/homework/list', params),
      get('/courseActivity/exam/list', params)
    ]).then(([hwRes, exRes]) => {
      const hw = Array.isArray(hwRes.data) ? hwRes.data : Array.isArray(hwRes.data?.data) ? hwRes.data.data : []
      const ex = Array.isArray(exRes.data) ? exRes.data : Array.isArray(exRes.data?.data) ? exRes.data.data : []
      const all = [...hw, ...ex].sort((a, b) => new Date(b.created_at || 0) - new Date(a.created_at || 0))
      this.setData({ allList: all, loading: false })
      this.filterList()
    }).catch(() => { this.setData({ allList: [], filtered: [], loading: false }) })
  },

  filterList() {
    const { allList, subTab } = this.data
    if (subTab === 'all') {
      this.setData({ filtered: allList })
    } else {
      this.setData({ filtered: allList.filter(item => item.item_type === subTab) })
    }
  },

  goToPublish() {
    const { scheduleId, scheduleType } = this.data
    wx.navigateTo({ url: '/pages/teacher/publishHomework/publishHomework?scheduleId=' + scheduleId + '&scheduleType=' + encodeURIComponent(scheduleType) })
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    const type = e.currentTarget.dataset.type || ''
    wx.navigateTo({ url: '/pages/teacher/homeworkDetail/homeworkDetail?id=' + id + '&type=' + type })
  },

  deleteItem(e) {
    const id = e.currentTarget.dataset.id
    const type = e.currentTarget.dataset.type
    wx.showModal({ title: '确认删除', content: '确定要删除吗？', confirmColor: '#F5222D', success: (res) => {
      if (res.confirm) {
        const api = type === 'homework' ? '/courseActivity/homework/delete' : '/courseActivity/exam/delete'
        post(api, { id }).then(() => { wx.showToast({ title: '已删除' }); this.loadAll() }).catch(() => wx.showToast({ title: '失败', icon: 'none' }))
      }
    }})
  }
})
