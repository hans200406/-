const { get, post } = require('../../../utils/request')

Page({
  data: {
    rooms: [],
    buildings: [],
    loading: false,
    pageNum: 1,
    pageSize: 20,
    total: 0,
    showModal: false,
    editMode: false,
    formData: {
      id: null,
      roomName: '',
      roomNumber: '',
      buildingId: null,
      buildingName: '',
      floor: '',
      capacity: '',
      available: 1,
      status: 1
    }
  },

  onLoad() {
    this.loadBuildings()
    this.loadList()
  },

  onPullDownRefresh() {
    this.loadList().then(() => wx.stopPullDownRefresh())
  },

  loadBuildings() {
    get('/room/buildingList').then(res => {
      const data = res.data || []
      this.setData({ buildings: data })
    })
  },

  loadList() {
    this.setData({ loading: true })
    return get('/room/list', { pageNum: this.data.pageNum, pageSize: this.data.pageSize }).then(res => {
      const data = res.data || []
      this.setData({ rooms: data, total: res.total || data.length, loading: false })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  onAdd() {
    this.setData({
      showModal: true,
      editMode: false,
      formData: { id: null, roomName: '', roomNumber: '', buildingId: null, buildingName: '', floor: '', capacity: '', available: 1, status: 1 }
    })
  },

  onEdit(e) {
    const room = e.currentTarget.dataset.item
    this.setData({
      showModal: true,
      editMode: true,
      formData: { ...room }
    })
  },

  onDelete(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '确认删除',
      content: '确定要删除该实验室吗？',
      success: (res) => {
        if (res.confirm) {
          post('/room/delete/' + id).then(() => {
            wx.showToast({ title: '删除成功', icon: 'success' })
            this.loadList()
          })
        }
      }
    })
  },

  closeModal() {
    this.setData({ showModal: false })
  },

  onFormField(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ ['formData.' + field]: e.detail.value })
  },

  onBuildingChange(e) {
    const idx = parseInt(e.detail.value)
    const building = this.data.buildings[idx]
    this.setData({
      ['formData.buildingId']: building.id,
      ['formData.buildingName']: building.buildingName
    })
  },

  onSave() {
    const { formData, editMode } = this.data
    if (!formData.roomName) {
      wx.showToast({ title: '请输入实验室名称', icon: 'none' })
      return
    }
    const url = editMode ? '/room/update' : '/room/add'
    post(url, formData).then(() => {
      wx.showToast({ title: editMode ? '更新成功' : '新增成功', icon: 'success' })
      this.setData({ showModal: false })
      this.loadList()
    })
  },

  onToggleStatus(e) {
    const id = e.currentTarget.dataset.id
    post('/room/status/' + id).then(() => {
      wx.showToast({ title: '状态已切换', icon: 'success' })
      this.loadList()
    })
  }
})