const { get, post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    tasks: [],
    courses: [],
    courseNames: [],
    selectedCourseName: '',
    showAddTask: false,
    showScore: false,
    currentTask: null,
    currentCourse: null,
    newTask: {
      title: '',
      description: '',
      deadline: '',
      courseId: '',
      type: 'experiment'
    },
    scores: [],
    taskTypes: [
      { value: 'experiment', label: '实验任务' },
      { value: 'study', label: '学习任务' }
    ]
  },

  onLoad() {
    this.loadTasks()
    this.loadCourses()
  },

  loadTasks() {
    const userInfo = getUserInfo()
    get('/task/list', {
      teacherId: userInfo.id,
      pageNum: 1,
      pageSize: 50
    }).then(res => {
      const data = res.data || res
      this.setData({
        tasks: data.records || data || []
      })
    }).catch(() => {})
  },

  loadCourses() {
    const userInfo = getUserInfo()
    get('/schedule/search', {
      teacherId: userInfo.id,
      pageNum: 1,
      pageSize: 50
    }).then(res => {
      const data = res.data || res
      const courses = data.list || data.records || data || []
      const courseNames = courses.map(c => c.courseName || c.name || '-')
      this.setData({
        courses: courses,
        courseNames: courseNames
      })
    }).catch(() => {})
  },

  onCourseSelect(e) {
    const index = e.detail.value
    const course = this.data.courses[index]
    this.setData({
      newTask: { ...this.data.newTask, courseId: course.id },
      selectedCourseName: course.courseName || course.name || '-'
    })
  },

  openAddTask() {
    this.setData({ showAddTask: true })
  },

  closeAddTask() {
    this.setData({ 
      showAddTask: false, 
      selectedCourseName: '',
      newTask: {
        title: '',
        description: '',
        deadline: '',
        courseId: '',
        type: 'experiment'
      }
    })
  },

  onTaskInput(e) {
    const field = e.currentTarget.dataset.field
    const value = e.detail.value
    const newTask = { ...this.data.newTask, [field]: value }
    this.setData({ newTask })
  },

  submitTask() {
    const { newTask } = this.data
    const userInfo = getUserInfo()

    if (!newTask.title || !newTask.courseId) {
      wx.showToast({ title: '请填写必填项', icon: 'none' })
      return
    }

    post('/task/add', {
      ...newTask,
      teacherId: userInfo.id,
      teacherName: userInfo.name
    }).then(() => {
      wx.showToast({ title: '发布成功', icon: 'success' })
      this.closeAddTask()
      this.loadTasks()
    }).catch(() => {
      wx.showToast({ title: '发布失败', icon: 'none' })
    })
  },

  viewScores(e) {
    const task = e.currentTarget.dataset.task
    this.setData({ currentTask: task, showScore: true })
    this.loadTaskScores(task.id)
  },

  loadTaskScores(taskId) {
    get('/task/scores', {
      taskId: taskId,
      pageNum: 1,
      pageSize: 100
    }).then(res => {
      const data = res.data || res
      this.setData({
        scores: data.records || data || []
      })
    }).catch(() => {
      this.setData({ scores: [] })
    })
  },

  closeScore() {
    this.setData({ showScore: false, currentTask: null, scores: [] })
  },

  onScoreInput(e) {
    const index = e.currentTarget.dataset.index
    const value = e.detail.value
    const scores = [...this.data.scores]
    scores[index].score = value
    this.setData({ scores })
  },

  saveScore(e) {
    const index = e.currentTarget.dataset.index
    const score = this.data.scores[index]
    const { currentTask } = this.data

    if (!score.score) {
      wx.showToast({ title: '请输入成绩', icon: 'none' })
      return
    }

    const scoreValue = parseFloat(score.score)
    if (isNaN(scoreValue) || scoreValue < 0 || scoreValue > 100) {
      wx.showToast({ title: '成绩应为0-100', icon: 'none' })
      return
    }

    post('/task/saveScore', {
      taskId: currentTask.id,
      studentId: score.studentId || score.id,
      score: scoreValue,
      comment: score.comment || ''
    }).then(() => {
      wx.showToast({ title: '保存成功', icon: 'success' })
      this.loadTaskScores(currentTask.id)
    }).catch(() => {
      wx.showToast({ title: '保存失败', icon: 'none' })
    })
  }
})