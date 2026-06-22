<template>
  <div class="consumable-statistics-page">
    <div class="page-header">
      <h2>耗材数据统计</h2>
      <div class="header-actions">
        <el-button type="primary" icon="el-icon-download" @click="exportExcel">导出报表</el-button>
        <el-button type="success" icon="el-icon-camera" @click="captureScreen">截图导出</el-button>
      </div>
    </div>

    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-icon blue"><i class="el-icon-s-grid"></i></div>
        <div class="stat-info">
          <p class="stat-value">{{ summary.totalTypes || 0 }}</p>
          <p class="stat-label">耗材种类</p>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon green"><i class="el-icon-s-data"></i></div>
        <div class="stat-info">
          <p class="stat-value">{{ summary.totalStock || 0 }}</p>
          <p class="stat-label">库存总量</p>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon orange"><i class="el-icon-warning"></i></div>
        <div class="stat-info">
          <p class="stat-value">{{ summary.lowStockCount || 0 }}</p>
          <p class="stat-label">低库存预警</p>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon purple"><i class="el-icon-s-order"></i></div>
        <div class="stat-info">
          <p class="stat-value">{{ summary.monthlyOutboundCount || 0 }}</p>
          <p class="stat-label">本月领用次数</p>
        </div>
      </el-card>
    </div>

    <div class="dashboard-grid">
      <!-- 低库存预警列表 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>低库存预警</h3>
          <span v-if="lowStockAlerts.length > 0" class="alert-badge">{{ lowStockAlerts.length }}</span>
        </div>
        <div class="alerts-list">
          <div v-if="lowStockAlerts.length === 0" class="empty-alerts">
            <el-empty description="暂无低库存预警"></el-empty>
          </div>
          <div v-for="(alert, index) in lowStockAlerts" :key="index" class="alert-item">
            <i class="alert-icon el-icon-warning"></i>
            <div class="alert-content">
              <p class="alert-title">{{ alert.name }}（{{ alert.code }}）</p>
              <p class="alert-desc">
                当前库存：<b>{{ alert.currentStock }}</b> {{ alert.unit }}，
                安全库存：{{ alert.safetyStock }} {{ alert.unit }}，
                缺额：<b style="color: #E74C3C;">{{ alert.shortage }}</b> {{ alert.unit }}
              </p>
            </div>
          </div>
        </div>
      </div>

      <!-- 分类占比饼图 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>分类占比</h3>
        </div>
        <div class="pie-chart-container">
          <svg viewBox="0 0 200 200" class="pie-chart">
            <path v-for="(slice, index) in pieSlices" :key="index"
                  :d="slice.path" :fill="pieColors[index % pieColors.length]"
                  stroke="#fff" stroke-width="2" />
            <circle v-if="pieSlices.length === 0" cx="100" cy="100" r="80" fill="#eee" />
          </svg>
          <div class="pie-legend">
            <div v-for="(item, index) in categoryRatio" :key="index" class="legend-item">
              <span class="legend-color" :style="{ backgroundColor: pieColors[index % pieColors.length] }"></span>
              <span class="legend-text">{{ item.name }}</span>
              <span class="legend-ratio">{{ item.ratio }}%</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 近12月出入库趋势 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>出入库趋势（近12月）</h3>
        </div>
        <div class="chart-container">
          <svg viewBox="0 0 600 200" class="line-chart">
            <line v-for="i in 5" :key="'h'+i" x1="50" :y1="20 + (i-1)*35" x2="580" :y2="20 + (i-1)*35" stroke="#eee" stroke-width="1"/>
            <path :d="inboundLinePath" fill="none" stroke="#409EFF" stroke-width="2" />
            <path :d="outboundLinePath" fill="none" stroke="#E74C3C" stroke-width="2" />
            <circle v-for="(p, i) in inboundPoints" :key="'in'+i" :cx="p.x" :cy="p.y" r="3" fill="#409EFF" />
            <circle v-for="(p, i) in outboundPoints" :key="'out'+i" :cx="p.x" :cy="p.y" r="3" fill="#E74C3C" />
            <text v-for="(item, i) in monthlyTrend" :key="'m'+i"
                  :x="52 + (i * (528 / Math.max(monthlyTrend.length - 1, 1)))" y="195"
                  text-anchor="middle" fill="#999" font-size="9">{{ item.month.slice(-2) }}月</text>
          </svg>
          <div class="chart-legend">
            <span class="cl-item"><span class="cl-dot" style="background:#409EFF;"></span> 入库</span>
            <span class="cl-item"><span class="cl-dot" style="background:#E74C3C;"></span> 出库</span>
          </div>
        </div>
      </div>

      <!-- 各分类库存 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>各分类库存统计</h3>
        </div>
        <div class="bar-chart-container">
          <div v-for="(item, index) in inventoryByCategory" :key="index" class="bar-item">
            <div class="bar-label">{{ item.category.length > 4 ? item.category.slice(0,4) : item.category }}</div>
            <div class="bar-wrapper">
              <div class="bar-fill" :style="{ height: getBarHeight(item.totalStock) + '%' }"></div>
            </div>
            <div class="bar-value">{{ item.totalStock }}</div>
          </div>
        </div>
      </div>

      <!-- 最近入库 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>最近入库记录</h3>
        </div>
        <el-table :data="recentInbound" size="small" style="width: 100%;">
          <el-table-column prop="inboundNo" label="单号" width="140" show-overflow-tooltip></el-table-column>
          <el-table-column prop="consumableName" label="耗材" width="100"></el-table-column>
          <el-table-column prop="quantity" label="数量" width="60"></el-table-column>
          <el-table-column prop="operator" label="操作人" width="80"></el-table-column>
          <el-table-column label="时间" min-width="120">
            <template slot-scope="scope">{{ scope.row.createTime ? scope.row.createTime.slice(0,10) : '-' }}</template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 最近出库 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>最近领用记录</h3>
        </div>
        <el-table :data="recentOutbound" size="small" style="width: 100%;">
          <el-table-column prop="outboundNo" label="单号" width="140" show-overflow-tooltip></el-table-column>
          <el-table-column prop="applicantName" label="领用人" width="80"></el-table-column>
          <el-table-column prop="purpose" label="用途" width="80"></el-table-column>
          <el-table-column label="时间" min-width="100">
            <template slot-scope="scope">{{ scope.row.createTime ? scope.row.createTime.slice(0,10) : '-' }}</template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script>
