<template>
  <div class="teaching-course-management-page">
    <div class="page-header">
      <div class="header-left">
        <span class="tab active">我教的课</span>
      </div>
      <div class="header-right">
        <el-select v-model="searchForm.semesterId" placeholder="学期" style="width: 160px;" clearable @change="search">
          <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
        </el-select>
        <el-select v-model="searchForm.scheduleType" placeholder="排课类型" style="width: 140px;" clearable @change="search">
          <el-option value="centralized" label="集中排课"></el-option>
          <el-option value="reservation" label="预约"></el-option>
          <el-option value="teachingApply" label="授课申请"></el-option>
        </el-select>
        <el-input v-model="filterKeyword" placeholder="搜索课程" prefix-icon="el-icon-search"
                  style="width: 200px;" clearable></el-input>
        <el-button type="primary" icon="el-icon-search" @click="search">查询</el-button>
        <el-button icon="el-icon-refresh" @click="reset">重置</el-button>
      </div>
    </div>

    <!-- 卡片网格（可滚动区域） -->
    <div class="course-grid-wrapper" v-loading="loading">
      <div class="course-grid">
        <div v-for="course in filteredCourses" :key="course.id" class="course-card" @click="goToDetail(course)">
          <div class="card-cover" :style="{ background: getCardColor(course.id) }">
            <div class="cover-text">{{ getCoverText(course.courseName) }}</div>
            <div class="card-badge" :class="'badge-' + course.status">
              {{ getStatusLabel(course.status) }}
            </div>
            <div class="card-actions" @click.stop>
              <el-button size="mini" type="primary" plain @click="openStudentDialog(course)">管理学生</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="card-title">{{ course.courseName || '未命名课程' }}</div>
            <div class="card-teacher">{{ course.teacherName || '未知教师' }}</div>
            <div class="card-info">
              <span v-if="course.className">{{ course.className }}</span>
              <span v-if="course.semesterName">{{ course.semesterName }}</span>
              <span v-if="course.weekRange">{{ course.weekRange }}</span>
              <span v-if="course.roomNumber">{{ course.roomNumber }}</span>
            </div>
          </div>
        </div>
        <div v-if="!loading && filteredCourses.length === 0" class="empty-tip">
          暂无开设课程
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <el-pagination
      style="margin-top: 16px; text-align: right;"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pagination.pageNum"
      :page-sizes="[10, 20, 50, 100]"
      :page-size="pagination.pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="pagination.total">
    </el-pagination>

    <!-- 学生管理弹窗 -->
    <el-dialog title="学生管理" :visible.sync="studentDialogVisible" width="700px" @close="closeStudentDialog">
      <div style="margin-bottom: 10px; font-size: 14px; color: #606266;">
        课程：<strong>{{ currentCourse.courseName }}</strong>
      </div>

      <!-- 搜索区域 -->
      <div style="margin: 15px 0; display: flex; gap: 10px;">
        <el-input v-model="studentSearchKeyword" placeholder="输入学号或姓名搜索学生"
                  style="width: 250px;" @keyup.enter.native="searchStudents" clearable></el-input>
        <el-button type="primary" @click="searchStudents" :loading="studentSearchLoading">搜索</el-button>
      </div>

      <!-- 搜索结果 -->
      <div v-if="studentSearchResults.length > 0" style="margin-bottom: 15px;">
        <h4>搜索结果</h4>
        <el-table :data="studentSearchResults" border size="small" max-height="200">
          <el-table-column prop="no" label="学号" width="120"></el-table-column>
          <el-table-column prop="name" label="姓名" width="120"></el-table-column>
          <el-table-column label="操作" width="80">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click="addStudentToCourse(scope.row)">添加</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else-if="studentSearchKeyword && !studentSearchLoading" style="color: #999; margin-bottom: 15px;">
        未搜索到匹配的学生
      </div>

      <!-- 已添加学生列表 -->
      <h4>已添加学生 ({{ enrolledStudents.length }})</h4>
      <el-table :data="enrolledStudents" border size="small" max-height="300" v-loading="enrolledLoading">
        <el-table-column prop="no" label="学号" width="120"></el-table-column>
        <el-table-column prop="studentName" label="姓名" width="120"></el-table-column>
        <el-table-column prop="addTime" label="添加时间" width="180"></el-table-column>
        <el-table-column label="操作" width="80">
          <template slot-scope="scope">
            <el-button type="text" size="small" style="color: #f56c6c;" @click="removeStudentFromCourse(scope.row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div slot="footer">
        <el-button @click="studentDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'TeachingCourseManagementPage',
  data() {
    return {
      loading: false,
      currentUser: null,
      semesterList: [],
      courseList: [],
      searchForm: {
        semesterId: '',
        scheduleType: ''
      },
      pagination: {
        pageNum: 1,
        pageSize: 20,
        total: 0
      },
      filterKeyword: '',
      weekDays: [
        { value: 1, label: '周一' },
        { value: 2, label: '周二' },
        { value: 3, label: '周三' },
        { value: 4, label: '周四' },
        { value: 5, label: '周五' },
        { value: 6, label: '周六' },
        { value: 7, label: '周日' }
      ],
      // 学生管理
      studentDialogVisible: false,
      currentCourse: {},
      studentSearchKeyword: '',
      studentSearchResults: [],
      studentSearchLoading: false,
      enrolledStudents: [],
      enrolledLoading: false
    }
  },
  computed: {
    filteredCourses() {
      let list = this.courseList
      if (this.filterKeyword && this.filterKeyword.trim()) {
        const kw = this.filterKeyword.trim().toLowerCase()
        list = list.filter(c =>
          (c.courseName && c.courseName.toLowerCase().includes(kw)) ||
          (c.teacherName && c.teacherName.toLowerCase().includes(kw)) ||
          (c.className && c.className.toLowerCase().includes(kw))
        )
      }
      return list
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadSemesters()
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
          if (this.semesterList.length > 0 && !this.searchForm.semesterId) {
            this.searchForm.semesterId = this.semesterList[0].id
          }
          this.search()
        }
      })
    },
    search() {
      if (!this.currentUser || !this.currentUser.id) {
        this.courseList = []
        return
      }

      this.loading = true
      const params = {
        teacherId: this.currentUser.id,
        pageNum: this.pagination.pageNum,
        pageSize: this.pagination.pageSize
      }
      if (this.searchForm.semesterId) {
        params.semesterId = this.searchForm.semesterId
      }
      if (this.searchForm.scheduleType) {
        params.scheduleType = this.searchForm.scheduleType
      }

      this.$axios.get(this.$httpUrl + '/schedule/search', { params }).then(res => {
        this.loading = false
        if (res.data && res.data.code === 0 && res.data.data) {
          this.courseList = res.data.data.list || []
          this.pagination.total = res.data.data.total || 0
        } else {
          this.courseList = []
        }
      }).catch(() => {
        this.loading = false
        this.courseList = []
      })
    },
    reset() {
      this.searchForm.scheduleType = ''
      this.pagination.pageNum = 1
      this.search()
    },
    handleSizeChange(pageSize) {
      this.pagination.pageSize = pageSize
      this.pagination.pageNum = 1
      this.search()
    },
    handleCurrentChange(pageNum) {
      this.pagination.pageNum = pageNum
      this.search()
    },
    getWeekDayLabel(weekday) {
      const day = this.weekDays.find(d => d.value === weekday)
      return day ? day.label : ''
    },
    getScheduleTypeLabel(type) {
      const map = {
        centralized: '集中排课',
        reservation: '预约',
        teachingApply: '授课申请'
      }
      return map[type] || type || ''
    },
    getStatusLabel(status) {
      const map = {
        centralized: '已排课',
        'approved-reservation': '已通过',
        'pending-reservation': '待审批',
        'approved-teaching': '已通过',
        'pending-teaching': '待审批',
        cancelled: '已取消'
      }
      return map[status] || status || ''
    },
    goToDetail(course) {
      const type = course.type || 'schedule'
      this.$router.push('/Seven/teacherCourseDetail/' + type + '/' + course.id)
    },
    // ==================== 卡片样式 ====================
    getCardColor(id) {
      const colors = [
        'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
        'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
        'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
        'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
        'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)',
        'linear-gradient(135deg, #fccb90 0%, #d57eeb 100%)',
        'linear-gradient(135deg, #e0c3fc 0%, #8ec5fc 100%)'
      ]
      return colors[id % colors.length]
    },
    getCoverText(name) {
      return name ? name.substring(0, 2) : '课'
    },
    // ==================== 学生管理 ====================
    openStudentDialog(row) {
      this.currentCourse = row
      this.studentDialogVisible = true
      this.studentSearchKeyword = ''
      this.studentSearchResults = []
      this.loadEnrolledStudents()
    },
    closeStudentDialog() {
      this.studentSearchKeyword = ''
      this.studentSearchResults = []
      this.enrolledStudents = []
      this.currentCourse = {}
    },
    searchStudents() {
      if (!this.studentSearchKeyword.trim()) {
        this.$message.warning('请输入学号或姓名')
        return
      }
      this.studentSearchLoading = true
      this.$axios.get(this.$httpUrl + '/schedule/searchStudent', {
        params: { keyword: this.studentSearchKeyword.trim() }
      }).then(res => {
        this.studentSearchLoading = false
        if (res.data && res.data.code === 0) {
          this.studentSearchResults = res.data.data || []
        } else {
          this.studentSearchResults = []
        }
      }).catch(() => {
        this.studentSearchLoading = false
        this.studentSearchResults = []
      })
    },
    addStudentToCourse(student) {
      this.$axios.post(this.$httpUrl + '/schedule/addStudent', {
        scheduleId: this.currentCourse.id,
        studentId: student.id,
        scheduleType: this.currentCourse.scheduleType || this.currentCourse.type || 'centralized'
      }).then(res => {
        if (res.data && res.data.code === 0) {
          this.$message.success('添加成功')
          this.loadEnrolledStudents()
          this.studentSearchResults = this.studentSearchResults.filter(s => s.id !== student.id)
        } else {
          this.$message.warning(res.data.msg || '添加失败')
        }
      }).catch(() => {
        this.$message.error('添加失败')
      })
    },
    loadEnrolledStudents() {
      this.enrolledLoading = true
      this.$axios.get(this.$httpUrl + '/schedule/students', {
        params: { scheduleId: this.currentCourse.id, scheduleType: this.currentCourse.scheduleType || this.currentCourse.type || 'centralized' }
      }).then(res => {
        this.enrolledLoading = false
        if (res.data && res.data.code === 0) {
          this.enrolledStudents = res.data.data || []
        } else {
          this.enrolledStudents = []
        }
      }).catch(() => {
        this.enrolledLoading = false
        this.enrolledStudents = []
      })
    },
    removeStudentFromCourse(student) {
      this.$confirm('确定要将学生 ' + student.studentName + '(' + student.no + ') 从课程中移除吗？', '确认移除', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + '/schedule/removeStudent', {
          scheduleId: this.currentCourse.id,
          studentId: student.studentId,
          scheduleType: this.currentCourse.scheduleType || this.currentCourse.type || 'centralized'
        }).then(res => {
          if (res.data && res.data.code === 0) {
            this.$message.success('移除成功')
            this.loadEnrolledStudents()
          } else {
            this.$message.warning(res.data.msg || '移除失败')
          }
        }).catch(() => {
          this.$message.error('移除失败')
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.teaching-course-management-page {
  padding: 24px;
  height: calc(100vh - 84px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-shrink: 0;
}
.header-left .tab {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}
.header-left .tab.active {
  color: #409eff;
  border-bottom: 2px solid #409eff;
  padding-bottom: 4px;
}
.header-right {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* 可滚动卡片区域 */
.course-grid-wrapper {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding-right: 4px;
}
.course-grid-wrapper::-webkit-scrollbar {
  width: 6px;
}
.course-grid-wrapper::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 3px;
}
.course-grid-wrapper::-webkit-scrollbar-track {
  background: transparent;
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}
.course-card {
  border-radius: 12px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  transition: all 0.3s ease;
  cursor: pointer;
}
.course-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}

.card-cover {
  height: 160px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.cover-text {
  font-size: 36px;
  font-weight: bold;
  color: rgba(255,255,255,0.85);
  letter-spacing: 2px;
}
.card-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 2px 10px;
  border-radius: 12px;
  font-size: 12px;
  color: #fff;
}
.badge-centralized { background-color: #409eff; }
.badge-approved-reservation,
.badge-approved-teaching { background-color: #67c23a; }
.badge-pending-reservation,
.badge-pending-teaching { background-color: #e6a23c; }
.badge-cancelled { background-color: #f56c6c; }

.card-actions {
  position: absolute;
  top: 10px;
  right: 10px;
  opacity: 0;
  transition: opacity 0.3s;
}
.course-card:hover .card-actions {
  opacity: 1;
}

.card-body {
  padding: 16px;
}
.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.card-teacher {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}
.card-info {
  font-size: 12px;
  color: #b0b0b0;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.empty-tip {
  grid-column: 1 / -1;
  text-align: center;
  color: #999;
  padding: 60px 0;
  font-size: 14px;
}
</style>