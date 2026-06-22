const { get, post } = require('../../../../utils/request')
const { getUserInfo } = require('../../../../utils/storage')

Page({
  data: {
    list: [],
    loading: false,
    currentTab: 'pending',
    tabs: [
      { key: 'pending', name: '待审批' },
      { key: 'approved', name: '已通过' },
      { key: 'rejected', name: '已驳回' }
    ]
  },

  onLoad() {
    this.loadList()
  },

  onShow() {
    this.loadList()
  },

  onPullDownRefresh() {
    this.loadList().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  loadList() {
    this.setData({ loading: true })
    const { currentTab } = this.data

    return get('/labReservation/list', {
      status: currentTab,
      pageNum: 1,
      pageSize: 50
    }).then(res => {
      const data = res.data || res
      this.setData({
        list: data.records || data || [],
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ currentTab: tab })
    this.loadList()
  },

  approve(e) {
    const item = e.currentTarget.dataset.item
    const userInfo = getUserInfo()

    wx.showModal({
      title: '确认通过',
      content: `确认通过 ${item.applicantName || '该学生'} 的预约申请？`,
      success: (res) => {
        if (res.confirm) {
          post('/labReservation/approve', {
            id: item.id,
            status: 'approved',
            approverId: userInfo.id,
            approverName: userInfo.name
          }).then(() => {
            wx.showToast({ title: '审批成功', icon: 'success' })
            this.loadList()
          }).catch(() => {
            wx.showToast({ title: '审批失败', icon: 'none' })
          })
        }
      }
    })
  },

  reject(e) {
    const item = e.currentTarget.dataset.item
    const userInfo = getUserInfo()

    wx.showModal({
      title: '驳回申请',
      content: `确认驳回 ${item.applicantName || '该学生'} 的预约申请？`,
      editable: true,
      placeholderText: '请输入驳回原因（选填）',
      success: (res) => {
        if (res.confirm) {
          post('/labReservation/approve', {
            id: item.id,
            status: 'rejected',
            approverId: userInfo.id,
            approverName: userInfo.name,
            approveRemark: res.content || ''
          }).then(() => {
            wx.showToast({ title: '已驳回', icon: 'success' })
            this.loadList()
          }).catch(() => {
            wx.showToast({ title: '操作失败', icon: 'none' })
          })
        }
      }
    })
  },

  getStatusText(status) {
    const map = {
      'pending': '待审批',
      'approved': '已通过',
      'rejected': '已驳回'
    }
    return map[status] || status
  },

  formatDate(dateStr) {
    if (!dateStr) return ''
    const date = new Date(dateStr)
    return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
  }
})
