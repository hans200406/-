<template>
  <div class="teaching-grade-edit-page">
    <!-- 顶部导航栏 -->
    <div class="detail-header">
      <el-button icon="el-icon-arrow-left" @click="goBack">返回课程列表</el-button>
      <span class="header-title">{{ courseInfo.courseName || '成绩录入' }}</span>
      <div class="header-tags">
        <el-tag type="success" v-if="courseInfo.className">{{ courseInfo.className }}</el-tag>
        <el-tag type="warning" v-if="courseInfo.semesterName">{{ courseInfo.semesterName }}</el-tag>
      </div>
    </div>

    <!-- 权重配置区 -->
    <div class="section-card">
      <div class="section-title">
        权重配置
        <span class="weight-sum" :class="{ 'weight-error': weightSum !== 100 }">
          合计: {{ weightSum }}%
        </span>
      </div>
      <div class="weight-row">
        <div class="weight-item">
          <label>平时成绩</label>
          <el-input-number v-model="weightRegular" :min="0" :max="100" :precision="2" :step="1"
            size="small" @change="onWeightChange"></el-input-number>
          <span class="unit">%</span>
        </div>
        <div class="weight-item">
          <label>期末成绩</label>
          <el-input-number v-model="weightExam" :min="0" :max="100" :precision="2" :step="1"
            size="small" @change="onWeightChange"></el-input-number>
          <span class="unit">%</span>
        </div>
        <div class="weight-item">
          <label>实验成绩</label>
          <el-input-number v-model="weightExperiment" :min="0" :max="100" :precision="2" :step="1"
            size="small" @change="onWeightChange"></el-input-number>
          <span class="unit">%</span>
        </div>
        <el-button type="primary" size="small" @click="saveConfig" :loading="configSaving" style="margin-left: 20px;">
          保存权重
        </el-button>
      </div>
    </div>

    <!-- 学生成绩编辑区 -->
    <div class="section-card">
      <div class="section-title">
        学生成绩
        <span class="grade-stats">
          已录入 {{ filledCount }} / {{ studentList.length }} 人
        </span>
      </div>
      <el-table :data="studentList" border size="small" v-loading="studentLoading" max-height="500" stripe>
        <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>
        <el-table-column prop="no" label="学号" width="140"></el-table-column>
        <el-table-column prop="studentName" label="姓名" width="120"></el-table-column>
        <el-table-column label="平时成绩" width="140" align="center">
          <template slot-scope="scope">
            <el-input-number v-model="scope.row.regularScore" :min="0" :max="100" :precision="1"
              size="small" controls-position="right" placeholder="0-100"
              @change="calcTotalScore(scope.row)"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="期末成绩" width="140" align="center">
          <template slot-scope="scope">
            <el-input-number v-model="scope.row.examScore" :min="0" :max="100" :precision="1"
              size="small" controls-position="right" placeholder="0-100"
              @change="calcTotalScore(scope.row)"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="实验成绩" width="140" align="center">
          <template slot-scope="scope">
            <el-input-number v-model="scope.row.experimentScore" :min="0" :max="100" :precision="1"
              size="small" controls-position="right" placeholder="0-100"
              @change="calcTotalScore(scope.row)"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="总评成绩" width="120" align="center">
          <template slot-scope="scope">
            <span class="total-score" :class="{ 'has-score': scope.row.totalScore != null }">
              {{ scope.row.totalScore != null ? scope.row.totalScore : '-' }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="studentList.length === 0 && !studentLoading" class="empty-tip">
        暂无选课学生
      </div>

      <div class="action-row" v-if="studentList.length > 0">
        <el-button type="primary" icon="el-icon-upload" @click="saveGrades" :loading="gradeSaving" :disabled="weightSum < 99 || weightSum > 101">
          保存成绩
        </el-button>
        <el-button type="success" icon="el-icon-s-promotion" @click="publishGrades" :loading="gradePublishing">
          {{ publishStatus === 'published' ? '重新发布成绩' : '发布成绩（学生可见）' }}
        </el-button>
        <el-tag v-if="publishStatus === 'published'" type="success" size="small">已发布</el-tag>
        <span v-if="weightSum < 99 || weightSum > 101" class="action-hint">请先配置权重合计为100%</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TeachingGradeEditPage',
  data() {
    return {
      courseId: null,
      scheduleType: 'centralized',
      courseInfo: {},
      weightRegular: 33.33,
      weightExam: 33.33,
      weightExperiment: 33.34,
      configSaving: false,
      studentList: [],
      studentLoading: false,
      gradeSaving: false,
      gradePublishing: false,
      publishStatus: 'draft'
    }
  },
  computed: {
    weightSum() {
      const sum = (this.weightRegular || 0) + (this.weightExam || 0) + (this.weightExperiment || 0)
      return Math.round(sum * 100) / 100
    },
    filledCount() {
      return this.studentList.filter(s =>
        s.regularScore != null || s.examScore != null || s.experimentScore != null
      ).length
    }
  },
  mounted() {
    this.courseId = this.$route.params.id
    this.scheduleType = decodeURIComponent(this.$route.params.scheduleType || 'centralized')
    this.loadCourseInfo()
    this.loadConfig()
    this.loadStudentGrades()
  },
  methods: {
    loadCourseInfo() {
      const userStr = sessionStorage.getItem('CurUser')
      let currentUser = null
      if (userStr) {
        try { currentUser = JSON.parse(userStr) } catch (e) { /* ignore */ }
      }
      if (!currentUser || !currentUser.id) return

      this.$axios.get(this.$httpUrl + '/schedule/search', {
        params: { teacherId: currentUser.id, pageNum: 1, pageSize: 200 }
      }).then(res => {
        if (res.data && res.data.code === 0 && res.data.data) {
          const courses = res.data.data.list || []
          this.courseInfo = courses.find(c => c.id == this.courseId && (c.scheduleType || c.schedule_type) === this.scheduleType) || {}
        }
      })
    },
    goBack() { this.$router.push('/Seven/teachingGradeImport') },

    loadConfig() {
      if (!this.courseId) return
      this.$axios.get(this.$httpUrl + '/grade/config', {
        params: { scheduleId: this.courseId, scheduleType: this.scheduleType }
      }).then(res => {
        if (res.data && res.data.code === 0 && res.data.data) {
          const cfg = res.data.data
          this.weightRegular = Number(cfg.regularWeight) || 33.33
          this.weightExam = Number(cfg.examWeight) || 33.33
          this.weightExperiment = Number(cfg.experimentWeight) || 33.34
          this.publishStatus = cfg.status || 'draft'
        }
      }).catch(() => {})
    },
    saveConfig() {
      if (!this.courseId) return
      this.configSaving = true
      this.$axios.post(this.$httpUrl + '/grade/config/save', {
        scheduleId: this.courseId,
        scheduleType: this.scheduleType,
        regularWeight: this.weightRegular,
        examWeight: this.weightExam,
        experimentWeight: this.weightExperiment
      }).then(res => {
        this.configSaving = false
        if (res.data && res.data.code === 0) {
          this.$message.success('权重配置保存成功')
          this.studentList.forEach(s => this.calcTotalScore(s))
        } else {
          this.$message.warning(res.data.msg || '保存失败')
        }
      }).catch(() => {
        this.configSaving = false
        this.$message.error('保存失败')
      })
    },
    loadStudentGrades() {
      if (!this.courseId) return
      this.studentLoading = true
      this.$axios.get(this.$httpUrl + '/grade/students', {
        params: { scheduleId: this.courseId, scheduleType: this.scheduleType }
      }).then(res => {
        this.studentLoading = false
        if (res.data && res.data.code === 0) {
          this.studentList = (res.data.data || []).map(s => ({
            ...s,
            regularScore: s.regularScore != null ? Number(s.regularScore) : null,
            examScore: s.examScore != null ? Number(s.examScore) : null,
            experimentScore: s.experimentScore != null ? Number(s.experimentScore) : null,
            totalScore: s.totalScore != null ? Number(s.totalScore) : null
          }))
        } else {
          this.studentList = []
        }
      }).catch(() => {
        this.studentLoading = false
        this.studentList = []
      })
    },
    calcTotalScore(student) {
      const r = student.regularScore != null ? Number(student.regularScore) : 0
      const e = student.examScore != null ? Number(student.examScore) : 0
      const exp = student.experimentScore != null ? Number(student.experimentScore) : 0

      const hasAny = student.regularScore != null || student.examScore != null || student.experimentScore != null
      if (!hasAny) {
        student.totalScore = null
        return
      }

      const total = (r * this.weightRegular + e * this.weightExam + exp * this.weightExperiment) / 100
      student.totalScore = Math.round(total * 100) / 100
    },
    onWeightChange() {
      this.studentList.forEach(s => this.calcTotalScore(s))
    },
    saveGrades() {
      if (!this.courseId) return

      const grades = this.studentList
        .filter(s => s.regularScore != null || s.examScore != null || s.experimentScore != null)
        .map(s => ({
          studentId: s.studentId,
          regularScore: s.regularScore,
          examScore: s.examScore,
          experimentScore: s.experimentScore,
          totalScore: s.totalScore
        }))

      if (grades.length === 0) {
        this.$message.warning('没有需要保存的成绩')
        return
      }

      this.gradeSaving = true
      this.$axios.post(this.$httpUrl + '/grade/save', {
        scheduleId: this.courseId,
        scheduleType: this.scheduleType,
        grades: grades
      }).then(res => {
        this.gradeSaving = false
        if (res.data && res.data.code === 0) {
          this.$message.success(res.data.msg || '成绩保存成功')
        } else {
          this.$message.warning(res.data.msg || '保存失败')
        }
      }).catch(() => {
        this.gradeSaving = false
        this.$message.error('保存失败')
      })
    },
    publishGrades() {
      if (!this.courseId) return
      this.gradePublishing = true
      this.$axios.post(this.$httpUrl + '/grade/publish', {
        scheduleId: this.courseId,
        scheduleType: this.scheduleType
      }).then(res => {
        this.gradePublishing = false
        if (res.data && res.data.code === 0) {
          this.publishStatus = 'published'
          this.$message.success(res.data.msg || '成绩已发布，学生可查看')
        } else {
          this.$message.warning(res.data.msg || '发布失败')
        }
      }).catch(() => {
        this.gradePublishing = false
        this.$message.error('发布失败')
      })
    }
  }
}
</script>

<style scoped>
.teaching-grade-edit-page {
  padding: 24px;
}
.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.header-tags {
  display: flex;
  gap: 6px;
}

.section-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.weight-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.weight-item {
  display: flex;
  align-items: center;
  gap: 6px;
  background: #f5f7fa;
  border-radius: 6px;
  padding: 6px 12px;
}
.weight-item label {
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}
.weight-item .unit {
  font-size: 13px;
  color: #909399;
}
.weight-sum {
  font-size: 14px;
  font-weight: normal;
  color: #67c23a;
}
.weight-sum.weight-error {
  color: #f56c6c;
}

.grade-stats {
  font-size: 13px;
  font-weight: normal;
  color: #409eff;
}

.total-score {
  font-size: 14px;
  color: #c0c4cc;
}
.total-score.has-score {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
}

.action-row {
  margin-top: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.action-hint {
  font-size: 12px;
  color: #e6a23c;
}

.empty-tip {
  text-align: center;
  color: #999;
  padding: 40px 0;
  font-size: 14px;
}
</style>