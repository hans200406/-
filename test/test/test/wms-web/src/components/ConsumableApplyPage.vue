<template>
  <div class="consumable-apply-page">
    <el-tabs v-model="activeTab" @tab-click="handleTabClick">
      <!-- 领用申请 -->
      <el-tab-pane label="领用申请" name="apply">
        <div style="display: flex; gap: 20px; margin-top: 2px;">
          <!-- 左侧：耗材选择 -->
          <div style="flex: 2; min-width: 0;">
            <div style="margin-bottom: 10px;">
              <el-input v-model="applySearch" placeholder="搜索耗材名称/编号" style="width: 220px;" size="small" @keyup.enter.native="searchAvailable"></el-input>
              <el-button type="primary" size="small" style="margin-left: 5px;" @click="searchAvailable">搜索</el-button>
              <el-button size="small" style="margin-left: 5px;" @click="applySearch = ''; searchAvailable()">重置</el-button>
            </div>
            <el-table :data="filteredAvailable" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border
                      size="small" max-height="400" @selection-change="handleSelectionChange" ref="applyTable">
              <el-table-column type="selection" width="45"></el-table-column>
              <el-table-column prop="code" label="编号" width="100"></el-table-column>
              <el-table-column prop="name" label="名称" min-width="120"></el-table-column>
              <el-table-column prop="category" label="分类" width="80"></el-table-column>
              <el-table-column prop="specification" label="规格" width="80"></el-table-column>
              <el-table-column prop="unit" label="单位" width="50"></el-table-column>
              <el-table-column prop="currentStock" label="库存" width="60"></el-table-column>
              <el-table-column label="数量" width="90">
                <template slot-scope="scope">
                  <el-input-number v-model="applyQuantities[scope.row.id]" :min="1" :max="scope.row.currentStock"
                    size="small" style="width: 80px;" controls-position="right"></el-input-number>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 右侧：申请信息 + 已选清单 -->
          <div style="flex: 1; min-width: 300px;">
            <el-card shadow="never" style="margin-bottom: 15px;">
              <div slot="header" style="font-weight: bold; font-size: 14px;">申请信息</div>
              <el-form :model="applyForm" ref="applyFormRef" label-width="80px" size="small" :rules="applyRules">
                <el-form-item label="领用人">
                  <el-input v-model="applyForm.applicantName" disabled></el-input>
                </el-form-item>
                <el-form-item label="联系电话">
                  <el-input v-model="applyForm.applicantPhone" placeholder="请输入电话"></el-input>
                </el-form-item>
                <el-form-item label="部门" prop="department">
                  <el-input v-model="applyForm.department" placeholder="请输入部门"></el-input>
                </el-form-item>
                <el-form-item label="用途" prop="purpose">
                  <el-input v-model="applyForm.purpose" placeholder="请输入用途"></el-input>
                </el-form-item>
                <el-form-item label="指导老师">
                  <el-input v-model="applyForm.advisorName" placeholder="请输入指导老师"></el-input>
                </el-form-item>
                <el-form-item label="备注">
                  <el-input v-model="applyForm.remark" type="textarea" :rows="2" placeholder="备注信息"></el-input>
                </el-form-item>
              </el-form>
            </el-card>

            <el-card shadow="never">
              <div slot="header" style="font-weight: bold; font-size: 14px;">
                已选耗材
                <el-tag v-if="selectedItems.length === 0" size="mini" style="margin-left: 8px;" type="info">请勾选左侧耗材并设置数量</el-tag>
              </div>
              <div v-if="selectedItems.length === 0" style="text-align: center; padding: 20px; color: #999;">
                尚未选择耗材
              </div>
              <div v-else>
                <div v-for="(item, idx) in selectedItems" :key="idx" style="display: flex; align-items: center; padding: 6px 0; border-bottom: 1px solid #eee;">
                  <span style="flex: 1; font-size: 13px;">{{ item.name }} × {{ item.quantity }} {{ item.unit }}</span>
                  <el-button type="text" size="mini" style="color: #F56C6C;" @click="removeItem(idx)">移除</el-button>
                </div>
                <div style="margin-top: 12px; text-align: right;">
                  <el-button type="primary" @click="submitApply" :disabled="selectedItems.length === 0">提交申请</el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>
      </el-tab-pane>

      <!-- 我的领用 -->
      <el-tab-pane label="我的领用" name="myOutbound">
        <el-table :data="myOutboundList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border style="margin-top: -5px;">
          <el-table-column prop="outboundNo" label="领用单号" width="140"></el-table-column>
          <el-table-column label="耗材明细" min-width="200">
            <template slot-scope="scope">
              <span v-if="scope.row.items">
                {{ formatItems(scope.row.items) }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="purpose" label="用途" width="100"></el-table-column>
          <el-table-column prop="department" label="部门" width="130"></el-table-column>
          <el-table-column label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="statusTagType(scope.row.status)">{{ statusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="approverName" label="审批人" width="100"></el-table-column>
          <el-table-column label="申请时间" width="140">
            <template slot-scope="scope">{{ scope.row.createTime }}</template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click="showDetail(scope.row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 详情弹窗 -->
    <el-dialog title="领用详情" :visible.sync="detailVisible" width="550px">
      <el-descriptions :column="2" border v-if="detailRecord">
        <el-descriptions-item label="领用单号">{{ detailRecord.outboundNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailRecord.status)" size="small">{{ statusText(detailRecord.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="领用人">{{ detailRecord.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailRecord.applicantPhone }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ detailRecord.department }}</el-descriptions-item>
        <el-descriptions-item label="用途">{{ detailRecord.purpose }}</el-descriptions-item>
        <el-descriptions-item label="指导老师" v-if="detailRecord.advisorName">{{ detailRecord.advisorName }}</el-descriptions-item>
        <el-descriptions-item label="审批人" v-if="detailRecord.approverName">{{ detailRecord.approverName }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2" v-if="detailRecord.approvalRemark">{{ detailRecord.approvalRemark }}</el-descriptions-item>
        <el-descriptions-item label="申请备注" :span="2" v-if="detailRecord.remark">{{ detailRecord.remark }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ detailRecord.createTime }}</el-descriptions-item>
        <el-descriptions-item label="耗材明细" :span="2">
          <span v-if="detailRecord.items">{{ formatItems(detailRecord.items) }}</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    const curUser = JSON.parse(sessionStorage.getItem('CurUser') || '{}');
    return {
      activeTab: 'apply',
      curUser,
      // 领用申请
      availableList: [],
      applySearch: '',
      applyQuantities: {},
      applyForm: {
        applicantName: curUser.name || '',
        applicantPhone: '',
        department: '',
        purpose: '',
        advisorName: '',
        remark: ''
      },
      applyRules: {
        department: [{ required: true, message: '请输入部门', trigger: 'blur' }],
        purpose: [{ required: true, message: '请输入用途', trigger: 'blur' }]
      },
      selectedRows: [],
      // 我的领用
      myOutboundList: [],
      // 详情
      detailVisible: false,
      detailRecord: null
    };
  },
  computed: {
    filteredAvailable() {
      if (!this.applySearch) return this.availableList;
      const kw = this.applySearch.toLowerCase();
      return this.availableList.filter(c =>
        (c.name && c.name.toLowerCase().includes(kw)) ||
        (c.code && c.code.toLowerCase().includes(kw))
      );
    },
    selectedItems() {
      return this.selectedRows.map(row => ({
        consumableId: row.id,
        name: row.name,
        unit: row.unit,
        quantity: this.applyQuantities[row.id] || 1
      }));
    }
  },
  created() {
    this.loadAvailable();
  },
  methods: {
    loadAvailable() {
      this.$axios.get(this.$httpUrl + '/consumableRecord/outbound/list').then(res => {
        if (res.data.code === 200) {
          this.availableList = res.data.data || [];
        }
      });
    },
    searchAvailable() {},
    handleSelectionChange(rows) {
      this.selectedRows = rows;
    },
    removeItem(idx) {
      const removed = this.selectedRows[idx];
      this.selectedRows.splice(idx, 1);
      if (this.$refs.applyTable) {
        this.$refs.applyTable.toggleRowSelection(removed, false);
      }
    },
    handleTabClick(tab) {
      if (tab.name === 'myOutbound' && this.myOutboundList.length === 0) {
        this.loadMyOutbound();
      }
    },
    loadMyOutbound() {
      if (!this.curUser.id) return;
      this.$axios.get(this.$httpUrl + '/consumableRecord/outbound/myList', {
        params: { applicantId: this.curUser.id }
      }).then(res => {
        if (res.data.code === 200) {
          this.myOutboundList = res.data.data;
        }
      });
    },
    submitApply() {
      this.$refs.applyFormRef.validate(valid => {
        if (!valid) return;
        if (this.selectedItems.length === 0) {
          this.$message.warning('请至少选择一种耗材');
          return;
        }
        for (const item of this.selectedItems) {
          if (!item.quantity || item.quantity <= 0) {
            this.$message.warning('请为所有选中的耗材设置数量');
            return;
          }
        }
        const params = {
          ...this.applyForm,
          applicantId: this.curUser.id || null,
          items: JSON.stringify(this.selectedItems)
        };
        this.$axios.post(this.$httpUrl + '/consumableRecord/outbound/apply', params).then(res => {
          if (res.data.code === 200) {
            this.$message.success('领用申请已提交，请等待审批');
            this.selectedRows = [];
            this.applyQuantities = {};
            if (this.$refs.applyTable) {
              this.$refs.applyTable.clearSelection();
            }
            this.applyForm.remark = '';
          } else {
            this.$message.error(res.data.msg || '提交失败');
          }
        }).catch(() => {
          this.$message.error('网络错误');
        });
      });
    },
    showDetail(row) {
      this.detailRecord = row;
      this.detailVisible = true;
    },
    formatItems(itemsJson) {
      try {
        const items = JSON.parse(itemsJson);
        return items.map(i => i.name + ' ×' + i.quantity + i.unit).join('、');
      } catch (e) {
        return '-';
      }
    },
    statusText(status) {
      const map = { pending_approval: '待审批', approved: '已通过', rejected: '已驳回', fulfilled: '已完成' };
      return map[status] || status;
    },
    statusTagType(status) {
      const map = { pending_approval: 'warning', approved: 'success', rejected: 'danger', fulfilled: 'info' };
      return map[status] || 'info';
    }
  }
};
</script>

<style scoped>
.consumable-apply-page {
  padding: 20px;
}
</style>