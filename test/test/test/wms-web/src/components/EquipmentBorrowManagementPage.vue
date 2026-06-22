<template>
  <div>
    <el-tabs v-model="activeTab" @tab-click="onTabChange">
      <el-tab-pane label="待导师审批" name="pending">
        <el-alert title="以下申请需要导师先审批，管理员暂不能操作" type="info" show-icon style="margin-bottom:10px" closable />
        <el-table :data="records" border stripe>
          <el-table-column prop="applicationNo" label="申请编号" width="200" />
          <el-table-column prop="applicantName" label="申请人" width="150" />
          <el-table-column prop="applicantPhone" label="电话" width="150" />
          <el-table-column prop="purpose" label="借用目的" width="200" />
          <el-table-column prop="equipmentCount" label="设备数" width="100" />
          <el-table-column prop="expectedReturnTime" label="预计归还" width="200" />
          <el-table-column prop="createTime" label="申请时间" width="200" />
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click.stop="showDetailDialog(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="待管理员审批" name="pending_approval">
        <el-table :data="records" border stripe @row-click="showDetail">
          <el-table-column prop="applicationNo" label="申请编号" width="200" />
          <el-table-column prop="applicantName" label="申请人" width="150" />
          <el-table-column prop="applicantPhone" label="电话" width="150" />
          <el-table-column prop="purpose" label="借用目的" width="200" />
          <el-table-column prop="equipmentCount" label="设备数" width="100" />
          <el-table-column prop="expectedReturnTime" label="预计归还" width="200" />
          <el-table-column prop="createTime" label="申请时间" width="200" />
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button type="success" size="small" @click.stop="approveDialog(scope.row)">通过</el-button>
              <el-button type="danger" size="small" @click.stop="rejectDialog(scope.row)">驳回</el-button>
              <el-button type="text" size="small" @click.stop="showDetailDialog(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="待领取" name="approved">
        <el-table :data="records" border stripe>
          <el-table-column prop="applicationNo" label="申请编号" width="300" />
          <el-table-column prop="applicantName" label="申请人" width="200" />
          <el-table-column prop="equipmentCount" label="设备数" width="100" />
          <el-table-column prop="adminApproverName" label="审批人" width="200" />
          <el-table-column prop="adminApprovalTime" label="审批时间" width="300" />
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button type="primary" size="small" @click.stop="pickupDialog(scope.row)">确认领取</el-button>
              <el-button type="text" size="small" @click.stop="showDetailDialog(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="使用中" name="picked_up">
        <el-table :data="records" border stripe :row-class-name="overdueRowClass">
          <el-table-column prop="applicationNo" label="申请编号" width="300" />
          <el-table-column prop="applicantName" label="借用人" width="150" />
          <el-table-column prop="equipmentCount" label="设备数" width="100" />
          <el-table-column prop="expectedReturnTime" label="预计归还" width="250" />
          <el-table-column label="逾期状态" width="150">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.overdueFlag===1" type="danger" size="small">逾期{{scope.row.overdueDays}}天</el-tag>
              <el-tag v-else type="success" size="small">正常</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="续借" width="150">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.renewalApprovalStatus==='pending'" type="warning" size="small">续借待审</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button type="warning" size="small" @click.stop="returnDialog(scope.row)">归还验收</el-button>
              <el-button v-if="scope.row.renewalApprovalStatus==='pending'" type="primary" size="small" @click.stop="renewalApproveDialog(scope.row)">续借审批</el-button>
              <el-button type="text" size="small" @click.stop="showDetailDialog(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="已归还" name="returned">
        <el-table :data="records" border stripe>
          <el-table-column prop="applicationNo" label="申请编号" width="300" />
          <el-table-column prop="applicantName" label="借用人" width="180" />
          <el-table-column prop="returnConfirmTime" label="归还时间" width="300" />
          <el-table-column prop="returnConfirmer" label="验收人" width="180" />
          <el-table-column label="验收结果" width="150">
            <template slot-scope="scope">
              <el-tag :type="scope.row.inspectionResult==='intact'?'success':'danger'" size="small">
                {{ inspectionLabel(scope.row.inspectionResult) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click.stop="showDetailDialog(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="逾期提醒" name="overdue">
        <el-alert title="以下设备已超过预计归还时间，请及时关注处理" type="error" show-icon style="margin-bottom:15px" />
        <el-table :data="overdueRecords" border stripe>
          <el-table-column prop="applicationNo" label="申请编号" width="300" />
          <el-table-column prop="applicantName" label="借用人" width="250" />
          <el-table-column prop="applicantPhone" label="电话" width="250" />
          <el-table-column prop="equipmentCount" label="设备数" width="100" />
          <el-table-column prop="expectedReturnTime" label="预计归还" width="250" />
          <el-table-column label="逾期天数" width="100">
            <template slot-scope="scope">
              <span style="color:red;font-weight:bold">{{ scope.row.overdueDays }} 天</span>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template slot-scope="scope">
              <el-button type="danger" size="small" @click="sendReminder(scope.row)">催还通知</el-button>
              <el-button type="text" size="small" @click="showDetailDialog(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 审批对话框 -->
    <el-dialog title="审批借用申请" :visible.sync="approveVisible" width="650px">
      <el-descriptions v-if="currentRecord" :column="2" border size="small">
        <el-descriptions-item label="申请人">{{ currentRecord.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ currentRecord.applicantPhone }}</el-descriptions-item>
        <el-descriptions-item label="借用目的">{{ currentRecord.purpose }}</el-descriptions-item>
        <el-descriptions-item label="使用地点">{{ currentRecord.useLocation }}</el-descriptions-item>
        <el-descriptions-item label="设备数量">{{ currentRecord.equipmentCount }}</el-descriptions-item>
        <el-descriptions-item label="原预计归还">{{ currentRecord.expectedReturnTime }}</el-descriptions-item>
      </el-descriptions>

      <h4 style="margin-top:15px; margin-bottom: 10px;">设备清单（取消勾选表示移除）</h4>
      <el-table :data="approveItems" border stripe size="small">
        <el-table-column type="selection" :selection="i => approveItemIds.includes(i.id)"></el-table-column>
        <el-table-column prop="assetNo" label="资产编号" width="120"></el-table-column>
        <el-table-column prop="equipmentName" label="设备名称" width="160"></el-table-column>
        <el-table-column prop="equipmentModel" label="型号" width="100"></el-table-column>
        <el-table-column prop="quantity" label="数量" width="60"></el-table-column>
      </el-table>

      <el-form label-width="110px" style="margin-top:15px">
        <el-form-item label="调整预计归还">
          <el-date-picker v-model="approveForm.adjustedReturnTime" type="datetime" 
            placeholder="保持原时间则不选" value-format="yyyy-MM-dd HH:mm:ss" style="width:100%"></el-date-picker>
          <div style="font-size: 12px; color: #999; margin-top: 5px;">如需要调整归还时间，请重新选择；不修改则保持原样</div>
        </el-form-item>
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

    <!-- 领取对话框 -->
    <el-dialog title="确认领取" :visible.sync="pickupVisible" width="500px">
      <el-form label-width="100px">
        <el-form-item label="资产编号扫码">
          <el-input v-model="pickupForm.assetNo" placeholder="扫描或输入资产编号" @keyup.enter.native="doPickup" />
        </el-form-item>
        <el-form-item label="领取人">
          <el-input v-model="pickupForm.receiverName" placeholder="领取人姓名" />
        </el-form-item>
      </el-form>
      <p style="color:#999;font-size:12px">支持条码枪扫描，或手动输入资产编号</p>
      <span slot="footer">
        <el-button @click="pickupVisible=false">取消</el-button>
        <el-button type="primary" @click="doPickup">确认领取</el-button>
        <el-button type="primary" @click="pickupForm.assetNo='';doPickupAll()">全部领取</el-button>
      </span>
    </el-dialog>

    <!-- 归还验收对话框 -->
    <el-dialog title="归还验收" :visible.sync="returnVisible" width="700px">
      <h4>逐项检测设备状态</h4>
      <el-table :data="returnItems" border stripe size="small">
        <el-table-column prop="assetNo" label="资产编号" width="140" />
        <el-table-column prop="equipmentName" label="设备名称" width="180" />
        <el-table-column prop="equipmentModel" label="型号" width="140" />
        <el-table-column label="检测结果" width="200">
          <template slot-scope="scope">
            <el-radio-group v-model="scope.row.inspectionStatus" size="small">
              <el-radio label="intact">完好</el-radio>
              <el-radio label="damaged">损坏</el-radio>
              <el-radio label="missing">缺件</el-radio>
            </el-radio-group>
          </template>
        </el-table-column>
        <el-table-column label="备注" width="150">
          <template slot-scope="scope">
            <el-input v-model="scope.row.inspectionRemark" size="small" placeholder="检测备注" />
          </template>
        </el-table-column>
      </el-table>
      <el-form label-width="80px" style="margin-top:15px">
        <el-form-item label="验收人">
          <el-input v-model="returnForm.returnConfirmer" placeholder="验收人姓名" />
        </el-form-item>
        <el-form-item label="整体备注">
          <el-input v-model="returnForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="returnVisible=false">取消</el-button>
        <el-button type="primary" @click="doReturn">确认归还</el-button>
      </span>
    </el-dialog>

    <!-- 续借审批对话框 -->
    <el-dialog title="续借审批" :visible.sync="renewalApproveVisible" width="500px">
      <el-descriptions v-if="currentRecord" :column="1" border size="small">
        <el-descriptions-item label="申请人">{{ currentRecord.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="原归还时间">{{ currentRecord.expectedReturnTime }}</el-descriptions-item>
        <el-descriptions-item label="申请延至">{{ currentRecord.renewalExpectedReturnTime }}</el-descriptions-item>
        <el-descriptions-item label="续借原因">{{ currentRecord.renewalApprovalRemark }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" style="margin-top:15px">
        <el-form-item label="审批意见">
          <el-input v-model="renewalApproveForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="renewalApproveVisible=false">取消</el-button>
        <el-button type="danger" @click="doRenewalReject">驳回</el-button>
        <el-button type="success" @click="doRenewalApprove">通过</el-button>
      </span>
    </el-dialog>

    <!-- 详情对话框 -->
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
          <el-tag :type="detailRecord.advisorApprovalStatus==='approved'?'success':'info'" size="small">
            {{ detailRecord.advisorApprovalStatus==='approved'?'已通过':'待审批' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="领取人">{{ detailRecord.receiverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="领取时间">{{ detailRecord.receiveTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="归还验收人">{{ detailRecord.returnConfirmer || '-' }}</el-descriptions-item>
        <el-descriptions-item label="归还时间">{{ detailRecord.returnConfirmTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="验收结果" :span="2">{{ inspectionLabel(detailRecord.inspectionResult) }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin-top:15px">设备清单</h4>
      <el-table :data="detailItems" border stripe size="small">
        <el-table-column prop="assetNo" label="资产编号" width="140" />
        <el-table-column prop="equipmentName" label="名称" />
        <el-table-column prop="equipmentModel" label="型号" width="120" />
        <el-table-column prop="quantity" label="数量" width="60" />
        <el-table-column label="领取" width="80">
          <template slot-scope="scope">{{ scope.row.pickupStatus==='picked_up'?'已取':'待取' }}</template>
        </el-table-column>
        <el-table-column label="归还" width="80">
          <template slot-scope="scope">{{ scope.row.returnStatus==='returned'?'已还':'待还' }}</template>
        </el-table-column>
        <el-table-column label="检测结果" width="100">
          <template slot-scope="scope">{{ inspectionLabel(scope.row.inspectionStatus) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      activeTab: 'pending_approval',
      records: [],
      overdueRecords: [],
      currentRecord: null,
      approveVisible: false,
      approveMode: 'approve',
      approveForm: { id: null, remark: '', adjustedReturnTime: '' },
      pickupVisible: false,
      pickupForm: { id: null, assetNo: '', receiverName: '' },
      returnVisible: false,
      returnItems: [],
      returnForm: { id: null, returnConfirmer: '', remark: '' },
      renewalApproveVisible: false,
      renewalApproveForm: { id: null, remark: '' },
      detailVisible: false,
      detailRecord: null,
      detailItems: [],
      approveItems: [],
      approveItemIds: [],
      curUser: null
    }
  },
  created() {
    const user = sessionStorage.getItem('CurUser')
    if (user) this.curUser = JSON.parse(user)
    this.loadRecords()
  },
  methods: {
    onTabChange(tab) {
      if (tab.name === 'overdue') {
        this.loadOverdueRecords()
      } else {
        this.loadRecords()
      }
    },
    loadRecords() {
      const params = { pageNum: 1, pageSize: 1000 }
      if (this.activeTab === 'pending' || this.activeTab === 'pending_approval') {
        params.param = {}
      } else if (this.activeTab !== 'overdue') {
        params.param = { status: this.activeTab }
      }
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/adminList', params).then(res => {
        if (res.data.code === 200) {
          let list = res.data.data || []
          if (this.activeTab === 'pending') {
            list = list.filter(r => r.status === 'pending')
          } else if (this.activeTab === 'pending_approval') {
            list = list.filter(r => r.status === 'pending_approval')
          }
          this.records = list
        }
      })
    },
    loadOverdueRecords() {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/adminList', {
        pageNum: 1, pageSize: 1000,
        param: { status: 'picked_up' }
      }).then(res => {
        this.overdueRecords = (res.data.data || []).filter(r => r.overdueFlag === 1)
      })
    },
    approveDialog(row) {
      this.currentRecord = row
      this.approveMode = 'approve'
      this.approveForm = { id: row.id, remark: '', adjustedReturnTime: '' }
      this.approveItemIds = []
      this.approveItems = []
      // 加载设备清单
      this.$axios.get(this.$httpUrl + '/equipmentBorrow/detail/' + row.id).then(res => {
        if (res.data.code === 200) {
          this.approveItems = res.data.data.items || []
          this.approveItemIds = this.approveItems.map(i => i.id)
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
      const data = {
        id: this.approveForm.id,
        remark: this.approveForm.remark,
        approverId: this.curUser ? this.curUser.id : null,
        approverName: this.curUser ? this.curUser.name : null,
        adjustedReturnTime: this.approveForm.adjustedReturnTime || '',
        approvedItemIds: this.approveItemIds
      }
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/adminApprove', data).then(res => {
        if (res.data.code === 200) {
          this.$message.success('审批通过')
          this.approveVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      })
    },
    doReject() {
      const data = {
        id: this.approveForm.id,
        remark: this.approveForm.remark,
        approverId: this.curUser ? this.curUser.id : null,
        approverName: this.curUser ? this.curUser.name : null
      }
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/adminReject', data).then(res => {
        if (res.data.code === 200) {
          this.$message.success('已驳回')
          this.approveVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      })
    },
    pickupDialog(row) {
      this.currentRecord = row
      this.pickupForm = { id: row.id, assetNo: '', receiverName: this.curUser ? this.curUser.name : '' }
      this.pickupVisible = true
    },
    doPickup() {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/pickup', this.pickupForm).then(res => {
        if (res.data.code === 200) {
          this.$message.success('领取确认成功')
          this.pickupVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      })
    },
    doPickupAll() {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/pickup', {
        id: this.pickupForm.id,
        receiverName: this.pickupForm.receiverName
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('全部领取确认成功')
          this.pickupVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      })
    },
    returnDialog(row) {
      this.currentRecord = row
      this.returnForm = {
        id: row.id,
        returnConfirmer: this.curUser ? this.curUser.name : '',
        remark: ''
      }
      this.$axios.get(this.$httpUrl + '/equipmentBorrow/detail/' + row.id).then(res => {
        if (res.data.code === 200) {
          this.returnItems = (res.data.data.items || []).map(item => ({
            ...item,
            inspectionStatus: 'intact',
            inspectionRemark: ''
          }))
        }
      })
      this.returnVisible = true
    },
    doReturn() {
      const data = {
        id: this.returnForm.id,
        returnConfirmer: this.returnForm.returnConfirmer,
        remark: this.returnForm.remark,
        items: this.returnItems.map(item => ({
          itemId: item.id,
          inspectionStatus: item.inspectionStatus,
          inspectionRemark: item.inspectionRemark
        }))
      }
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/return', data).then(res => {
        if (res.data.code === 200) {
          this.$message.success('归还验收完成')
          this.returnVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      })
    },
    renewalApproveDialog(row) {
      this.currentRecord = row
      this.renewalApproveForm = { id: row.id, remark: '' }
      this.renewalApproveVisible = true
    },
    doRenewalApprove() {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/approveRenewal', {
        id: this.renewalApproveForm.id,
        approvalStatus: 'approved',
        remark: this.renewalApproveForm.remark
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('续借已通过')
          this.renewalApproveVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      })
    },
    doRenewalReject() {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/approveRenewal', {
        id: this.renewalApproveForm.id,
        approvalStatus: 'rejected',
        remark: this.renewalApproveForm.remark
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('续借已驳回')
          this.renewalApproveVisible = false
          this.loadRecords()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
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
    sendReminder(row) {
      this.$axios.post(this.$httpUrl + '/equipmentBorrow/sendReminder/' + row.id).then(res => {
        if (res.data.code === 200) {
          this.$message.success('催还通知已发送')
        }
      })
    },
    overdueRowClass({ row }) {
      return row.overdueFlag === 1 ? 'overdue-row' : ''
    },
    statusType(status) {
      const map = { pending: 'info', pending_approval: 'warning', approved: 'success', rejected: 'danger', picked_up: '', returned: 'success', cancelled: 'info' }
      return map[status] || 'info'
    },
    statusLabel(status) {
      const map = { pending: '待导师审批', pending_approval: '待管理员审批', approved: '已通过', rejected: '已驳回', picked_up: '使用中', returned: '已归还', cancelled: '已取消' }
      return map[status] || status
    },
    inspectionLabel(val) {
      const map = { intact: '完好', damaged: '损坏', missing: '缺件', mixed: '部分异常' }
      return map[val] || (val || '-')
    }
  }
}
</script>

<style scoped>
.el-table .overdue-row {
  background-color: #fef0f0;
}
</style>
