const { get, post } = require('../../../utils/request')

Page({
  data: {
    currentTab: 1,
    subTab: 0, // 0=实验室预约, 1=授课申请, 2=耗材申请, 3=设备借用
    subTabs: ['实验室预约', '授课申请', '耗材申请', '设备借用'],
    // 列表数据
    list: [],
    loading: false,
    pageNum: 1,
    pageSize: 10,
    total: 0
  },

  onLoad() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.setData({ pageNum: 1, list: [] })
    this.loadData().then(() => wx.stopPullDownRefresh())
  },

  onReachBottom() {
    if (this.data.list.length < this.data.total) {
      this.setData({ pageNum: this.data.pageNum + 1 })
      this.loadData(true)
    }
  },

  switchSubTab(e) {
    const idx = e.currentTarget.dataset.idx
    this.setData({ subTab: idx, pageNum: 1, list: [], total: 0 })
    this.loadData()
  },

  loadData(append) {
    this.setData({ loading: true })
    const { subTab, pageNum, pageSize } = this.data

    let promise
    if (subTab === 0) {
      promise = get('/labReservation/adminList', { pageNum, pageSize })
    } else if (subTab === 1) {
      promise = get('/teachingApplication/adminList', { pageNum, pageSize })
    } else if (subTab === 2) {
      promise = post('/consumableRecord/approval/listPage', { pageNum, pageSize })
    } else {
      promise = post('/equipmentBorrow/adminList', { pageNum, pageSize })
    }

    return promise.then(res => {
      const data = res.data || res
      const records = data.records || data.list || data || []
      const total = data.total || 0
      this.setData({
        list: append ? [...this.data.list, ...records] : records,
        total,
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  // 审批操作
  approve(e) {
    const { id, type } = e.currentTarget.dataset
    wx.showModal({
      title: '确认通过',
      content: '确定通过该申请？',
      success: (res) => {
        if (res.confirm) {
          let url
          if (type === 'lab') url = '/labReservation/approve'
          else if (type === 'teach') url = '/teachingApplication/approve'
          else if (type === 'consumable') url = '/consumableRecord/approval/approve'
          else url = '/equipmentBorrow/adminApprove'

          post(url, { id, status: 'approved' }).then(() => {
            wx.showToast({ title: '已通过', icon: 'success' })
            this.setData({ pageNum: 1, list: [] })
            this.loadData()
          })
        }
      }
    })
  },

  reject(e) {
    const { id, type } = e.currentTarget.dataset
    wx.showModal({
      title: '确认驳回',
      content: '确定驳回该申请？',
      success: (res) => {
        if (res.confirm) {
          let url
          if (type === 'lab') url = '/labReservation/approve'
          else if (type === 'teach') url = '/teachingApplication/approve'
          else if (type === 'consumable') url = '/consumableRecord/approval/approve'
          else url = '/equipmentBorrow/adminReject'

          post(url, { id, status: 'rejected' }).then(() => {
            wx.showToast({ title: '已驳回', icon: 'none' })
            this.setData({ pageNum: 1, list: [] })
            this.loadData()
          })
        }
      }
    })
  },

  switchTab(e) {
    const tab = parseInt(e.currentTarget.dataset.tab)
    this.setData({ currentTab: tab })
    if (tab === 0) wx.redirectTo({ url: '/pages/admin/home/home' })
    else if (tab === 2) wx.redirectTo({ url: '/pages/admin/statistics/statistics' })
    else if (tab === 3) wx.redirectTo({ url: '/pages/admin/my/my' })
  }
})