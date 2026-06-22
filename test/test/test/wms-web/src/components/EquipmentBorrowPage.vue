<template>
  <div>
    <el-tabs v-model="activeTab" @tab-click="onTabChange">
      <el-tab-pane label="借用申请" name="apply">
        <el-steps :active="step" align-center style="margin-bottom:30px">
          <el-step title="选择设备" />
          <el-step title="填写信息" />
          <el-step title="提交申请" />
        </el-steps>

        <div v-if="step===0">
          <div style="margin-bottom:15px">
            <el-input v-model="search.name" placeholder="设备名称" style="width:180px;margin-right:10px" clearable />
            <el-input v-model="search.category" placeholder="类别" style="width:150px;margin-right:10px" clearable />
            <el-input v-model="search.model" placeholder="型号" style="width:150px;margin-right:10px" clearable />
            <el-button type="primary" icon="el-icon-search" @click="searchEquipment">查询</el-button>
          </div>
          <el-table :data="availableEquipment" border stripe @selection-change="onSelectionChange" ref="eqTable">
            <el-table-column type="selection" width="50" />
            <el-table-column prop="assetNo" label="资产编号" width="200" />
            <el-table-column prop="name" label="设备名称" width="300" />
            <el-table-column prop="model" label="型号" width="200" />
            <el-table-column prop="category" label="类别" width="200" />
            <el-table-column prop="brand" label="品牌" width="200" />
            <el-table-column prop="location" label="存放位置" width="200" />
            <el-table-column prop="quantity" label="可用数量" width="80" />
            <el-table-column label="是否重要">
              <template slot-scope="scope">
                <el-tag :type="scope.row.isImportant===1?'danger':'info'" size="small">
                  {{ scope.row.isImportant===1?'重要设备':'普通设备' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top:20px">
            <span style="color:#999">已选<strong>{{selectedEquipment.length}}</strong>台设备</span>
            <el-button type="primary" style="float:right" @click="step=1" :disabled="selectedEquipment.length===0">下一步</el-button>
          </div>
        </div>

        <div v-if="step===1">
          <el-form :model="form" label-width="100px" style="max-width:600px">
            <el-form-item label="申请人">
              <el-input v-model="form.applicantName" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="联系电话">
              <el-input v-model="form.applicantPhone" placeholder="请输入电话" />
            </el-form-item>
            <el-form-item label="借用目的">
              <el-select v-model="form.purpose" placeholder="请选择" style="width:100%">
                <el-option label="教学实验" value="教学实验" />
                <el-option label="科研项目" value="科研项目" />
                <el-option label="竞赛训练" value="竞赛训练" />
                <el-option label="毕业设计" value="毕业设计" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
            <el-form-item label="使用地点">
              <el-input v-model="form.useLocation" placeholder="请输入使用地点" />
            </el-form-item>
            <el-form-item label="预计归还">
              <el-date-picker v-model="form.expectedReturnTime" type="datetime" placeholder="选择归还时间" value-format="yyyy-MM-dd HH:mm:ss" style="width:100%" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="其他说明" />
            </el-form-item>
          </el-form>

          <el-alert v-if="needAdvisor" title="您包含重要设备或以学生身份借用，需要导师审批" type="warning" show-icon style="margin:15px 0" />
          <div v-if="needAdvisor" style="max-width:600px">
            <el-form-item label="导师姓名">
              <el-input v-model="form.advisorName" placeholder="请输入导师姓名" />
            </el-form-item>
          </div>

          <el-divider />
          <el-table :data="selectedEquipment" border stripe size="small">
            <el-table-column prop="assetNo" label="资产编号" width="140" />
            <el-table-column prop="name" label="设备名称" width="250" />
            <el-table-column prop="model" label="型号" width="200" />
            <el-table-column prop="category" label="类别" width="100"/>
            <el-table-column label="借用数量" width="120">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.borrowQty" :min="1" :max="scope.row.quantity || 999" size="small" style="width:100%"></el-input-number>
              </template>
            </el-table-column>
          </el-table>

          <div style="margin-top:20px">
            <el-button @click="step=0">上一步</el-button>
            <el-button type="primary" style="float:right" @click="submitApply">提交申请</el-button>
          </div>
        </div>

        <div v-if="step===2" style="text-align:center;padding:40px">
          <i class="el-icon-success" style="font-size:60px;color:#67C23A" />
          <p style="font-size:18px;color:#333;margin-top:20px">申请已提交</p>
          <p style="color:#999">申请编号: {{ submitResult.applicationNo }}</p>
          <el-button type="primary" @click="resetApply" style="margin-top:20px">继续借用</el-button>
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的借用" name="myBorrows">
        <el-table :data="myRecords" border stripe @row-click="showDetail">
          <el-table-column prop="applicationNo" label="申请编号" width="250" />
          <el-table-column prop="equipmentCount" label="设备数量" width="120" />
          <el-table-column prop="purpose" label="借用目的" width="200" />
          <el-table-column prop="useLocation" label="使用地点" width="150" />
          <el-table-column prop="expectedReturnTime" label="预计归还" width="250" />
          <el-table-column label="状态" width="130">
            <template slot-scope="scope">
              <el-tag :type="statusType(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag>
              <el-tag v-if="scope.row.overdueFlag===1" type="danger" size="mini">逾期{{scope.row.overdueDays}}天</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button v-if="canCancel(scope.row.status)" type="text" size="small" @click.stop="cancelRecord(scope.row)">取消</el-button>
              <el-button v-if="scope.row.status==='picked_up'" type="text" size="small" @click.stop="showRenewalDialog(scope.row)">续借</el-button>
              <el-button type="text" size="small" @click.stop="showDetailDialog(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="借用详情" :visible.sync="detailVisible" width="700px">
      <el-descriptions v-if="detailRecord" :column="2" border size="small">
        <el-descriptions-item label="申请编号">{{ detailRecord.applicationNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(detailRecord.status)" size="small">{{ statusLabel(detailRecord.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请人">{{ detailRecord.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ detailRecord.applicantPhone }}</el-descriptions-item>
        <el-descriptions-item label="借用目的">{{ detailRecord.purpose }}</el-descriptions-item>
        <el-descriptions-item label="使用地点">{{ detailRecord.useLocation }}</el-descriptions-item>
        <el-descriptions-item label="预计归还">{{ detailRecord.expectedReturnTime }}</el-descriptions-item>
        <el-descriptions-item label="导师审批" v-if="detailRecord.requiresAdvisor===1">
          <el-tag :type="detailRecord.advisorApprovalStatus==='approved'?'success':'warning'" size="small">
            {{ detailRecord.advisorApprovalStatus==='approved'?'已通过':'待审批' }}
          </el-tag>
          <span v-if="detailRecord.advisorName" style="margin-left: 5px; font-size: 12px; color: #999;">({{ detailRecord.advisorName }})</span>
        </el-descriptions-item>
        <el-descriptions-item label="领取人">{{ detailRecord.receiverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="领取时间">{{ detailRecord.receiveTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="归还时间">{{ detailRecord.returnConfirmTime || detailRecord.actualReturnTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="验收结果">{{ inspectionLabel(detailRecord.inspectionResult) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailRecord.createTime }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin-top:15px">设备清单</h4>
      <el-table :data="detailItems" border stripe size="small">
        <el-table-column prop="assetNo" label="资产编号" width="140" />
        <el-table-column prop="equipmentName" label="名称" width="180" />
        <el-table-column prop="equipmentModel" label="型号" width="140" />
        <el-table-column label="领取状态" width="100">
          <template slot-scope="scope">{{ scope.row.pickupStatus==='picked_up'?'已领取':'待领取' }}</template>
        </el-table-column>
        <el-table-column label="归还检测" width="100">
          <template slot-scope="scope">{{ inspectionLabel(scope.row.inspectionStatus) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog title="申请续借" :visible.sync="renewalVisible" width="500px">
      <el-form label-width="100px">
        <el-form-item label="新归还时间">
          <el-date-picker v-model="renewalForm.renewalExpectedReturnTime" type="datetime" placeholder="选择新归还时间" value-format="yyyy-MM-dd HH:mm:ss" style="width:100%" />
        </el-form-item>
        <el-form-item label="续借原因">
          <el-input v-model="renewalForm.reason" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="renewalVisible=false">取消</el-button>
        <el-button type="primary" @click="submitRenewal">提交</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      activeTab: 'apply',
      step: 0,
      search: { name: '', category: '', model: '' },
      availableEquipment: [],
      selectedEquipment: [],
      needAdvisor: false,
      form: {
        applicantName: '',
        applicantPhone: '',
        purpose: '',
        useLocation: '',
        expectedReturnTime: '',
        remark: '',
        advisorName: ''
      },
      submitResult: {},
      myRecords: [],
      detailVisible: false,
      detailRecord: null,
      detailItems: [],
      renewalVisible: false,
      renewalForm: { id: null, renewalExpectedReturnTime: '', reason: '' },
      curUser: null
    }
  },
  created() {
    const user = sessionStorage.getItem('CurUser')
    if (user) {
      this.curUser = JSON.parse(user)
      this.form.applicantName = this.curUser.name || ''
    }
    this.searchEquipment()
  },
  methods: {
    onTabChange(tab) {
      if (tab.name === 'myBorrows' && this.curUser) {
        this.loadMyRecords()
      }
    },
    searchEquipment() {
      const params = {}
      if (this.search.name) params.name = this.search.name
      if (this.search.category) params.category = this.search.category
      if (this.search.model) params.model = this.search.model
      this.$axios.get(this.$httpUrl + '/equipmentBorrow/availableEquipment', { params }).then(res => {
        this.availableEquipment = res.data.data || []
      })
    },
    onSelectionChange(rows) {
      this.selectedEquipment = rows.map(r => ({ ...r, borrowQty: 1 }))
      // 双重验证判断：学生身份 或 包含重要设备 需要导师审批
      const isStudent = this.curUser && this.curUser.roleId !== 0 && this.curUser.roleId !== 1
      const hasImportant = rows.some(r => r.isImportant === 1)
      this.needAdvisor = isStudent || hasImportant
    },
    submitApply() {
      if (!this.form.applicantName || !this.form.applicantPhone || !this.form.purpose || !this.form.expectedReturnTime) {
        this.$message.warning('请填写完整信息')
        return
      }
      const items = this.selectedEquipment.map(e => ({
        equipmentId: e.id,
        assetNo: e.assetNo,
        equipmentName: e.name,
        equipmentModel: e.model,
        quantity: e.borrowQty || 1
      }))
      const data = {
        applicantName: this.form.applicantName,
        applicantPhone: this.form.applicantPhone,
        applicantId: this.curUser ? this.curUser.id : null,
        purpose: this.form.purpose,
        useLocation: this.form.useLocation,
        expectedReturnTime: this.form.expectedReturnTime,
        requiresAdvisor: this.needAdvisor,
        advisorName: this.needAdvisor ? this.form.advisorName : null,
        remark: this.form.remark,
        items: items
      }
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/apply', data).then(res => {
        if (res.data.code === 200) {
          this.submitResult = res.data.data
          this.step = 2
          this.$message.success('申请提交成功')
        } else {
          this.$message.error(res.data.msg || '提交失败')
        }
      })
    },
    resetApply() {
      this.step = 0
      this.selectedEquipment = []
      this.availableEquipment = []
      this.form = { applicantName: '', applicantPhone: '', purpose: '', useLocation: '', expectedReturnTime: '', remark: '', advisorName: '' }
      this.needAdvisor = false
    },
    loadMyRecords() {
      this.$axios.get(this.$httpUrl + '/equipmentBorrow/list', { params: { applicantId: this.curUser.id } }).then(res => {
        this.myRecords = res.data.data || []
      })
    },
    showDetail() {},
    showDetailDialog(row) {
      this.detailRecord = row
      this.$axios.get(this.$httpUrl + '/equipmentBorrow/detail/' + row.id).then(res => {
        if (res.data.code === 200) {
          this.detailRecord = res.data.data.record
          this.detailItems = res.data.data.items
          this.detailVisible = true
        }
      })
    },
    cancelRecord(row) {
      this.$confirm('确定取消此申请吗?', '提示', { type: 'warning' }).then(() => {
        this.$axios.post(this.$httpUrl + '/equipmentBorrow/cancel/' + row.id).then(res => {
          if (res.data.code === 200) {
            this.$message.success('已取消')
            this.loadMyRecords()
          } else {
            this.$message.error(res.data.msg || '取消失败')
          }
        })
      })
    },
    showRenewalDialog(row) {
      this.renewalForm = { id: row.id, renewalExpectedReturnTime: '', reason: '' }
      this.renewalVisible = true
    },
    submitRenewal() {
      if (!this.renewalForm.renewalExpectedReturnTime) {
        this.$message.warning('请选择新归还时间')
        return
      }
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/renew', this.renewalForm).then(res => {
        if (res.data.code === 200) {
          this.$message.success('续借申请已提交')
          this.renewalVisible = false
          this.loadMyRecords()
        } else {
          this.$message.error(res.data.msg || '续借失败')
        }
      })
    },
    canCancel(status) {
      return ['pending', 'pending_advisor', 'pending_approval', 'approved'].includes(status)
    },
    statusType(status) {
      const map = { pending: 'info', pending_advisor: 'info', pending_approval: 'warning', approved: 'success', rejected: 'danger', picked_up: '', returned: 'success', cancelled: 'info' }
      return map[status] || 'info'
    },
    statusLabel(status) {
      const map = { pending: '待导师审批', pending_advisor: '待导师审批', pending_approval: '待管理员审批', approved: '已通过', rejected: '已驳回', picked_up: '使用中', returned: '已归还', cancelled: '已取消' }
      return map[status] || status
    },
    inspectionLabel(val) {
      const map = { intact: '完好', damaged: '损坏', missing: '缺件', mixed: '部分异常' }
      return map[val] || (val || '-')
    }
  }
}
</script>
