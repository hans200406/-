const { get, post } = require('../../../utils/request')

Page({
  data: {
    equipments: [],
    loading: false,
    pageNum: 1,
    pageSize: 20,
    total: 0,
    showModal: false,
    editMode: false,
    statusOptions: [
      { value: 0, label: '在库可用' },
      { value: 1, label: '在库待维修' },
      { value: 2, label: '在库已预约' },
      { value: 3, label: '借出' },
      { value: 4, label: '送修' },
      { value: 5, label: '报废' },
      { value: 6, label: '丢失' }
    ],
    formData: {
      id: null,
      name: '',
      assetNo: '',
      model: '',
      category: '',
      quantity: '',
      unit: '',
      location: '',
      responsiblePerson: '',
      status: 0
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
    return get('/equipment/listPage', { pageNum: this.data.pageNum, pageSize: this.data.pageSize }).then(res => {
      const data = res.data || res
      const records = data.records || data || []
      this.setData({ equipments: records, total: data.total || records.length, loading: false })
    }).catch(() => {
      this.setData({ loading: false })
    })
  },

  onAdd() {
    this.setData({
      showModal: true,
      editMode: false,
      formData: { id: null, name: '', assetNo: '', model: '', category: '', quantity: '', unit: '', location: '', responsiblePerson: '', status: 0 }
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
        assetNo: item.assetNo || '',
        model: item.model || '',
        category: item.category || '',
        quantity: item.quantity || '',
        unit: item.unit || '',
        location: item.location || '',
        responsiblePerson: item.responsiblePerson || '',
        status: item.status !== undefined ? item.status : 0
      }
    })
  },

  onDelete(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '确认删除',
      content: '确定要删除该设备吗？',
      success: (res) => {
        if (res.confirm) {
          get('/equipment/delete/' + id).then(() => {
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

  onStatusChange(e) {
    const idx = parseInt(e.detail.value)
    this.setData({ ['formData.status']: this.data.statusOptions[idx].value })
  },

  onSave() {
    const { formData, editMode } = this.data
    if (!formData.name) {
      wx.showToast({ title: '请输入设备名称', icon: 'none' })
      return
    }
    const url = editMode ? '/equipment/update' : '/equipment/save'
    const payload = { ...formData }
    if (payload.quantity) payload.quantity = parseInt(payload.quantity)
    post(url, payload).then(() => {
      wx.showToast({ title: editMode ? '更新成功' : '新增成功', icon: 'success' })
      this.setData({ showModal: false })
      this.loadList()
    })
  },

  getStatusLabel(status) {
    const opt = this.data.statusOptions.find(o => o.value === status)
    return opt ? opt.label : '未知'
  }
})