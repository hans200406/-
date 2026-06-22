const { get, post } = require('../../utils/request')
const { getUserInfo } = require('../../utils/storage')

const COVER_COLORS = [
  'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
]

Page({
  data: {
    courseId: null,
    scheduleType: '',
    course: {},
    activeTab: 'checkin',
    // 签到
    checkinList: [],
    checkinLoading: false,
    checkinStatusMap: {},
    // 作业
    homeworkList: [],
    homeworkLoading: false,
    submissionInfoMap: {},
    // 考试
    examList: [],
    examLoading: false,
    // 讨论
    discussionList: [],
    discussionLoading: false,
    // 学生列表
    students: [],
    loading: false,
    coverColor: '',
    coverText: ''
  },

  onLoad(options) {
    const id = options.id
    const scheduleType = decodeURIComponent(options.scheduleType || '')
    if (!id) {
      wx.showToast({ title: '参数错误', icon: 'none' })
      return
    }
    this.setData({
      courseId: id,
      scheduleType: scheduleType || (options.type || 'centralized'),
      coverColor: COVER_COLORS[id % COVER_COLORS.length]
    })

    // 从 experiment.js 传入的课程数据作为初始显示（使用专用变量，避免与教师端串数据）
    const app = getApp()
    const studentCourse = app._studentCourse
    if (studentCourse && String(studentCourse.id) === String(id)) {
      this.setData({
        course: studentCourse,
        coverText: (studentCourse.courseName || '').substring(0, 2) || '课'
      })
    }

    // 从后端加载完整课程详情（权威数据源，使用 type=schedule 让后端自动检测）
    // 先确认 scheduleType，再在 loadCourseDetail 回调中加载其他数据
    this.loadCourseDetail()
  },

  loadCourseDetail() {
    const { courseId, scheduleType } = this.data
    if (!courseId) return
    // 使用实际 scheduleType，避免后端自动检测返回错误课程
    get('/schedule/courseDetail', {
      type: scheduleType || 'schedule',
      scheduleId: parseInt(courseId)
    }).then(res => {
      const data = res.data || res
      const course = data && data.id ? data : null
      if (course) {
        // 后端返回 snake_case，映射为 camelCase 供前端使用
        const confirmedType = course.scheduleType || course.schedule_type || this.data.scheduleType
        this.setData({
          course: {
            ...course,
            courseName: course.courseName || course.course_name || course.name || '',
            teacherName: course.teacherName || course.teacher_name || '',
            className: course.className || course.class_name || '',
            semesterName: course.semesterName || course.semester_name || '',
            roomNumber: course.roomNumber || course.room_number || '',
            scheduleType: confirmedType
          },
          scheduleType: confirmedType,
          coverText: ((course.courseName || course.course_name || course.name) || '').substring(0, 2) || '课'
        })
        // scheduleType 确认后，加载学生、签到、作业、考试、讨论数据
        this.loadStudents()
        this.loadCheckinList()
        this.loadHomeworkList()
        this.loadExamList()
        this.loadDiscussionList()
      } else {
        console.error('[studentCourseDetail] 课程详情为空, courseId:', courseId)
      }
    }).catch((err) => {
      console.error('[studentCourseDetail] 加载课程详情失败:', err)
    })
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
    switch (tab) {
      case 'checkin': this.loadCheckinList(); break
      case 'homework': this.loadHomeworkList(); break
      case 'exam': this.loadExamList(); break
      case 'discussion': this.loadDiscussionList(); break
    }
  },

  // ==================== 签到 ====================
  loadCheckinList() {
    const { courseId, scheduleType } = this.data
    if (!courseId) return
    this.setData({ checkinLoading: true })
    get('/courseActivity/checkin/list', { scheduleId: parseInt(courseId), scheduleType }).then(res => {
      const list = Array.isArray(res.data) ? res.data : Array.isArray(res) ? res : []
      this.setData({ checkinList: list, checkinLoading: false })
      this.loadCheckinStatuses(list)
    }).catch(() => { this.setData({ checkinList: [], checkinLoading: false }) })
  },

  loadCheckinStatuses(list) {
    const userInfo = getUserInfo()
    if (!userInfo || !list.length) return
    list.forEach(item => {
      get('/courseActivity/checkin/studentStatus', { checkinId: item.id, studentId: userInfo.id }).then(res => {
        if (res.data && res.data.checkedIn) {
          this.setData({ ['checkinStatusMap.' + item.id]: res.data.record.status || 'present' })
        }
      }).catch(() => {})
    })
  },

  goToCheckin(e) {
    const id = e.currentTarget.dataset.id
    const item = this.data.checkinList.find(c => c.id == id)
    if (!item || item.is_ended) return
    wx.navigateTo({ url: '/pages/student/checkin/checkin?checkinId=' + id })
  },

  // ==================== 作业 ====================
  loadHomeworkList() {
    const { courseId, scheduleType } = this.data
    if (!courseId) return
    this.setData({ homeworkLoading: true })
    get('/courseActivity/homework/list', { scheduleId: parseInt(courseId), scheduleType }).then(res => {
      const list = Array.isArray(res.data) ? res.data : Array.isArray(res) ? res : []
      this.setData({ homeworkList: list, homeworkLoading: false })
      this.loadHomeworkStatuses(list)
    }).catch(() => { this.setData({ homeworkList: [], homeworkLoading: false }) })
  },

  loadHomeworkStatuses(list) {
    const userInfo = getUserInfo()
    if (!userInfo || !list.length) return
    list.forEach(hw => {
      get('/courseActivity/homework/mySubmission', { homeworkId: hw.id, studentId: userInfo.id }).then(res => {
        if (res.submitted) {
          this.setData({ ['submissionInfoMap.' + hw.id]: res.submission })
        }
      }).catch(() => {})
    })
  },

  // ==================== 考试 ====================
  loadExamList() {
    const { courseId, scheduleType } = this.data
    if (!courseId) return
    this.setData({ examLoading: true })
    get('/courseActivity/exam/list', { scheduleId: parseInt(courseId), scheduleType }).then(res => {
      const list = Array.isArray(res.data) ? res.data : Array.isArray(res) ? res : []
      this.setData({ examList: list, examLoading: false })
    }).catch(() => { this.setData({ examList: [], examLoading: false }) })
  },

  // ==================== 讨论 ====================
  loadDiscussionList() {
    const { courseId, scheduleType } = this.data
    if (!courseId) return
    this.setData({ discussionLoading: true })
    get('/courseActivity/discussion/list', { scheduleId: parseInt(courseId), scheduleType }).then(res => {
      const list = Array.isArray(res.data) ? res.data : Array.isArray(res) ? res : []
      this.setData({ discussionList: list, discussionLoading: false })
    }).catch(() => { this.setData({ discussionList: [], discussionLoading: false }) })
  },

  // ==================== 学生列表 ====================
  loadStudents() {
    this.setData({ loading: true })
    const { courseId, scheduleType } = this.data
    get('/schedule/students', { scheduleId: parseInt(courseId), scheduleType: scheduleType || 'centralized' }).then(res => {
      const data = res.data || res
      this.setData({ students: Array.isArray(data) ? data : (data.data || []), loading: false })
    }).catch(() => { this.setData({ students: [], loading: false }) })
  }
})
