Component({
  properties: {
    pageKey: {
      type: String,
      value: ''
    },
    size: {
      type: String,
      value: '64rpx'
    }
  },

  data: {
    x: 520,
    y: 80,
    startX: 0,
    startY: 0,
    dragging: false
  },

  lifetimes: {
    attached() {
      this.loadPosition()
    }
  },

  methods: {
    loadPosition() {
      const key = 'floatBtnPos_' + (this.properties.pageKey || 'default')
      const saved = wx.getStorageSync(key)
      if (saved) {
        this.setData({ x: saved.x || 520, y: saved.y || 80 })
      } else {
        // 默认右上角
        try {
          const sysInfo = wx.getWindowInfo()
          this.setData({ x: sysInfo.windowWidth - 50, y: 20 })
        } catch (e) {}
      }
    },

    savePosition(x, y) {
      const key = 'floatBtnPos_' + (this.properties.pageKey || 'default')
      wx.setStorageSync(key, { x, y })
    },

    onTouchStart(e) {
      const touch = e.touches[0]
      this.setData({
        startX: touch.clientX - this.data.x,
        startY: touch.clientY - this.data.y,
        dragging: true
      })
    },

    onTouchMove(e) {
      if (!this.data.dragging) return
      e.preventDefault && e.preventDefault()
      const touch = e.touches[0]
      let newX = touch.clientX - this.data.startX
      let newY = touch.clientY - this.data.startY

      // 限制在屏幕内
      let maxX, maxY
      try {
        const sysInfo = wx.getWindowInfo()
        maxX = sysInfo.windowWidth
        maxY = sysInfo.windowHeight
      } catch (e) {
        maxX = 375
        maxY = 667
      }

      const btnSize = 64
      newX = Math.max(0, Math.min(newX, maxX - btnSize))
      newY = Math.max(0, Math.min(newY, maxY - btnSize))

      this.setData({ x: newX, y: newY })
    },

    onTouchEnd() {
      if (this.data.dragging) {
        this.setData({ dragging: false })
        this.savePosition(this.data.x, this.data.y)
      }
    },

    onTap() {
      this.triggerEvent('tap')
    }
  }
})
