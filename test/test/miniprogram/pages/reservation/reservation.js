const { get, post } = require('../../utils/request')
const { getUserInfo } = require('../../utils/storage')
const { getStatusText, getStatusIcon, formatDate, getWeekdayText } = require('../../utils/common')

Page({
  data: {
    // 当前服务类型: lab(实验室预约), equipment(设备借用), consumable(耗材申请), 为空时显示服务选择卡片
    currentService: '',
    activeTab: 'rooms',
    rooms: [],
    myReservations: [],
    showModal: false,
    selectedRoom: null,
    formData: {
      projectName: '',
      projectCategory: '',
      projectManager: '',
      managerPhone: '',
      participantGrade: '',
      participantClass: '',
      participantCount: '',
      duration: '',
      remark: ''
    },
    // 项目类别列表
    categoryList: ['课程教学项目', '科研项目', '创新创业项目', '学科竞赛项目', '其他'],
    selectedCategoryIndex: 0,
    // 筛选器数据
    semesterList: [],
    selectedSemester: null,
    selectedSemesterIndex: 0,
    weekList: [],
    selectedWeek: null,
    selectedWeekIndex: 0,
    weekdayList: [
      { value: 1, name: '星期一' },
      { value: 2, name: '星期二' },
      { value: 3, name: '星期三' },
      { value: 4, name: '星期四' },
      { value: 5, name: '星期五' },
      { value: 6, name: '星期六' },
      { value: 7, name: '星期日' }
    ],
    selectedWeekday: null,
    selectedWeekdayIndex: 0,
    sectionList: [],
    selectedSection: null,
    selectedSectionIndex: 0,

    // 设备借用数据
    equipmentSearch: '',
    equipmentList: [],
    selectedEquipment: [],
    hasImportantEquipment: false,
    borrowForm: {
      purpose: '',
      useLocation: '',
      expectedReturnTime: '',
      remark: '',
      requiresAdvisor: false,
      advisorName: ''
    },
    borrowDuration: '',
    // 耗材申请数据
    consumableSearch: '',
    consumableList: [],
    selectedConsumables: [],
    consumableForm: {
      purpose: '',
      useLocation: '',
      department: '',
      advisorName: '',
      remark: ''
    }
  },

  onLoad() {
    this.loadSemesters()
    this.loadSections()
    this.loadMyReservations()
  },

  onShow() {
    if (this.data.activeTab === 'my') {
      this.loadMyReservations()
    }
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
    if (tab === 'rooms') {
      // 切换到房间列表时，清空房间列表，等待用户选择筛选条件
      this.setData({ rooms: [] })
    } else {
      this.loadMyReservations()
    }
  },

  // 服务类型切换
  navigateToLabReservation() {
    this.setData({ currentService: 'lab' })
  },

  navigateToEquipmentBorrow() {
    this.setData({ currentService: 'equipment' })
    this.loadEquipmentList()
  },

  navigateToConsumableApply() {
    this.setData({ currentService: 'consumable' })
    this.loadConsumableList()
  },

  // 返回服务选择页面
  goBackToServices() {
    this.setData({ currentService: '' })
  },

  // 设备借用相关方法
  loadEquipmentList() {
    get('/equipmentBorrow/availableEquipment')
      .then(res => {
        const data = res.data || res
        this.setData({ equipmentList: data })
      })
      .catch(() => {
        this.setData({ equipmentList: [] })
      })
  },

  onEquipmentSearch(e) {
    this.setData({ equipmentSearch: e.detail.value })
  },

  searchEquipment() {
    const { equipmentSearch } = this.data
    get('/equipmentBorrow/availableEquipment', {
      name: equipmentSearch
    })
      .then(res => {
        const data = res.data || res
        this.setData({ equipmentList: data })
      })
  },

  // 检查是否有重要设备
  checkImportantEquipment() {
    const hasImportantEquipment = this.data.selectedEquipment.some(item => item.isImportant == 1)
    this.setData({ hasImportantEquipment })
  },

  addEquipmentItem(e) {
    const equipmentId = e.currentTarget.dataset.id
    const equipment = this.data.equipmentList.find(eq => eq.id === equipmentId)
    if (!equipment) return

    const selectedEquipment = [...this.data.selectedEquipment]
    const existing = selectedEquipment.find(item => item.equipmentId === equipmentId)
    if (existing) {
      existing.quantity += 1
    } else {
      selectedEquipment.push({
        equipmentId: equipment.id,
        equipmentName: equipment.name,
        equipmentModel: equipment.model,
        assetNo: equipment.assetNo,
        quantity: 1,
        isImportant: equipment.isImportant
      })
    }
    
    // 检查是否有重要设备，如果有则自动开启导师审批并禁用开关
    const hasImportantEquipment = selectedEquipment.some(item => item.isImportant == 1)
    if (hasImportantEquipment && !this.data.borrowForm.requiresAdvisor) {
      this.setData({ 
        selectedEquipment,
        'borrowForm.requiresAdvisor': true,
        hasImportantEquipment: true
      })
      wx.showToast({ 
        title: '借用重要设备需导师审批', 
        icon: 'none',
        duration: 1500
      })
    } else {
      this.setData({ 
        selectedEquipment,
        hasImportantEquipment
      })
    }
  },

  decreaseQty(e) {
    const index = e.currentTarget.dataset.index
    const selectedEquipment = [...this.data.selectedEquipment]
    if (selectedEquipment[index].quantity > 1) {
      selectedEquipment[index].quantity -= 1
      this.setData({ selectedEquipment })
    }
  },

  increaseQty(e) {
    const index = e.currentTarget.dataset.index
    const selectedEquipment = [...this.data.selectedEquipment]
    selectedEquipment[index].quantity += 1
    this.setData({ selectedEquipment })
  },

  removeEquipment(e) {
    const index = e.currentTarget.dataset.index
    const selectedEquipment = this.data.selectedEquipment.filter((_, i) => i !== index)
    
    // 检查移除后是否还有重要设备
    const hasImportantEquipment = selectedEquipment.some(item => item.isImportant == 1)
    if (!hasImportantEquipment) {
      // 没有重要设备了，允许用户自由选择是否需要导师审批
      this.setData({ 
        selectedEquipment,
        'borrowForm.requiresAdvisor': false,
        hasImportantEquipment: false
      })
      wx.showToast({ 
        title: '可自由选择是否需要导师审批', 
        icon: 'none',
        duration: 1500
      })
    } else {
      this.setData({ 
        selectedEquipment,
        hasImportantEquipment: true
      })
    }
  },

  clearSelectedEquipment() {
    this.setData({ selectedEquipment: [] })
  },

  onPurposeInput(e) {
    this.setData({ 'borrowForm.purpose': e.detail.value })
  },

  onUseLocationInput(e) {
    this.setData({ 'borrowForm.useLocation': e.detail.value })
  },

  onReturnDateChange(e) {
    const selectedDate = e.detail.value
    this.setData({ 'borrowForm.expectedReturnTime': selectedDate })
    // 计算借用时长
    const today = new Date()
    const returnDate = new Date(selectedDate)
    const diffTime = returnDate - today
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
    if (diffDays >= 0) {
      this.setData({ borrowDuration: `${diffDays + 1} 天` })
    } else {
      this.setData({ borrowDuration: '日期已过期' })
    }
  },

  onRemarkInput(e) {
    this.setData({ 'borrowForm.remark': e.detail.value })
  },

  onAdvisorSwitchChange(e) {
    const newValue = e.detail.value
    // 如果用户想关闭导师审批，但选中的设备中有重要设备，则禁止关闭
    if (!newValue) {
      const hasImportantEquipment = this.data.selectedEquipment.some(item => item.isImportant == 1)
      if (hasImportantEquipment) {
        wx.showToast({ 
          title: '借用重要设备必须经过导师审批', 
          icon: 'none',
          duration: 2000
        })
        return
      }
    }
    this.setData({ 'borrowForm.requiresAdvisor': newValue })
  },

  onAdvisorNameInput(e) {
    this.setData({ 'borrowForm.advisorName': e.detail.value })
  },

  submitEquipmentBorrow() {
    const userInfo = getUserInfo()
    const { selectedEquipment, borrowForm } = this.data

    if (selectedEquipment.length === 0) {
      wx.showToast({ title: '请选择设备', icon: 'none' })
      return
    }

    if (!borrowForm.purpose || !borrowForm.purpose.trim()) {
      wx.showToast({ title: '请填写借用用途', icon: 'none' })
      return
    }

    if (!borrowForm.useLocation || !borrowForm.useLocation.trim()) {
      wx.showToast({ title: '请填写使用地点', icon: 'none' })
      return
    }

    if (!borrowForm.expectedReturnTime) {
      wx.showToast({ title: '请选择预计归还时间', icon: 'none' })
      return
    }

    if (borrowForm.requiresAdvisor && !borrowForm.advisorName) {
      wx.showToast({ title: '请填写导师姓名', icon: 'none' })
      return
    }

    const data = {
      applicantId: userInfo.id,
      applicantName: userInfo.name,
      applicantPhone: userInfo.phone,
      purpose: borrowForm.purpose,
      useLocation: borrowForm.useLocation,
      expectedReturnTime: borrowForm.expectedReturnTime,
      remark: borrowForm.remark,
      requiresAdvisor: borrowForm.requiresAdvisor ? 1 : 0,
      advisorName: borrowForm.advisorName,
      items: selectedEquipment.map(item => ({
        equipmentId: item.equipmentId,
        equipmentName: item.equipmentName,
        equipmentModel: item.equipmentModel,
        assetNo: item.assetNo,
        quantity: item.quantity
      }))
    }

    post('/equipmentBorrow/apply', data)
      .then(() => {
        wx.showToast({ title: '借用申请已提交', icon: 'success' })
        this.setData({
          selectedEquipment: [],
          borrowForm: { purpose: '', useLocation: '', expectedReturnTime: '' }
        })
      })
      .catch(() => {
        wx.showToast({ title: '提交失败', icon: 'none' })
      })
  },

  // 耗材申请相关方法
  loadConsumableList() {
    get('/consumable/list', { pageNum: 1, pageSize: 100 })
      .then(res => {
        const data = res.data?.records || res.data || res
        this.setData({ consumableList: data })
      })
      .catch(() => {
        this.setData({ consumableList: [] })
      })
  },

  onConsumableSearch(e) {
    this.setData({ consumableSearch: e.detail.value })
  },

  searchConsumable() {
    const { consumableSearch } = this.data
    get('/consumable/list', {
      pageNum: 1,
      pageSize: 100,
      name: consumableSearch
    })
      .then(res => {
        const data = res.data?.records || res.data || res
        this.setData({ consumableList: data })
      })
  },

  addConsumableItem(e) {
    const consumableId = e.currentTarget.dataset.id
    const consumable = this.data.consumableList.find(c => c.id === consumableId)
    if (!consumable) return

    const selectedConsumables = [...this.data.selectedConsumables]
    const existing = selectedConsumables.find(item => item.id === consumableId)
    if (existing) {
      existing.quantity += 1
    } else {
      selectedConsumables.push({
        id: consumable.id,
        name: consumable.name,
        specification: consumable.specification,
        unit: consumable.unit,
        quantity: 1
      })
    }
    this.setData({ selectedConsumables })
  },

  decreaseConsumableQty(e) {
    const index = e.currentTarget.dataset.index
    const selectedConsumables = [...this.data.selectedConsumables]
    if (selectedConsumables[index].quantity > 1) {
      selectedConsumables[index].quantity -= 1
      this.setData({ selectedConsumables })
    }
  },

  increaseConsumableQty(e) {
    const index = e.currentTarget.dataset.index
    const selectedConsumables = [...this.data.selectedConsumables]
    selectedConsumables[index].quantity += 1
    this.setData({ selectedConsumables })
  },

  removeConsumable(e) {
    const index = e.currentTarget.dataset.index
    const selectedConsumables = this.data.selectedConsumables.filter((_, i) => i !== index)
    this.setData({ selectedConsumables })
  },

  clearSelectedConsumables() {
    this.setData({ selectedConsumables: [] })
  },

  onConsumablePurposeInput(e) {
    this.setData({ 'consumableForm.purpose': e.detail.value })
  },

  onConsumableLocationInput(e) {
    this.setData({ 'consumableForm.useLocation': e.detail.value })
  },

  onConsumableDepartmentInput(e) {
    this.setData({ 'consumableForm.department': e.detail.value })
  },

  onConsumableAdvisorInput(e) {
    this.setData({ 'consumableForm.advisorName': e.detail.value })
  },

  onConsumableRemarkInput(e) {
    this.setData({ 'consumableForm.remark': e.detail.value })
  },

  submitConsumableApply() {
    const userInfo = getUserInfo()
    const { selectedConsumables, consumableForm } = this.data

    if (selectedConsumables.length === 0) {
      wx.showToast({ title: '请选择耗材', icon: 'none' })
      return
    }

    const data = {
      applicantId: userInfo.id,
      applicantName: userInfo.name,
      applicantPhone: userInfo.phone,
      purpose: consumableForm.purpose,
      useLocation: consumableForm.useLocation,
      department: consumableForm.department,
      advisorName: consumableForm.advisorName,
      remark: consumableForm.remark,
      items: selectedConsumables.map(item => ({
        consumableId: item.id,
        name: item.name,
        specification: item.specification,
        unit: item.unit,
        quantity: item.quantity
      }))
    }

    post('/consumableRecord/outbound/apply', data)
      .then(() => {
        wx.showToast({ title: '耗材申请已提交', icon: 'success' })
        this.setData({
          selectedConsumables: [],
          consumableForm: { purpose: '', useLocation: '', department: '', advisorName: '', remark: '' }
        })
      })
      .catch(() => {
        wx.showToast({ title: '提交失败', icon: 'none' })
      })
  },

  loadSemesters() {
    get('/semester/list', { pageNum: 1, pageSize: 100 })
      .then(res => {
        // 后端返回格式：{ code: 200, data: { data: [...], total: N } }
        const responseData = res.data || res
        const semesterList = responseData.data || responseData || []
        // 过滤出启用的学期（status: "Y" 表示启用）
        const activeSemesters = semesterList.filter(s => s.status === 'Y')
        this.setData({ semesterList: activeSemesters })
      })
  },

  loadSections() {
    get('/section/list', { pageNum: 1, pageSize: 100 })
      .then(res => {
        // 后端返回格式：{ code: 200, data: [...], total: N }
        const responseData = res.data || res
        const sectionList = responseData.data || responseData || []
        // 过滤出启用的节次（status: 1 表示启用）
        const activeSections = sectionList.filter(s => s.status === 1)
        this.setData({ sectionList: activeSections })
      })
  },

  onSemesterChange(e) {
    const index = e.detail.value
    const selectedSemester = this.data.semesterList[index]
    this.setData({
      selectedSemester,
      selectedSemesterIndex: index,
      selectedWeek: null,
      selectedWeekIndex: 0
    })

    // 根据学期生成教学周列表
    if (selectedSemester && selectedSemester.totalWeeks) {
      const weekList = []
      for (let i = 1; i <= selectedSemester.totalWeeks; i++) {
        weekList.push(i)
      }
      this.setData({ weekList })
    }
  },

  onWeekChange(e) {
    const index = e.detail.value
    const selectedWeek = this.data.weekList[index]
    this.setData({
      selectedWeek,
      selectedWeekIndex: index
    })
  },

  onWeekdayChange(e) {
    const index = e.detail.value
    const selectedWeekday = this.data.weekdayList[index]
    this.setData({
      selectedWeekday,
      selectedWeekdayIndex: index
    })
  },

  onSectionChange(e) {
    const index = e.detail.value
    const selectedSection = this.data.sectionList[index]
    this.setData({
      selectedSection,
      selectedSectionIndex: index
    })
  },

  queryRooms() {
    const { selectedSemester, selectedWeek, selectedWeekday, selectedSection } = this.data

    if (!selectedSemester || !selectedWeek || !selectedWeekday || !selectedSection) {
      wx.showToast({
        title: '请选择完整的筛选条件',
        icon: 'none'
      })
      return
    }

    // selectedWeek是数字类型
    const weekNum = selectedWeek
    
    // 构造查询参数 - 后端使用weekRange参数名
    const queryParams = {
      semesterId: selectedSemester.id,
      weekday: selectedWeekday.value,
      sectionId: selectedSection.id,
      weekRange: String(weekNum),  // 转为字符串，后端会解析
      pageNum: 1,
      pageSize: 100,
      scheduleType: ''  // 空字符串表示查询所有类型
    }
    
    console.log('========== 查询参数 ==========')
    console.log('queryParams:', queryParams)
    console.log('selectedSemester:', selectedSemester)
    console.log('selectedWeek:', selectedWeek, '类型:', typeof selectedWeek)
    console.log('selectedWeekday:', selectedWeekday)
    console.log('selectedSection:', selectedSection)
    
    // 查询指定时间段内已被占用的房间（包括集中排课、预约、授课申请）
    get('/schedule/search', queryParams)
      .then(scheduleRes => {
        console.log('========== 排课查询响应 ==========')
        console.log('完整响应:', JSON.stringify(scheduleRes, null, 2))
        
        // 尝试多种方式解析数据
        let scheduleList = []
        
        // 方式1：标准分页格式 {data: {list: [...]}}
        if (scheduleRes.data?.list) {
          scheduleList = scheduleRes.data.list
          console.log('解析方式1成功: scheduleRes.data.list')
        }
        // 方式2：直接是数组 {data: [...]}
        else if (Array.isArray(scheduleRes.data)) {
          scheduleList = scheduleRes.data
          console.log('解析方式2成功: scheduleRes.data是数组')
        }
        // 方式3：响应本身就是分页格式 {list: [...], data: {...}}
        else if (scheduleRes.list) {
          scheduleList = scheduleRes.list
          console.log('解析方式3成功: scheduleRes.list')
        }
        // 方式4：检查data字段
        else if (scheduleRes.data) {
          // 如果data是数组
          if (Array.isArray(scheduleRes.data)) {
            scheduleList = scheduleRes.data
            console.log('解析方式4成功: scheduleRes.data是数组')
          }
          // 如果data是对象，尝试获取其他可能的字段
          else if (typeof scheduleRes.data === 'object') {
            const dataObj = scheduleRes.data
            // 尝试各种可能的字段名
            if (dataObj.records) scheduleList = dataObj.records
            else if (dataObj.list) scheduleList = dataObj.list
            else if (dataObj.data) scheduleList = dataObj.data
            console.log('解析方式4成功: 遍历对象字段')
          }
        }
        
        console.log('最终解析的排课记录数量:', scheduleList.length)
        console.log('排课记录详情:', scheduleList)
        
        // 获取已被占用的房间ID列表
        const occupiedRoomIds = new Set()
        scheduleList.forEach(item => {
          console.log('排课项:', item)
          if (item.roomId) {
            // 确保roomId是数字类型
            const roomIdNum = typeof item.roomId === 'string' ? parseInt(item.roomId) : item.roomId
            occupiedRoomIds.add(roomIdNum)
            console.log('添加已占用房间ID:', roomIdNum, '课程:', item.courseName || item.projectName)
          }
        })

        console.log('已占用的房间ID:', Array.from(occupiedRoomIds))

        // 查询所有可用的房间
        return get('/room/list', {
          pageNum: 1,
          pageSize: 20,
          status: 1,
          available: 1
        }).then(roomRes => {
          console.log('========== 房间查询响应 ==========')
          console.log('完整响应:', JSON.stringify(roomRes, null, 2))
          
          const roomData = roomRes.data || roomRes
          const rooms = roomData.records || roomData.data || roomData || []
          
          console.log('所有可用房间数量:', rooms.length)
          console.log('所有可用房间:', rooms)
          
          // 过滤出未被占用的房间
          const availableRooms = rooms.filter(room => {
            const roomIdNum = typeof room.id === 'string' ? parseInt(room.id) : room.id
            const isOccupied = occupiedRoomIds.has(roomIdNum)
            console.log('房间:', room.roomNumber, 'ID:', roomIdNum, '是否被占用:', isOccupied)
            return !isOccupied
          })
          
          console.log('可预约房间数量:', availableRooms.length)
          console.log('可预约房间:', availableRooms)
          
          this.setData({ rooms: availableRooms })

          if (availableRooms.length === 0) {
            wx.showToast({
              title: '该时间段无可预约实验室',
              icon: 'none'
            })
          }
        })
      })
      .catch(err => {
        console.error('========== 查询失败 ==========')
        console.error('错误详情:', err)
        wx.showToast({
          title: '查询失败',
          icon: 'none'
        })
      })
  },

  loadRooms() {
    // 这个方法不再自动加载，需要用户先选择筛选条件
  },

  loadMyReservations() {
    const userInfo = getUserInfo()
    if (!userInfo) return

    get('/labReservation/list', {
      applicantId: userInfo.id,
      pageNum: 1,
      pageSize: 20
    })
      .then(res => {
        const data = res.data || res
        this.setData({
          myReservations: data.records || data
        })
      })
  },

  showRoomDetail(e) {
    const room = e.currentTarget.dataset.item
    this.setData({
      selectedRoom: room,
      showModal: true,
      formData: {
        projectName: '',
        date: '',
        duration: '',
        remark: ''
      }
    })
  },

  closeModal() {
    this.setData({ showModal: false })
  },

  stopPropagation() {},

  onProjectNameInput(e) {
    this.setData({ 'formData.projectName': e.detail.value })
  },

  onDateChange(e) {
    this.setData({ 'formData.date': e.detail.value })
  },

  onDurationInput(e) {
    this.setData({ 'formData.duration': e.detail.value })
  },

  onRemarkInput(e) {
    this.setData({ 'formData.remark': e.detail.value })
  },

  onCategoryChange(e) {
    const index = e.detail.value
    const categoryList = this.data.categoryList
    this.setData({
      selectedCategoryIndex: index,
      'formData.projectCategory': categoryList[index]
    })
  },

  onProjectManagerInput(e) {
    this.setData({ 'formData.projectManager': e.detail.value })
  },

  onManagerPhoneInput(e) {
    this.setData({ 'formData.managerPhone': e.detail.value })
  },

  onParticipantGradeInput(e) {
    this.setData({ 'formData.participantGrade': e.detail.value })
  },

  onParticipantClassInput(e) {
    this.setData({ 'formData.participantClass': e.detail.value })
  },

  onParticipantCountInput(e) {
    this.setData({ 'formData.participantCount': e.detail.value })
  },

  submitReservation() {
    const userInfo = getUserInfo()
    const { projectName, projectCategory, projectManager, managerPhone, participantGrade, participantClass, participantCount, duration, remark } = this.data.formData
    const { selectedRoom, selectedSemester, selectedWeek, selectedWeekday, selectedSection } = this.data

    if (!projectName || !duration) {
      wx.showToast({ title: '请填写项目名称和时长', icon: 'none' })
      return
    }

    const data = {
      roomId: selectedRoom.id,
      roomName: selectedRoom.roomName,
      buildingId: selectedRoom.buildingId,
      buildingName: selectedRoom.buildingName,
      roomNumber: selectedRoom.roomNumber,
      semesterId: selectedSemester.id,
      semesterName: selectedSemester.semesterName,
      week: selectedWeek,
      weekday: selectedWeekday.value,
      sectionId: selectedSection.id,
      sectionName: selectedSection.name,
      projectName,
      projectCategory,
      projectManager,
      managerPhone,
      participantGrade,
      participantClass,
      participantCount: participantCount ? parseInt(participantCount) : null,
      estimatedDuration: parseInt(duration),
      remark,
      applicantId: userInfo.id,
      applicantName: userInfo.name,
      applicantPhone: userInfo.phone,
      status: 'pending'
    }

    post('/labReservation/add', data)
      .then(() => {
        wx.showToast({ title: '预约申请已提交', icon: 'success' })
        this.closeModal()
        this.loadMyReservations()
        // 清空房间列表，重新查询
        this.setData({ rooms: [] })
      })
      .catch(() => {
        wx.showToast({ title: '提交失败', icon: 'none' })
      })
  },

  cancelReservation(e) {
    const id = e.currentTarget.dataset.id
    
    wx.showModal({
      title: '确认取消',
      content: '确定要取消此预约吗？',
      success: (res) => {
        if (res.confirm) {
          post('/labReservation/cancel/' + id)
            .then(() => {
              wx.showToast({ title: '已取消', icon: 'success' })
              this.loadMyReservations()
            })
        }
      }
    })
  }
})
