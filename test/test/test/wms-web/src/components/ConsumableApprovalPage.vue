<template>
  <div class="consumable-approval-page">
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <el-tab-pane label="待审批" name="pending_approval">
        <el-table :data="pendingList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border style="margin-top: -5px;">
          <el-table-column prop="outboundNo" label="领用单号" width="140"></el-table-column>
          <el-table-column prop="applicantName" label="领用人" width="100"></el-table-column>
          <el-table-column prop="department" label="部门" width="130"></el-table-column>
          <el-table-column prop="purpose" label="用途" width="100"></el-table-column>
          <el-table-column label="耗材明细" min-width="180">
            <template slot-scope="scope">{{ formatItems(scope.row.items) }}</template>
          </el-table-column>
          <el-table-column prop="advisorName" label="指导老师" width="100">
            <template slot-scope="scope">{{ scope.row.advisorName || '-' }}</template>
          </el-table-column>
          <el-table-column label="申请时间" width="140">
            <template slot-scope="scope">{{ scope.row.createTime }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template slot-scope="scope">
              <el-button type="success" size="mini" @click="openApproveDialog(scope.row, 'approved')">通过</el-button>
              <el-button type="danger" size="mini" @click="openApproveDialog(scope.row, 'rejected')">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="已通过" name="approved">
        <el-table :data="approvedList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border style="margin-top: -5px;">
          <el-table-column prop="outboundNo" label="领用单号" width="140"></el-table-column>
          <el-table-column prop="applicantName" label="领用人" width="100"></el-table-column>
          <el-table-column prop="department" label="部门" width="130"></el-table-column>
          <el-table-column prop="purpose" label="用途" width="100"></el-table-column>
          <el-table-column label="耗材明细" min-width="180">
            <template slot-scope="scope">{{ formatItems(scope.row.items) }}</template>
          </el-table-column>
          <el-table-column prop="approverName" label="审批人" width="100"></el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template slot-scope="scope">
              <el-button type="primary" size="mini" @click="confirmFulfill(scope.row)">出库执行</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="已驳回" name="rejected">
        <el-table :data="rejectedList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border style="margin-top: -5px;">
          <el-table-column prop="outboundNo" label="领用单号" width="140"></el-table-column>
          <el-table-column prop="applicantName" label="领用人" width="100"></el-table-column>
          <el-table-column prop="department" label="部门" width="130"></el-table-column>
          <el-table-column prop="purpose" label="用途" width="100"></el-table-column>
          <el-table-column prop="approverName" label="审批人" width="100"></el-table-column>
          <el-table-column prop="approvalRemark" label="驳回原因" min-width="150"></el-table-column>
          <el-table-column label="申请时间" width="140">
            <template slot-scope="scope">{{ scope.row.createTime }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="已完成" name="fulfilled">
        <el-table :data="fulfilledList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border style="margin-top: -5px;">
          <el-table-column prop="outboundNo" label="领用单号" width="140"></el-table-column>
          <el-table-column prop="applicantName" label="领用人" width="100"></el-table-column>
          <el-table-column prop="department" label="部门" width="130"></el-table-column>
          <el-table-column prop="purpose" label="用途" width="100"></el-table-column>
          <el-table-column label="耗材明细" min-width="180">
            <template slot-scope="scope">{{ formatItems(scope.row.items) }}</template>
          </el-table-column>
          <el-table-column prop="approverName" label="审批人" width="100"></el-table-column>
          <el-table-column label="完成时间" width="140">
            <template slot-scope="scope">{{ scope.row.updateTime }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 审批弹窗 -->
    <el-dialog :title="approveAction === 'approved' ? '确认通过' : '确认驳回'" :visible.sync="approveDialogVisible" width="450px">
      <p v-if="approveRow" style="margin-bottom: 10px;">
        领用单号：<b>{{ approveRow.outboundNo }}</b>&nbsp;&nbsp;领用人：<b>{{ approveRow.applicantName }}</b>
      </p>
      <el-input v-model="approveRemark" type="textarea" :rows="3" placeholder="请输入审批意见（驳回时必填）"></el-input>
      <div slot="footer">
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button :type="approveAction === 'approved' ? 'success' : 'danger'" @click="doApprove">确认</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    const curUser = JSON.parse(sessionStorage.getItem('CurUser') || '{}');
    return {
      activeTab: 'pending_approval',
      curUser,
      pendingList: [],
      approvedList: [],
      rejectedList: [],
      fulfilledList: [],
      approveDialogVisible: false,
      approveAction: '',
      approveRow: null,
      approveRemark: ''
    };
  },
  created() {
    this.loadPending();
  },
  methods: {
    loadPending() {
      this.$axios.post(this.$httpUrl + '/consumableRecord/approval/listPage', {
        pageNum: 1, pageSize: 100,
        param: { status: 'pending_approval' }
      }).then(res => {
        if (res.data.code === 200) this.pendingList = res.data.data;
      });
    },
    loadApproved() {
      this.$axios.post(this.$httpUrl + '/consumableRecord/approval/listPage', {
        pageNum: 1, pageSize: 100,
        param: { status: 'approved' }
      }).then(res => {
        if (res.data.code === 200) this.approvedList = res.data.data;
      });
    },
    loadRejected() {
      this.$axios.post(this.$httpUrl + '/consumableRecord/approval/listPage', {
        pageNum: 1, pageSize: 100,
        param: { status: 'rejected' }
      }).then(res => {
        if (res.data.code === 200) this.rejectedList = res.data.data;
      });
    },
    loadFulfilled() {
      this.$axios.post(this.$httpUrl + '/consumableRecord/approval/listPage', {
        pageNum: 1, pageSize: 100,
        param: { status: 'fulfilled' }
      }).then(res => {
        if (res.data.code === 200) this.fulfilledList = res.data.data;
      });
    },
    handleTabClick(tab) {
      if (tab.name === 'approved' && this.approvedList.length === 0) this.loadApproved();
      if (tab.name === 'rejected' && this.rejectedList.length === 0) this.loadRejected();
      if (tab.name === 'fulfilled' && this.fulfilledList.length === 0) this.loadFulfilled();
    },
    openApproveDialog(row, action) {
      this.approveRow = row;
      this.approveAction = action;
      this.approveRemark = '';
      this.approveDialogVisible = true;
    },
    doApprove() {
      if (this.approveAction === 'rejected' && !this.approveRemark.trim()) {
        this.$message.warning('驳回时请填写审批意见');
        return;
      }
      this.$axios.post(this.$httpUrl + '/consumableRecord/approval/approve', {
        id: this.approveRow.id,
        status: this.approveAction,
        approverName: this.curUser.name || '管理员',
        remark: this.approveRemark
      }).then(res => {
        if (res.data.code === 200) {
          this.$message.success('操作成功');
          this.approveDialogVisible = false;
          this.loadPending();
          if (this.approveAction === 'approved') this.loadApproved();
          else this.loadRejected();
        } else {
          this.$message.error(res.data.msg || '操作失败');
        }
      });
    },
    confirmFulfill(row) {
      this.$confirm('确认出库该领用单？将扣减对应库存。', '确认出库', { type: 'warning' }).then(() => {
        this.$axios.post(this.$httpUrl + '/consumableRecord/approval/fulfill', { id: row.id }).then(res => {
          if (res.data.code === 200) {
            this.$message.success('出库完成，库存已扣减');
            this.loadApproved();
            this.loadFulfilled();
          } else {
            this.$message.error(res.data.msg || '出库失败');
          }
        });
      }).catch(() => {});
    },
    formatItems(itemsJson) {
      try {
        const items = JSON.parse(itemsJson);
        return items.map(i => i.name + ' ×' + i.quantity + i.unit).join('、');
      } catch (e) { return '-'; }
    }
  }
};
</script>

<style scoped>
.consumable-approval-page {
  padding: 20px;
}
</style>
