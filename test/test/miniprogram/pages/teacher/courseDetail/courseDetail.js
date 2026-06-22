const { get, post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    tabs: [
      { key: 'task', name: '任务' },
      { key: 'chapter', name: '章节' },
      { key: 'more', name: '更多' }
    ],
    activeTab: 'task',
    course: null,

    // ===== Tab: 任务（功能入口导航，无需数据） =====

    // ===== Tab: 章节 =====
    students: [],
    studentsLoading: false,
    showStudentSearch: false,
    searchKeyword: '',
    searchResults: [],

    // ===== Tab: 更多 - 签到 =====
    checkinList: [],

    // ===== Tab: 更多 - 成绩 =====
    gradeStudents: [],
    gradeLoading: false,
    gradeSaving: false,
    gradePublishing: false,
    publishStatus: 'draft',  // draft | published
    weightRegular: '33.33',
    weightExam: '33.33',
    weightExperiment: '33.34',
    weightSum: '100.00'
  },

  onLoad() {
    const app = getApp()
    const course = app._currentCourse || null
    if (course) {
      console.log('[courseDetail] 课程数据:', JSON.stringify({ id: course.id, name: course.courseName || course.name, type: course.scheduleType || course.type }))
      this.setData({ course })
      this.loadAllData(course)
    }
  },

  // 加载所有Tab的初始数据
  loadAllData(course) {
    this.loadStudents(course.id)
    this.loadCheckinList(course.id)
    this.loadGradeConfig(course.id)
    this.loadGradeStudents(course.id)
  },

  // ========== Tab 切换 ==========
  switchTab(e) {
    this.setData({ activeTab: e.currentTarget.dataset.key })
  },

  stopPropagation() {},

  // ================================================================
  //  Tab: 任务（功能入口导航）
  // ================================================================

  goToPublishCheckin() {
    const { course } = this.data
    if (!course) return
    const scheduleType = course.scheduleType || course.type || 'centralized'
    console.log('[courseDetail] 跳转签到列表, scheduleId:', course.id, 'scheduleType:', scheduleType)
    wx.navigateTo({
      url: '/pages/teacher/checkinList/checkinList?scheduleId=' + course.id + '&scheduleType=' + encodeURIComponent(scheduleType)
    })
  },

  goToPublishDiscussion() {
    const { course } = this.data
    if (!course) return
    const scheduleType = course.scheduleType || course.type || 'centralized'
    wx.navigateTo({
      url: '/pages/teacher/discussionList/discussionList?scheduleId=' + course.id + '&scheduleType=' + encodeURIComponent(scheduleType)
    })
  },

  goToPublishHomework() {
    const { course } = this.data
    if (!course) return
    const scheduleType = course.scheduleType || course.type || 'centralized'
    wx.navigateTo({
      url: '/pages/teacher/homeworkList/homeworkList?scheduleId=' + course.id + '&scheduleType=' + encodeURIComponent(scheduleType)
    })
  },

  // ================================================================
  //  Tab: 章节（整合自 course.js）
  // ================================================================

  loadStudents(scheduleId) {
    this.setData({ studentsLoading: true })

    const { course } = this.data
    const scheduleType = course ? (course.scheduleType || course.type || 'centralized') : 'centralized'

    get('/schedule/students', {
      scheduleId: scheduleId,
      scheduleType: scheduleType,
      pageNum: 1,
      pageSize: 200
    }).then(res => {
      const data = res.data || res
      let students = Array.isArray(data) ? data : (data.data || data.list || data.records || [])
      this.setData({ students, studentsLoading: false })
    }).catch(() => {
      this.setData({ students: [], studentsLoading: false })
    })
  },

  openStudentSearch() {
    this.setData({ showStudentSearch: true, searchKeyword: '', searchResults: [] })
  },

  closeStudentSearch() {
    this.setData({ showStudentSearch: false, searchKeyword: '', searchResults: [] })
  },

  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value })
  },

  doSearchStudent() {
    const keyword = (this.data.searchKeyword || '').trim()
    if (!keyword) {
      wx.showToast({ title: '请输入搜索内容', icon: 'none' })
      return
    }

    const { course } = this.data
    const lowerKeyword = keyword.toLowerCase()

    // 调用 /user/list 搜索学生
    wx.request({
      url: 'http://localhost:8090/user/list',
      method: 'GET',
      data: { roleId: 3 },
      success: (res) => {
        const allStudents = res.data || []
        const filtered = allStudents.filter(s =>
          (s.no && s.no.toLowerCase().includes(lowerKeyword)) ||
          (s.name && s.name.includes(keyword))
        )
        // 过滤掉已在课程中的学生
        const existingIds = new Set(this.data.students.map(s => s.studentId || s.id))
        const available = filtered.filter(s => !existingIds.has(s.id))
        this.setData({ searchResults: available })
      },
      fail: () => {
        this.setData({ searchResults: [] })
      }
    })
  },

  addStudent(e) {
    const student = e.currentTarget.dataset.student
    const { course, students } = this.data

    // 检查重复
    const exists = students.some(s => (s.studentId || s.id) === student.id)
    if (exists) {
      wx.showToast({ title: '该学生已在课程中', icon: 'none' })
      return
    }

    const scheduleType = course.scheduleType || course.type || 'centralized'
    post('/schedule/addStudent', {
      scheduleId: course.id,
      studentId: student.id,
      scheduleType: scheduleType
    }).then(() => {
      wx.showToast({ title: '添加成功', icon: 'success' })
      this.setData({ searchResults: [] })
      this.loadStudents(course.id)
    }).catch((err) => {
      wx.showToast({ title: err.msg || '添加失败', icon: 'none' })
    })
  },

  removeStudent(e) {
    const idx = e.currentTarget.dataset.index
    const { course, students } = this.data
    const student = students[idx]

    wx.showModal({
      title: '确认移除',
      content: `确认移除 ${student.studentName || student.name || '该学生'}？`,
      success: (res) => {
        if (res.confirm) {
          const scheduleType = course.scheduleType || course.type || 'centralized'
          post('/schedule/removeStudent', {
            scheduleId: course.id,
            studentId: student.studentId || student.id,
            scheduleType: scheduleType
          }).then(() => {
            wx.showToast({ title: '移除成功', icon: 'success' })
            this.loadStudents(course.id)
          }).catch(() => {
            wx.showToast({ title: '移除失败', icon: 'none' })
          })
        }
      }
    })
  },

  // ================================================================
  //  Tab: 更多 - 签到管理（整合自 checkin.js）
  // ================================================================

  loadCheckinList(courseId) {
    const { course } = this.data
    const scheduleType = course ? (course.scheduleType || course.type || 'centralized') : 'centralized'
    get('/courseActivity/checkin/list', {
      scheduleId: parseInt(courseId),
      scheduleType: scheduleType
    }).then(res => {
      const list = Array.isArray(res.data) ? res.data : []
      this.setData({ checkinList: list })
    }).catch(() => {
      this.setData({ checkinList: [] })
    })
  },

  goToCheckinList() {
    const { course } = this.data
    if (!course) return
    const scheduleType = course.scheduleType || course.type || 'centralized'
    wx.navigateTo({
      url: '/pages/teacher/checkinList/checkinList?scheduleId=' + course.id + '&scheduleType=' + encodeURIComponent(scheduleType)
    })
  },

  // ================================================================
  //  Tab: 更多 - 成绩录入（使用新 /grade/* 接口）
  // ================================================================

  loadGradeConfig(scheduleId) {
    const course = this.data.course || {}
    const st = course.scheduleType || course.type || 'centralized'
    get('/grade/config', { scheduleId: scheduleId, scheduleType: st }).then(res => {
      const data = res.data || res
      if (data && data.id) {
        const wr = data.regularWeight != null ? String(data.regularWeight) : '33.33'
        const we = data.examWeight != null ? String(data.examWeight) : '33.33'
        const wt = data.experimentWeight != null ? String(data.experimentWeight) : '33.34'
        const sum = (parseFloat(wr) + parseFloat(we) + parseFloat(wt)).toFixed(2)
        this.setData({
          weightRegular: wr,
          weightExam: we,
          weightExperiment: wt,
          weightSum: sum,
          publishStatus: data.status || 'draft'
        })
      }
    }).catch(() => {})
  },

  saveConfig() {
    const { course, weightRegular, weightExam, weightExperiment } = this.data
    const r = parseFloat(weightRegular) || 0
    const e = parseFloat(weightExam) || 0
    const t = parseFloat(weightExperiment) || 0
    const sum = r + e + t

    if (Math.abs(sum - 100) > 0.01) {
      wx.showToast({ title: '权重合计须为100%', icon: 'none' })
      return
    }

    post('/grade/config/save', {
      scheduleId: course.id,
      scheduleType: course.scheduleType || course.type || 'centralized',
      regularWeight: r,
      examWeight: e,
      experimentWeight: t
    }).then(() => {
      wx.showToast({ title: '保存成功', icon: 'success' })
    }).catch(() => {
      wx.showToast({ title: '保存失败', icon: 'none' })
    })
  },

  onWeightInput(e) {
    const field = e.currentTarget.dataset.field
    const value = e.detail.value
    let obj = {}
    obj['weight' + field.charAt(0).toUpperCase() + field.slice(1)] = value

    const r = field === 'regular' ? (parseFloat(value) || 0) : parseFloat(this.data.weightRegular) || 0
    const ex = field === 'exam' ? (parseFloat(value) || 0) : parseFloat(this.data.weightExam) || 0
    const et = field === 'experiment' ? (parseFloat(value) || 0) : parseFloat(this.data.weightExperiment) || 0

    obj.weightSum = (r + ex + et).toFixed(2)
    this.setData(obj)
  },

  loadGradeStudents(scheduleId) {
    this.setData({ gradeLoading: true })
    const course = this.data.course || {}
    const st = course.scheduleType || course.type || 'centralized'
    get('/grade/students', { scheduleId: scheduleId, scheduleType: st }).then(res => {
      const data = res.data || res
      this.setData({
        gradeStudents: data.data || data.list || data.records || data || [],
        gradeLoading: false
      })
    }).catch(() => {
      this.setData({ gradeStudents: [], gradeLoading: false })
    })
  },

  onGradeInput(e) {
    const index = e.currentTarget.dataset.index
    const field = e.currentTarget.dataset.field
    const value = e.detail.value

    // 实时计算总分
    const wr = parseFloat(this.data.weightRegular) || 0
    const we = parseFloat(this.data.weightExam) || 0
    const wt = parseFloat(this.data.weightExperiment) || 0

    const gradeStudents = this.data.gradeStudents
    const student = gradeStudents[index]

    // 根据当前输入更新对应字段
    let rs = parseFloat(student.regularScore) || 0
    let es = parseFloat(student.examScore) || 0
    let ts = parseFloat(student.experimentScore) || 0

    if (field === 'regularScore') rs = parseFloat(value) || 0
    if (field === 'examScore') es = parseFloat(value) || 0
    if (field === 'experimentScore') ts = parseFloat(value) || 0

    const totalScore = ((rs * wr + es * we + ts * wt) / 100).toFixed(1)

    // 使用路径方式更新，确保视图层能感知变化
    this.setData({
      [`gradeStudents[${index}].${field}`]: value,
      [`gradeStudents[${index}].totalScore`]: totalScore
    })
  },

  saveAllGrades() {
    const { gradeStudents, course, gradeSaving } = this.data
    if (gradeSaving) return

    const validStudents = gradeStudents.filter(s =>
      s.regularScore || s.examScore || s.experimentScore
    )
    if (validStudents.length === 0) {
      wx.showToast({ title: '请先输入至少一项成绩', icon: 'none' })
      return
    }

    wx.showModal({
      title: '确认保存',
      content: `确认保存 ${validStudents.length} 名学生的成绩？`,
      success: (res) => {
        if (res.confirm) {
          this.setData({ gradeSaving: true })
          post('/grade/save', {
            scheduleId: course.id,
            scheduleType: course.scheduleType || course.type || 'centralized',
            grades: validStudents.map(s => ({
              studentId: s.studentId || s.id,
              regularScore: parseFloat(s.regularScore) || 0,
              examScore: parseFloat(s.examScore) || 0,
              experimentScore: parseFloat(s.experimentScore) || 0
            }))
          }).then(() => {
            wx.showToast({ title: '保存成功', icon: 'success' })
            this.setData({ gradeSaving: false })
            // 不重新加载，保留本地 totalScore；但刷新一下以获取后端计算的精确值
            this.loadGradeStudents(course.id)
          }).catch(() => {
            wx.showToast({ title: '保存失败', icon: 'none' })
            this.setData({ gradeSaving: false })
          })
        }
      }
    })
  },

  publishGrades() {
    const { course, gradePublishing } = this.data
    if (gradePublishing) return

    wx.showModal({
      title: '发布成绩',
      content: '发布后学生将能看到成绩，确认发布？',
      success: (res) => {
        if (res.confirm) {
          this.setData({ gradePublishing: true })
          post('/grade/publish', {
            scheduleId: course.id,
            scheduleType: course.scheduleType || course.type || 'centralized'
          }).then(() => {
            wx.showToast({ title: '发布成功', icon: 'success' })
            this.setData({ gradePublishing: false, publishStatus: 'published' })
          }).catch(() => {
            wx.showToast({ title: '发布失败', icon: 'none' })
            this.setData({ gradePublishing: false })
          })
        }
      }
    })
  }
})
