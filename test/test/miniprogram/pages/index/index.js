const { get } = require('../../utils/request')
const { getUserInfo } = require('../../utils/storage')
const { getStatusText } = require('../../utils/common')

Page({
  data: {
    userInfo: {},
    reservations: [],
    borrowRecords: [],
    pendingPickupCount: 0
  },

  onLoad() {
    const userInfo = getUserInfo()
    this.setData({ userInfo })
    this.loadReservations()
    this.loadBorrowRecords()
  },

  onShow() {
    this.loadReservations()
    this.loadBorrowRecords()
  },

  loadReservations() {
    const userInfo = getUserInfo()
    if (!userInfo) return

    get('/labReservation/list', {
      applicantId: userInfo.id,
      pageNum: 1,
      pageSize: 5
    })
      .then(res => {
        const data = res.data || res
        this.setData({
          reservations: data.records || data
        })
      })
  },

  loadBorrowRecords() {
    const userInfo = getUserInfo()
    if (!userInfo) return

    get('/equipmentBorrow/list', {
      applicantId: userInfo.id
    })
      .then(res => {
        const data = res.data || res
        this.processBorrowRecords(data)
      })
  },

  processBorrowRecords(records) {
    const today = new Date()
    today.setHours(0, 0, 0, 0)

    const borrowRecords = []
    let pendingPickupCount = 0

    records.forEach(record => {
      // 只处理待领取、使用中和已逾期的记录（支持 picked_up 和 using 两种状态）
      if (['approved', 'picked_up', 'using', 'overdue'].includes(record.status)) {
        // 计算逾期天数
        let isOverdue = false
        let overdueDays = 0
        let displayStatus = record.status
        
        // 统一处理 picked_up 和 using 状态为 using
        if (record.status === 'picked_up') {
          displayStatus = 'using'
        }
        
        if (record.expectedReturnTime) {
          const returnDate = new Date(record.expectedReturnTime)
          returnDate.setHours(0, 0, 0, 0)
          
          if (returnDate < today && record.status !== 'returned') {
            isOverdue = true
            overdueDays = Math.floor((today - returnDate) / (1000 * 60 * 60 * 24))
            displayStatus = 'overdue'
          }
        }

        // 提取设备名称
        const equipmentNames = this.getEquipmentNames(record)

        borrowRecords.push({
          ...record,
          equipmentNames,
          isOverdue,
          overdueDays,
          status: displayStatus
        })

        // 统计待领取数量
        if (record.status === 'approved') {
          pendingPickupCount++
        }
      }
    })

    this.setData({
      borrowRecords,
      pendingPickupCount
    })
  },

  getEquipmentNames(record) {
    // 如果有items字段，提取设备名称
    if (record.items && Array.isArray(record.items)) {
      return record.items.map(item => item.equipmentName).join('、')
    }
    // 否则返回申请单号作为标识
    return record.applicationNo || '设备'
  },

  getBorrowStatusText(status) {
    const statusMap = {
      'approved': '待领取',
      'using': '使用中',
      'overdue': '已逾期',
      'returned': '已归还'
    }
    return statusMap[status] || status
  },

  goToExperiment() {
    wx.switchTab({ url: '/pages/experiment/experiment' })
  },

  goToReservation() {
    wx.switchTab({ url: '/pages/reservation/reservation' })
  },

  goToEquipment() {
    wx.switchTab({ url: '/pages/reservation/reservation' })
  },

  goToNotification() {
    wx.showToast({ title: '功能开发中', icon: 'none' })
  }
})