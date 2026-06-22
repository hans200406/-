<template>
  <div>
    <h3 style="margin-bottom:15px">统计报表</h3>

    <el-row :gutter="15" style="margin-bottom:20px">
      <el-col :span="6">
        <el-card shadow="hover"><div class="stat-box">
          <i class="el-icon-suitcase" style="font-size:28px;color:#409EFF" />
          <div><p class="stat-num">{{ summary.totalCount }}</p><p class="stat-txt">设备总数</p></div>
        </div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover"><div class="stat-box">
          <i class="el-icon-money" style="font-size:28px;color:#67C23A" />
          <div><p class="stat-num">¥{{ summary.totalValue }}</p><p class="stat-txt">总资产值</p></div>
        </div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover"><div class="stat-box">
          <i class="el-icon-warning" style="font-size:28px;color:#E6A23C" />
          <div><p class="stat-num">{{ summary.inRepairCount }}</p><p class="stat-txt">维修中</p></div>
        </div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover"><div class="stat-box">
          <i class="el-icon-alarm-clock" style="font-size:28px;color:#F56C6C" />
          <div><p class="stat-num">{{ summary.overdueCount }}</p><p class="stat-txt">逾期中</p></div>
        </div></el-card>
      </el-col>
    </el-row>

    <el-tabs v-model="activeTab" @tab-click="onTabChange">
      <el-tab-pane label="设备总账" name="categorySummary">
        <el-table :data="categorySummary.categoryBreakdown" border stripe>
          <el-table-column prop="category" label="类别" />
          <el-table-column prop="count" label="数量" sortable />
          <el-table-column label="总价值" sortable>
            <template slot-scope="scope">¥{{ scope.row.totalPrice }}</template>
          </el-table-column>
          <el-table-column label="占比" width="200">
            <template slot-scope="scope">
              <div class="progress-wrap">
                <div class="progress-fill" :style="{width:scope.row.percent+'%',background:barColor(scope.$index)}" />
                <span class="progress-text">{{ scope.row.percent }}%</span>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="状态分布" name="statusDistribution">
        <el-table :data="statusDist" border stripe>
          <el-table-column prop="statusLabel" label="状态" />
          <el-table-column prop="count" label="数量" sortable />
          <el-table-column label="占比" width="200">
            <template slot-scope="scope">
              <div class="progress-wrap">
                <div class="progress-fill" :style="{width:getPercent(scope.row.count,statusDist)+'%',background:statusColor(scope.row.status)}" />
                <span class="progress-text">{{ getPercent(scope.row.count,statusDist) }}%</span>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="借还流水账" name="borrowLedger">
        <el-table :data="borrowLedger" border stripe max-height="500">
          <el-table-column prop="applicationNo" label="申请编号" width="160" sortable />
          <el-table-column prop="applicantName" label="借用人" width="100" />
          <el-table-column prop="equipmentNames" label="设备" min-width="160" />
          <el-table-column prop="purpose" label="目的" width="110" />
          <el-table-column label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="ledgerStatusTag(scope.row.status)" size="small">{{ ledgerStatusLabel(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="expectedReturnTime" label="预计归还" width="160" />
          <el-table-column prop="actualReturnTime" label="实际归还" width="160" />
          <el-table-column label="检测结果" width="90">
            <template slot-scope="scope">{{ inspectionLabel(scope.row.inspectionResult) }}</template>
          </el-table-column>
          <el-table-column label="逾期" width="80">
            <template slot-scope="scope">
              <span v-if="scope.row.overdueFlag===1" style="color:#F56C6C">{{ scope.row.overdueDays }}天</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="使用率" name="usageRate">
        <el-table :data="usageRate" border stripe>
          <el-table-column prop="assetNo" label="资产编号" width="140" />
          <el-table-column prop="equipmentName" label="设备名称" />
          <el-table-column prop="borrowCount" label="借用次数" sortable />
          <el-table-column label="累计借出时长" width="200">
            <template slot-scope="scope">
              <div class="progress-wrap">
                <div class="progress-fill" :style="{width:rateBarWidth(scope.row.totalBorrowDays)+'%',background:'#409EFF'}" />
                <span class="progress-text">{{ scope.row.totalBorrowDays }} 天</span>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="逾期清单" name="overdueList">
        <el-table :data="overdueList" border stripe :row-class-name="()=>'overdue-row'">
          <el-table-column prop="applicationNo" label="申请编号" width="160" />
          <el-table-column prop="applicantName" label="借用人" width="100" />
          <el-table-column prop="applicantPhone" label="电话" width="120" />
          <el-table-column prop="equipmentNames" label="借用设备" min-width="160" />
          <el-table-column prop="expectedReturnTime" label="应归还" width="160" />
          <el-table-column label="逾期天数" width="100">
            <template slot-scope="scope">
              <span style="color:#F56C6C;font-weight:bold">{{ scope.row.overdueDays }} 天</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="故障维修" name="repairStatistics">
        <el-row :gutter="15" style="margin-bottom:15px">
          <el-col :span="8">
            <el-card><div style="text-align:center"><p style="font-size:24px;color:#E6A23C;margin:0">{{ repairStats.inRepairCount }}</p><p style="color:#999;margin:5px 0">当前维修中</p></div></el-card>
          </el-col>
          <el-col :span="8">
            <el-card><div style="text-align:center"><p style="font-size:24px;color:#F56C6C;margin:0">{{ repairStats.historyDamagedCount }}</p><p style="color:#999;margin:5px 0">历史损坏次数</p></div></el-card>
          </el-col>
        </el-row>
        <h4 v-if="repairStats.repairingEquipment && repairStats.repairingEquipment.length>0">维修中设备</h4>
        <el-table v-if="repairStats.repairingEquipment && repairStats.repairingEquipment.length>0" :data="repairStats.repairingEquipment" border stripe>
          <el-table-column prop="assetNo" label="资产编号" width="140" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="model" label="型号" />
          <el-table-column prop="category" label="类别" />
          <el-table-column label="状态">
            <template slot-scope="scope">
              <el-tag :type="scope.row.status===4?'danger':'warning'" size="small">{{ scope.row.status===4?'送修':'待维修' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="location" label="位置" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
export default {
  data() {
    return {
      activeTab: 'categorySummary',
      summary: { totalCount: 0, totalValue: 0, inRepairCount: 0, overdueCount: 0 },
      categorySummary: { categoryBreakdown: [] },
      statusDist: [],
      borrowLedger: [],
      usageRate: [],
      overdueList: [],
      repairStats: { inRepairCount: 0, historyDamagedCount: 0, repairingEquipment: [] },
      loaded: {}
    }
  },
  mounted() {
    this.fetchCategorySummary()
    this.fetchStatusDist()
    this.fetchRepairStats()
  },
  methods: {
    onTabChange(tab) {
      if (this.loaded[tab.name]) return
      this.loaded[tab.name] = true
      if (tab.name === 'borrowLedger') this.fetchBorrowLedger()
      else if (tab.name === 'usageRate') this.fetchUsageRate()
      else if (tab.name === 'overdueList') this.fetchOverdueList()
    },
    fetchCategorySummary() {
      this.$axios.get(this.$httpUrl + '/equipmentStatistics/categorySummary').then(res => {
        if (res.data.code === 200 && res.data.data) {
          this.categorySummary = res.data.data
          this.summary.totalCount = res.data.data.totalCount || 0
          this.summary.totalValue = res.data.data.totalValue || 0
        }
      })
    },
    fetchStatusDist() {
      this.$axios.get(this.$httpUrl + '/equipmentStatistics/statusDistribution').then(res => {
        if (res.data.code === 200) this.statusDist = res.data.data || []
      })
    },
    fetchBorrowLedger() {
      this.$axios.get(this.$httpUrl + '/equipmentStatistics/borrowLedger').then(res => {
        if (res.data.code === 200) this.borrowLedger = res.data.data || []
      })
    },
    fetchUsageRate() {
      this.$axios.get(this.$httpUrl + '/equipmentStatistics/usageRate').then(res => {
        if (res.data.code === 200) this.usageRate = res.data.data || []
      })
    },
    fetchOverdueList() {
      this.$axios.get(this.$httpUrl + '/equipmentStatistics/overdueList').then(res => {
        if (res.data.code === 200) this.overdueList = res.data.data || []
      })
    },
    fetchRepairStats() {
      this.$axios.get(this.$httpUrl + '/equipmentStatistics/repairStatistics').then(res => {
        if (res.data.code === 200 && res.data.data) {
          this.repairStats = res.data.data
          this.summary.inRepairCount = res.data.data.inRepairCount || 0
        }
        this.fetchOverdueCount()
      })
    },
    fetchOverdueCount() {
      this.$axios.get(this.$httpUrl + '/equipmentStatistics/overdueList').then(res => {
        if (res.data.code === 200) {
          this.summary.overdueCount = (res.data.data || []).length
        }
      })
    },
    getPercent(count, list) {
      const total = list.reduce((s, r) => s + (r.count || 0), 0)
      return total > 0 ? Math.round(count / total * 100) : 0
    },
    rateBarWidth(days) {
      const max = Math.max(...this.usageRate.map(r => r.totalBorrowDays || 0), 1)
      return Math.round(days / max * 100)
    },
    barColor(i) {
      const colors = ['#409EFF','#67C23A','#E6A23C','#F56C6C','#909399','#B37FEB','#36CFC9']
      return colors[i % colors.length]
    },
    statusColor(s) {
      const map = {0:'#67C23A',1:'#E6A23C',2:'#409EFF',3:'#909399',4:'#E6A23C',5:'#F56C6C',6:'#F56C6C'}
      return map[s] || '#909399'
    },
    ledgerStatusTag(s) {
      const map = {pending:'info',pending_approval:'warning',approved:'success',rejected:'danger',picked_up:'',returned:'success',cancelled:'info'}
      return map[s] || 'info'
    },
    ledgerStatusLabel(s) {
      const map = {pending:'待导师审批',pending_approval:'待审批',approved:'已通过',rejected:'已驳回',picked_up:'使用中',returned:'已归还',cancelled:'已取消'}
      return map[s] || s
    },
    inspectionLabel(v) {
      const map = {intact:'完好',damaged:'损坏',missing:'缺件',mixed:'部分异常'}
      return map[v] || (v || '-')
    }
  }
}
</script>

<style scoped>
.stat-box { display:flex;align-items:center;gap:12px }
.stat-num { font-size:22px;font-weight:bold;margin:0 }
.stat-txt { color:#999;font-size:13px;margin:3px 0 0 0 }
.progress-wrap { display:flex;align-items:center;gap:8px;position:relative }
.progress-fill { height:18px;border-radius:3px;min-width:2px }
.progress-text { font-size:12px;color:#666;white-space:nowrap }
.el-table .overdue-row { background-color:#fef0f0 }
</style>
