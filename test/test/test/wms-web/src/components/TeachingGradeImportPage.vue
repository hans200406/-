<template>
  <div class="teaching-grade-import-page">
    <!-- 顶部筛选栏 -->
    <div class="page-header">
      <div class="header-left">
        <span class="tab active">课程成绩导入</span>
      </div>
      <div class="header-right">
        <el-select v-model="searchForm.semesterId" placeholder="学期" style="width: 160px;" clearable @change="search">
          <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
        </el-select>
        <el-input v-model="filterKeyword" placeholder="搜索课程" prefix-icon="el-icon-search"
                  style="width: 200px;" clearable></el-input>
        <el-button type="primary" icon="el-icon-search" @click="search">查询</el-button>
        <el-button icon="el-icon-refresh" @click="reset">重置</el-button>
      </div>
    </div>

    <!-- 课程卡片网格 -->
    <div class="course-grid-wrapper" v-loading="courseLoading">
      <div class="course-grid">
        <div v-for="(course, index) in filteredCourses" :key="'grade-course-' + index + '-' + (course.id || '')"
             class="course-card"
             @click="goToEdit(course)">
          <div class="card-cover" :style="{ background: getCardColor(course.id) }">
            <div class="cover-text">{{ getCoverText(course.courseName) }}</div>
            <div class="card-badge" :class="'badge-' + course.status">
              {{ getStatusLabel(course.status) }}
            </div>
            <div v-if="hasGradeData[course.id]" class="has-grade-badge">
              已录入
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
        <div v-if="!courseLoading && filteredCourses.length === 0" class="empty-tip">
          暂无开设课程
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TeachingGradeImportPage',
  data() {
    return {
      currentUser: null,
      semesterList: [],
      courseList: [],
      courseLoading: false,
      searchForm: {
        semesterId: ''
      },
      filterKeyword: '',
      hasGradeData: {} // 记录哪些课程已有成绩数据
    }
  },
  computed: {
    filteredCourses() {
      let list = this.courseList
      if (this.searchForm.semesterId) {
        list = list.filter(c => c.semesterId === this.searchForm.semesterId)
      }
      if (this.filterKeyword && this.filterKeyword.trim()) {
        const kw = this.filterKeyword.trim().toLowerCase()
        list = list.filter(c =>
          (c.courseName && c.courseName.toLowerCase().includes(kw)) ||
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

      this.courseLoading = true
      const params = {
        teacherId: this.currentUser.id,
        pageNum: 1,
        pageSize: 200
      }
      if (this.searchForm.semesterId) {
        params.semesterId = this.searchForm.semesterId
      }

      this.$axios.get(this.$httpUrl + '/schedule/search', { params }).then(res => {
        this.courseLoading = false
        if (res.data && res.data.code === 0 && res.data.data) {
          this.courseList = res.data.data.list || []
        } else {
          this.courseList = []
        }
      }).catch(() => {
        this.courseLoading = false
        this.courseList = []
      })
    },
    reset() {
      this.searchForm.semesterId = ''
      this.filterKeyword = ''
      this.search()
    },
    goToEdit(course) {
      // 标记已访问，保存后回填标记
      this.$set(this.hasGradeData, course.id, true)
      const st = encodeURIComponent(course.scheduleType || course.schedule_type || 'centralized')
      this.$router.push('/Seven/teachingGradeEdit/' + course.id + '/' + st)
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
    getStatusLabel(status) {
      const map = {
        centralized: '已排课',
        'approved-reservation': '已通过',
        'pending-reservation': '待审批',
        'approved-teaching': '已通过',
        'pending-teaching': '待审批',
        cancelled: '已取消'
      }
      return map[status] || status || '-'
    }
  }
}
</script>

<style scoped>
.teaching-grade-import-page {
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
.has-grade-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 11px;
  color: #fff;
  background-color: #67c23a;
}
.badge-centralized { background-color: #409eff; }
.badge-approved-reservation,
.badge-approved-teaching { background-color: #67c23a; }
.badge-pending-reservation,
.badge-pending-teaching { background-color: #e6a23c; }
.badge-cancelled { background-color: #f56c6c; }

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