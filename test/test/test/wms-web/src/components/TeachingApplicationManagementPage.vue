<template>
  <div class="teaching-application-management-page">
    <div class="page-header">
      <h2>授课申请管理</h2>
    </div>

    <div class="filter-bar">
      <el-select v-model="statusFilter" placeholder="全部状态" style="width: 150px;" @change="loadApplications" clearable>
        <el-option label="待审批" value="pending"></el-option>
        <el-option label="已审批" value="approved"></el-option>
        <el-option label="已驳回" value="rejected"></el-option>
      </el-select>
      <el-button type="primary" @click="loadApplications">查询</el-button>
    </div>

    <el-table :data="applicationList" border style="width: 100%;">
      <el-table-column prop="courseName" label="课程名称" width="180"></el-table-column>
      <el-table-column prop="major" label="专业" width="160"></el-table-column>
      <el-table-column prop="grade" label="年级" width="120"></el-table-column>
      <el-table-column prop="className" label="班级" width="160"></el-table-column>
      <el-table-column prop="teacherName" label="申请教师" width="100"></el-table-column>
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
          <el-button v-if="scope.row.status === 'pending'" type="text" @click="showApproveDialog(scope.row)">审批</el-button>
          <el-button v-if="scope.row.status === 'approved'" type="text" @click="goToSchedule(scope.row)">去排课</el-button>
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

    <!-- 审批对话框 -->
    <el-dialog title="审批授课申请" :visible.sync="approveDialogVisible" width="500px">
      <div v-if="currentApplication" class="approve-form">
        <el-form :model="approveForm" label-width="100px">
          <el-form-item label="课程名称">
            <el-input :value="currentApplication.courseName" disabled></el-input>
          </el-form-item>
          <el-form-item label="申请教师">
            <el-input :value="currentApplication.teacherName" disabled></el-input>
          </el-form-item>
          <el-form-item label="上课时间">
            <el-input :value="'第' + currentApplication.weeks + '周 ' + getWeekDayLabel(currentApplication.weekday) + ' ' + currentApplication.sectionName" disabled></el-input>
          </el-form-item>
          <el-form-item label="期望实验室">
            <el-input :value="currentApplication.expectedRoomName || '未指定'" disabled></el-input>
          </el-form-item>
          <el-form-item label="审批意见">
            <el-input v-model="approveForm.remark" type="textarea" :rows="3" placeholder="请输入审批意见（选填）"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="rejectApplication">驳回</el-button>
        <el-button type="primary" @click="approveApplication">通过</el-button>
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
          <el-descriptions-item label="申请教师">{{ currentApplication.teacherName }}</el-descriptions-item>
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
  name: 'TeachingApplicationManagementPage',
  data() {
    return {
      statusFilter: '',
      applicationList: [],
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      sections: [],
      currentUser: null,

      approveDialogVisible: false,
      detailDialogVisible: false,
      currentApplication: null,

      approveForm: {
        remark: ''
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
    this.loadSections()
    this.loadApplications()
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

    loadSections() {
      this.$axios.get(this.$httpUrl + '/section/list').then(res => {
        if (res.data.code === 200) {
          this.sections = res.data.data || []
        }
      })
    },

    loadApplications() {
      const params = {
        pageNum: this.pagination.pageNum,
        pageSize: this.pagination.pageSize,
        roleId: this.currentUser?.roleId
      }
      if (this.statusFilter) {
        params.status = this.statusFilter
      }

      this.$axios.get(this.$httpUrl + '/teachingApplication/adminList', { params }).then(res => {
        if (res.data.code === 200) {
          this.applicationList = res.data.data || []
          this.pagination.total = res.data.total || 0
        } else if (res.data.code === 403) {
          this.$message.error(res.data.msg || '无权限访问')
        }
      })
    },

    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.loadApplications()
    },

    handlePageChange(val) {
      this.pagination.pageNum = val
      this.loadApplications()
    },

    getWeekDayLabel(value) {
      const day = this.weekDays.find(d => d.value === value)
      return day ? day.label : value
    },

    getSectionName(sectionId) {
      const section = this.sections.find(s => s.id === sectionId)
      return section ? section.name : ''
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
    },

    showApproveDialog(row) {
      this.currentApplication = row
      this.approveForm.remark = ''
      this.approveDialogVisible = true
    },

    approveApplication() {
      if (!this.currentUser) {
        this.$message.error('请先登录')
        return
      }

      this.$axios.post(this.$httpUrl + '/teachingApplication/approve', {
        id: this.currentApplication.id,
        status: 'approved',
        approverId: this.currentUser.id,
        approverName: this.currentUser.name,
        approveRemark: this.approveForm.remark,
        roleId: this.currentUser.roleId
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('审批通过')
          this.approveDialogVisible = false
          this.loadApplications()
        } else {
          this.$message.error(res.data.msg || '审批失败')
        }
      }).catch(err => {
        console.error('审批失败', err)
        this.$message.error(err.response?.data?.msg || '审批失败')
      })
    },

    rejectApplication() {
      if (!this.currentUser) {
        this.$message.error('请先登录')
        return
      }

      this.$axios.post(this.$httpUrl + '/teachingApplication/approve', {
        id: this.currentApplication.id,
        status: 'rejected',
        approverId: this.currentUser.id,
        approverName: this.currentUser.name,
        approveRemark: this.approveForm.remark,
        roleId: this.currentUser.roleId
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('已驳回')
          this.approveDialogVisible = false
          this.loadApplications()
        } else {
          this.$message.error(res.data.msg || '驳回失败')
        }
      }).catch(err => {
        console.error('驳回失败', err)
        this.$message.error(err.response?.data?.msg || '驳回失败')
      })
    },

    goToSchedule(row) {
      // 跳转到集中排课页面，并携带申请信息
      this.$router.push({
        path: '/Four/centralizedSchedule',
        query: {
          applicationId: row.id,
          courseName: row.courseName,
          teacherName: row.teacherName,
          weeks: row.weeks,
          weekday: row.weekday,
          sectionId: row.sectionId,
          expectedRoomId: row.expectedRoomId
        }
      })
    },

    viewDetail(row) {
      this.currentApplication = row
      this.detailDialogVisible = true
    }
  }
}
</script>

<style scoped>
.teaching-application-management-page {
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

.approve-form {
  padding: 10px 0;
}

.detail-content {
  padding: 10px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
