const { get } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    courses: [],
    todayCourses: [],
    loading: false,
    activeTab: 'today'
  },

  onLoad() {
    this.loadCourses()
  },

  onShow() {
    this.loadCourses()
  },

  loadCourses() {
    const userInfo = getUserInfo()
    this.setData({ loading: true })

    get('/schedule/search', {
      teacherId: userInfo.id,
      pageNum: 1,
      pageSize: 50
    }).then(res => {
      const data = res.data || res
      const allCourses = data.list || data.records || data || []

      // 分离今日课程和其他课程
      const today = new Date()
      const todayWeekday = today.getDay()
      if (todayWeekday === 0) { todayWeekday = 7 }

      const todayCourses = allCourses.filter(c => c.weekday === todayWeekday)
      const otherCourses = allCourses.filter(c => c.weekday !== todayWeekday)

      this.setData({
        courses: otherCourses,
        todayCourses,
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
  },

  selectCourse(e) {
    const course = e.currentTarget.dataset.course
    const scheduleType = course.scheduleType || course.type || 'centralized'
    wx.navigateTo({
      url: '/pages/teacher/checkinList/checkinList?scheduleId=' + course.id + '&scheduleType=' + encodeURIComponent(scheduleType)
    })
  }
})
