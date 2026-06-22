<template>
  <div class="schedule-search-page">
    <div class="page-header">
      <h2>排课检索</h2>
      <div class="view-toggle">
        <el-button :type="viewMode === 'timetable' ? 'primary' : 'default'" @click="viewMode = 'timetable'">课程表视图</el-button>
        <el-button :type="viewMode === 'list' ? 'primary' : 'default'" @click="viewMode = 'list'">列表视图</el-button>
      </div>
    </div>

    <div class="search-panel">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="学期">
          <el-select v-model="searchForm.semesterId" placeholder="请选择学期" style="width: 200px;" :clearable="false">
            <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="教学周">
          <el-input v-model="searchForm.weekRange" placeholder="" style="width: 150px;"></el-input>
        </el-form-item>
        <el-form-item label="楼宇">
          <el-select v-model="searchForm.buildingId" placeholder="请选择楼宇" style="width: 200px;" @change="onBuildingChange">
            <el-option value="" label="全部"></el-option>
            <el-option v-for="building in buildingList" :key="building.id" :label="building.buildingName" :value="building.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="实验室/教室">
          <el-select v-model="searchForm.roomId" placeholder="请选择房间" style="width: 200px;">
            <el-option value="" label="全部"></el-option>
            <el-option v-for="room in filteredRooms" :key="room.id" :label="room.roomNumber" :value="room.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="专业">
          <el-select v-model="searchForm.majorId" placeholder="请选择专业" style="width: 200px;" @change="onMajorChange">
            <el-option value="" label="全部"></el-option>
            <el-option v-for="major in majorList" :key="major.id" :label="major.name" :value="major.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="searchForm.classId" placeholder="请选择班级" style="width: 200px;">
            <el-option value="" label="全部"></el-option>
            <el-option v-for="cls in filteredClasses" :key="cls.id" :label="cls.name" :value="cls.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="教师">
          <el-input v-model="searchForm.teacherName" placeholder="请输入教师姓名" style="width: 200px;"></el-input>
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="searchForm.courseId" placeholder="请选择课程" style="width: 200px;">
            <el-option value="" label="全部"></el-option>
            <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排课类型">
          <el-select v-model="searchForm.scheduleType" placeholder="请选择类型" style="width: 150px;">
            <el-option value="" label="全部"></el-option>
            <el-option value="centralized" label="集中排课"></el-option>
            <el-option value="reservation" label="预约"></el-option>
            <el-option value="teachingApply" label="授课申请"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">检索</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div v-if="viewMode === 'timetable'" class="timetable-view">
      <div class="timetable-container">
        <div class="timetable-header">
          <div class="header-cell"></div>
          <div class="header-cell" v-for="day in weekDays" :key="day.value">{{ day.label }}</div>
        </div>
        <div class="timetable-body">
          <div class="timetable-row" v-for="section in sections" :key="section.id">
            <div class="row-header">{{ section.sectionName }}</div>
            <div 
              class="schedule-cell" 
              v-for="day in weekDays" 
              :key="day.value"
              @click="handleCellClick(section.id, day.value)"
            >
              <div 
                v-for="schedule in getSchedulesBySectionAndDay(section.id, day.value)" 
                :key="schedule.id"
                :class="['schedule-item', schedule.status]"
              >
                <div class="schedule-course">{{ schedule.courseName }}</div>
                <div class="schedule-info">{{ schedule.className }}/{{ schedule.teacherName }}</div>
                <div class="schedule-room">{{ schedule.roomNumber }}</div>
                <div class="schedule-weeks">{{ formatWeekRange(schedule.weekRange) }}</div>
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

    <!-- 详情弹窗 -->
    <el-dialog title="详情" :visible.sync="detailDialogVisible" width="500px">
      <div v-if="currentSchedule" class="detail-content">
        <el-form :model="currentSchedule" label-width="140px">
          <template v-if="currentSchedule.type === 'reservation'">
            <el-form-item label="项目名称">
              {{ currentSchedule.courseName }}
            </el-form-item>
            <el-form-item label="项目类别">
              {{ currentSchedule.projectCategory }}
            </el-form-item>
            <el-form-item label="申请人">
              {{ currentSchedule.teacherName }}
            </el-form-item>
            <el-form-item label="申请人电话">
              {{ currentSchedule.applicantPhone }}
            </el-form-item>
            <el-form-item label="项目负责人">
              {{ currentSchedule.projectManager }}
            </el-form-item>
            <el-form-item label="负责人电话">
              {{ currentSchedule.managerPhone }}
            </el-form-item>
            <el-form-item label="参与班级">
              {{ currentSchedule.className }}
            </el-form-item>
            <el-form-item label="教学楼">
              {{ currentSchedule.buildingName }}
            </el-form-item>
            <el-form-item label="实验室/教室">
              {{ currentSchedule.roomNumber }}
            </el-form-item>
            <el-form-item label="教学周">
              {{ currentSchedule.weekRange }}
            </el-form-item>
            <el-form-item label="星期">
              {{ getWeekDayLabel(currentSchedule.weekday) }}
            </el-form-item>
            <el-form-item label="排课类型">
              {{ getScheduleTypeLabel(currentSchedule.scheduleType) }}
            </el-form-item>
            <el-form-item label="状态">
              <span :class="['status-tag', currentSchedule.status]">{{ getStatusLabel(currentSchedule.status) }}</span>
            </el-form-item>
          </template>
          <template v-else>
            <el-form-item label="课程名称">
              {{ currentSchedule.courseName }}
            </el-form-item>
            <el-form-item label="授课教师">
              {{ currentSchedule.teacherName }}
            </el-form-item>
            <el-form-item label="班级">
              {{ currentSchedule.className }}
            </el-form-item>
            <el-form-item label="教学楼">
              {{ currentSchedule.buildingName }}
            </el-form-item>
            <el-form-item label="实验室/教室">
              {{ currentSchedule.roomNumber }}
            </el-form-item>
            <el-form-item label="学期">
              {{ currentSchedule.semesterName }}
            </el-form-item>
            <el-form-item label="教学周">
              {{ currentSchedule.weekRange }}
            </el-form-item>
            <el-form-item label="星期">
              {{ getWeekDayLabel(currentSchedule.weekday) }}
            </el-form-item>
            <el-form-item label="节次">
              {{ currentSchedule.sectionName }}
            </el-form-item>
            <el-form-item label="排课类型">
              {{ getScheduleTypeLabel(currentSchedule.scheduleType) }}
            </el-form-item>
            <el-form-item label="状态">
              <span :class="['status-tag', currentSchedule.status]">{{ getStatusLabel(currentSchedule.status) }}</span>
            </el-form-item>
          </template>
        </el-form>
      </div>
    </el-dialog>

    <!-- 审批弹窗 -->
    <el-dialog title="审批预约" :visible.sync="approveDialogVisible" width="500px">
      <div v-if="currentSchedule" class="approve-form">
        <el-form :model="approveForm" label-width="100px">
          <el-form-item label="项目名称">
            <el-input :value="currentSchedule.courseName" disabled></el-input>
          </el-form-item>
          <el-form-item label="申请人">
            <el-input :value="currentSchedule.teacherName" disabled></el-input>
          </el-form-item>
          <el-form-item label="使用时间">
            <el-input :value="'第' + currentSchedule.weekRange + '周 ' + getWeekDayLabel(currentSchedule.weekday)" disabled></el-input>
          </el-form-item>
          <el-form-item label="审批意见">
            <el-input v-model="approveForm.remark" type="textarea" :rows="3" placeholder="请输入审批意见（选填）"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="rejectReservation">驳回</el-button>
        <el-button type="primary" @click="approveReservation">通过</el-button>
      </div>
    </el-dialog>

    <div v-if="viewMode === 'list'" class="list-view">
      <el-table :data="scheduleList" border style="width: 100%;">
        <el-table-column prop="courseName" label="课程名称" width="180"></el-table-column>
        <el-table-column prop="className" label="班级" width="120"></el-table-column>
        <el-table-column prop="teacherName" label="教师" width="120"></el-table-column>
        <el-table-column prop="roomNumber" label="实验室/教室" width="150"></el-table-column>
        <el-table-column prop="buildingName" label="楼宇" width="120"></el-table-column>
        <el-table-column prop="weekRange" label="教学周" width="100"></el-table-column>
        <el-table-column prop="weekday" label="星期" width="80">
          <template slot-scope="scope">
            {{ getWeekDayLabel(scope.row.weekday) }}
          </template>
        </el-table-column>
        <el-table-column prop="sectionName" label="节次" width="100"></el-table-column>
        <el-table-column prop="scheduleType" label="排课类型" width="120">
          <template slot-scope="scope">
            {{ getScheduleTypeLabel(scope.row.scheduleType) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <span :class="['status-tag', scope.row.status]">{{ getStatusLabel(scope.row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button v-if="scope.row.status === 'pending-reservation' || scope.row.status === 'pending-teaching'" type="text" @click="goToApproval(scope.row)">审批</el-button>
            <el-button type="text" @click="viewDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination 
        @size-change="handleSizeChange" 
        @current-change="handleCurrentChange"
        :current-page="pagination.pageNum"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper">
      </el-pagination>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ScheduleSearchPage',
  data() {
    return {
      viewMode: 'timetable',
      searchForm: {
        semesterId: '',
        weekRange: '',
        buildingId: '',
        roomId: '',
        majorId: '',
        classId: '',
        teacherName: '',
        courseId: '',
        scheduleType: ''
      },
      semesterList: [],
      buildingList: [],
      roomList: [],
      majorList: [],
      classList: [],
      teacherList: [],
      courseList: [],
      scheduleList: [],
      timetableData: [],
      sections: [],
      detailDialogVisible: false,
      approveDialogVisible: false,
      currentSchedule: null,
      currentUser: null,
      approveForm: {
        remark: ''
      },
      pagination: {
        pageNum: 1,
        pageSize: 20,
        total: 0
      },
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
  mounted() {
    this.loadCurrentUser()
    this.loadSemesters()
    this.loadBuildings()
    this.loadRooms()
    this.loadMajors()
    this.loadClasses()
    this.loadTeachers()
    this.loadCourses()
    this.loadSections()
    // search() 在 loadSemesters 中调用，确保学期选择后再搜索
  },
  computed: {
    filteredRooms() {
      if (!this.searchForm.buildingId) {
        return this.roomList
      }
      return this.roomList.filter(room => room.buildingId === this.searchForm.buildingId)
    },
    filteredClasses() {
      if (!this.searchForm.majorId) {
        return this.classList
      }
      return this.classList.filter(cls => cls.majorId === this.searchForm.majorId)
    }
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
    loadSemesters() {
      this.$axios.get(this.$httpUrl + '/semester/list').then(res => {
        if (res.data.code === 200) {
          this.semesterList = res.data.data.data || []
          // 自动选择第一个学期
          if (this.semesterList.length > 0 && !this.searchForm.semesterId) {
            this.searchForm.semesterId = this.semesterList[0].id
            // 学期选择后执行搜索
            this.search()
          }
        }
      })
    },
    loadBuildings() {
      this.$axios.get(this.$httpUrl + '/building/list').then(res => {
        if (res.data.code === 200) {
          this.buildingList = res.data.data || []
        }
      })
    },
    loadRooms() {
      this.$axios.get(this.$httpUrl + '/room/list').then(res => {
        if (res.data.code === 200) {
          this.roomList = res.data.data || []
        }
      })
    },
    loadMajors() {
      this.$axios.get(this.$httpUrl + '/major/list').then(res => {
        if (res.data.code === 200) {
          this.majorList = res.data.data || []
        }
      })
    },
    loadClasses() {
      this.$axios.get(this.$httpUrl + '/class/list').then(res => {
        if (res.data.code === 200) {
          this.classList = res.data.data || []
        }
      })
    },
    loadTeachers() {
      this.$axios.get(this.$httpUrl + '/user/list').then(res => {
        if (res.data.code === 200) {
          this.teacherList = (res.data.data || []).filter(u => u.roleId === 2)
        }
      })
    },
    loadCourses() {
      this.$axios.get(this.$httpUrl + '/course/list').then(res => {
        if (res.data.code === 200) {
          this.courseList = res.data.data.data || []
        }
      })
    },
    loadSections() {
      this.$axios.get(this.$httpUrl + '/section/list').then(res => {
        if (res.data.code === 200) {
          this.sections = res.data.data || []
        }
      })
    },
    onBuildingChange() {
      this.searchForm.roomId = ''
    },
    onMajorChange() {
      this.searchForm.classId = ''
    },
    search() {
      const params = {
        ...this.searchForm,
        pageNum: this.pagination.pageNum,
        pageSize: this.pagination.pageSize
      }
      // 确保数字类型参数正确转换
      if (params.roomId !== '' && params.roomId !== undefined && params.roomId !== null) {
        params.roomId = parseInt(params.roomId, 10)
        console.log('转换后roomId类型:', typeof params.roomId, '值:', params.roomId)
      } else {
        delete params.roomId
      }
      if (params.buildingId !== '' && params.buildingId !== undefined && params.buildingId !== null) {
        params.buildingId = parseInt(params.buildingId, 10)
      } else {
        delete params.buildingId
      }
      console.log('搜索参数:', params)
      this.$axios.get(this.$httpUrl + '/schedule/search', { params }).then(res => {
        if (res.data && res.data.code === 0 && res.data.data) {
          this.scheduleList = res.data.data.list || []
          this.pagination = {
            pageNum: res.data.data.pageNum || 1,
            pageSize: res.data.data.pageSize || 20,
            total: res.data.data.total || 0
          }
        } else {
          this.scheduleList = []
          this.$message.error(res.data?.msg || '查询失败，请稍后重试')
        }
      }).catch(() => {
        this.scheduleList = []
        this.$message.error('网络异常，请检查后端服务是否启动')
      })
    },
    reset() {
      // 重置时保留第一个学期作为默认选择
      const defaultSemesterId = this.semesterList.length > 0 ? this.semesterList[0].id : ''
      this.searchForm = {
        semesterId: defaultSemesterId,
        weekRange: '',
        buildingId: '',
        roomId: '',
        majorId: '',
        classId: '',
        teacherId: '',
        courseId: '',
        scheduleType: ''
      }
      this.pagination.pageNum = 1
    },
    getSchedulesBySectionAndDay(sectionId, day) {
      return this.scheduleList.filter(s => s.sectionId === sectionId && s.weekday === day)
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
    parseWeekRange(weekRange) {
      const weeks = new Set()
      
      if (typeof weekRange === 'string') {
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
    handleCellClick(sectionId, day) {
      const schedules = this.getSchedulesBySectionAndDay(sectionId, day)
      if (schedules.length === 1) {
        this.viewDetail(schedules[0])
      }
    },
    getWeekDayLabel(value) {
      const day = this.weekDays.find(d => d.value === value)
      return day ? day.label : value
    },
    getScheduleTypeLabel(type) {
      const labels = {
        'centralized': '集中排课',
        'experiment': '集中排课',
        'reservation': '预约',
        'teachingApply': '授课申请'
      }
      return labels[type] || type
    },
    getStatusLabel(status) {
      const labels = {
        'centralized': '正常',
        'approved-reservation': '已审批',
        'pending-reservation': '待审批',
        'approved-teaching': '已审批',
        'pending-teaching': '待审批',
        'cancelled': '已取消'
      }
      return labels[status] || status
    },
    goToApproval(schedule) {
      this.currentSchedule = schedule
      this.approveForm.remark = ''
      this.approveDialogVisible = true
    },
    approveReservation() {
      if (!this.currentUser) {
        this.$message.error('请先登录')
        return
      }
      if (!this.currentSchedule || !this.currentSchedule.reservationId) {
        this.$message.error('无法获取预约信息')
        return
      }

      this.$axios.post(this.$httpUrl + '/labReservation/approve', {
        id: this.currentSchedule.reservationId,
        status: 'approved',
        approverId: this.currentUser.id,
        approverName: this.currentUser.name,
        approveRemark: this.approveForm.remark,
        roleId: this.currentUser.roleId
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('审批通过')
          this.approveDialogVisible = false
          this.search()
        } else {
          this.$message.error(res.data.msg || '审批失败')
        }
      }).catch(err => {
        console.error('审批失败', err)
        this.$message.error(err.response?.data?.msg || '审批失败')
      })
    },
    rejectReservation() {
      if (!this.currentUser) {
        this.$message.error('请先登录')
        return
      }
      if (!this.currentSchedule || !this.currentSchedule.reservationId) {
        this.$message.error('无法获取预约信息')
        return
      }

      this.$axios.post(this.$httpUrl + '/labReservation/approve', {
        id: this.currentSchedule.reservationId,
        status: 'rejected',
        approverId: this.currentUser.id,
        approverName: this.currentUser.name,
        approveRemark: this.approveForm.remark,
        roleId: this.currentUser.roleId
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('已驳回')
          this.approveDialogVisible = false
          this.search()
        } else {
          this.$message.error(res.data.msg || '驳回失败')
        }
      }).catch(err => {
        console.error('驳回失败', err)
        this.$message.error(err.response?.data?.msg || '驳回失败')
      })
    },
    viewDetail(schedule) {
      this.currentSchedule = schedule
      this.detailDialogVisible = true
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.search()
    },
    handleCurrentChange(val) {
      this.pagination.pageNum = val
      this.search()
    }
  }
}
</script>

<style scoped>
.schedule-search-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
}

.view-toggle {
  display: flex;
  gap: 10px;
}

.search-panel {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.search-form {
  flex-wrap: wrap;
  gap: 15px;
}

.timetable-view {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.timetable-container {
  overflow-x: auto;
}

.timetable-header {
  display: flex;
  border-bottom: 1px solid #e6e6e6;
}

.header-cell {
  flex: 1;
  min-width: 100px;
  padding: 10px;
  text-align: center;
  font-weight: bold;
  border-right: 1px solid #e6e6e6;
}

.header-cell:first-child {
  width: 120px;
  min-width: 120px;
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
  width: 120px;
  padding: 10px;
  background: #f5f5f5;
  border-right: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: center;
}

.schedule-cell {
  flex: 1;
  min-width: 100px;
  min-height: 80px;
  border-right: 1px solid #e6e6e6;
  padding: 5px;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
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
}

.schedule-room {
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

.list-view {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.status-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-tag.centralized {
  background: #f5f5f5;
  color: #333;
}

.status-tag.approved-reservation,
.status-tag.approved-teaching {
  background: #e6f7ff;
  color: #1890ff;
}

.status-tag.pending-reservation,
.status-tag.pending-teaching {
  background: #fff7e6;
  color: #fa8c16;
}

.status-tag.cancelled {
  background: #f5f5f5;
  color: #999;
  text-decoration: line-through;
}

.el-pagination {
  margin-top: 20px;
  text-align: right;
}

.approve-form {
  padding: 10px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>