import * as XLSX from 'xlsx'
import html2canvas from 'html2canvas'

export default {
  name: 'ConsumableStatisticsPage',
  data() {
    return {
      summary: {},
      lowStockAlerts: [],
      categoryRatio: [],
      inventoryByCategory: [],
      monthlyTrend: [],
      recentInbound: [],
      recentOutbound: [],
      pieColors: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#00D4FF', '#9B59B6', '#E91E63']
    }
  },
  computed: {
    pieSlices() {
      if (!this.categoryRatio.length) return []
      const total = this.categoryRatio.reduce((sum, item) => sum + (item.value || 0), 0)
      if (total === 0) return []
      const slices = []
      let currentAngle = 0
      this.categoryRatio.forEach(item => {
        const sweepAngle = ((item.value || 0) / total) * 360
        slices.push({ path: this.describeArc(100, 100, 80, currentAngle, sweepAngle) })
        currentAngle += sweepAngle
      })
      return slices
    },
    maxTrend() {
      if (!this.monthlyTrend.length) return 10
      const max = Math.max(
        ...this.monthlyTrend.map(t => Math.max(t.inbound || 0, t.outbound || 0))
      )
      return max > 0 ? max : 10
    },
    inboundPoints() {
      return this.monthlyTrend.map((item, i) => ({
        x: 52 + (i * (528 / Math.max(this.monthlyTrend.length - 1, 1))),
        y: 170 - ((item.inbound || 0) / this.maxTrend) * 150
      }))
    },
    outboundPoints() {
      return this.monthlyTrend.map((item, i) => ({
        x: 52 + (i * (528 / Math.max(this.monthlyTrend.length - 1, 1))),
        y: 170 - ((item.outbound || 0) / this.maxTrend) * 150
      }))
    },
    inboundLinePath() {
      return this.buildLinePath(this.inboundPoints)
    },
    outboundLinePath() {
      return this.buildLinePath(this.outboundPoints)
    }
  },
  mounted() {
    this.loadAll()
  },
  methods: {
    polarToCartesian(cx, cy, r, angleDeg) {
      const rad = (angleDeg - 90) * Math.PI / 180
      return { x: cx + r * Math.cos(rad), y: cy + r * Math.sin(rad) }
    },
    describeArc(cx, cy, r, startAngle, sweepAngle) {
      if (sweepAngle >= 360) sweepAngle = 359.99
      const start = this.polarToCartesian(cx, cy, r, startAngle + sweepAngle)
      const end = this.polarToCartesian(cx, cy, r, startAngle)
      const largeArc = sweepAngle > 180 ? 1 : 0
      return `M ${cx} ${cy} L ${start.x} ${start.y} A ${r} ${r} 0 ${largeArc} 0 ${end.x} ${end.y} Z`
    },
    buildLinePath(points) {
      if (!points.length) return ''
      return points.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ')
    },
    getBarHeight(stock) {
      const max = Math.max(...this.inventoryByCategory.map(i => i.totalStock || 0), 1)
      return Math.round((stock / max) * 100)
    },

    loadAll() {
      this.loadSummary()
      this.loadLowStockAlerts()
      this.loadCategoryRatio()
      this.loadInventoryByCategory()
      this.loadMonthlyTrend()
      this.loadRecentInbound()
      this.loadRecentOutbound()
    },
    loadSummary() {
      this.$axios.get(this.$httpUrl + '/consumableStatistics/summary').then(res => {
        if (res.data && res.data.code === 200) this.summary = res.data.data || {}
      }).catch(() => {})
    },
    loadLowStockAlerts() {
      this.$axios.get(this.$httpUrl + '/consumableStatistics/lowStockAlerts').then(res => {
        if (res.data && res.data.code === 200) this.lowStockAlerts = res.data.data || []
      }).catch(() => {})
    },
    loadCategoryRatio() {
      this.$axios.get(this.$httpUrl + '/consumableStatistics/categoryRatio').then(res => {
        if (res.data && res.data.code === 200) this.categoryRatio = res.data.data || []
      }).catch(() => {})
    },
    loadInventoryByCategory() {
      this.$axios.get(this.$httpUrl + '/consumableStatistics/inventoryByCategory').then(res => {
        if (res.data && res.data.code === 200) this.inventoryByCategory = res.data.data || []
      }).catch(() => {})
    },
    loadMonthlyTrend() {
      this.$axios.get(this.$httpUrl + '/consumableStatistics/monthlyTrend').then(res => {
        if (res.data && res.data.code === 200) this.monthlyTrend = res.data.data || []
      }).catch(() => {})
    },
    loadRecentInbound() {
      this.$axios.get(this.$httpUrl + '/consumableStatistics/recentInbound').then(res => {
        if (res.data && res.data.code === 200) this.recentInbound = res.data.data || []
      }).catch(() => {})
    },
    loadRecentOutbound() {
      this.$axios.get(this.$httpUrl + '/consumableStatistics/recentOutbound').then(res => {
        if (res.data && res.data.code === 200) this.recentOutbound = res.data.data || []
      }).catch(() => {})
    },

    exportExcel() {
      try {
        const wb = XLSX.utils.book_new()

        // Sheet 1: 汇总
        const summaryData = [{
          '指标': '耗材种类', '数值': this.summary.totalTypes || 0
        }, {
          '指标': '库存总量', '数值': this.summary.totalStock || 0
        }, {
          '指标': '低库存预警数', '数值': this.summary.lowStockCount || 0
        }, {
          '指标': '库存总价值', '数值': this.summary.totalValue || 0
        }, {
          '指标': '本月入库次数', '数值': this.summary.monthlyInboundCount || 0
        }, {
          '指标': '本月领用次数', '数值': this.summary.monthlyOutboundCount || 0
        }]
        XLSX.utils.book_append_sheet(wb, XLSX.utils.json_to_sheet(summaryData), '汇总统计')

        // Sheet 2: 低库存预警
        if (this.lowStockAlerts.length) {
          XLSX.utils.book_append_sheet(wb, XLSX.utils.json_to_sheet(this.lowStockAlerts), '低库存预警')
        }

        // Sheet 3: 趋势
        if (this.monthlyTrend.length) {
          XLSX.utils.book_append_sheet(wb, XLSX.utils.json_to_sheet(this.monthlyTrend), '出入库趋势')
        }

        const fileName = `耗材数据统计_${this.formatDate(new Date())}.xlsx`
        XLSX.writeFile(wb, fileName)
        this.$message.success('导出成功')
      } catch (e) {
        this.$message.error('导出失败')
      }
    },
    formatDate(date) {
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      return `${y}${m}${d}`
    },
    captureScreen() {
      const el = document.querySelector('.consumable-statistics-page')
      if (!el) {
        this.$message.error('未找到可截图的内容')
        return
      }
      this.$message.info('正在生成截图...')
      html2canvas(el, { backgroundColor: '#f5f5f5', scale: 2, useCORS: true, logging: false })
        .then(canvas => {
          const link = document.createElement('a')
          link.download = `耗材数据统计_${this.formatDate(new Date())}.png`
          link.href = canvas.toDataURL('image/png')
          link.click()
          this.$message.success('截图导出成功')
        }).catch(() => {
          this.$message.error('截图导出失败')
        })
    }
  }
}
</script>

