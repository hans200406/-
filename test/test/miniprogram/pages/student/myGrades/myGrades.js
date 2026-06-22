const { get } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

Page({
  data: {
    grades: [],
    loading: false,
    _loaded: false
  },

  onShow() {
    if (!this.data._loaded) {
      this.loadMyGrades()
      this.setData({ _loaded: true })
    }
  },

  onPullDownRefresh() {
    this.loadMyGrades().then(() => { wx.stopPullDownRefresh() })
  },

  loadMyGrades() {
    const userInfo = getUserInfo()
    if (!userInfo) return Promise.resolve()

    this.setData({ loading: true })

    return get('/grade/myGrades', {
      studentId: userInfo.id
    }).then(res => {
      // request.js 已 unwrap，res = { code, msg, data }
      const list = res.data || []
      const grades = list.map(item => {
        const score = item.totalScore != null ? parseFloat(item.totalScore) : null
        return {
          ...item,
          scoreDisplay: score != null ? score.toFixed(1) : '-',
          hasScore: score != null
        }
      })
      this.setData({ grades, loading: false })
    }).catch(() => {
      this.setData({ grades: [], loading: false })
    })
  }
})