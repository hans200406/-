<template>
  <div class="student-grade-page">
    <div class="page-header">
      <h2>课程成绩查询</h2>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <el-select v-model="searchForm.semesterId" placeholder="学期" clearable style="width: 180px;">
        <el-option v-for="s in semesterList" :key="s.id" :label="s.semesterName" :value="s.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.nature" placeholder="课程属性" clearable style="width: 160px;">
        <el-option label="必修" value="必修"></el-option>
        <el-option label="选修" value="选修"></el-option>
        <el-option label="实践" value="实践"></el-option>
        <el-option label="其他" value="其他"></el-option>
      </el-select>
      <el-button type="primary" icon="el-icon-search" @click="search">查询</el-button>
      <el-button icon="el-icon-refresh" @click="reset">重置</el-button>
    </div>

    <!-- 成绩表格 -->
    <div class="table-wrapper" v-loading="loading">
      <el-table :data="gradeList" border stripe size="small" empty-text="未查询到数据"
                :header-cell-style="{ background: '#f5f7fa', color: '#303133' }">
        <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>
        <el-table-column prop="courseName" label="课程名称" min-width="150"></el-table-column>
        <el-table-column prop="nature" label="课程属性" width="100" align="center">
          <template slot-scope="scope">
            <el-tag size="small">{{ scope.row.nature || '-' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="className" label="班级" width="120"></el-table-column>
        <el-table-column prop="semesterName" label="学期" min-width="160"></el-table-column>
        <el-table-column prop="teacherName" label="授课教师" width="100"></el-table-column>
        <el-table-column label="总评成绩" width="120" align="center">
          <template slot-scope="scope">
            <span v-if="scope.row.totalScore != null" class="total-score">
              {{ scope.row.totalScore }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="gradeList.length > 0" class="table-footer">
        共 {{ gradeList.length }} 条记录
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'StudentGradePage',
  data() {
    return {
      currentUser: null,
      semesterList: [],
      searchForm: {
        semesterId: '',
        nature: ''
      },
      gradeList: [],
      loading: false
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
        try { this.currentUser = JSON.parse(userStr) } catch (e) { /* ignore */ }
      }
    },
    loadSemesters() {
      this.$axios.get(this.$httpUrl + '/semester/list').then(res => {
        if (res.data.code === 200) {
          this.semesterList = res.data.data.data || []
        }
      })
    },
    search() {
      if (!this.currentUser || !this.currentUser.id) return
      this.loading = true

      const params = { studentId: this.currentUser.id }
      if (this.searchForm.semesterId) params.semesterId = this.searchForm.semesterId
      if (this.searchForm.nature) params.nature = this.searchForm.nature

      this.$axios.get(this.$httpUrl + '/grade/myGrades', { params }).then(res => {
        this.loading = false
        if (res.data && res.data.code === 0) {
          this.gradeList = res.data.data || []
        } else {
          this.gradeList = []
        }
      }).catch(() => {
        this.loading = false
        this.gradeList = []
      })
    },
    reset() {
      this.searchForm.semesterId = ''
      this.searchForm.nature = ''
      this.gradeList = []
    }
  }
}
</script>

<style scoped>
.student-grade-page {
  padding: 24px;
}
.page-header h2 {
  margin: 0 0 20px 0;
  font-size: 20px;
  color: #303133;
}

.filter-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.table-wrapper {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.total-score {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
}

.table-footer {
  text-align: right;
  font-size: 13px;
  color: #909399;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  margin-top: -1px;
}
</style>