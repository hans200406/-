<template>
  <div class="usage-record-page">
    <div class="page-header">
      <h2>使用登记</h2>
    </div>

    <el-tabs v-model="activeTab" type="card">
      <!-- 待登记 -->
      <el-tab-pane label="待登记" name="pending">
        <div v-if="pendingRecords.length === 0" class="empty-state">
          <el-empty description="暂无待登记的记录"></el-empty>
        </div>
        <el-table v-else :data="pendingRecords" border style="width: 100%;">
          <el-table-column prop="roomName" label="实验室名称" width="250"></el-table-column>
          <el-table-column prop="buildingName" label="楼名" width="150"></el-table-column>
          <el-table-column prop="roomNumber" label="房间号" width="150"></el-table-column>
          <el-table-column prop="useDate" label="使用日期" width="200">
            <template slot-scope="scope">{{ formatDate(scope.row.useDate) }}</template>
          </el-table-column>
          <el-table-column prop="courseOrProjectName" label="课程/项目名称" width="300"></el-table-column>
          <el-table-column prop="sourceType" label="来源类型" width="100">
            <template slot-scope="scope">
              <el-tag type="info" size="small">{{ getSourceTypeLabel(scope.row.sourceType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button type="primary" size="small" @click="showRegisterDialog(scope.row)">填写登记</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 已登记 -->
      <el-tab-pane label="已登记" name="completed">
        <div class="filter-bar">
          <el-select v-model="statusFilter" placeholder="全部状态" style="width: 150px;" @change="loadRecords" clearable>
            <el-option label="已登记" value="completed"></el-option>
            <el-option label="逾期未登记" value="overdue"></el-option>
          </el-select>
        </div>

        <el-table :data="recordList" border style="width: 100%;">
          <el-table-column prop="roomName" label="实验室名称" width="150"></el-table-column>
          <el-table-column prop="useDate" label="使用日期" width="120">
            <template slot-scope="scope">{{ formatDate(scope.row.useDate) }}</template>
          </el-table-column>
          <el-table-column prop="courseOrProjectName" label="课程/项目名称" width="180"></el-table-column>
          <el-table-column prop="experimentName" label="实验项目" width="150">
            <template slot-scope="scope">{{ scope.row.experimentName || '-' }}</template>
          </el-table-column>
          <el-table-column prop="actualHours" label="实际时长" width="100"></el-table-column>
          <el-table-column prop="actualStudents" label="实到人数" width="100"></el-table-column>
          <el-table-column prop="sourceTypeName" label="来源类型" width="100"></el-table-column>
          <el-table-column prop="statusLabel" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="getStatusTagType(scope.row.status)" size="small">{{ scope.row.statusLabel }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template slot-scope="scope">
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

    <!-- 登记表单对话框 -->
    <el-dialog title="填写使用登记" :visible.sync="registerDialogVisible" width="800px">
      <el-form :model="registerForm" :rules="registerRules" ref="registerForm" label-width="140px">
        <el-divider content-position="left">基本信息</el-divider>
        <el-form-item label="所在部门">
          <el-input v-model="registerForm.department" disabled></el-input>
        </el-form-item>
        <el-form-item label="填写时间">
          <el-input v-model="registerForm.fillTimeStr" disabled></el-input>
        </el-form-item>

        <el-divider content-position="left">实验室信息</el-divider>
        <el-form-item label="实验室名称" prop="roomName">
          <el-input v-model="registerForm.roomName" disabled></el-input>
        </el-form-item>
        <el-form-item label="楼名" prop="buildingName">
          <el-input v-model="registerForm.buildingName" disabled></el-input>
        </el-form-item>
        <el-form-item label="房间号" prop="roomNumber">
          <el-input v-model="registerForm.roomNumber" disabled></el-input>
        </el-form-item>
        <el-form-item label="使用日期" prop="useDate">
          <el-date-picker v-model="registerForm.useDate" type="date" disabled></el-date-picker>
        </el-form-item>

        <el-divider content-position="left">课程/项目信息</el-divider>
        <el-form-item label="课程名称/项目名称" prop="courseOrProjectName">
          <el-input v-model="registerForm.courseOrProjectName" disabled></el-input>
        </el-form-item>
        <el-form-item label="实验项目名称">
          <el-input v-model="registerForm.experimentName" placeholder="理论授课请填课程名"></el-input>
        </el-form-item>
        <el-form-item label="实验项目类型">
          <el-select v-model="registerForm.experimentType" placeholder="请选择" style="width: 100%;">
            <el-option label="基础" value="基础"></el-option>
            <el-option label="综合" value="综合"></el-option>
            <el-option label="设计" value="设计"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>

        <el-divider content-position="left">时间信息</el-divider>
        <el-form-item label="计划学时">
          <el-input v-model="registerForm.plannedHours" type="number" disabled></el-input>
        </el-form-item>
        <el-form-item label="实际使用时长(小时)" prop="actualHours">
          <el-input v-model="registerForm.actualHours" type="number" step="0.5" placeholder="请输入实际使用时长"></el-input>
        </el-form-item>

        <el-divider content-position="left">班级与考勤</el-divider>
        <el-form-item label="班级">
          <el-input v-model="registerForm.className" disabled></el-input>
        </el-form-item>
        <el-form-item label="应到人数">
          <el-input v-model="registerForm.expectedStudents" type="number" disabled></el-input>
        </el-form-item>
        <el-form-item label="实到人数" prop="actualStudents">
          <el-input v-model="registerForm.actualStudents" type="number" placeholder="请输入实到人数"></el-input>
        </el-form-item>
        <el-form-item label="学生考勤记录">
          <el-input v-model="registerForm.attendanceRecord" type="textarea" :rows="2" placeholder="迟到或旷课情况文字记录，默认'无'"></el-input>
        </el-form-item>

        <el-divider content-position="left">情况记录</el-divider>
        <el-form-item label="教学情况记录">
          <el-select v-model="registerForm.teachingRecord" style="width: 100%;">
            <el-option label="正常" value="正常"></el-option>
            <el-option label="异常" value="异常"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="仪器设备情况记录">
          <el-select v-model="registerForm.equipmentRecord" style="width: 100%;">
            <el-option label="正常" value="正常"></el-option>
            <el-option label="异常" value="异常"></el-option>
          </el-select>
        </el-form-item>

        <el-divider content-position="left">填报人</el-divider>
        <el-form-item label="填报人">
          <el-input v-model="registerForm.fillerName" disabled></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="registerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRegister">提交登记</el-button>
      </div>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog title="使用登记详情" :visible.sync="detailDialogVisible" width="700px">
      <div v-if="currentRecord" class="detail-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="来源类型">{{ currentRecord.sourceTypeName }}</el-descriptions-item>
          <el-descriptions-item label="所在部门">{{ currentRecord.department || '-' }}</el-descriptions-item>
          <el-descriptions-item label="填写时间">{{ formatDate(currentRecord.fillTime) }}</el-descriptions-item>
          <el-descriptions-item label="实验室名称">{{ currentRecord.roomName }}</el-descriptions-item>
          <el-descriptions-item label="楼名">{{ currentRecord.buildingName }}</el-descriptions-item>
          <el-descriptions-item label="房间号">{{ currentRecord.roomNumber }}</el-descriptions-item>
          <el-descriptions-item label="使用日期">{{ formatDate(currentRecord.useDate) }}</el-descriptions-item>
          <el-descriptions-item label="课程/项目名称">{{ currentRecord.courseOrProjectName }}</el-descriptions-item>
          <el-descriptions-item label="实验项目名称">{{ currentRecord.experimentName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="实验项目类型">{{ currentRecord.experimentType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="计划学时">{{ currentRecord.plannedHours || '-' }}</el-descriptions-item>
          <el-descriptions-item label="实际使用时长">{{ currentRecord.actualHours }} 小时</el-descriptions-item>
          <el-descriptions-item label="班级">{{ currentRecord.className || '-' }}</el-descriptions-item>
          <el-descriptions-item label="应到人数">{{ currentRecord.expectedStudents || '-' }}</el-descriptions-item>
          <el-descriptions-item label="实到人数">{{ currentRecord.actualStudents }}</el-descriptions-item>
          <el-descriptions-item label="学生考勤记录">{{ currentRecord.attendanceRecord || '无' }}</el-descriptions-item>
          <el-descriptions-item label="教学情况记录">{{ currentRecord.teachingRecord }}</el-descriptions-item>
          <el-descriptions-item label="仪器设备情况">{{ currentRecord.equipmentRecord }}</el-descriptions-item>
          <el-descriptions-item label="填报人">{{ currentRecord.fillerName }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(currentRecord.status)">{{ currentRecord.statusLabel }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'UsageRecordPage',
  data() {
    return {
      activeTab: 'pending',
      statusFilter: '',
      pendingRecords: [],
      recordList: [],
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      
      registerDialogVisible: false,
      detailDialogVisible: false,
      currentRecord: null,
      currentSource: null,
      
      registerForm: {
        sourceType: '',
        sourceId: null,
        department: '',
        fillTimeStr: '',
        roomName: '',
        buildingName: '',
        roomNumber: '',
        useDate: null,
        courseOrProjectName: '',
        experimentName: '',
        experimentType: '',
        plannedHours: null,
        actualHours: null,
        className: '',
        expectedStudents: null,
        actualStudents: null,
        attendanceRecord: '无',
        teachingRecord: '正常',
        equipmentRecord: '正常',
        fillerId: null,
        fillerName: ''
      },
      
      registerRules: {
        roomName: [{ required: true, message: '请选择实验室', trigger: 'blur' }],
        buildingName: [{ required: true, message: '请填写楼名', trigger: 'blur' }],
        roomNumber: [{ required: true, message: '请填写房间号', trigger: 'blur' }],
        useDate: [{ required: true, message: '请选择使用日期', trigger: 'change' }],
        courseOrProjectName: [{ required: true, message: '请填写课程/项目名称', trigger: 'blur' }],
        actualHours: [{ required: true, message: '请填写实际使用时长', trigger: 'blur' }],
        actualStudents: [{ required: true, message: '请填写实到人数', trigger: 'blur' }]
      },
      
      currentUser: null
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadPendingRecords()
    this.loadRecords()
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
    
    loadPendingRecords() {
      if (!this.currentUser?.id) return
      
      this.$axios.get(this.$httpUrl + '/usageRecord/getPendingRecords', {
        params: { userId: this.currentUser.id }
      }).then(res => {
        if (res.data.code === 200) {
          this.pendingRecords = res.data.data || []
        }
      })
    },
    
    loadRecords() {
      if (!this.currentUser?.id) return
      
      const params = {
        pageNum: this.pagination.pageNum,
        pageSize: this.pagination.pageSize,
        fillerId: this.currentUser.id
      }
      if (this.statusFilter) {
        params.status = this.statusFilter
      }
      
      this.$axios.get(this.$httpUrl + '/usageRecord/list', { params }).then(res => {
        if (res.data.code === 200) {
          this.recordList = res.data.data || []
          this.pagination.total = res.data.total || 0
        }
      })
    },
    
    showRegisterDialog(record) {
      this.currentSource = record
      
      const now = new Date()
      this.registerForm = {
        sourceType: record.sourceType,
        sourceId: record.id,
        department: this.currentUser?.department || '',
        fillTimeStr: now.toLocaleString('zh-CN'),
        roomName: record.roomName || '',
        buildingName: record.buildingName || '',
        roomNumber: record.roomNumber || '',
        useDate: record.useDate ? new Date(record.useDate) : new Date(),
        courseOrProjectName: record.courseOrProjectName || '',
        experimentName: '',
        experimentType: '',
        plannedHours: record.plannedHours,
        actualHours: null,
        className: record.className || '',
        expectedStudents: record.expectedStudents,
        actualStudents: null,
        attendanceRecord: '无',
        teachingRecord: '正常',
        equipmentRecord: '正常',
        fillerId: this.currentUser.id,
        fillerName: this.currentUser.name
      }
      
      this.registerDialogVisible = true
    },
    
    submitRegister() {
      this.$refs.registerForm.validate((valid) => {
        if (!valid) return
        
        const data = {
          sourceType: this.registerForm.sourceType,
          sourceId: this.registerForm.sourceId,
          department: this.registerForm.department,
          roomName: this.registerForm.roomName,
          buildingName: this.registerForm.buildingName,
          roomNumber: this.registerForm.roomNumber,
          useDate: this.registerForm.useDate,
          courseOrProjectName: this.registerForm.courseOrProjectName,
          experimentName: this.registerForm.experimentName,
          experimentType: this.registerForm.experimentType,
          plannedHours: this.registerForm.plannedHours,
          actualHours: this.registerForm.actualHours,
          className: this.registerForm.className,
          expectedStudents: this.registerForm.expectedStudents,
          actualStudents: this.registerForm.actualStudents,
          attendanceRecord: this.registerForm.attendanceRecord,
          teachingRecord: this.registerForm.teachingRecord,
          equipmentRecord: this.registerForm.equipmentRecord,
          fillerId: this.registerForm.fillerId,
          fillerName: this.registerForm.fillerName
        }
        
        this.$axios.post(this.$httpUrl + '/usageRecord/add', data).then(res => {
          if (res.data.code === 200) {
            this.$message.success('登记成功')
            this.registerDialogVisible = false
            this.loadPendingRecords()
            this.loadRecords()
          } else {
            this.$message.error(res.data.msg || '登记失败')
          }
        }).catch(err => {
          console.error('登记失败', err)
          this.$message.error(err.response?.data?.msg || '登记失败')
        })
      })
    },
    
    viewDetail(row) {
      this.currentRecord = row
      this.detailDialogVisible = true
    },
    
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.loadRecords()
    },
    
    handlePageChange(val) {
      this.pagination.pageNum = val
      this.loadRecords()
    },
    
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN', { 
        year: 'numeric', 
        month: '2-digit', 
        day: '2-digit' 
      })
    },
    
    getStatusTagType(status) {
      const types = {
        'pending': 'warning',
        'completed': 'success',
        'overdue': 'danger'
      }
      return types[status] || ''
    },
    
    getSourceTypeLabel(type) {
      const labels = {
        'schedule': '排课',
        'reservation': '预约',
        'teaching': '授课申请'
      }
      return labels[type] || type
    }
  }
}
</script>

<style scoped>
.usage-record-page {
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

.empty-state {
  padding: 50px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.detail-content {
  padding: 10px 0;
}
</style>
