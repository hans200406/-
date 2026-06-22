<template>
  <div class="lab-reservation-page">
    <div class="page-header">
      <h2>实验室预约申请</h2>
    </div>

    <el-tabs v-model="activeTab" type="card">
      <el-tab-pane label="预约申请" name="apply">
        <div class="apply-form-container">
          <div class="step-section">
            <div class="step-title">
              <span class="step-number">1</span>
              选择实验室
            </div>
            
            <div class="select-method-toggle">
              <el-radio-group v-model="selectMethod" size="small">
                <el-radio-button label="list">从列表选择</el-radio-button>
                <el-radio-button label="floorplan">从平面图选择</el-radio-button>
              </el-radio-group>
            </div>

            <div v-if="selectMethod === 'list'" class="room-list-select">
              <div class="filter-row">
                <el-select v-model="filterBuildingId" placeholder="请选择楼宇" style="width: 200px;" @change="onFilterBuildingChange">
                  <el-option label="全部" value=""></el-option>
                  <el-option v-for="building in buildingList" :key="building.id" :label="building.buildingName" :value="building.id"></el-option>
                </el-select>
              </div>
              <el-table 
                :data="filteredRoomList" 
                style="width: 100%;"
                @row-click="handleRoomRowClick"
                :row-class-name="tableRowClassName"
                highlight-current-row
              >
                <el-table-column prop="roomNumber" label="房间号" width="120"></el-table-column>
                <el-table-column prop="roomName" label="房间名称" width="150"></el-table-column>
                <el-table-column prop="buildingName" label="所属楼宇" width="150"></el-table-column>
                <el-table-column prop="floor" label="楼层" width="80"></el-table-column>
                <el-table-column prop="seatCount" label="座位数" width="100"></el-table-column>
                <el-table-column prop="type" label="类型" width="120"></el-table-column>
                <el-table-column label="状态" width="100">
                  <template slot-scope="scope">
                    <el-tag :type="scope.row.available === 1 ? 'success' : scope.row.available === 2 ? 'warning' : 'danger'" size="small">
                      {{ scope.row.available === 1 ? '可用' : scope.row.available === 2 ? '使用中' : '不可用' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div v-if="selectMethod === 'floorplan'" class="floorplan-select">
              <div class="floorplan-controls">
                <el-select v-model="floorplanBuildingId" placeholder="请选择楼宇" style="width: 200px;" @change="onFloorplanBuildingChange">
                  <el-option v-for="building in buildingList" :key="building.id" :label="building.buildingName" :value="building.id"></el-option>
                </el-select>
                <div class="floor-buttons" v-if="floorList.length > 0">
                  <el-button 
                    v-for="floor in floorList" 
                    :key="floor.floor"
                    :type="selectedFloor === floor.floor ? 'primary' : 'default'"
                    size="small"
                    @click="selectFloorFromPlan(floor.floor)"
                  >
                    {{ floor.floor }}楼
                  </el-button>
                </div>
              </div>
              <div class="floorplan-canvas" v-if="selectedFloor">
                <div 
                  v-for="room in floorplanRoomList" 
                  :key="room.id"
                  class="floorplan-room"
                  :class="['status-' + getRoomStatusClass(room), { selected: selectedRoom?.id === room.id }]"
                  :style="{ left: (room.x || 50) + 'px', top: (room.y || 50) + 'px', width: (room.width || 100) + 'px', height: (room.height || 80) + 'px' }"
                  @click="selectRoomFromPlan(room)"
                >
                  <div class="room-code">{{ room.roomNumber }}</div>
                  <div class="room-status-text">{{ getRoomStatusText(room.available) }}</div>
                </div>
              </div>
              <div v-else class="floorplan-empty">
                请先选择楼宇和楼层
              </div>
            </div>

            <div v-if="selectedRoom" class="selected-room-info">
              <el-alert type="info" show-icon>
                <div slot="title">
                  已选择：{{ selectedRoom.buildingName }} {{ selectedRoom.roomNumber }} ({{ selectedRoom.roomName }})
                </div>
              </el-alert>
            </div>
          </div>

          <div class="step-section">
            <div class="step-title">
              <span class="step-number">2</span>
              查看排课情况
            </div>
            <div v-if="!selectedRoom" class="empty-hint">请先选择实验室</div>
            <div v-else class="schedule-view">
              <div class="semester-selector">
                <span class="label">学期：</span>
                <el-select v-model="viewSemesterId" placeholder="请选择学期" style="width: 200px;" @change="onSemesterChange">
                  <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
                </el-select>
              </div>
              <div class="timetable-container">
                <div class="timetable-header">
                  <div class="header-cell"></div>
                  <div class="header-cell" v-for="day in weekDays" :key="day.value">{{ day.label }}</div>
                </div>
                <div class="timetable-body">
                  <div class="timetable-row" v-for="section in sections" :key="section.id">
                    <div class="row-header">{{ section.name }}</div>
                    <div 
                      class="schedule-cell" 
                      v-for="day in weekDays" 
                      :key="day.value"
                      :class="{ occupied: isCellOccupied(section.id, day.value), selectable: !isCellOccupied(section.id, day.value) }"
                      @click="handleTimeSlotClick(section.id, day.value)"
                    >
                      <div 
                        v-for="item in getTimeSlotItems(section.id, day.value)" 
                        :key="item.id"
                        :class="['schedule-item', item.status]"
                        @click.stop="viewScheduleDetail(item)"
                      >
                        <div class="schedule-course">{{ item.courseName || item.projectName }}</div>
                        <div class="schedule-info">{{ item.className || item.participantClass }}/{{ item.teacherName || item.applicantName }}</div>
                        <div class="schedule-weeks">{{ formatWeekRange(item.weekRange || item.week) }}</div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="legend">
                <span class="legend-item"><span class="legend-color centralized"></span>集中排课</span>
                <span class="legend-item"><span class="legend-color approved-reservation"></span>已审批预约</span>
                <span class="legend-item"><span class="legend-color pending-reservation"></span>待审批预约</span>
                <span class="legend-item"><span class="legend-color approved-teaching"></span>已审批授课申请</span>
                <span class="legend-item"><span class="legend-color pending-teaching"></span>待审批授课申请</span>
                <span class="legend-item"><span class="legend-color cancelled"></span>已取消</span>
              </div>
            </div>
          </div>

          <div class="step-section">
            <div class="step-title">
              <span class="step-number">3</span>
              选择时间
            </div>
            <el-form :model="timeForm" label-width="120px">
              <el-form-item label="学期" prop="semesterId">
                <el-select v-model="selectedSemesterId" placeholder="请选择学期" style="width: 100%;" @change="onSelectedSemesterChange">
                  <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="选择星期">
                <el-radio-group v-model="selectedWeekday" size="medium">
                  <el-radio-button v-for="day in weekDays" :key="day.value" :label="day.value">
                    {{ day.label }}
                  </el-radio-button>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="选择节次">
                <el-checkbox-group v-model="selectedSections">
                  <el-checkbox v-for="section in sections" :key="section.id" :label="section.id">
                    {{ section.name }}
                  </el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              <el-form-item label="重复规则">
                <el-radio-group v-model="repeatMode" size="small">
                  <el-radio label="once">仅一次</el-radio>
                  <el-radio label="weekly">每周重复</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item v-if="repeatMode === 'weekly'" label="重复周次">
                <div class="week-selector">
                  <el-checkbox v-for="w in totalWeeks" :key="w" :label="w" v-model="selectedWeeks">
                    {{ w }}
                  </el-checkbox>
                </div>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="checkReservationConflict" :disabled="!selectedRoom || !selectedSemesterId || !selectedWeekday || selectedSections.length === 0">
                  检测冲突
                </el-button>
              </el-form-item>
            </el-form>
            
            <!-- 冲突检测结果 -->
            <div v-if="conflictResult" class="conflict-result">
              <h4>冲突检测结果</h4>
              
              <div v-if="conflictResult.hardConflicts && conflictResult.hardConflicts.length > 0" class="conflict-section hard">
                <h5>硬冲突（禁止预约）</h5>
                <el-alert v-for="(conflict, index) in conflictResult.hardConflicts" :key="index" type="error" :message="conflict"></el-alert>
              </div>
              
              <div v-if="conflictResult.softConflicts && conflictResult.softConflicts.length > 0" class="conflict-section soft">
                <h5>软冲突（警告）</h5>
                <el-alert v-for="(conflict, index) in conflictResult.softConflicts" :key="index" type="warning" :message="conflict"></el-alert>
                <el-checkbox v-model="forceSubmit">强制提交（忽略软冲突）</el-checkbox>
              </div>
              
              <div v-if="(!conflictResult.hardConflicts || conflictResult.hardConflicts.length === 0) && (!conflictResult.softConflicts || conflictResult.softConflicts.length === 0)" class="conflict-section success">
                <el-alert type="success" message="未检测到冲突，可以预约"></el-alert>
              </div>
            </div>
          </div>

          <div class="step-section">
            <div class="step-title">
              <span class="step-number">4</span>
              填写预约信息
            </div>
            <el-form :model="reservationForm" :rules="reservationRules" ref="reservationForm" label-width="120px">
              <el-form-item label="实验室名称">
                <el-input v-model="reservationForm.roomName" disabled></el-input>
              </el-form-item>
              <el-form-item label="楼名">
                <el-input v-model="reservationForm.buildingName" disabled></el-input>
              </el-form-item>
              <el-form-item label="房间号">
                <el-input v-model="reservationForm.roomNumber" disabled></el-input>
              </el-form-item>
              <el-form-item label="申请时间">
                <el-input :value="currentDateStr" disabled></el-input>
              </el-form-item>
              <el-form-item label="开展项目名称" prop="projectName">
                <el-input v-model="reservationForm.projectName" placeholder="请输入项目名称"></el-input>
              </el-form-item>
              <el-form-item label="项目类别" prop="projectCategory">
                <el-select v-model="reservationForm.projectCategory" placeholder="请选择" style="width: 100%;">
                  <el-option label="课程教学项目" value="课程教学项目"></el-option>
                  <el-option label="教师科研项目" value="教师科研项目"></el-option>
                  <el-option label="学生科研项目" value="学生科研项目"></el-option>
                  <el-option label="创新创业项目" value="创新创业项目"></el-option>
                  <el-option label="毕业设计论文" value="毕业设计论文"></el-option>
                  <el-option label="学生活动项目" value="学生活动项目"></el-option>
                  <el-option label="单位活动" value="单位活动"></el-option>
                  <el-option label="其他" value="其他"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="申请人">
                <el-input :value="currentUser?.name || ''" disabled></el-input>
              </el-form-item>
              <el-form-item label="申请人联系电话" prop="applicantPhone">
                <el-input v-model="reservationForm.applicantPhone" placeholder="请输入联系电话"></el-input>
              </el-form-item>
              <el-form-item label="项目负责人" prop="projectManager">
                <el-input v-model="reservationForm.projectManager" placeholder="请输入项目负责人"></el-input>
              </el-form-item>
              <el-form-item label="项目负责人联系电话" prop="managerPhone">
                <el-input v-model="reservationForm.managerPhone" placeholder="请输入负责人电话"></el-input>
              </el-form-item>
              <el-form-item label="参与成员-年级" prop="participantGrade">
                <el-input v-model="reservationForm.participantGrade" placeholder="请输入年级"></el-input>
              </el-form-item>
              <el-form-item label="参与成员-班级" prop="participantClass">
                <el-input v-model="reservationForm.participantClass" placeholder="请输入班级"></el-input>
              </el-form-item>
              <el-form-item label="参与成员-人数" prop="participantCount">
                <el-input-number v-model="reservationForm.participantCount" :min="1" style="width: 100%;"></el-input-number>
              </el-form-item>
              <el-form-item label="使用时间">
                <el-input :value="getTimeSlotText()" disabled></el-input>
              </el-form-item>
              <el-form-item label="预计使用时长（小时）" prop="estimatedDuration">
                <el-input-number v-model="reservationForm.estimatedDuration" :min="1" style="width: 100%;"></el-input-number>
              </el-form-item>
              <el-form-item label="备注">
                <el-input v-model="reservationForm.remark" type="textarea" :rows="3" placeholder="请输入备注信息（选填）"></el-input>
              </el-form-item>
            </el-form>
          </div>

          <div class="submit-section">
            <el-button type="primary" size="large" @click="submitReservation">提交申请</el-button>
            <el-button size="large" @click="resetForm">重置</el-button>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的预约" name="my">
        <div class="my-reservations">
          <div class="filter-bar">
            <el-select v-model="myStatusFilter" placeholder="全部状态" style="width: 150px;" @change="loadMyReservations" clearable>
              <el-option label="待审批" value="pending"></el-option>
              <el-option label="已审批" value="approved"></el-option>
              <el-option label="已拒绝" value="rejected"></el-option>
              <el-option label="已取消" value="cancelled"></el-option>
            </el-select>
          </div>
          <el-table :data="myReservationList" border style="width: 100%;">
            <el-table-column prop="roomName" label="实验室" width="150"></el-table-column>
            <el-table-column prop="buildingName" label="楼宇" width="120"></el-table-column>
            <el-table-column prop="roomNumber" label="房间号" width="100"></el-table-column>
            <el-table-column label="使用时间" width="200">
              <template slot-scope="scope">
                第{{ scope.row.week }}周 {{ getWeekDayLabel(scope.row.weekday) }} {{ getSectionName(scope.row.sectionId) }}
              </template>
            </el-table-column>
            <el-table-column prop="projectName" label="项目名称" width="150"></el-table-column>
            <el-table-column prop="applyDate" label="申请时间" width="160">
              <template slot-scope="scope">
                {{ formatDate(scope.row.applyDate) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="getStatusTagType(scope.row.status)" size="small">
                  {{ getStatusLabel(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template slot-scope="scope">
                <el-button v-if="scope.row.status === 'pending' || scope.row.status === 'approved'" type="text" @click="cancelReservation(scope.row)">取消</el-button>
                <el-button type="text" @click="viewReservationDetail(scope.row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination 
            @size-change="handleMySizeChange" 
            @current-change="handleMyPageChange"
            :current-page="myPagination.pageNum"
            :page-sizes="[10, 20, 50, 100]"
            :page-size="myPagination.pageSize"
            :total="myPagination.total"
            layout="total, sizes, prev, pager, next, jumper">
          </el-pagination>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="排课详情" :visible.sync="detailDialogVisible" width="600px">
      <div v-if="currentScheduleDetail" class="detail-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="课程/项目名称">{{ currentScheduleDetail.courseName || currentScheduleDetail.projectName }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ this.getScheduleTypeLabel(currentScheduleDetail.scheduleType) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="this.getStatusTagType(currentScheduleDetail.status)">
              {{ this.getStatusLabel(currentScheduleDetail.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="班级">{{ currentScheduleDetail.className || currentScheduleDetail.participantClass || '无' }}</el-descriptions-item>
          <el-descriptions-item label="教师/申请人">{{ currentScheduleDetail.teacherName || currentScheduleDetail.applicantName || '无' }}</el-descriptions-item>
          <el-descriptions-item label="实验室">{{ currentScheduleDetail.roomNumber || '无' }}</el-descriptions-item>
          <el-descriptions-item label="楼宇">{{ currentScheduleDetail.buildingName || '无' }}</el-descriptions-item>
          <el-descriptions-item label="星期">{{ this.getWeekDayLabel(currentScheduleDetail.weekday) }}</el-descriptions-item>
          <el-descriptions-item label="节次">{{ currentScheduleDetail.sectionName || '无' }}</el-descriptions-item>
          <el-descriptions-item label="周次">{{ currentScheduleDetail.weekRange || currentScheduleDetail.week || '无' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <div v-else-if="currentReservation" class="detail-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="实验室">{{ currentReservation.roomName }}</el-descriptions-item>
          <el-descriptions-item label="楼宇">{{ currentReservation.buildingName }}</el-descriptions-item>
          <el-descriptions-item label="房间号">{{ currentReservation.roomNumber }}</el-descriptions-item>
          <el-descriptions-item label="使用时间">
            第{{ currentReservation.week }}周 {{ getWeekDayLabel(currentReservation.weekday) }} {{ getSectionName(currentReservation.sectionId) }}
          </el-descriptions-item>
          <el-descriptions-item label="项目名称">{{ currentReservation.projectName }}</el-descriptions-item>
          <el-descriptions-item label="项目类别">{{ currentReservation.projectCategory }}</el-descriptions-item>
          <el-descriptions-item label="申请人">{{ currentReservation.applicantName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentReservation.applicantPhone }}</el-descriptions-item>
          <el-descriptions-item label="项目负责人">{{ currentReservation.projectManager }}</el-descriptions-item>
          <el-descriptions-item label="负责人电话">{{ currentReservation.managerPhone }}</el-descriptions-item>
          <el-descriptions-item label="参与年级">{{ currentReservation.participantGrade }}</el-descriptions-item>
          <el-descriptions-item label="参与班级">{{ currentReservation.participantClass }}</el-descriptions-item>
          <el-descriptions-item label="参与人数">{{ currentReservation.participantCount }}</el-descriptions-item>
          <el-descriptions-item label="预计时长">{{ currentReservation.estimatedDuration }}小时</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ formatDate(currentReservation.applyDate) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentReservation.status)">
              {{ getStatusLabel(currentReservation.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="currentReservation.approveRemark" label="审批意见">
            {{ currentReservation.approveRemark }}
          </el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentReservation.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'LabReservationPage',
  data() {
    return {
      activeTab: 'apply',
      selectMethod: 'list',
      buildingList: [],
      roomList: [],
      filterBuildingId: '',
      selectedRoom: null,
      
      floorplanBuildingId: null,
      floorList: [],
      selectedFloor: null,
      floorplanRoomList: [],
      
      semesterList: [],
      viewSemesterId: null,
      selectedSemesterId: null,
      currentSemester: null,
      sections: [],
      timetableData: [],
      
      timeForm: {
        usageDate: null
      },
      calculatedWeek: null,
      calculatedWeekday: null,
      totalWeeks: 20,
      
      datePickerOptions: {
        disabledDate: (time) => {
          if (!this.currentSemester) return false
          const start = new Date(this.currentSemester.startDate)
          const end = new Date(this.currentSemester.endDate)
          return time.getTime() < start.getTime() || time.getTime() > end.getTime()
        }
      },

      selectedSections: [],
      selectedWeekday: null,
      selectedWeeks: [],
      repeatMode: 'once',
      forceSubmit: false,
      
      reservationForm: {
        roomId: null,
        roomName: '',
        buildingId: null,
        buildingName: '',
        roomNumber: '',
        semesterId: null,
        week: null,
        weekday: null,
        sectionId: null,
        projectName: '',
        projectCategory: '',
        applicantId: null,
        applicantName: '',
        applicantPhone: '',
        projectManager: '',
        managerPhone: '',
        participantGrade: '',
        participantClass: '',
        participantCount: 1,
        usageDate: null,
        estimatedDuration: 2,
        remark: ''
      },
      
      reservationRules: {
        projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
        projectCategory: [{ required: true, message: '请选择项目类别', trigger: 'change' }],
        applicantPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
        projectManager: [{ required: true, message: '请输入项目负责人', trigger: 'blur' }],
        managerPhone: [{ required: true, message: '请输入负责人电话', trigger: 'blur' }],
        participantGrade: [{ required: true, message: '请输入年级', trigger: 'blur' }],
        participantClass: [{ required: true, message: '请输入班级', trigger: 'blur' }],
        participantCount: [{ required: true, message: '请输入人数', trigger: 'blur' }],
        estimatedDuration: [{ required: true, message: '请输入预计使用时长', trigger: 'blur' }]
      },
      
      currentUser: null,
      
      myStatusFilter: '',
      myReservationList: [],
      myPagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      
      detailDialogVisible: false,
      currentReservation: null,
      currentScheduleDetail: null,
      conflictResult: null,
      
      weekDays: [
        { value: 1, label: '周一' },
        { value: 2, label: '周二' },
        { value: 3, label: '周三' },
        { value: 4, label: '周四' },
        { value: 5, label: '周五' },
        { value: 6, label: '周六' },
        { value: 7, label: '周日' }
      ]
    }
  },
  computed: {
    currentDateStr() {
      const now = new Date()
      return now.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
    },
    defaultDate() {
      if (!this.currentSemester) return null
      const now = new Date()
      const start = new Date(this.currentSemester.startDate)
      const end = new Date(this.currentSemester.endDate)
      
      if (now >= start && now <= end) {
        return now
      }
      return start
    },
    filteredRoomList() {
      let list = this.roomList
      if (this.filterBuildingId) {
        list = list.filter(r => r.buildingId === this.filterBuildingId)
      }
      return list
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadBuildings()
    this.loadRooms()
    this.loadSemesters()
    this.loadSections()
    this.loadMyReservations()
  },
  methods: {
    loadCurrentUser() {
      const userStr = sessionStorage.getItem('CurUser')
      if (userStr) {
        try {
          this.currentUser = JSON.parse(userStr)
        } catch (e) {
          console.error('解析用户信息失败', e)
        }
      }
    },
    loadBuildings() {
      this.$axios.get(this.$httpUrl + '/building/list').then(res => {
        if (res.data.code === 200) {
          this.buildingList = res.data.data || []
        }
      })
    },
    loadRooms() {
      this.$axios.get(this.$httpUrl + '/room/list', { params: { pageNum: 1, pageSize: 1000 } }).then(res => {
        if (res.data.code === 200) {
          this.roomList = res.data.data || []
        }
      })
    },
    loadSemesters() {
      this.$axios.get(this.$httpUrl + '/semester/list').then(res => {
        if (res.data.code === 200) {
          const data = res.data.data?.data || []
          this.semesterList = data
          const current = data.find(s => s.currentSemester === '1')
          if (current) {
            this.currentSemester = current
            this.viewSemesterId = current.id
            this.selectedSemesterId = current.id
            this.totalWeeks = current.totalWeeks || 20
          } else if (data.length > 0) {
            this.currentSemester = data[0]
            this.viewSemesterId = data[0].id
            this.selectedSemesterId = data[0].id
            this.totalWeeks = data[0].totalWeeks || 20
          }
          
          // 计算当前周次
          if (this.currentSemester) {
            const startDate = new Date(this.currentSemester.startDate)
            const currentDate = new Date()
            const diffTime = currentDate - startDate
            const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
            let weekNum = Math.floor(diffDays / 7) + 1
            if (weekNum < 1) weekNum = 1
            if (weekNum > this.totalWeeks) weekNum = this.totalWeeks
            this.calculatedWeek = weekNum
            
            if (this.repeatMode === 'once') {
              this.selectedWeeks = [this.calculatedWeek]
            }
            
            console.log('初始化时计算的周次:', this.calculatedWeek)
          }
        }
      })
    },
    onSemesterChange() {
      const semester = this.semesterList.find(s => s.id === this.viewSemesterId)
      if (semester) {
        this.currentSemester = semester
        this.totalWeeks = semester.totalWeeks || 20
        
        if (this.timeForm.usageDate) {
          this.onDateChange()
        }
      }
      this.loadRoomSchedule()
    },
    onSelectedSemesterChange() {
      const semester = this.semesterList.find(s => s.id === this.selectedSemesterId)
      if (semester) {
        this.currentSemester = semester
        this.totalWeeks = semester.totalWeeks || 20
        
        // 计算当前周次
        const startDate = new Date(semester.startDate)
        const currentDate = new Date()
        const diffTime = currentDate - startDate
        const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
        let weekNum = Math.floor(diffDays / 7) + 1
        if (weekNum < 1) weekNum = 1
        if (weekNum > this.totalWeeks) weekNum = this.totalWeeks
        this.calculatedWeek = weekNum
        
        if (this.repeatMode === 'once') {
          this.selectedWeeks = [this.calculatedWeek]
        }
        
        console.log('学期变更后计算的周次:', this.calculatedWeek)
      }
    },
    loadSections() {
      this.$axios.get(this.$httpUrl + '/section/list').then(res => {
        if (res.data.code === 200) {
          this.sections = res.data.data || []
        }
      })
    },
    onFilterBuildingChange() {
    },
    handleRoomRowClick(row) {
      if (row.available !== 1) {
        this.$message.warning('该实验室当前不可用')
        return
      }
      this.selectedRoom = row
      this.updateReservationFormFromRoom()
      this.loadRoomSchedule()
    },
    tableRowClassName({ row }) {
      if (this.selectedRoom?.id === row.id) {
        return 'current-row'
      }
      return ''
    },
    onFloorplanBuildingChange() {
      this.selectedFloor = null
      this.floorplanRoomList = []
      if (this.floorplanBuildingId) {
        this.loadFloorList()
      }
    },
    loadFloorList() {
      this.$axios.get(this.$httpUrl + '/floorplan/floorList', { params: { buildingId: this.floorplanBuildingId } }).then(res => {
        if (res.data.code === 200) {
          this.floorList = res.data.data || []
        }
      })
    },
    selectFloorFromPlan(floor) {
      this.selectedFloor = floor
      this.loadFloorplanRooms()
    },
    loadFloorplanRooms() {
      this.$axios.get(this.$httpUrl + '/room/list', { 
        params: { 
          pageNum: 1, 
          pageSize: 1000, 
          buildingId: this.floorplanBuildingId, 
          floor: this.selectedFloor 
        } 
      }).then(res => {
        if (res.data.code === 200) {
          this.floorplanRoomList = (res.data.data || []).map(room => {
            let layout = { x: 50, y: 50, width: 100, height: 80 }
            if (room.layout) {
              try {
                layout = JSON.parse(room.layout)
              } catch (e) {
                // 忽略解析错误，使用默认布局
              }
            }
            return { ...room, ...layout }
          })
        }
      })
    },
    selectRoomFromPlan(room) {
      if (room.available !== 1) {
        this.$message.warning('该实验室当前不可用')
        return
      }
      this.selectedRoom = room
      this.updateReservationFormFromRoom()
      this.loadRoomSchedule()
    },
    getRoomStatusClass(room) {
      if (room.available === 1) return 'idle'
      if (room.available === 2) return 'in-use'
      return 'full'
    },
    getRoomStatusText(available) {
      if (available === 1) return '可用'
      if (available === 2) return '使用中'
      return '不可用'
    },
    updateReservationFormFromRoom() {
      if (this.selectedRoom) {
        this.reservationForm.roomId = this.selectedRoom.id
        this.reservationForm.roomName = this.selectedRoom.roomName
        this.reservationForm.buildingId = this.selectedRoom.buildingId
        this.reservationForm.buildingName = this.selectedRoom.buildingName
        this.reservationForm.roomNumber = this.selectedRoom.roomNumber
        if (this.currentSemester) {
          this.reservationForm.semesterId = this.currentSemester.id
        }
      }
    },
    loadRoomSchedule() {
      if (!this.selectedRoom || !this.viewSemesterId) {
        console.log('loadRoomSchedule: 缺少必要参数', { selectedRoom: this.selectedRoom, viewSemesterId: this.viewSemesterId })
        return
      }
      console.log('loadRoomSchedule: 开始加载课程表', { roomId: this.selectedRoom.id, semesterId: this.viewSemesterId })
      this.$axios.get(this.$httpUrl + '/schedule/search', { 
        params: { 
          roomId: this.selectedRoom.id, 
          semesterId: this.viewSemesterId,
          includeReservations: true,
          pageNum: 1,
          pageSize: 1000
        } 
      }).then(res => {
        console.log('loadRoomSchedule: 收到响应', res.data)
        if (res.data.code === 0) {
          this.timetableData = res.data.data?.list || []
          console.log('loadRoomSchedule: 加载了', this.timetableData.length, '条排课记录')
        } else {
          console.error('loadRoomSchedule: 返回错误', res.data.msg)
        }
      }).catch(err => {
        console.error('loadRoomSchedule: 请求失败', err)
      })
    },
    isCellOccupied(sectionId, weekday) {
      if (!this.timetableData || this.timetableData.length === 0) {
        return false
      }
      const occupied = this.timetableData.some(item => {
        const itemSectionId = Number(item.sectionId)
        const itemWeekday = Number(item.weekday)
        if (itemSectionId !== sectionId || itemWeekday !== weekday) return false
        if (item.status === 'cancelled') return false
        
        if (!this.calculatedWeek) return false
        
        const weekRange = item.weekRange || item.week
        if (!weekRange) return true
        
        const weeks = this.parseWeekRange(weekRange)
        return weeks.includes(this.calculatedWeek)
      })
      return occupied
    },
    getTimeSlotItems(sectionId, weekday) {
      if (!this.timetableData || this.timetableData.length === 0) {
        return []
      }
      const items = this.timetableData.filter(item => {
        const itemSectionId = Number(item.sectionId)
        const itemWeekday = Number(item.weekday)
        const matchesSection = !sectionId || itemSectionId === sectionId
        const matchesWeekday = !weekday || itemWeekday === weekday
        if (!matchesSection || !matchesWeekday) return false
        if (item.status === 'cancelled') return false
        return true
      })
      console.log('getTimeSlotItems:', { sectionId, weekday, resultCount: items.length, totalData: this.timetableData.length })
      return items
    },
    parseWeekRange(weekRange) {
      const weeks = new Set()
      if (typeof weekRange === 'number') {
        weeks.add(weekRange)
      } else if (typeof weekRange === 'string') {
        const parts = weekRange.split(',')
        parts.forEach(part => {
          part = part.trim()
          if (part.includes('-')) {
            const [start, end] = part.split('-').map(n => parseInt(n.trim()))
            for (let i = start; i <= end; i++) {
              weeks.add(i)
            }
          } else {
            const num = parseInt(part)
            if (!isNaN(num)) {
              weeks.add(num)
            }
          }
        })
      }
      return Array.from(weeks).sort((a, b) => a - b)
    },
    formatWeekRange(weekRange) {
      if (!weekRange) return ''
      
      const weeks = this.parseWeekRange(weekRange)
      if (weeks.length === 0) return ''
      if (weeks.length === 1) return `${weeks[0]}周`
      
      const formattedRanges = this.formatConsecutiveWeeks(weeks)
      return formattedRanges.map(range => {
        if (range.start === range.end) {
          return `${range.start}周`
        } else {
          return `${range.start}-${range.end}周`
        }
      }).join(',')
    },
    formatConsecutiveWeeks(weeks) {
      if (weeks.length === 0) return []
      
      const ranges = []
      let rangeStart = weeks[0]
      let rangeEnd = weeks[0]
      
      for (let i = 1; i < weeks.length; i++) {
        if (weeks[i] === rangeEnd + 1) {
          rangeEnd = weeks[i]
        } else {
          ranges.push({ start: rangeStart, end: rangeEnd })
          rangeStart = weeks[i]
          rangeEnd = weeks[i]
        }
      }
      
      ranges.push({ start: rangeStart, end: rangeEnd })
      return ranges
    },
    viewScheduleDetail(item) {
      this.currentScheduleDetail = item
      this.detailDialogVisible = true
    },
    handleTimeSlotClick(sectionId, weekday) {
      if (this.isCellOccupied(sectionId, weekday)) {
        this.$message.warning('该时间段已被占用')
        return
      }
      if (!this.selectedSections.includes(sectionId)) {
        this.selectedSections.push(sectionId)
      }
      if (!this.calculatedWeekday) {
        this.calculatedWeekday = weekday
      }
      if (!this.calculatedWeek && this.currentSemester) {
        const startDate = new Date(this.currentSemester.startDate)
        const currentDate = new Date()
        const diffTime = currentDate - startDate
        const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
        let weekNum = Math.floor(diffDays / 7) + 1
        if (weekNum < 1) weekNum = 1
        if (weekNum > this.totalWeeks) weekNum = this.totalWeeks
        this.calculatedWeek = weekNum
        if (this.repeatMode === 'once') {
          this.selectedWeeks = [this.calculatedWeek]
        }
      }
    },
    onDateChange() {
      if (this.timeForm.usageDate && this.currentSemester) {
        const startDate = new Date(this.currentSemester.startDate)
        const selectedDate = new Date(this.timeForm.usageDate)
        const diffTime = selectedDate - startDate
        const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
        let calculatedWeek = Math.floor(diffDays / 7) + 1
        
        // 验证周数是否在有效范围内
        if (calculatedWeek < 1) {
          calculatedWeek = 1
          this.$message.warning('所选日期早于学期开始，已自动调整到第1周')
        } else if (calculatedWeek > this.totalWeeks) {
          calculatedWeek = this.totalWeeks
          this.$message.warning('所选日期晚于学期结束，已自动调整到第' + this.totalWeeks + '周')
        }
        
        this.calculatedWeek = calculatedWeek
        this.calculatedWeekday = selectedDate.getDay() || 7
        if (this.repeatMode === 'once') {
          this.selectedWeeks = [this.calculatedWeek]
        }
        this.loadRoomSchedule()
      }
    },
    getWeekDayLabel(value) {
      const day = this.weekDays.find(d => d.value === value)
      return day ? day.label : value
    },
    getSectionName(sectionId) {
      const section = this.sections.find(s => s.id === sectionId)
      return section ? section.name : ''
    },
    getTimeSlotText() {
      if (!this.selectedRoom || !this.calculatedWeek || !this.calculatedWeekday || this.selectedSections.length === 0) {
        return ''
      }
      const sectionNames = this.selectedSections.map(id => this.getSectionName(id)).join('、')
      return `第${this.calculatedWeek}周 ${this.getWeekDayLabel(this.calculatedWeekday)} ${sectionNames}`
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', { 
        year: 'numeric', 
        month: '2-digit', 
        day: '2-digit', 
        hour: '2-digit', 
        minute: '2-digit' 
      })
    },
    getStatusLabel(status) {
      const labels = {
        'pending': '待审批',
        'approved': '已审批',
        'rejected': '已拒绝',
        'cancelled': '已取消',
        'centralized': '正常',
        'approved-reservation': '已审批',
        'pending-reservation': '待审批',
        'approved-teaching': '已审批',
        'pending-teaching': '待审批'
      }
      return labels[status] || status
    },
    getStatusTagType(status) {
      const types = {
        'pending': 'warning',
        'approved': 'success',
        'rejected': 'danger',
        'cancelled': 'info',
        'centralized': 'info',
        'approved-reservation': 'success',
        'pending-reservation': 'warning',
        'approved-teaching': 'success',
        'pending-teaching': 'warning'
      }
      return types[status] || ''
    },
    getScheduleTypeLabel(type) {
      const labels = {
        'centralized': '集中排课',
        'experiment': '集中排课',
        'reservation': '预约',
        'teachingApply': '授课申请'
      }
      return labels[type] || type || '未知'
    },
    submitReservation() {
      if (!this.selectedSemesterId) {
        this.$message.error('请先选择学期')
        return
      }
      if (!this.selectedRoom) {
        this.$message.error('请先选择实验室')
        return
      }
      if (!this.selectedWeekday) {
        this.$message.error('请选择星期')
        return
      }
      if (this.selectedSections.length === 0) {
        this.$message.error('请选择节次')
        return
      }
      
      this.$refs.reservationForm.validate((valid) => {
        if (!valid) {
          return
        }
        
        // 检查冲突检测结果
        if (this.conflictResult) {
          // 检查硬冲突
          if (this.conflictResult.hardConflicts && this.conflictResult.hardConflicts.length > 0) {
            this.$message.error('存在硬冲突，无法提交预约，请先解决冲突')
            return
          }
          // 检查软冲突
          if (this.conflictResult.softConflicts && this.conflictResult.softConflicts.length > 0 && !this.forceSubmit) {
            this.$message.warning('存在软冲突，请先检测冲突并勾选强制提交选项')
            return
          }
        }
        
        // 无冲突或已确认忽略软冲突，直接提交
        this.doSubmitReservation()
      })
    },
    checkReservationConflict() {
      if (!this.selectedSemesterId) {
        this.$message.warning('请先选择学期')
        return
      }
      if (!this.selectedWeekday) {
        this.$message.warning('请先选择星期')
        return
      }
      if (!this.selectedRoom) {
        this.$message.warning('请先选择实验室')
        return
      }
      
      const weeks = this.repeatMode === 'weekly' && this.selectedWeeks.length > 0 
        ? this.selectedWeeks 
        : [this.calculatedWeek]
      
      console.log('冲突检测参数:', {
        semesterId: this.selectedSemesterId,
        weekdays: [this.selectedWeekday],
        sections: this.selectedSections,
        weeks: weeks,
        labId: this.selectedRoom.id,
        calculatedWeek: this.calculatedWeek,
        currentSemester: this.currentSemester
      })
      
      this.$axios.post(this.$httpUrl + '/schedule/checkConflict', {
        semesterId: this.selectedSemesterId,
        weekdays: [this.selectedWeekday],
        sections: this.selectedSections,
        weeks: weeks,
        weekType: 'all',
        labIds: [this.selectedRoom.id]
      }).then(res => {
        if (res.data.code === 0) {
          this.conflictResult = res.data.data
          this.$message.success('冲突检测完成')
        } else {
          this.$message.error(res.data.msg || '冲突检测失败')
        }
      }).catch(err => {
        console.error('冲突检测失败', err)
        this.$message.error('冲突检测失败')
      })
    },
    doSubmitReservation() {
      this.reservationForm.applicantId = this.currentUser?.id
      this.reservationForm.applicantName = this.currentUser?.name
      this.reservationForm.semesterId = this.selectedSemesterId
      this.reservationForm.week = this.calculatedWeek
      this.reservationForm.weekday = this.selectedWeekday
      
      const submitRequests = []
      const weeks = this.repeatMode === 'weekly' && this.selectedWeeks.length > 0 
        ? this.selectedWeeks 
        : [this.calculatedWeek]
      
      this.selectedSections.forEach(sectionId => {
        weeks.forEach(week => {
          const data = { 
            ...this.reservationForm, 
            sectionId, 
            week 
          }
          submitRequests.push(this.$axios.post(this.$httpUrl + '/labReservation/add', data))
        })
      })
      
      Promise.all(submitRequests)
        .then(results => {
          const success = results.every(r => r.data.code === 200)
          if (success) {
            this.$message.success('申请提交成功，请等待管理员审批')
            this.loadRoomSchedule()
            this.loadMyReservations()
            this.resetForm()
          } else {
            this.$message.error('部分申请提交失败')
          }
        })
        .catch(err => {
          console.error('提交失败', err)
          this.$message.error(err.response?.data?.msg || '申请提交失败')
        })
    },
    resetForm() {
      this.selectedRoom = null
      this.timeForm.usageDate = null
      this.calculatedWeek = null
      this.calculatedWeekday = null
      this.selectedWeekday = null
      this.selectedSections = []
      this.selectedWeeks = []
      this.repeatMode = 'once'
      this.forceSubmit = false
      this.conflictResult = null
      this.reservationForm = {
        roomId: null,
        roomName: '',
        buildingId: null,
        buildingName: '',
        roomNumber: '',
        semesterId: this.currentSemester?.id,
        week: null,
        weekday: null,
        sectionId: null,
        projectName: '',
        projectCategory: '',
        applicantId: null,
        applicantName: '',
        applicantPhone: '',
        projectManager: '',
        managerPhone: '',
        participantGrade: '',
        participantClass: '',
        participantCount: 1,
        usageDate: null,
        estimatedDuration: 2,
        remark: ''
      }
    },
    loadMyReservations() {
      if (!this.currentUser?.id) return
      
      const params = {
        pageNum: this.myPagination.pageNum,
        pageSize: this.myPagination.pageSize,
        applicantId: this.currentUser.id
      }
      if (this.myStatusFilter) {
        params.status = this.myStatusFilter
      }
      
      this.$axios.get(this.$httpUrl + '/labReservation/list', { params }).then(res => {
        if (res.data.code === 200) {
          this.myReservationList = res.data.data || []
          this.myPagination.total = res.data.total || 0
        }
      })
    },
    handleMySizeChange(val) {
      this.myPagination.pageSize = val
      this.loadMyReservations()
    },
    handleMyPageChange(val) {
      this.myPagination.pageNum = val
      this.loadMyReservations()
    },
    cancelReservation(row) {
      this.$confirm('确定要取消该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + '/labReservation/cancel/' + row.id).then(res => {
          if (res.data.code === 200) {
            this.$message.success('取消成功')
            this.loadMyReservations()
            this.loadRoomSchedule()
          } else {
            this.$message.error(res.data.msg || '取消失败')
          }
        })
      }).catch(() => {})
    },
    viewReservationDetail(row) {
      this.currentReservation = row
      this.detailDialogVisible = true
    }
  }
}
</script>

<style scoped>
.lab-reservation-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
}

.step-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.step-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.step-number {
  width: 28px;
  height: 28px;
  background: #409EFF;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.select-method-toggle {
  margin-bottom: 20px;
}

.filter-row {
  margin-bottom: 15px;
}

.room-list-select {
  padding: 10px 0;
}

.floorplan-select {
  padding: 10px 0;
}

.floorplan-controls {
  margin-bottom: 20px;
  display: flex;
  gap: 15px;
  align-items: center;
}

.floor-buttons {
  display: flex;
  gap: 8px;
}

.floorplan-canvas {
  position: relative;
  height: 400px;
  background: #f5f5f5;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
}

.floorplan-room {
  position: absolute;
  border: 2px solid;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 5px;
  transition: all 0.3s;
}

.floorplan-room.status-idle {
  background: rgba(103, 194, 58, 0.2);
  border-color: #67C23A;
}

.floorplan-room.status-in-use {
  background: rgba(230, 162, 60, 0.2);
  border-color: #E6A23C;
}

.floorplan-room.status-full {
  background: rgba(245, 108, 108, 0.2);
  border-color: #F56C6C;
}

.floorplan-room.selected {
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.5);
  transform: scale(1.02);
}

.floorplan-room:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.room-code {
  font-weight: bold;
  font-size: 12px;
  margin-bottom: 4px;
}

.room-status-text {
  font-size: 10px;
  color: #666;
}

.floorplan-empty {
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  background: #f5f5f5;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
}

.selected-room-info {
  margin-top: 15px;
}

.empty-hint {
  color: #999;
  text-align: center;
  padding: 40px;
}

.semester-selector {
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.timetable-container {
  overflow-x: auto;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
}

.timetable-header {
  display: flex;
  border-bottom: 1px solid #e6e6e6;
  background: #f5f7fa;
}

.header-cell {
  flex: 1;
  min-width: 100px;
  padding: 12px;
  text-align: center;
  font-weight: bold;
  border-right: 1px solid #e6e6e6;
}

.header-cell:first-child {
  width: 100px;
  min-width: 100px;
  flex: none;
}

.timetable-body {
  border-bottom: 1px solid #e6e6e6;
}

.timetable-row {
  display: flex;
  border-top: 1px solid #e6e6e6;
}

.row-header {
  width: 100px;
  padding: 10px;
  background: #f5f7fa;
  border-right: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
}

.schedule-cell {
  flex: 1;
  min-width: 100px;
  min-height: 70px;
  border-right: 1px solid #e6e6e6;
  padding: 5px;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  background: #fff;
}

.schedule-cell.occupied {
  background: #f5f5f5;
  cursor: not-allowed;
}

.schedule-cell.selectable {
  cursor: pointer;
}

.schedule-cell.selectable:hover {
  background: #ecf5ff;
}

.schedule-item {
  width: 100%;
  padding: 5px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
}

.schedule-item.centralized {
  background: #f5f5f5;
}

.schedule-item.approved-reservation {
  background: #e6f7ff;
}

.schedule-item.pending-reservation {
  background: #fff7e6;
}

.schedule-item.approved-teaching {
  background: #f6ffed;
}

.schedule-item.pending-teaching {
  background: #fff2e8;
}

.schedule-item.cancelled {
  background: #f5f5f5;
  text-decoration: line-through;
  opacity: 0.5;
}

.schedule-course {
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.schedule-info {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 11px;
}

.schedule-weeks {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 10px;
  color: #409EFF;
  margin-top: 2px;
}

.legend {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px dashed #e6e6e6;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 2px;
}

.legend-color.centralized {
  background: #f5f5f5;
}

.legend-color.approved-reservation {
  background: #e6f7ff;
}

.legend-color.pending-reservation {
  background: #fff7e6;
}

.legend-color.approved-teaching {
  background: #f6ffed;
}

.legend-color.pending-teaching {
  background: #fff2e8;
}

.legend-color.cancelled {
  background: #d9d9d9;
}

.date-info {
  margin-bottom: 15px;
  padding-left: 120px;
}

.week-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.submit-section {
  display: flex;
  gap: 15px;
  justify-content: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.my-reservations {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.filter-bar {
  margin-bottom: 15px;
}

/* 冲突检测结果样式 */
.conflict-result {
  margin-top: 20px;
  padding: 15px;
  background: #fafafa;
  border-radius: 8px;
}

.conflict-result h4 {
  margin: 0 0 15px 0;
  font-size: 14px;
  font-weight: bold;
  color: #303133;
}

.conflict-section {
  margin-bottom: 15px;
}

.conflict-section:last-child {
  margin-bottom: 0;
}

.conflict-section h5 {
  margin: 0 0 10px 0;
  font-size: 13px;
  font-weight: bold;
}

.conflict-section.hard h5 {
  color: #f56c6c;
}

.conflict-section.soft h5 {
  color: #e6a23c;
}

.conflict-section.success h5 {
  color: #67c23a;
}

.conflict-section .el-alert {
  margin-bottom: 8px;
}

.conflict-section .el-alert:last-child {
  margin-bottom: 0;
}

.conflict-section.soft .el-checkbox {
  margin-top: 10px;
}

.detail-content {
  padding: 10px 0;
}

.current-row {
  background: #ecf5ff !important;
}
</style>
