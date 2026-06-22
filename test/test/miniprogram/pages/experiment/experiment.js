const { get } = require('../../utils/request')
const { getUserInfo } = require('../../utils/storage')

// 学生端卡片渐变色
const STUDENT_COVER_COLORS = [
  'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
  'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
  'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)'
]

// 教师端图标纯色（与 courses.js 一致）
const TEACHER_COVER_COLORS = [
  '#4a90d9', '#e07a5f', '#3d8bfd', '#e8e8e8',
  '#f5a623', '#7b68ee', '#2c3e50', '#27ae60'
]

Page({
  data: {
    // 角色判断
    isTeacher: false,

    // ===== 学生端数据 =====
    studentCourses: [],
    loading: false,
    _loaded: false,

    // ===== 教师端数据 =====
    courses: [],
    filteredCourses: [],
    keyword: ''
  },

  onShow() {
    const userInfo = getUserInfo()
    if (!userInfo) return

    const isTeacher = (userInfo.roleId === 2 || userInfo.roleId === '2')
    this.setData({ isTeacher })

    if (isTeacher) {
      if (!this.data._loaded) {
        this.loadTeacherCourses()
        this.setData({ _loaded: true })
      }
    } else {
      if (!this.data._loaded) {
        this.loadMyCourses()
        this.setData({ _loaded: true })
      }
    }
  },

  onPullDownRefresh() {
    if (this.data.isTeacher) {
      this.loadTeacherCourses().then(() => { wx.stopPullDownRefresh() })
    } else {
      this.loadMyCourses().then(() => { wx.stopPullDownRefresh() })
    }
  },

  // ========== 教师端：课程列表 ==========

  loadTeacherCourses() {
    const userInfo = getUserInfo()
    if (!userInfo) return Promise.resolve()

    this.setData({ loading: true })

    return get('/schedule/search', {
      teacherId: userInfo.id,
      pageNum: 1,
      pageSize: 200
    }).then(res => {
      const data = res.data || res
      let courses = data.list || data.records || data || []

      courses = courses.map((item, index) => {
        const name = item.courseName || item.name || ''
        return {
          ...item,
          courseName: name,
          coverColor: TEACHER_COVER_COLORS[index % TEACHER_COVER_COLORS.length],
          coverText: name ? name.substring(0, 2) : '课'
        }
      })

      this.setData({
        courses,
        filteredCourses: courses,
        loading: false
      })

      const app = getApp()
      app._teacherCourses = courses
    }).catch(() => {
      this.setData({ courses: [], filteredCourses: [], loading: false })
    })
  },

  onSearchInput(e) {
    this.setData({ keyword: e.detail.value })
    this.filterCourses()
  },

  doSearch() {
    this.filterCourses()
  },

  filterCourses() {
    const kw = (this.data.keyword || '').trim().toLowerCase()
    if (!kw) {
      this.setData({ filteredCourses: this.data.courses })
      return
    }
    const filtered = this.data.courses.filter(c =>
      (c.courseName && c.courseName.toLowerCase().includes(kw)) ||
      (c.className && c.className.toLowerCase().includes(kw))
    )
    this.setData({ filteredCourses: filtered })
  },

  goToTeacherDetail(e) {
    const id = e.currentTarget.dataset.id
    const course = e.currentTarget.dataset.course

    const app = getApp()
    app._currentCourse = course

    wx.navigateTo({
      url: '/pages/teacher/courseDetail/courseDetail?id=' + id
    })
  },

  // ========== 学生端：我的课程 ==========

  loadMyCourses() {
    const userInfo = getUserInfo()
    if (!userInfo) return Promise.resolve()

    this.setData({ loading: true })

    return get('/schedule/myCourses', {
      studentId: userInfo.id
    }).then(res => {
      const data = res.data || res
      let courses = data.list || data.records || data || []

      courses = courses.map((item, index) => {
        const courseName = item.courseName || item.name || ''
        return {
          ...item,
          courseName: courseName,
          coverColor: STUDENT_COVER_COLORS[index % STUDENT_COVER_COLORS.length],
          coverText: courseName ? courseName.substring(0, 2) : '课',
          statusText: this.getStatusLabel(item.status),
          status: item.status || 'centralized'
        }
      })

      this.setData({ studentCourses: courses, loading: false })
    }).catch(() => {
      this.setData({ studentCourses: [], loading: false })
    })
    return Promise.resolve()
  },

  getStatusLabel(status) {
    const map = {
      centralized: '已排课',
      'approved-reservation': '已通过',
      'approved-teaching': '已通过',
      cancelled: '已取消'
    }
    return map[status] || status || '-'
  },

  goToStudentDetail(e) {
    const id = e.currentTarget.dataset.id
    const type = e.currentTarget.dataset.type
    if (!id) return

    // 使用 id + scheduleType 精确匹配，避免不同表 ID 重叠导致串数据
    const course = this.data.studentCourses.find(c => {
      const cType = c.scheduleType || c.schedule_type || ''
      return (c.id == id || String(c.id) === String(id)) && cType === type
    })
    if (!course) {
      wx.showToast({ title: '课程信息异常', icon: 'none' })
      return
    }
    const app = getApp()
    app._studentCourse = course
    const st = (course.scheduleType || course.schedule_type) ? encodeURIComponent(course.scheduleType || course.schedule_type) : ''

    wx.navigateTo({
      url: '/pages/studentCourseDetail/studentCourseDetail?id=' + id + '&scheduleType=' + st
    })
  }
})