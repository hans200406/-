const { post } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    scheduleId: '',
    scheduleType: '',
    type: 'homework',
    title: '',
    content: '',
    // 作业字段
    deadline: '',
    allowLateSubmission: false,
    // 考试字段
    examDate: '',
    duration: '',
    publishing: false
  },

  onLoad(options) {
    this.setData({
      scheduleId: options.scheduleId || '',
      scheduleType: decodeURIComponent(options.scheduleType || 'centralized')
    })
  },

  switchType(e) {
    this.setData({ type: e.currentTarget.dataset.type })
  },

  onTitleInput(e) {
    this.setData({ title: e.detail.value })
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },

  onDeadlineChange(e) {
    this.setData({ deadline: e.detail.value })
  },

  onLateChange(e) {
    this.setData({ allowLateSubmission: e.detail.value })
  },

  onExamDateChange(e) {
    this.setData({ examDate: e.detail.value })
  },

  onDurationInput(e) {
    this.setData({ duration: e.detail.value })
  },

  publish() {
    const { scheduleId, type, title, content, publishing } = this.data
    if (publishing) return

    if (!title.trim()) {
      wx.showToast({ title: '请输入标题', icon: 'none' })
      return
    }

    if (!scheduleId) {
      wx.showToast({ title: '课程信息缺失', icon: 'none' })
      return
    }

    const userInfo = getUserInfo()
    if (!userInfo) return

    this.setData({ publishing: true })

    const baseParams = {
      scheduleId: parseInt(scheduleId),
      scheduleType: this.data.scheduleType,
      teacherId: userInfo.id,
      title: title.trim(),
      content: content.trim()
    }

    let api, params

    if (type === 'homework') {
      api = '/courseActivity/homework/create'
      params = {
        ...baseParams,
        deadline: this.data.deadline || null,
        allowLateSubmission: this.data.allowLateSubmission
      }
    } else {
      api = '/courseActivity/exam/create'
      params = {
        ...baseParams,
        examDate: this.data.examDate || null,
        duration: this.data.duration ? parseInt(this.data.duration) : null
      }
    }

    post(api, params).then(() => {
      wx.showToast({ title: '发布成功', icon: 'success' })
      setTimeout(() => { wx.navigateBack() }, 1500)
    }).catch(() => {
      wx.showToast({ title: '发布失败', icon: 'none' })
      this.setData({ publishing: false })
    })
  }
})
