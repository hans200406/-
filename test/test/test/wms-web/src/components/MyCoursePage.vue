<template>
  <div class="my-course-page">
    <div class="page-header">
      <h2>我学的课</h2>
      <el-button type="primary" size="small" icon="el-icon-plus" @click="openJoinDialog">加入课程</el-button>
    </div>

    <div class="course-grid-wrapper" v-loading="loading">
      <div class="course-grid">
        <div v-for="(course, index) in courseList" :key="'my-course-' + index + '-' + (course.id || '')"
             class="course-card"
             @click="goToDetail(course)">
          <div class="card-cover" :style="{ background: getCardColor(course.id) }">
            <div class="cover-text">{{ getCoverText(course.courseName) }}</div>
            <div class="card-badge" :class="'badge-' + course.status">
              {{ getStatusLabel(course.status) }}
            </div>
          </div>
          <div class="card-body">
            <div class="card-title">{{ course.courseName || '未命名课程' }}</div>
            <div class="card-teacher">{{ course.teacherName || '未知教师' }}</div>
            <div class="card-info">
              <span v-if="course.className">{{ course.className }}</span>
              <span v-if="course.semesterName">{{ course.semesterName }}</span>
            </div>
          </div>
        </div>
        <div v-if="!loading && courseList.length === 0" class="empty-tip">
          暂无选课记录，点击上方"加入课程"搜索并加入
        </div>
      </div>
    </div>

    <!-- 加入课程弹窗 -->
    <el-dialog title="加入课程" :visible.sync="joinDialogVisible" width="560px" :close-on-click-modal="false">
      <div class="join-search-bar">
        <el-input v-model="searchKeyword" placeholder="输入课程名称或教师姓名搜索" 
                  @keyup.enter.native="searchCourses" clearable>
          <el-button slot="append" icon="el-icon-search" @click="searchCourses" :loading="searchLoading">搜索</el-button>
        </el-input>
      </div>
      <div class="join-result-list" v-loading="searchLoading">
        <div v-if="searchResults.length > 0" style="margin-top: 12px;">
          <div v-for="course in searchResults" :key="course.scheduleType + '-' + course.id" class="join-course-item">
            <div class="join-course-info">
              <div class="join-course-name">{{ course.courseName }}</div>
              <div class="join-course-meta">
                <span>教师: {{ course.teacherName }}</span>
                <span v-if="course.className">班级: {{ course.className }}</span>
              </div>
            </div>
            <el-button v-if="course.enrolled" type="info" size="small" disabled>已加入</el-button>
            <el-button v-else type="primary" size="small" @click="joinCourse(course)" :loading="course._joining">加入</el-button>
          </div>
        </div>
        <div v-if="!searchLoading && searched && searchResults.length === 0" class="no-result">
          未找到匹配的课程
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'MyCoursePage',
  data() {
    return {
      currentUser: null,
      courseList: [],
      loading: false,
      joinDialogVisible: false,
      searchKeyword: '',
      searchLoading: false,
      searchResults: [],
      searched: false
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadMyCourses()
  },
  methods: {
    loadCurrentUser() {
      const userStr = sessionStorage.getItem('CurUser')
      if (userStr) {
        try { this.currentUser = JSON.parse(userStr) } catch (e) { /* ignore */ }
      }
    },
    loadMyCourses() {
      if (!this.currentUser || !this.currentUser.id) return
      this.loading = true
      this.$axios.get(this.$httpUrl + '/schedule/myCourses', {
        params: { studentId: this.currentUser.id }
      }).then(res => {
        this.loading = false
        if (res.data && res.data.code === 0 && res.data.data) {
          this.courseList = res.data.data.list || res.data.data || []
        } else {
          this.courseList = []
        }
      }).catch(() => {
        this.loading = false
        this.courseList = []
      })
    },
    goToDetail(course) {
      if (course.id) {
        const type = course.scheduleType || 'centralized'
        this.$router.push('/Seven/studentCourseDetail/' + type + '/' + course.id)
      }
    },
    openJoinDialog() {
      this.searchKeyword = ''
      this.searchResults = []
      this.searched = false
      this.joinDialogVisible = true
    },
    searchCourses() {
      if (!this.searchKeyword.trim()) return
      this.searchLoading = true
      this.searched = true
      this.$axios.get(this.$httpUrl + '/schedule/searchAllCourses', {
        params: { keyword: this.searchKeyword.trim(), studentId: this.currentUser.id }
      }).then(res => {
        this.searchLoading = false
        if (res.data && res.data.code === 0 && res.data.data) {
          this.searchResults = (res.data.data || []).map(c => ({ ...c, _joining: false }))
        } else {
          this.searchResults = []
        }
      }).catch(() => {
        this.searchLoading = false
        this.searchResults = []
      })
    },
    joinCourse(course) {
      this.$set(course, '_joining', true)
      this.$axios.post(this.$httpUrl + '/schedule/joinCourse', {
        studentId: this.currentUser.id,
        scheduleId: course.id,
        scheduleType: course.scheduleType || 'centralized'
      }).then(res => {
        this.$set(course, '_joining', false)
        if (res.data && res.data.code === 0) {
          this.$message.success('加入成功')
          this.$set(course, 'enrolled', true)
          this.loadMyCourses()
        } else {
          this.$message.warning(res.data.msg || '加入失败')
        }
      }).catch(() => {
        this.$set(course, '_joining', false)
        this.$message.error('加入失败，请重试')
      })
    },
    getCardColor(id) {
      const colors = [
        'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
        'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
        'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
        'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
        'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)'
      ]
      return colors[id % colors.length]
    },
    getCoverText(name) { return name ? name.substring(0, 2) : '课' },
    getStatusLabel(status) {
      const map = { centralized: '已排课', 'approved-reservation': '已通过', 'approved-teaching': '已通过', cancelled: '已取消' }
      return map[status] || status || '-'
    }
  }
}
</script>

<style scoped>
.my-course-page {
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
}
.page-header h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}
.course-grid-wrapper {
  flex: 1;
  overflow-y: auto;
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
  display: flex; align-items: center; justify-content: center;
  position: relative; overflow: hidden;
}
.cover-text {
  font-size: 36px; font-weight: bold; color: rgba(255,255,255,0.85); letter-spacing: 2px;
}
.card-badge {
  position: absolute; top: 10px; left: 10px;
  padding: 2px 10px; border-radius: 12px; font-size: 12px; color: #fff;
}
.badge-centralized { background-color: #409eff; }
.badge-approved-reservation,
.badge-approved-teaching { background-color: #67c23a; }
.badge-cancelled { background-color: #f56c6c; }
.card-body { padding: 16px; }
.card-title { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 6px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.card-teacher { font-size: 13px; color: #909399; margin-bottom: 8px; }
.card-info { font-size: 12px; color: #b0b0b0; display: flex; gap: 8px; flex-wrap: wrap; }
.empty-tip { grid-column: 1 / -1; text-align: center; color: #999; padding: 60px 0; font-size: 14px; }

.join-search-bar { margin-bottom: 4px; }
.join-result-list { min-height: 60px; }
.join-course-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 10px 12px; border-bottom: 1px solid #f0f0f0;
}
.join-course-item:last-child { border-bottom: none; }
.join-course-name { font-size: 14px; font-weight: 500; color: #303133; }
.join-course-meta { font-size: 12px; color: #909399; margin-top: 4px; display: flex; gap: 12px; }
.no-result { text-align: center; padding: 30px 0; color: #999; font-size: 13px; }
</style>