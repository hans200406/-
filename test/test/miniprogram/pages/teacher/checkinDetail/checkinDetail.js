const { get, post } = require('../../../utils/request')

const STATUS_MAP = {
  present: '已签到',
  late: '迟到',
  early_leave: '早退',
  absent: '旷课'
}

const TYPE_MAP = {
  qrcode: '二维码',
  code: '签到码',
  photo: '拍照',
  gesture: '手势'
}

const AVATAR_COLORS = [
  '#4A90E2', '#52c41a', '#fa8c16', '#7b68ee', '#eb2f96', '#13c2c2'
]

// 根据索引生成头像颜色
function getAvatarColor(index) {
  return AVATAR_COLORS[index % AVATAR_COLORS.length]
}

Page({
  data: {
    checkinId: '',
    detail: {},
    records: [],
    loading: false,
    stat: { present: 0, pending: 0, absent: 0, late: 0, early_leave: 0 },
    statusMap: STATUS_MAP,
    typeMap: TYPE_MAP,
    showPicker: false,
    pickerStudentId: null,
    statusOptions: [
      { value: 'present', label: '出勤' },
      { value: 'late', label: '迟到' },
      { value: 'early_leave', label: '早退' },
      { value: 'absent', label: '旷课' }
    ]
  },

  onLoad(options) {
    this.setData({ checkinId: options.checkinId || '' })
  },

  onShow() {
    if (this.data.checkinId) {
      this.loadDetail()
    }
  },

  onPullDownRefresh() {
    this.loadDetail().then(() => { wx.stopPullDownRefresh() })
  },

  loadDetail() {
    const { checkinId } = this.data
    if (!checkinId) return Promise.resolve()

    this.setData({ loading: true })

    return get('/courseActivity/checkin/records', { checkinId: parseInt(checkinId) }).then(res => {
      // request.js 已解包 res.data，所以 res 就是 { code, msg, data, detail }
      const data = res

      // detail 信息
      const detail = data.detail || {}
      // records 是学生列表（后台返回字段为 data）
      let records = Array.isArray(data.data) ? data.data : []

      // 处理每条记录：添加头像和颜色
      records = records.map((r, idx) => ({
        ...r,
        _color: getAvatarColor(idx),
        _avatar: (r.student_name || r.name || '?').substring(0, 1)
      }))

      // 统计各状态人数
      let stat = { present: 0, pending: 0, absent: 0, late: 0, early_leave: 0 }
      records.forEach(r => {
        if (r.status === 'present') stat.present++
        else if (r.status === 'late') stat.late++
        else if (r.status === 'early_leave') stat.early_leave++
        else if (r.status === 'absent') stat.absent++
        else stat.pending++
      })

      this.setData({ detail, records, loading: false, stat })
    }).catch(() => {
      this.setData({ records: [], loading: false })
    })
  },

  closeCheckin() {
    const { checkinId } = this.data
    wx.showModal({
      title: '确认关闭',
      content: '关闭后学生将无法再进行签到，确定关闭？',
      confirmColor: '#F5222D',
      success: (res) => {
        if (res.confirm) {
          post('/courseActivity/checkin/close', { checkinId: parseInt(checkinId) }).then(() => {
            wx.showToast({ title: '已关闭', icon: 'success' })
            this.loadDetail()
          }).catch(() => {
            wx.showToast({ title: '操作失败', icon: 'none' })
          })
        }
      }
    })
  },

  teacherSign(e) {
    const studentId = e.currentTarget.dataset.studentId
    const name = e.currentTarget.dataset.name
    const { checkinId } = this.data

    wx.showModal({
      title: '确认代签',
      content: `确认帮 ${name} 代签？`,
      success: (res) => {
        if (res.confirm) {
          post('/courseActivity/checkin/teacherSign', {
            checkinId: parseInt(checkinId),
            studentId: studentId
          }).then(() => {
            wx.showToast({ title: '代签成功', icon: 'success' })
            this.loadDetail()
          }).catch(() => {
            wx.showToast({ title: '代签失败', icon: 'none' })
          })
        }
      }
    })
  },

  showStatusPicker(e) {
    this.setData({
      showPicker: true,
      pickerStudentId: e.currentTarget.dataset.studentId
    })
  },

  hidePicker() {
    this.setData({ showPicker: false, pickerStudentId: null })
  },

  stopProp() {},

  doUpdateStatus(e) {
    const status = e.currentTarget.dataset.value
    const { checkinId, pickerStudentId } = this.data

    if (!pickerStudentId) return

    post('/courseActivity/checkin/updateStatus', {
      checkinId: parseInt(checkinId),
      studentId: pickerStudentId,
      status: status
    }).then(() => {
      wx.showToast({ title: '已更新', icon: 'success' })
      this.hidePicker()
      this.loadDetail()
    }).catch(() => {
      wx.showToast({ title: '更新失败', icon: 'none' })
    })
  }
})
