<template>
  <div class="reservation-management-page">
    <div class="page-header">
      <h2>预约管理</h2>
    </div>

    <div class="filter-bar">
      <el-select v-model="statusFilter" placeholder="全部状态" style="width: 150px;" @change="loadReservations" clearable>
        <el-option label="待审批" value="pending"></el-option>
        <el-option label="已审批" value="approved"></el-option>
        <el-option label="已驳回" value="rejected"></el-option>
        <el-option label="已取消" value="cancelled"></el-option>
      </el-select>
      <el-button type="primary" @click="loadReservations">查询</el-button>
    </div>

    <el-table :data="reservationList" border style="width: 100%;">
      <el-table-column prop="roomName" label="实验室" width="150"></el-table-column>
      <el-table-column prop="buildingName" label="楼宇" width="120"></el-table-column>
      <el-table-column prop="roomNumber" label="房间号" width="100"></el-table-column>
      <el-table-column label="使用时间" width="200">
        <template slot-scope="scope">
          第{{ scope.row.week }}周 {{ getWeekDayLabel(scope.row.weekday) }} {{ getSectionName(scope.row.sectionId) }}
        </template>
      </el-table-column>
      <el-table-column prop="projectName" label="项目名称" width="150"></el-table-column>
      <el-table-column prop="projectCategory" label="项目类别" width="120"></el-table-column>
      <el-table-column prop="applicantName" label="申请人" width="100"></el-table-column>
      <el-table-column prop="applicantPhone" label="联系电话" width="120"></el-table-column>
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
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-button v-if="scope.row.status === 'pending'" type="text" @click="showApproveDialog(scope.row)">审批</el-button>
          <el-button v-if="scope.row.status === 'approved'" type="text" @click="showAdminCancelDialog(scope.row)">取消预约</el-button>
          <el-button v-if="scope.row.status === 'cancelled'" type="text" disabled>已取消</el-button>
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

    <el-dialog title="审批预约" :visible.sync="approveDialogVisible" width="500px">
      <div v-if="currentReservation" class="approve-form">
        <el-form :model="approveForm" label-width="100px">
          <el-form-item label="项目名称">
            <el-input :value="currentReservation.projectName" disabled></el-input>
          </el-form-item>
          <el-form-item label="申请人">
            <el-input :value="currentReservation.applicantName" disabled></el-input>
          </el-form-item>
          <el-form-item label="使用时间">
            <el-input :value="'第' + currentReservation.week + '周 ' + getWeekDayLabel(currentReservation.weekday) + ' ' + getSectionName(currentReservation.sectionId)" disabled></el-input>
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

    <el-dialog title="取消预约" :visible.sync="cancelDialogVisible" width="450px">
      <div v-if="currentReservation" class="cancel-form">
        <el-form :model="cancelForm" label-width="100px">
          <el-form-item label="项目名称">
            <el-input :value="currentReservation.projectName" disabled></el-input>
          </el-form-item>
          <el-form-item label="取消原因" prop="reason">
            <el-input v-model="cancelForm.reason" type="textarea" :rows="3" placeholder="请输入取消原因（选填）"></el-input>
          </el-form-item>
        </el-form>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmAdminCancel">确认取消</el-button>
      </div>
    </el-dialog>

    <el-dialog title="预约详情" :visible.sync="detailDialogVisible" width="600px">
      <div v-if="currentReservation" class="detail-content">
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
          <el-descriptions-item v-if="currentReservation.approverName" label="审批人">
            {{ currentReservation.approverName }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentReservation.approveDate" label="审批时间">
            {{ formatDate(currentReservation.approveDate) }}
          </el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentReservation.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ReservationManagementPage',
  data() {
    return {
      statusFilter: '',
      reservationList: [],
      pagination: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      sections: [],
      currentUser: null,

      approveDialogVisible: false,
      cancelDialogVisible: false,
      detailDialogVisible: false,
      currentReservation: null,

      approveForm: {
        remark: ''
      },
      cancelForm: {
        reason: ''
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
    this.loadReservations()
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
    loadReservations() {
      const params = {
        pageNum: this.pagination.pageNum,
        pageSize: this.pagination.pageSize,
        roleId: this.currentUser?.roleId
      }
      if (this.statusFilter) {
        params.status = this.statusFilter
      }

      this.$axios.get(this.$httpUrl + '/labReservation/adminList', { params }).then(res => {
        if (res.data.code === 200) {
          this.reservationList = res.data.data || []
          this.pagination.total = res.data.total || 0
        } else if (res.data.code === 403) {
          this.$message.error(res.data.msg || '无权限访问')
        }
      })
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.loadReservations()
    },
    handlePageChange(val) {
      this.pagination.pageNum = val
      this.loadReservations()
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
      this.currentReservation = row
      this.approveForm.remark = ''
      this.approveDialogVisible = true
    },
    approveReservation() {
      if (!this.currentUser) {
        this.$message.error('请先登录')
        return
      }

      this.$axios.post(this.$httpUrl + '/labReservation/approve', {
        id: this.currentReservation.id,
        status: 'approved',
        approverId: this.currentUser.id,
        approverName: this.currentUser.name,
        approveRemark: this.approveForm.remark,
        roleId: this.currentUser.roleId
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('审批通过')
          this.approveDialogVisible = false
          this.loadReservations()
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

      this.$axios.post(this.$httpUrl + '/labReservation/approve', {
        id: this.currentReservation.id,
        status: 'rejected',
        approverId: this.currentUser.id,
        approverName: this.currentUser.name,
        approveRemark: this.approveForm.remark,
        roleId: this.currentUser.roleId
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('已驳回')
          this.approveDialogVisible = false
          this.loadReservations()
        } else {
          this.$message.error(res.data.msg || '驳回失败')
        }
      }).catch(err => {
        console.error('驳回失败', err)
        this.$message.error(err.response?.data?.msg || '驳回失败')
      })
    },
    showAdminCancelDialog(row) {
      this.currentReservation = row
      this.cancelForm.reason = ''
      this.cancelDialogVisible = true
    },
    confirmAdminCancel() {
      if (!this.currentUser) {
        this.$message.error('请先登录')
        return
      }

      this.$axios.post(this.$httpUrl + '/labReservation/adminCancel/' + this.currentReservation.id, {
        cancelReason: this.cancelForm.reason,
        operatorId: this.currentUser.id,
        operatorName: this.currentUser.name
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('取消成功')
          this.cancelDialogVisible = false
          this.loadReservations()
        } else {
          this.$message.error(res.data.msg || '取消失败')
        }
      }).catch(err => {
        console.error('取消失败', err)
        this.$message.error(err.response?.data?.msg || '取消失败')
      })
    },
    viewDetail(row) {
      this.currentReservation = row
      this.detailDialogVisible = true
    }
  }
}
</script>

<style scoped>
.reservation-management-page {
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

.approve-form,
.cancel-form {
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