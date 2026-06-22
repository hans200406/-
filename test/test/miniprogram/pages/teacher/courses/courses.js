const { get } = require('../../../utils/request')
const { getUserInfo } = require('../../../utils/storage')

// 卡片渐变色（与 PC 端一致）
const COVER_COLORS = [
  '#4a90d9', // 蓝色系（网页动画设计）
  '#e07a5f', // 橙红（23级版式设计）
  '#3d8bfd', // 蓝（Java程序设计）
  '#e8e8e8', // 浅灰（设计心理学）
  '#f5a623', // 橙黄（虚拟现实）
  '#7b68ee', // 紫（人工智能）
  '#2c3e50', // 深蓝（电子竞技）
  '#27ae60'  // 绿（其他）
]

Page({
  data: {
    courses: [],
    filteredCourses: [],
    keyword: '',
    loading: false,
    _loaded: false
  },

  onShow() {
    if (!this.data._loaded) {
      this.loadCourses()
      this.setData({ _loaded: true })
    }
  },

  onPullDownRefresh() {
    this.loadCourses().then(() => { wx.stopPullDownRefresh() })
  },

  loadCourses() {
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

      // 补充展示数据
      courses = courses.map((item, index) => {
        const name = item.courseName || item.name || ''
        return {
          ...item,
          courseName: name,
          coverColor: COVER_COLORS[index % COVER_COLORS.length],
          coverText: name ? name.substring(0, 2) : '课'
        }
      })

      this.setData({
        courses,
        filteredCourses: courses,
        loading: false
      })

      // 存入全局供详情页使用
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

  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    const course = e.currentTarget.dataset.course

    // 存入全局
    const app = getApp()
    app._currentCourse = course

    wx.navigateTo({
      url: '/pages/teacher/courseDetail/courseDetail?id=' + id
    })
  }
})