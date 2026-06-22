const { get, post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    courses: [],
    currentCourse: null,
    students: [],
    loading: false,
    showGrade: false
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

    // 获取教师的课程列表
    get('/schedule/search', {
      teacherId: userInfo.id,
      pageNum: 1,
      pageSize: 50
    }).then(res => {
      const data = res.data || res
      this.setData({
        courses: data.list || data.records || data || [],
        loading: false
      })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  selectCourse(e) {
    const course = e.currentTarget.dataset.course
    this.setData({ 
      currentCourse: course,
      showGrade: true 
    })
    this.loadStudents(course.id)
  },

  loadStudents(courseId) {
    // 获取该课程的学生成绩列表
    get('/experimentScore/list', {
      scheduleId: courseId,
      pageNum: 1,
      pageSize: 100
    }).then(res => {
      const data = res.data || res
      this.setData({
        students: data.records || data || []
      })
    }).catch(() => {
      this.setData({ students: [] })
    })
  },

  closeGrade() {
    this.setData({ showGrade: false, currentCourse: null, students: [] })
  },

  // 输入成绩
  onScoreInput(e) {
    const index = e.currentTarget.dataset.index
    const value = e.detail.value
    const students = this.data.students
    students[index].score = value
    this.setData({ students })
  },

  // 输入评语
  onCommentInput(e) {
    const index = e.currentTarget.dataset.index
    const value = e.detail.value
    const students = this.data.students
    students[index].comment = value
    this.setData({ students })
  },

  // 保存单个成绩
  saveScore(e) {
    const index = e.currentTarget.dataset.index
    const student = this.data.students[index]
    const { currentCourse } = this.data

    if (!student.score) {
      wx.showToast({ title: '请输入成绩', icon: 'none' })
      return
    }

    const score = parseFloat(student.score)
    if (isNaN(score) || score < 0 || score > 100) {
      wx.showToast({ title: '成绩应为0-100', icon: 'none' })
      return
    }

    post('/experimentScore/save', {
      scheduleId: currentCourse.id,
      studentId: student.studentId || student.id,
      score: score,
      comment: student.comment || ''
    }).then(() => {
      wx.showToast({ title: '保存成功', icon: 'success' })
      this.loadStudents(currentCourse.id)
    }).catch(() => {
      wx.showToast({ title: '保存失败', icon: 'none' })
    })
  },

  // 批量保存
  saveAll() {
    const { students, currentCourse } = this.data
    const userInfo = getUserInfo()

    const validStudents = students.filter(s => s.score && !isNaN(parseFloat(s.score)))
    if (validStudents.length === 0) {
      wx.showToast({ title: '请先输入成绩', icon: 'none' })
      return
    }

    wx.showModal({
      title: '确认保存',
      content: `确认保存 ${validStudents.length} 名学生的成绩？`,
      success: (res) => {
        if (res.confirm) {
          // 逐个保存
          let savedCount = 0
          validStudents.forEach((student, i) => {
            post('/experimentScore/save', {
              scheduleId: currentCourse.id,
              studentId: student.studentId || student.id,
              score: parseFloat(student.score),
              comment: student.comment || ''
            }).then(() => {
              savedCount++
              if (savedCount === validStudents.length) {
                wx.showToast({ title: '全部保存成功', icon: 'success' })
                this.loadStudents(currentCourse.id)
              }
            }).catch(() => {
              wx.showToast({ title: '部分保存失败', icon: 'none' })
            })
          })
        }
      }
    })
  }
})
