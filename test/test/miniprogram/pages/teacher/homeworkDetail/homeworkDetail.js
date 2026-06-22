const { get, post } = require('../../../utils/request')
const COLORS = ['#4A90E2', '#52c41a', '#fa8c16', '#7b68ee', '#eb2f96', '#13c2c2']

Page({
  data: {
    id: '', type: 'homework',
    detail: {}, students: [], submissions: [],
    loading: false, stat: { submitted: 0, unsubmitted: 0 },
    statusText: { submitted: '已提交', returned: '已打回', none: '未提交' }
  },

  onLoad(options) {
    this.setData({ id: options.id || '', type: options.type || 'homework' })
  },
  onShow() { if (this.data.id) this.loadDetail() },
  onPullDownRefresh() { this.loadDetail().then(() => wx.stopPullDownRefresh()) },

  loadDetail() {
    const { id, type } = this.data
    if (!id) return Promise.resolve()
    this.setData({ loading: true })

    // 加载详情
    const detailApi = type === 'homework'
      ? get('/courseActivity/homework/list', { scheduleId: 1 }) // 用 id 筛选
      : get('/courseActivity/exam/list', { scheduleId: 1 })

    return detailApi.then(res => {
      const list = Array.isArray(res.data) ? res.data : Array.isArray(res.data?.data) ? res.data.data : []
      const detail = list.find(item => String(item.id) === String(id)) || {}
      this.setData({ detail, loading: false })

      if (type === 'homework') {
        this.loadSubmissions(id)
      } else {
        this.loadStudents()
      }
    }).catch(() => this.setData({ loading: false }))
  },

  loadSubmissions(homeworkId) {
    get('/courseActivity/homework/submissions', { homeworkId: parseInt(homeworkId) }).then(res => {
      const data = Array.isArray(res.data) ? res.data : Array.isArray(res.data?.data) ? res.data.data : []
      const submissions = data.map((s, i) => ({
        ...s,
        _color: COLORS[i % COLORS.length],
        _avatar: (s.student_name || s.name || '?').substring(0, 1),
        _grade: s.grade || ''
      }))
      const submitted = submissions.filter(s => s.status === 'submitted').length
      this.setData({ submissions, stat: { submitted, unsubmitted: submissions.length - submitted } })
    }).catch(() => this.setData({ submissions: [] }))
  },

  loadStudents() {
    // 暂时显示空列表，后续可接入学生接口
    this.setData({ students: [] })
  },

  onGradeInput(e) {
    const idx = e.currentTarget.dataset.index
    const val = e.detail.value
    const submissions = [...this.data.submissions]
    submissions[idx]._grade = val
    this.setData({ submissions })
  },

  saveGrade(e) {
    const idx = e.currentTarget.dataset.index
    const sub = this.data.submissions[idx]
    const grade = parseFloat(sub._grade)
    if (isNaN(grade) || grade < 0 || grade > 100) {
      wx.showToast({ title: '分数应为0-100', icon: 'none' }); return
    }
    post('/courseActivity/homework/grade', {
      submissionId: sub.id,
      grade: grade
    }).then(() => { wx.showToast({ title: '评分成功' }); this.loadSubmissions(this.data.id) })
    .catch(() => wx.showToast({ title: '失败', icon: 'none' }))
  }
})
