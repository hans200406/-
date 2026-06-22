const { get, post } = require('../../../../utils/request')
const { getUserInfo } = require('../../../../utils/storage')

Page({
  data: {
    list: [],
    loading: false,
    currentTab: 'pending',
    tabs: [
      { key: 'pending', name: '待导师审批' },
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
    const userInfo = getUserInfo()

    // 查询需要导师审批的设备借用申请
    return get('/equipmentBorrow/list', {
      status: currentTab === 'pending' ? 'pending' : currentTab,
      requiresAdvisor: 1,
      pageNum: 1,
      pageSize: 50
    }).then(res => {
      const data = res.data || res
      let records = data.records || data || []

      // 如果是待审批状态，筛选出真正待导师审批的记录
      if (currentTab === 'pending') {
        records = records.filter(r => r.status === 'pending' && r.requiresAdvisor === 1)
      }

      this.setData({
        list: records,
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

  getEquipmentNames(record) {
    if (record.items && Array.isArray(record.items)) {
      return record.items.map(i => i.equipmentName || i.name).join('、')
    }
    return record.equipmentName || '-'
  },

  approve(e) {
    const item = e.currentTarget.dataset.item
    const userInfo = getUserInfo()

    wx.showModal({
      title: '确认通过',
      content: `确认通过 ${item.applicantName || '该学生'} 的设备借用申请？`,
      success: (res) => {
        if (res.confirm) {
          post('/equipmentBorrow/advisorApprove', {
            id: item.id,
            approvalStatus: 'approved',
            approverId: userInfo.id,
            remark: ''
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
      content: `确认驳回 ${item.applicantName || '该学生'} 的设备借用申请？`,
      editable: true,
      placeholderText: '请输入驳回原因（选填）',
      success: (res) => {
        if (res.confirm) {
          post('/equipmentBorrow/advisorApprove', {
            id: item.id,
            approvalStatus: 'rejected',
            approverId: userInfo.id,
            remark: res.content || ''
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
      'pending_advisor': '待导师审批',
      'pending_approval': '待管理员审批',
      'approved': '已通过',
      'rejected': '已驳回'
    }
    return map[status] || status
  }
})
