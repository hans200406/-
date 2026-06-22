const { get } = require('../../../utils/request')
const { getUserInfo, clearUserInfo } = require('../../../utils/storage')

Page({
  data: {
    userInfo: {},
    pendingLabCount: 0,
    pendingEquipmentCount: 0,
    todayCourseCount: 0,
    todayCourses: [],
    recentApprovals: []
  },

  onLoad() {
    const userInfo = getUserInfo()
    this.setData({ userInfo })
    this.loadDashboardData()
  },

  onShow() {
    this.loadDashboardData()
  },

  loadDashboardData() {
    const userInfo = getUserInfo()
    if (!userInfo) return

    // 加载待审批的实验室预约数量
    this.loadPendingLabReservations()
    // 加载待审批的设备借用数量
    this.loadPendingEquipmentBorrows()
    // 加载今日课程
    this.loadTodayCourses()
  },

  loadPendingLabReservations() {
    get('/labReservation/list', {
      status: 'pending',
      pageNum: 1,
      pageSize: 1
    }).then(res => {
      const data = res.data || res
      this.setData({
        pendingLabCount: data.total || 0
      })
    }).catch(() => {})
  },

  loadPendingEquipmentBorrows() {
    get('/equipmentBorrow/list', {
      status: 'pending',
      pageNum: 1,
      pageSize: 1
    }).then(res => {
      const data = res.data || res
      this.setData({
        pendingEquipmentCount: data.total || 0
      })
    }).catch(() => {})
  },

  loadTodayCourses() {
    const userInfo = getUserInfo()
    get('/schedule/search', {
      teacherId: userInfo.id,
      pageNum: 1,
      pageSize: 10
    }).then(res => {
      const data = res.data || res
      const courses = data.list || data.records || data || []
      this.setData({
        todayCourses: courses,
        todayCourseCount: courses.length
      })
    }).catch(() => {
      this.setData({ todayCourseCount: 0, todayCourses: [] })
    })
  },

  goToLabApproval() {
    wx.navigateTo({ url: '/pages/teacher/approval/lab/lab' })
  },

  goToEquipmentApproval() {
    wx.navigateTo({ url: '/pages/teacher/approval/equipment/equipment' })
  },

  goToCheckin() {
    wx.navigateTo({ url: '/pages/teacher/checkin/checkin' })
  },

  goToGrade() {
    wx.navigateTo({ url: '/pages/teacher/grade/grade' })
  },

  goToCourse() {
    wx.navigateTo({ url: '/pages/teacher/course/course' })
  },

  goToTask() {
    wx.navigateTo({ url: '/pages/teacher/task/task' })
  },

  goToProfile() {
    wx.navigateTo({ url: '/pages/teacher/profile/profile' })
  },

  handleLogout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          clearUserInfo()
          wx.redirectTo({ url: '/pages/login/login' })
        }
      }
    })
  },

  formatTime(timeStr) {
    if (!timeStr) return '-'
    return timeStr
  }
})
