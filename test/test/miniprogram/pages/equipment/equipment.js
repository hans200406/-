const { get, post } = require('../../utils/request')
const { getUserInfo } = require('../../utils/storage')

Page({
  data: {
    equipments: [],
    keyword: '',
    showModal: false,
    selectedEquipment: null,
    formData: {
      purpose: '',
      returnDate: '',
      remark: ''
    }
  },

  onLoad() {
    this.loadEquipments()
  },

  onKeywordInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  handleSearch() {
    this.loadEquipments()
  },

  loadEquipments() {
    get('/equipmentBorrow/availableEquipment', {
      name: this.data.keyword || undefined
    })
      .then(res => {
        const data = res.data || res
        this.setData({
          equipments: data
        })
      })
  },

  showBorrowModal(e) {
    const equipment = e.currentTarget.dataset.item
    this.setData({
      selectedEquipment: equipment,
      showModal: true,
      formData: {
        purpose: '',
        returnDate: '',
        remark: ''
      }
    })
  },

  closeModal() {
    this.setData({ showModal: false })
  },

  stopPropagation() {},

  onPurposeInput(e) {
    this.setData({ 'formData.purpose': e.detail.value })
  },

  onReturnDateChange(e) {
    this.setData({ 'formData.returnDate': e.detail.value })
  },

  onRemarkInput(e) {
    this.setData({ 'formData.remark': e.detail.value })
  },

  submitBorrow() {
    const userInfo = getUserInfo()
    const { purpose, returnDate, remark } = this.data.formData
    const { selectedEquipment } = this.data

    if (!purpose || !returnDate) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' })
      return
    }

    const data = {
      applicantId: userInfo.id,
      applicantName: userInfo.name,
      applicantPhone: userInfo.phone,
      purpose,
      expectedReturnTime: returnDate,
      remark,
      equipmentList: [{
        equipmentId: selectedEquipment.id,
        equipmentName: selectedEquipment.name,
        model: selectedEquipment.model,
        quantity: 1
      }]
    }

    post('/equipmentBorrow/apply', data)
      .then(() => {
        wx.showToast({ title: '借用申请已提交', icon: 'success' })
        this.closeModal()
      })
      .catch(() => {
        wx.showToast({ title: '提交失败', icon: 'none' })
      })
  }
})