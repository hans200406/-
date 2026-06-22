const { get, post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    courses: [],
    students: [],
    showAddCourse: false,
    showAddStudent: false,
    currentCourse: null,
    newCourse: {
      courseName: '',
      classroom: '',
      startTime: '',
      endTime: '',
      date: '',
      description: ''
    },
    searchStudentNo: '',
    searchStudentResult: []
  },

  onLoad() {
    this.loadCourses()
  },

  loadCourses() {
    const userInfo = getUserInfo()
    get('/schedule/search', {
      teacherId: userInfo.id,
      pageNum: 1,
      pageSize: 50
    }).then(res => {
      const data = res.data || res
      this.setData({
        courses: data.list || data.records || data || []
      })
    }).catch(() => {})
  },

  openAddCourse() {
    this.setData({ showAddCourse: true })
  },

  closeAddCourse() {
    this.setData({ showAddCourse: false, newCourse: {
      courseName: '',
      classroom: '',
      startTime: '',
      endTime: '',
      date: '',
      description: ''
    }})
  },

  onCourseInput(e) {
    const field = e.currentTarget.dataset.field
    const value = e.detail.value
    const newCourse = { ...this.data.newCourse, [field]: value }
    this.setData({ newCourse })
  },

  submitCourse() {
    const { newCourse } = this.data
    const userInfo = getUserInfo()

    if (!newCourse.courseName || !newCourse.date) {
      wx.showToast({ title: '请填写必填项', icon: 'none' })
      return
    }

    post('/schedule/addCourse', {
      ...newCourse,
      teacherId: userInfo.id,
      teacherName: userInfo.name
    }).then(() => {
      wx.showToast({ title: '创建成功', icon: 'success' })
      this.closeAddCourse()
      this.loadCourses()
    }).catch(() => {
      wx.showToast({ title: '创建失败', icon: 'none' })
    })
  },

  viewStudents(e) {
    const course = e.currentTarget.dataset.course
    this.setData({ currentCourse: course, showAddStudent: true })
    this.loadCourseStudents(course.id)
  },

  loadCourseStudents(courseId) {
    const course = this.data.currentCourse
    const scheduleType = course ? (course.scheduleType || course.type || 'centralized') : 'centralized'
    get('/schedule/students', {
      scheduleId: courseId,
      scheduleType: scheduleType,
      pageNum: 1,
      pageSize: 200
    }).then(res => {
      const data = res.data || res
      const students = Array.isArray(data) ? data : (data.data || data.list || [])
      this.setData({ students })
    }).catch(() => {
      this.setData({ students: [] })
    })
  },

  closeAddStudent() {
    this.setData({ showAddStudent: false, currentCourse: null, students: [], searchStudentNo: '', searchStudentResult: [] })
  },

  onSearchStudent(e) {
    const value = e.detail.value
    this.setData({ searchStudentNo: value })
  },

  searchStudent() {
    if (!this.data.searchStudentNo) {
      wx.showToast({ title: '请输入学号或姓名', icon: 'none' })
      return
    }

    // 直接请求 /user/list，绕过 request.js 的格式校验
    const keyword = this.data.searchStudentNo.toLowerCase()
    wx.request({
      url: 'http://localhost:8090/user/list',
      method: 'GET',
      data: { roleId: 3 },
      success: (res) => {
        const allStudents = res.data || []
        // 按学号或姓名模糊匹配
        const filtered = allStudents.filter(s =>
          (s.no && s.no.toLowerCase().includes(keyword)) ||
          (s.name && s.name.includes(keyword))
        )
        // 过滤掉已添加的学生
        const existingIds = this.data.students.map(s => s.studentId || s.id)
        const available = filtered.filter(s => !existingIds.includes(s.id))
        this.setData({ searchStudentResult: available })
      },
      fail: () => {
        this.setData({ searchStudentResult: [] })
      }
    })
  },

  addStudent(e) {
    const student = e.currentTarget.dataset.student
    const { currentCourse, students } = this.data

    // 检查是否已添加
    const exists = students.some(s => s.studentId === student.id)
    if (exists) {
      wx.showToast({ title: '该学生已在课程中', icon: 'none' })
      return
    }

    const scheduleType = currentCourse.scheduleType || currentCourse.type || 'centralized'
    post('/schedule/addStudent', {
      scheduleId: currentCourse.id,
      studentId: student.id,
      scheduleType: scheduleType
    }).then(() => {
      wx.showToast({ title: '添加成功', icon: 'success' })
      this.setData({ searchStudentNo: '', searchStudentResult: [] })
      this.loadCourseStudents(currentCourse.id)
    }).catch((err) => {
      wx.showToast({ title: err.msg || '添加失败', icon: 'none' })
    })
  },

  removeStudent(e) {
    const idx = e.currentTarget.dataset.index
    const { currentCourse, students } = this.data
    const student = students[idx]

    wx.showModal({
      title: '确认移除',
      content: `确认移除 ${student.studentName || student.name}？`,
      success: (res) => {
        if (res.confirm) {
          const scheduleType = currentCourse.scheduleType || currentCourse.type || 'centralized'
          post('/schedule/removeStudent', {
            scheduleId: currentCourse.id,
            studentId: student.studentId || student.id,
            scheduleType: scheduleType
          }).then(() => {
            wx.showToast({ title: '移除成功', icon: 'success' })
            this.loadCourseStudents(currentCourse.id)
          }).catch(() => {
            wx.showToast({ title: '移除失败', icon: 'none' })
          })
        }
      }
    })
  },

  deleteCourse(e) {
    const { id, name } = e.currentTarget.dataset

    wx.showModal({
      title: '确认删除',
      content: `确认删除课程「${name}」？删除后无法恢复。`,
      confirmColor: '#F5222D',
      success: (res) => {
        if (res.confirm) {
          wx.request({
            url: 'http://localhost:8090/schedule/delete/' + id,
            method: 'POST',
            success: () => {
              wx.showToast({ title: '删除成功', icon: 'success' })
              this.loadCourses()
            },
            fail: () => {
              const courses = this.data.courses.filter(c => c.id !== id)
              this.setData({ courses })
              wx.showToast({ title: '已移除', icon: 'none' })
            }
          })
        }
      }
    })
  }
})