<style scoped>
.consumable-statistics-page {
  padding: 20px;
  background: #f5f5f5;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-header h2 { margin: 0; }
.header-actions { display: flex; gap: 15px; }

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 15px;
}
.stat-icon {
  width: 50px; height: 50px;
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 24px;
}
.stat-icon.blue { background: #409EFF; }
.stat-icon.green { background: #67C23A; }
.stat-icon.orange { background: #E6A23C; }
.stat-icon.purple { background: #909399; }
.stat-value { font-size: 28px; font-weight: bold; margin: 0; }
.stat-label { font-size: 14px; color: #999; margin: 5px 0 0; }

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.dashboard-item {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}
.item-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 15px;
}
.item-header h3 { margin: 0; font-size: 16px; }
.alert-badge {
  background: #E74C3C; color: #fff;
  font-size: 12px; padding: 2px 8px; border-radius: 10px;
}

.alerts-list { max-height: 220px; overflow-y: auto; }
.alert-item {
  display: flex; align-items: flex-start; gap: 10px;
  padding: 10px; border-radius: 6px; margin-bottom: 8px;
  background: #fff3cd; border-left: 4px solid #f39c12;
}
.alert-icon { font-size: 18px; color: #f39c12; }
.alert-content { flex: 1; }
.alert-title { font-weight: bold; margin: 0 0 3px; font-size: 14px; }
.alert-desc { margin: 0; font-size: 12px; color: #666; }
.empty-alerts { padding: 30px 0; }

.pie-chart-container {
  display: flex; align-items: center; gap: 20px;
}
.pie-chart { width: 140px; height: 140px; flex-shrink: 0; }
.pie-legend { flex: 1; }
.legend-item { display: flex; align-items: center; gap: 8px; margin-bottom: 6px; }
.legend-color { width: 12px; height: 12px; border-radius: 2px; flex-shrink: 0; }
.legend-text { flex: 1; font-size: 13px; }
.legend-ratio { color: #999; font-size: 12px; }

.chart-container { padding: 10px 0; }
.line-chart { width: 100%; height: 200px; }
.chart-legend {
  display: flex; justify-content: center; gap: 25px; margin-top: 5px;
}
.cl-item { display: flex; align-items: center; gap: 5px; font-size: 12px; color: #666; }
.cl-dot { width: 10px; height: 10px; border-radius: 50%; display: inline-block; }

.bar-chart-container {
  display: flex; justify-content: space-around; align-items: flex-end;
  height: 160px; padding-top: 10px;
}
.bar-item { display: flex; flex-direction: column; align-items: center; width: 50px; }
.bar-label { font-size: 11px; margin-bottom: 5px; text-align: center; }
.bar-wrapper {
  width: 36px; height: 110px; background: #eee; border-radius: 4px;
  display: flex; flex-direction: column-reverse; overflow: hidden;
}
.bar-fill { background: #409EFF; transition: height 0.5s; }
.bar-value { font-size: 11px; font-weight: bold; margin-top: 4px; color: #666; }
</style>
