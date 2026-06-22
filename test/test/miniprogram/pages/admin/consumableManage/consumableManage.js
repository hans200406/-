const { get, post } = require('../../../utils/request')

Page({
  data: {
    consumables: [],
    loading: false,
    pageNum: 1,
    pageSize: 20,
    total: 0,
    showModal: false,
    editMode: false,
    formData: {
      id: null,
      name: '',
      code: '',
      model: '',
      category: '',
      quantity: '',
      unit: '',
      warningThreshold: '',
      location: ''
    }
  },

  onLoad() {
    this.loadList()
  },

  onPullDownRefresh() {
    this.loadList().then(() => wx.stopPullDownRefresh())
  },

  loadList() {
    this.setData({ loading: true })
    return get('/consumable/listPage', { pageNum: this.data.pageNum, pageSize: this.data.pageSize }).then(res => {
      const data = res.data || res
      const records = data.records || data || []
      this.setData({ consumables: records, total: data.total || records.length, loading: false })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  onAdd() {
    this.setData({
      showModal: true,
      editMode: false,
      formData: { id: null, name: '', code: '', model: '', category: '', quantity: '', unit: '', warningThreshold: '', location: '' }
    })
  },

  onEdit(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      showModal: true,
      editMode: true,
      formData: {
        id: item.id,
        name: item.name || '',
        code: item.code || '',
        model: item.model || '',
        category: item.category || '',
        quantity: item.quantity || '',
        unit: item.unit || '',
        warningThreshold: item.warningThreshold || '',
        location: item.location || ''
      }
    })
  },

  onDelete(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '确认删除',
      content: '确定要删除该耗材吗？',
      success: (res) => {
        if (res.confirm) {
          get('/consumable/delete/' + id).then(() => {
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

  onSave() {
    const { formData, editMode } = this.data
    if (!formData.name) {
      wx.showToast({ title: '请输入耗材名称', icon: 'none' })
      return
    }
    const url = editMode ? '/consumable/update' : '/consumable/save'
    const payload = { ...formData }
    if (payload.quantity) payload.quantity = parseInt(payload.quantity)
    if (payload.warningThreshold) payload.warningThreshold = parseInt(payload.warningThreshold)
    post(url, payload).then(() => {
      wx.showToast({ title: editMode ? '更新成功' : '新增成功', icon: 'success' })
      this.setData({ showModal: false })
      this.loadList()
    })
  }
})