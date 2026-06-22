<template>
  <div>
    <el-alert title="以下申请需要导师审批，审批通过后将提交给管理员进行最终审批" type="warning" show-icon style="margin-bottom:15px" closable />

    <el-table :data="records" border stripe>
      <el-table-column prop="applicationNo" label="申请编号" width="200" />
      <el-table-column prop="applicantName" label="申请人" width="120" />
      <el-table-column prop="applicantPhone" label="电话" width="150" />
      <el-table-column prop="purpose" label="借用目的" width="150" />
      <el-table-column prop="useLocation" label="使用地点" width="150" />
      <el-table-column prop="equipmentCount" label="设备数" width="100" />
      <el-table-column prop="expectedReturnTime" label="预计归还" width="180" />
      <el-table-column prop="createTime" label="申请时间" width="200" />
      <el-table-column label="操作">
        <template slot-scope="scope">
          <el-button type="success" size="small" @click="approveDialog(scope.row)">通过</el-button>
          <el-button type="danger" size="small" @click="rejectDialog(scope.row)">驳回</el-button>
          <el-button type="text" size="small" @click="showDetailDialog(scope.row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 审批对话框 -->
    <el-dialog title="导师审批" :visible.sync="approveVisible" width="500px">
      <el-descriptions v-if="currentRecord" :column="2" border size="small">
        <el-descriptions-item label="申请人">{{ currentRecord.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentRecord.applicantPhone }}</el-descriptions-item>
        <el-descriptions-item label="借用目的">{{ currentRecord.purpose }}</el-descriptions-item>
        <el-descriptions-item label="使用地点">{{ currentRecord.useLocation }}</el-descriptions-item>
        <el-descriptions-item label="设备数量">{{ currentRecord.equipmentCount }}</el-descriptions-item>
        <el-descriptions-item label="预计归还">{{ currentRecord.expectedReturnTime }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin-top:10px">设备清单</h4>
      <el-table :data="approveItems" border stripe size="small">
        <el-table-column prop="assetNo" label="资产编号" width="120" />
        <el-table-column prop="equipmentName" label="设备名称" />
        <el-table-column prop="equipmentModel" label="型号" width="100" />
        <el-table-column prop="quantity" label="数量" width="60" />
      </el-table>
      <el-form label-width="80px" style="margin-top:15px">
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.remark" type="textarea" :rows="2" placeholder="可选" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="approveVisible=false">取消</el-button>
        <el-button type="danger" @click="doReject" v-if="approveMode==='reject'">确认驳回</el-button>
        <el-button type="success" @click="doApprove" v-else>确认通过</el-button>
      </span>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog title="借用详情" :visible.sync="detailVisible" width="700px">
      <el-descriptions v-if="detailRecord" :column="2" border size="small">
        <el-descriptions-item label="申请编号">{{ detailRecord.applicationNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="info" size="small">待导师审批</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailRecord.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ detailRecord.applicantPhone }}</el-descriptions-item>
        <el-descriptions-item label="借用目的">{{ detailRecord.purpose }}</el-descriptions-item>
        <el-descriptions-item label="使用地点">{{ detailRecord.useLocation }}</el-descriptions-item>
        <el-descriptions-item label="预计归还">{{ detailRecord.expectedReturnTime }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailRecord.createTime }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin-top:15px">设备清单</h4>
      <el-table :data="detailItems" border stripe size="small">
        <el-table-column prop="assetNo" label="资产编号" width="140" />
        <el-table-column prop="equipmentName" label="名称" />
        <el-table-column prop="equipmentModel" label="型号" width="120" />
        <el-table-column prop="quantity" label="数量" width="60" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      records: [],
      currentRecord: null,
      approveVisible: false,
      approveMode: 'approve',
      approveForm: { id: null, remark: '' },
      approveItems: [],
      detailVisible: false,
      detailRecord: null,
      detailItems: [],
      curUser: null
    }
  },
  created() {
    const user = sessionStorage.getItem('CurUser')
    if (user) this.curUser = JSON.parse(user)
    this.loadRecords()
  },
  methods: {
    loadRecords() {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/advisorList', {
        pageNum: 1, pageSize: 1000
      }).then(res => {
        if (res.data.code === 200) {
          this.records = res.data.data || []
        }
      })
    },
    approveDialog(row) {
      this.currentRecord = row
      this.approveMode = 'approve'
      this.approveForm = { id: row.id, remark: '' }
      this.$axios.get(this.$httpUrl + '/equipmentBorrow/detail/' + row.id).then(res => {
        if (res.data.code === 200) {
          this.approveItems = res.data.data.items || []
        }
      })
      this.approveVisible = true
    },
    rejectDialog(row) {
      this.currentRecord = row
      this.approveMode = 'reject'
      this.approveForm = { id: row.id, remark: '' }
      this.approveVisible = true
    },
    doApprove() {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/advisorApprove', {
        id: this.approveForm.id,
        approvalStatus: 'approved',
        remark: this.approveForm.remark,
        approverId: this.curUser ? this.curUser.id : null
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('已通过，已提交至管理员审批')
          this.approveVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      })
    },
    doReject() {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/advisorApprove', {
        id: this.approveForm.id,
        approvalStatus: 'rejected',
        remark: this.approveForm.remark,
        approverId: this.curUser ? this.curUser.id : null
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('已驳回')
          this.approveVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      })
    },
    showDetailDialog(row) {
      this.detailRecord = row
      this.$axios.get(this.$httpUrl + '/equipmentBorrow/detail/' + row.id).then(res => {
        if (res.data.code === 200) {
          this.detailRecord = res.data.data.record
          this.detailItems = res.data.data.items
          this.detailVisible = true
        }
      })
    }
  }
}
</script>