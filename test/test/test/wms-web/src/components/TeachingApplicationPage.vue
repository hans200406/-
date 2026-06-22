<template>
  <div class="teaching-application-page">
    <div class="page-header">
      <h2>授课申请</h2>
    </div>

    <el-tabs v-model="activeTab" type="card">
      <!-- 授课申请列表 -->
      <el-tab-pane label="我的申请" name="list">
        <div class="filter-bar">
          <el-select v-model="statusFilter" placeholder="全部状态" style="width: 150px;" @change="loadApplications" clearable>
            <el-option label="待审批" value="pending"></el-option>
            <el-option label="已审批" value="approved"></el-option>
            <el-option label="已驳回" value="rejected"></el-option>
          </el-select>
          <el-button type="primary" @click="showApplyDialog">申请授课</el-button>
        </div>

        <el-table :data="applicationList" border style="width: 100%;">
          <el-table-column prop="courseName" label="课程名称" width="180"></el-table-column>
          <el-table-column prop="major" label="专业" width="160"></el-table-column>
          <el-table-column prop="grade" label="年级" width="120"></el-table-column>
          <el-table-column prop="className" label="班级" width="160"></el-table-column>
          <el-table-column label="上课时间" width="180">
            <template slot-scope="scope">
              第{{ scope.row.weeks }}周 {{ getWeekDayLabel(scope.row.weekday) }} {{ scope.row.sectionName }}
            </template>
          </el-table-column>
          <el-table-column prop="expectedRoomName" label="期望实验室" width="150">
            <template slot-scope="scope">
              {{ scope.row.expectedRoomName || '未指定' }}
            </template>
          </el-table-column>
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
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button v-if="scope.row.status === 'pending'" type="text" @click="cancelApplication(scope.row)">取消</el-button>
              <el-button type="text" @click="viewDetail(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination 
          @size-change="handleSizeChange" 
          @current-change="handlePageChange"
          :current-page="pagination.pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper">
        </el-pagination>
      </el-tab-pane>
    </el-tabs>

    <!-- 申请授课对话框 -->
    <el-dialog title="申请授课" :visible.sync="applyDialogVisible" width="700px">
      <div class="apply-steps">
        <el-steps :active="applyStep" finish-status="success">
          <el-step title="选择教学任务"></el-step>
          <el-step title="填写申请信息"></el-step>
        </el-steps>

        <!-- 步骤1：选择教学任务 -->
        <div v-if="applyStep === 0" class="step-content">
          <div class="task-list">
            <el-table :data="taskList" border style="width: 100%;" highlight-current-row @row-click="selectTask">
              <el-table-column prop="course" label="课程名称" width="180"></el-table-column>
              <el-table-column prop="teacher" label="授课教师" width="120"></el-table-column>
              <el-table-column prop="classField" label="班级" width="150"></el-table-column>
              <el-table-column prop="weeklyHours" label="周学时" width="80"></el-table-column>
              <el-table-column prop="startWeek" label="起始周" width="80"></el-table-column>
              <el-table-column prop="endWeek" label="结束周" width="80"></el-table-column>
            </el-table>
          </div>
          <div class="step-actions">
            <el-button type="primary" @click="nextStep" :disabled="!selectedTask">下一步</el-button>
          </div>
        </div>

        <!-- 步骤2：填写申请信息 -->
        <div v-if="applyStep === 1" class="step-content">
          <el-form :model="applicationForm" :rules="applicationRules" ref="applicationForm" label-width="120px">
            <el-divider content-position="left">课程信息</el-divider>
            <el-form-item label="上课课程">
              <el-input v-model="applicationForm.courseName" disabled></el-input>
            </el-form-item>
            <el-form-item label="专业">
              <el-input v-model="applicationForm.major" disabled></el-input>
            </el-form-item>
            <el-form-item label="年级">
              <el-input v-model="applicationForm.grade" disabled></el-input>
            </el-form-item>
            <el-form-item label="班级">
              <el-input v-model="applicationForm.className" disabled></el-input>
            </el-form-item>

            <el-divider content-position="left">上课时间</el-divider>
            <el-form-item label="学期" prop="semesterId">
              <el-select v-model="applicationForm.semesterId" placeholder="请选择学期" style="width: 100%;">
                <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="上课周次" prop="weeks">
              <el-input v-model="applicationForm.weeks" placeholder="如：1-16"></el-input>
            </el-form-item>
            <el-form-item label="星期" prop="weekday">
              <el-select v-model="applicationForm.weekday" placeholder="请选择" style="width: 100%;">
                <el-option v-for="day in weekDays" :key="day.value" :label="day.label" :value="day.value"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="节次" prop="sectionId">
              <el-select v-model="applicationForm.sectionId" placeholder="请选择" style="width: 100%;">
                <el-option v-for="section in sections" :key="section.id" :label="section.name" :value="section.id"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="checkConflict" :disabled="!applicationForm.semesterId || !applicationForm.weekday || !applicationForm.sectionId || !applicationForm.weeks || !applicationForm.expectedRoomId">
                检测冲突
              </el-button>
            </el-form-item>
            
            <!-- 冲突检测结果 -->
            <div v-if="conflictResult" class="conflict-result">
              <h4>冲突检测结果</h4>
              
              <div v-if="conflictResult.hardConflicts && conflictResult.hardConflicts.length > 0" class="conflict-section hard">
                <h5>硬冲突（禁止申请）</h5>
                <el-alert v-for="(conflict, index) in conflictResult.hardConflicts" :key="index" type="error" :message="conflict"></el-alert>
              </div>
              
              <div v-if="conflictResult.softConflicts && conflictResult.softConflicts.length > 0" class="conflict-section soft">
                <h5>软冲突（警告）</h5>
                <el-alert v-for="(conflict, index) in conflictResult.softConflicts" :key="index" type="warning" :message="conflict"></el-alert>
                <el-checkbox v-model="forceSubmit">强制提交（忽略软冲突）</el-checkbox>
              </div>
              
              <div v-if="(!conflictResult.hardConflicts || conflictResult.hardConflicts.length === 0) && (!conflictResult.softConflicts || conflictResult.softConflicts.length === 0)" class="conflict-section success">
                <el-alert type="success" message="未检测到冲突，可以申请"></el-alert>
              </div>
            </div>
            
            <el-divider content-position="left">其他信息</el-divider>
            <el-form-item label="期望实验室" prop="expectedRoomId">
              <el-select v-model="applicationForm.expectedRoomId" placeholder="请选择实验室" style="width: 100%;">
                <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="applicationForm.remark" type="textarea" :rows="3" placeholder="请输入其他特殊需求说明（选填）"></el-input>
            </el-form-item>
          </el-form>
          <div class="step-actions">
            <el-button @click="prevStep">上一步</el-button>
            <el-button type="primary" @click="submitApplication">提交申请</el-button>
          </div>
        </div>
      </div>
    </el-dialog>

    <!-- 申请详情对话框 -->
    <el-dialog title="申请详情" :visible.sync="detailDialogVisible" width="600px">
      <div v-if="currentApplication" class="detail-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="课程名称">{{ currentApplication.courseName }}</el-descriptions-item>
          <el-descriptions-item label="专业">{{ currentApplication.major || '-' }}</el-descriptions-item>
          <el-descriptions-item label="年级">{{ currentApplication.grade || '-' }}</el-descriptions-item>
          <el-descriptions-item label="班级">{{ currentApplication.className || '-' }}</el-descriptions-item>
          <el-descriptions-item label="上课时间">
            第{{ currentApplication.weeks }}周 {{ getWeekDayLabel(currentApplication.weekday) }} {{ currentApplication.sectionName }}
          </el-descriptions-item>
          <el-descriptions-item label="期望实验室">{{ currentApplication.expectedRoomName || '未指定' }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ formatDate(currentApplication.applyDate) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentApplication.status)">
              {{ getStatusLabel(currentApplication.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="currentApplication.approverName" label="审批人">
            {{ currentApplication.approverName }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentApplication.approveDate" label="审批时间">
            {{ formatDate(currentApplication.approveDate) }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentApplication.approveRemark" label="审批意见">
            {{ currentApplication.approveRemark }}
          </el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentApplication.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'TeachingApplicationPage',
  data() {
    return {
      activeTab: 'list',
      statusFilter: '',
      applicationList: [],
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      
      // 申请对话框
      applyDialogVisible: false,
      applyStep: 0,
      taskList: [],
      selectedTask: null,
      sections: [],
      roomList: [],
      semesterList: [],
      
      applicationForm: {
        taskId: null,
        courseName: '',
        major: '',
        grade: '',
        className: '',
        semesterId: null,
        weeks: '',
        weekday: null,
        sectionId: null,
        expectedRoomId: null,
        expectedRoomName: '',
        remark: ''
      },
      
      applicationRules: {
        semesterId: [{ required: true, message: '请选择学期', trigger: 'change' }],
        weeks: [{ required: true, message: '请输入上课周次', trigger: 'blur' }],
        weekday: [{ required: true, message: '请选择星期', trigger: 'change' }],
        sectionId: [{ required: true, message: '请选择节次', trigger: 'change' }],
        expectedRoomId: [{ required: true, message: '请选择实验室', trigger: 'change' }]
      },
      
      conflictResult: null,
      forceSubmit: false,
      
      // 详情对话框
      detailDialogVisible: false,
      currentApplication: null,
      
      currentUser: null,
      currentSemester: null,
      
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
    this.loadCurrentSemester()
    this.loadApplications()
    this.loadSections()
    this.loadRooms()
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
        }
      }).catch(err => {
        console.error('获取学期列表失败', err)
      })
    },
    
    loadCurrentSemester() {
      this.$axios.get(this.$httpUrl + '/semester/current').then(res => {
        if (res.data.code === 200) {
          this.currentSemester = res.data.data
        }
      }).catch(err => {
        console.error('获取当前学期失败', err)
      })
    },
    
    loadApplications() {
      if (!this.currentUser?.id) return
      
      const params = {
        pageNum: this.pagination.pageNum,
        pageSize: this.pagination.pageSize,
        teacherId: this.currentUser.id
      }
      if (this.statusFilter) {
        params.status = this.statusFilter
      }
      
      this.$axios.get(this.$httpUrl + '/teachingApplication/list', { params }).then(res => {
        if (res.data.code === 200) {
          this.applicationList = res.data.data || []
          this.pagination.total = res.data.total || 0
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
    
    loadRooms() {
      this.$axios.get(this.$httpUrl + '/room/list', { params: { pageNum: 1, pageSize: 1000 } }).then(res => {
        if (res.data.code === 200) {
          this.roomList = res.data.data || []
        }
      })
    },
    
    loadTasks() {
      if (!this.currentUser?.id) return
      
      this.$axios.get(this.$httpUrl + '/teachingApplication/getTasks', {
        params: {
          userId: this.currentUser.id,
          roleId: this.currentUser.roleId
        }
      }).then(res => {
        if (res.data.code === 200) {
          this.taskList = res.data.data || []
        }
      })
    },
    
    showApplyDialog() {
      this.applyStep = 0
      this.selectedTask = null
      this.resetApplicationForm()
      this.loadTasks()
      this.applyDialogVisible = true
    },
    
    resetApplicationForm() {
      this.applicationForm = {
        taskId: null,
        courseName: '',
        major: '',
        grade: '',
        className: '',
        weeks: '',
        weekday: null,
        sectionId: null,
        expectedRoomId: null,
        expectedRoomName: '',
        remark: ''
      }
    },
    
    selectTask(row) {
      this.selectedTask = row
    },
    
    nextStep() {
      if (this.selectedTask) {
        // 填充课程信息
        this.applicationForm.taskId = this.selectedTask.id
        this.applicationForm.courseName = this.selectedTask.course
        this.applicationForm.className = this.selectedTask.className || this.selectedTask.classField
        // 直接使用后端返回的专业和年级
        this.applicationForm.major = this.selectedTask.major || ''
        this.applicationForm.grade = this.selectedTask.grade || ''
        // 默认填充周次
        this.applicationForm.weeks = this.selectedTask.startWeek + '-' + this.selectedTask.endWeek
        
        this.applyStep = 1
      }
    },
    
    prevStep() {
      this.applyStep = 0
    },
    
    submitApplication() {
      this.$refs.applicationForm.validate((valid) => {
        if (!valid) return
        
        // 检查冲突检测结果
        if (this.conflictResult) {
          // 检查硬冲突
          if (this.conflictResult.hardConflicts && this.conflictResult.hardConflicts.length > 0) {
            this.$message.error('存在硬冲突，无法提交申请，请先解决冲突')
            return
          }
          // 检查软冲突
          if (this.conflictResult.softConflicts && this.conflictResult.softConflicts.length > 0 && !this.forceSubmit) {
            this.$message.warning('存在软冲突，请先检测冲突并勾选强制提交选项')
            return
          }
        }
        
        const data = {
          ...this.applicationForm,
          teacherId: this.currentUser.id,
          teacherName: this.currentUser.name
        }
        
        // 获取期望实验室名称
        if (data.expectedRoomId) {
          const room = this.roomList.find(r => r.id === data.expectedRoomId)
          if (room) {
            data.expectedRoomName = room.roomName
          }
        }
        
        this.$axios.post(this.$httpUrl + '/teachingApplication/add', data).then(res => {
          if (res.data.code === 200) {
            this.$message.success('申请提交成功')
            this.applyDialogVisible = false
            this.loadApplications()
            this.resetForm()
          } else {
            this.$message.error(res.data.msg || '申请提交失败')
          }
        }).catch(err => {
          console.error('提交失败', err)
          this.$message.error(err.response?.data?.msg || '申请提交失败')
        })
      })
    },
    
    checkConflict() {
      const weeks = this.parseWeekRange(this.applicationForm.weeks)
      
      if (!this.applicationForm.expectedRoomId) {
        this.$message.warning('请先选择实验室')
        return
      }
      
      this.$axios.post(this.$httpUrl + '/schedule/checkConflict', {
        semesterId: this.applicationForm.semesterId,
        weekdays: [this.applicationForm.weekday],
        sections: [this.applicationForm.sectionId],
        weeks: weeks,
        weekType: 'all',
        labIds: [this.applicationForm.expectedRoomId]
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
    
    parseWeekRange(weekStr) {
      if (!weekStr) return []
      
      const weeks = []
      const parts = weekStr.split(',')
      
      parts.forEach(part => {
        part = part.trim()
        if (part.includes('-')) {
          const [start, end] = part.split('-').map(Number)
          for (let i = start; i <= end; i++) {
            if (!weeks.includes(i)) {
              weeks.push(i)
            }
          }
        } else {
          const week = parseInt(part)
          if (!isNaN(week) && !weeks.includes(week)) {
            weeks.push(week)
          }
        }
      })
      
      return weeks.sort((a, b) => a - b)
    },
    
    resetForm() {
      this.applicationForm = {
        taskId: null,
        courseName: '',
        major: '',
        grade: '',
        className: '',
        semesterId: null,
        weeks: '',
        weekday: null,
        sectionId: null,
        expectedRoomId: null,
        expectedRoomName: '',
        remark: ''
      }
      this.conflictResult = null
      this.forceSubmit = false
      this.applyStep = 0
      this.selectedTask = null
    },
    
    cancelApplication(row) {
      this.$confirm('确定要取消该申请吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + '/teachingApplication/cancel/' + row.id).then(res => {
          if (res.data.code === 200) {
            this.$message.success('取消成功')
            this.loadApplications()
          } else {
            this.$message.error(res.data.msg || '取消失败')
          }
        })
      }).catch(() => {})
    },
    
    viewDetail(row) {
      this.currentApplication = row
      this.detailDialogVisible = true
    },
    
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.loadApplications()
    },
    
    handlePageChange(val) {
      this.pagination.pageNum = val
      this.loadApplications()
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
    
    getWeekDayLabel(value) {
      const day = this.weekDays.find(d => d.value === value)
      return day ? day.label : value
    },
    
    getStatusLabel(status) {
      const labels = {
        'pending': '待审批',
        'approved': '已审批',
        'rejected': '已驳回',
        'cancelled': '已取消'
      }
      return labels[status] || status
    },
    
    getStatusTagType(status) {
      const types = {
        'pending': 'warning',
        'approved': 'success',
        'rejected': 'danger',
        'cancelled': 'info'
      }
      return types[status] || ''
    }
  }
}
</script>

<style scoped>
.teaching-application-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
}

.filter-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
  align-items: center;
}

.apply-steps {
  padding: 20px;
}

.step-content {
  margin-top: 30px;
}

.task-list {
  margin-bottom: 20px;
}

.step-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}

.detail-content {
  padding: 10px 0;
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
</style>
