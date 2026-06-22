<template>
  <div class="statistics-page">
    <div class="page-header">
      <h2>排课数据统计</h2>
      <div class="header-actions">
        <el-radio-group v-model="viewMode" class="mode-switch">
          <el-radio label="daily">日常监控</el-radio>
          <el-radio label="period">阶段统计</el-radio>
        </el-radio-group>
        <el-button type="primary" icon="el-icon-download" @click="exportExcel">导出报表</el-button>
        <el-button type="success" icon="el-icon-camera" @click="captureScreen">截图导出</el-button>
      </div>
    </div>

    <div v-if="viewMode === 'period'" class="time-range-bar">
      <el-date-picker v-model="startDate" type="date" placeholder="开始日期" value-format="yyyy-MM-dd"></el-date-picker>
      <span class="time-separator">至</span>
      <el-date-picker v-model="endDate" type="date" placeholder="结束日期" value-format="yyyy-MM-dd"></el-date-picker>
      <el-button type="primary" @click="loadAllStatistics">查询</el-button>
    </div>

    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-icon blue"><i class="el-icon-building"></i></div>
        <div class="stat-info">
          <p class="stat-value">{{ statistics.totalRooms || 0 }}</p>
          <p class="stat-label">实验室总数</p>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon green"><i class="el-icon-calendar-check"></i></div>
        <div class="stat-info">
          <p class="stat-value">{{ statistics.scheduleCount || 0 }}</p>
          <p class="stat-label">排课总数</p>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon orange"><i class="el-icon-user"></i></div>
        <div class="stat-info">
          <p class="stat-value">{{ statistics.reservationCount || 0 }}</p>
          <p class="stat-label">预约总数</p>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-icon purple"><i class="el-icon-check-circle"></i></div>
        <div class="stat-info">
          <p class="stat-value">{{ statistics.completionRate || 0 }}%</p>
          <p class="stat-label">登记完成率</p>
        </div>
      </el-card>
    </div>

    <div class="dashboard-grid">
      <!-- 实时占用状态 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>实时占用状态</h3>
          <span class="live-badge">LIVE</span>
        </div>
        <div class="occupancy-grid">
          <div v-for="room in realTimeOccupancy" :key="room.roomId"
               class="occupancy-item" :class="{ occupied: room.occupied }">
            <div class="occupancy-status" :class="{ occupied: room.occupied }"></div>
            <div class="occupancy-info">
              <p class="room-name">{{ room.roomName }}</p>
              <p class="room-location">{{ room.buildingName }}-{{ room.roomNumber }}</p>
              <p v-if="room.occupied" class="occupant">
                <span class="label">占用：</span>{{ room.occupant }}
              </p>
              <p v-if="room.course" class="course">{{ room.course }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 当日排课热力图 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>当日排课热力图</h3>
        </div>
        <div class="heatmap-container">
          <div v-for="(data, building) in dailyOverview" :key="building" class="heatmap-item">
            <div class="building-name">{{ building }}</div>
            <div class="heatmap-bar">
              <div class="bar-fill" :style="{ width: data.usageRate + '%', backgroundColor: getHeatColor(data.usageRate) }"></div>
            </div>
            <div class="heatmap-info">
              <span class="used">{{ data.usedRooms || 0 }}</span>
              <span class="divider">/</span>
              <span class="total">{{ data.totalRooms || 0 }}</span>
              <span class="rate">({{ data.usageRate || 0 }}%)</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 使用率趋势图 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>使用率趋势</h3>
        </div>
        <div class="chart-container">
          <svg viewBox="0 0 600 200" class="line-chart">
            <defs>
              <linearGradient id="lineGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                <stop offset="0%" style="stop-color:#409EFF;stop-opacity:0.5" />
                <stop offset="100%" style="stop-color:#409EFF;stop-opacity:0" />
              </linearGradient>
            </defs>
            <line v-for="i in 5" :key="'h'+i" x1="50" :y1="30 + (i-1)*35" x2="550" :y2="30 + (i-1)*35" stroke="#eee" stroke-width="1"/>
            <path :d="linePath" fill="url(#lineGradient)" />
            <path :d="linePath" fill="none" stroke="#409EFF" stroke-width="2" />
            <circle v-for="(point, index) in linePoints" :key="index"
                    :cx="point.x" :cy="point.y" r="4" fill="#409EFF" />
            <text v-for="(point, index) in linePoints" :key="'label'+index"
                  :x="point.x" y="190" text-anchor="middle" fill="#999" font-size="10">
              {{ weeklyTrend[index]?.week?.slice(-3) || '' }}
            </text>
          </svg>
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
                  :d="slice.path" :fill="pieColors[index]"
                  stroke="#fff" stroke-width="2" />
            <circle v-if="pieSlices.length === 0" cx="100" cy="100" r="80"
                    fill="#eee" />
          </svg>
          <div class="pie-legend">
            <div v-for="(item, index) in categoryRatio" :key="index" class="legend-item">
              <span class="legend-color" :style="{ backgroundColor: pieColors[index] }"></span>
              <span class="legend-text">{{ item.name }}: {{ item.value }}</span>
              <span class="legend-ratio">({{ item.ratio }}%)</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 使用登记完成率柱状图 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>各部门登记完成率</h3>
        </div>
        <div class="bar-chart-container">
          <div v-for="(stats, dept) in completionByDept" :key="dept" class="bar-item">
            <div class="bar-label">{{ dept }}</div>
            <div class="bar-wrapper">
              <div class="bar-completed" :style="{ height: getDeptRate(stats) + '%' }"></div>
              <div class="bar-pending" :style="{ height: getDeptPendingRate(stats) + '%' }"></div>
              <div class="bar-overdue" :style="{ height: getDeptOverdueRate(stats) + '%' }"></div>
            </div>
            <div class="bar-rate">{{ getDeptRate(stats) }}%</div>
          </div>
        </div>
        <div class="bar-legend">
          <span class="legend-item"><span class="color completed"></span> 已登记</span>
          <span class="legend-item"><span class="color pending"></span> 待登记</span>
          <span class="legend-item"><span class="color overdue"></span> 逾期</span>
        </div>
      </div>

      <!-- 异常提醒 -->
      <div class="dashboard-item">
        <div class="item-header">
          <h3>异常提醒</h3>
          <span v-if="abnormalAlerts.length > 0" class="alert-badge">{{ abnormalAlerts.length }}</span>
        </div>
        <div class="alerts-list">
          <div v-if="abnormalAlerts.length === 0" class="empty-alerts">
            <el-empty description="暂无异常信息"></el-empty>
          </div>
          <div v-for="(alert, index) in abnormalAlerts" :key="index"
               class="alert-item" :class="alert.type">
            <i class="alert-icon" :class="alert.type === 'overdue' ? 'el-icon-clock' : 'el-icon-warning'"></i>
            <div class="alert-content">
              <p class="alert-title">{{ alert.title }}</p>
              <p class="alert-desc">{{ alert.content }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="report-section">
      <div class="section-header">
        <h3>统计报表</h3>
        <el-select v-model="reportType" placeholder="选择报表" style="width: 200px;">
          <el-option label="每周课室使用汇总表" value="weeklyRoomUsage"></el-option>
          <el-option label="实验室使用人次统计" value="roomUsageByBuilding"></el-option>
          <el-option label="分专业统计" value="usageByMajor"></el-option>
          <el-option label="分课程统计" value="usageByCourse"></el-option>
          <el-option label="预约使用统计" value="reservationStatistics"></el-option>
          <el-option label="使用登记完成率" value="usageRecordCompletionRate"></el-option>
        </el-select>
      </div>

      <el-table :data="reportData" border style="width: 100%;">
        <template v-if="reportType === 'weeklyRoomUsage'">
          <el-table-column prop="buildingName" label="楼宇"></el-table-column>
          <el-table-column prop="roomName" label="实验室名称"></el-table-column>
          <el-table-column prop="roomNumber" label="房间号"></el-table-column>
          <el-table-column prop="week" label="周次"></el-table-column>
          <el-table-column prop="scheduledCount" label="排课节数"></el-table-column>
          <el-table-column prop="freeCount" label="空闲节数"></el-table-column>
          <el-table-column prop="usageRate" label="使用率(%)"></el-table-column>
        </template>
        <template v-else-if="reportType === 'roomUsageByBuilding'">
          <el-table-column prop="roomName" label="实验室名称"></el-table-column>
          <el-table-column prop="roomNumber" label="房间号"></el-table-column>
          <el-table-column prop="scheduleCount" label="排课次数"></el-table-column>
          <el-table-column prop="reservationCount" label="预约次数"></el-table-column>
          <el-table-column prop="totalUsage" label="总使用次数"></el-table-column>
        </template>
        <template v-else-if="reportType === 'usageByMajor'">
          <el-table-column prop="major" label="专业"></el-table-column>
          <el-table-column prop="hours" label="使用课时数"></el-table-column>
        </template>
        <template v-else-if="reportType === 'usageByCourse'">
          <el-table-column prop="course" label="课程"></el-table-column>
          <el-table-column prop="hours" label="使用课时数"></el-table-column>
        </template>
        <template v-else-if="reportType === 'reservationStatistics'">
          <el-table-column prop="category" label="项目类别"></el-table-column>
          <el-table-column prop="count" label="预约次数"></el-table-column>
          <el-table-column prop="totalDuration" label="总时长(小时)"></el-table-column>
        </template>
        <template v-else-if="reportType === 'usageRecordCompletionRate'">
          <el-table-column prop="department" label="部门"></el-table-column>
          <el-table-column prop="completed" label="已登记"></el-table-column>
          <el-table-column prop="pending" label="待登记"></el-table-column>
          <el-table-column prop="overdue" label="逾期"></el-table-column>
          <el-table-column prop="rate" label="完成率(%)"></el-table-column>
        </template>
      </el-table>
    </div>
  </div>
</template>

<script>
import * as XLSX from 'xlsx'
import html2canvas from 'html2canvas'

export default {
  name: 'StatisticsPage',
  data() {
    return {
      viewMode: 'daily',
      startDate: null,
      endDate: null,
      reportType: 'weeklyRoomUsage',

      statistics: {
        totalRooms: 0,
        scheduleCount: 0,
        reservationCount: 0,
        completionRate: 0
      },

      realTimeOccupancy: [],
      dailyOverview: {},
      weeklyTrend: [],
      categoryRatio: [],
      completionByDept: {},
      abnormalAlerts: [],
      reportData: [],

      pieColors: ['#409EFF', '#67C23A', '#E6A23C']
    }
  },
  computed: {
    linePoints() {
      if (!this.weeklyTrend.length) return []
      const rates = this.weeklyTrend.map(t => t.usageRate || 0)
      const maxRate = Math.max(...rates, 10)
      return this.weeklyTrend.map((item, index) => ({
        x: 50 + (index * (500 / Math.max(this.weeklyTrend.length - 1, 1))),
        y: 170 - ((item.usageRate || 0) / maxRate) * 140
      }))
    },
    linePath() {
      if (!this.linePoints.length) return ''
      const pts = this.linePoints
      let d = this.linePoints.map((p, i) => `${i === 0 ? 'M' : 'L'} ${p.x} ${p.y}`).join(' ')
      d += ` L ${pts[pts.length - 1].x} 170 L ${pts[0].x} 170 Z`
      return d
    },
    pieSlices() {
      if (!this.categoryRatio.length) return []
      const total = this.categoryRatio.reduce((sum, item) => sum + item.value, 0)
      if (total === 0) return []
      const slices = []
      let currentAngle = 0
      this.categoryRatio.forEach(item => {
        const sweepAngle = (item.value / total) * 360
        slices.push({
          path: this.describeArc(100, 100, 80, currentAngle, sweepAngle)
        })
        currentAngle += sweepAngle
      })
      return slices
    }
  },
  mounted() {
    this.loadAllStatistics()
  },
  methods: {
    polarToCartesian(cx, cy, r, angleDeg) {
      const rad = (angleDeg - 90) * Math.PI / 180
      return {
        x: cx + r * Math.cos(rad),
        y: cy + r * Math.sin(rad)
      }
    },
    describeArc(cx, cy, r, startAngle, sweepAngle) {
      if (sweepAngle >= 360) sweepAngle = 359.99
      const start = this.polarToCartesian(cx, cy, r, startAngle + sweepAngle)
      const end = this.polarToCartesian(cx, cy, r, startAngle)
      const largeArc = sweepAngle > 180 ? 1 : 0
      return `M ${cx} ${cy} L ${start.x} ${start.y} A ${r} ${r} 0 ${largeArc} 0 ${end.x} ${end.y} Z`
    },

    getDateParams() {
      if (this.viewMode === 'period' && this.startDate && this.endDate) {
        return { startDate: this.startDate, endDate: this.endDate }
      }
      return {}
    },

    loadAllStatistics() {
      this.loadRealTimeOccupancy()
      this.loadDailyOverview()
      this.loadWeeklyTrend()
      this.loadCategoryRatio()
      this.loadCompletionRate()
      this.loadAbnormalAlerts()
      this.loadReportData()
      this.loadSummaryStatistics()
    },

    getCurrentRoleId() {
      try {
        const userStr = sessionStorage.getItem('CurUser')
        if (userStr) {
          const user = JSON.parse(userStr)
          return user.roleId
        }
      } catch (e) {
        // ignore parse error
      }
      return null
    },

    loadSummaryStatistics() {
      const dateParams = this.getDateParams()
      const roleId = this.getCurrentRoleId()

      this.$axios.get(this.$httpUrl + '/statistics/weeklyRoomUsage', {
        params: { roleId, ...dateParams }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          this.statistics.totalRooms = res.data.data.length
        }
      }).catch(() => {})

      this.$axios.get(this.$httpUrl + '/statistics/categoryRatio', {
        params: { roleId, ...dateParams }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          const data = res.data.data
          this.statistics.scheduleCount = data.find(d => d.name === '集中排课')?.value || 0
          this.statistics.reservationCount = data.find(d => d.name === '预约')?.value || 0
        }
      }).catch(() => {})

      this.$axios.get(this.$httpUrl + '/statistics/usageRecordCompletionRate', {
        params: { roleId, ...dateParams }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          this.statistics.completionRate = res.data.data.completionRate || 0
        }
      }).catch(() => {})
    },

    loadRealTimeOccupancy() {
      this.$axios.get(this.$httpUrl + '/statistics/realTimeOccupancy', {
        params: { roleId: this.getCurrentRoleId() }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          this.realTimeOccupancy = res.data.data
        }
      }).catch(() => {
        this.realTimeOccupancy = []
      })
    },

    loadDailyOverview() {
      this.$axios.get(this.$httpUrl + '/statistics/dailyScheduleOverview', {
        params: { roleId: this.getCurrentRoleId() }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          this.dailyOverview = res.data.data
        }
      }).catch(() => {
        this.dailyOverview = {}
      })
    },

    loadWeeklyTrend() {
      const dateParams = this.getDateParams()
      this.$axios.get(this.$httpUrl + '/statistics/weeklyUsageTrend', {
        params: { roleId: this.getCurrentRoleId(), ...dateParams }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          this.weeklyTrend = res.data.data
        }
      }).catch(() => {
        this.weeklyTrend = []
      })
    },

    loadCategoryRatio() {
      const dateParams = this.getDateParams()
      this.$axios.get(this.$httpUrl + '/statistics/categoryRatio', {
        params: { roleId: this.getCurrentRoleId(), ...dateParams }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          this.categoryRatio = res.data.data
        }
      }).catch(() => {
        this.categoryRatio = []
      })
    },

    loadCompletionRate() {
      const dateParams = this.getDateParams()
      this.$axios.get(this.$httpUrl + '/statistics/usageRecordCompletionRate', {
        params: { roleId: this.getCurrentRoleId(), ...dateParams }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          this.completionByDept = res.data.data.byDepartment || {}
        }
      }).catch(() => {
        this.completionByDept = {}
      })
    },

    loadAbnormalAlerts() {
      this.$axios.get(this.$httpUrl + '/statistics/abnormalAlerts', {
        params: { roleId: this.getCurrentRoleId() }
      }).then(res => {
        if (res.data && res.data.code === 200 && res.data.data) {
          this.abnormalAlerts = res.data.data
        }
      }).catch(() => {
        this.abnormalAlerts = []
      })
    },

    loadReportData() {
      const dateParams = this.getDateParams()
      this.$axios.get(this.$httpUrl + '/statistics/' + this.reportType, {
        params: { roleId: this.getCurrentRoleId(), ...dateParams }
      }).then(res => {
        if (!res.data || res.data.code !== 200 || !res.data.data) {
          this.reportData = []
          return
        }
        let data = res.data.data
        if (this.reportType === 'roomUsageByBuilding') {
          let flatData = []
          Object.keys(data).forEach(building => {
            data[building].forEach(room => { flatData.push(room) })
          })
          data = flatData
        } else if (this.reportType === 'reservationStatistics') {
          data = Object.keys(data).map(key => ({
            category: key,
            count: data[key].count,
            totalDuration: data[key].totalDuration
          }))
        } else if (this.reportType === 'usageRecordCompletionRate') {
          const byDept = data.byDepartment || {}
          data = Object.keys(byDept).map(dept => {
            const stats = byDept[dept]
            const total = stats.completed + stats.pending + stats.overdue
            return {
              department: dept,
              completed: stats.completed,
              pending: stats.pending,
              overdue: stats.overdue,
              rate: total > 0 ? Math.round(stats.completed / total * 100) : 0
            }
          })
        }
        this.reportData = data
      }).catch(() => {
        this.reportData = []
      })
    },

    getHeatColor(rate) {
      if (rate >= 80) return '#E74C3C'
      if (rate >= 50) return '#F39C12'
      if (rate >= 30) return '#3498DB'
      return '#2ECC71'
    },

    getDeptRate(stats) {
      const total = (stats.completed || 0) + (stats.pending || 0) + (stats.overdue || 0)
      return total > 0 ? Math.round((stats.completed || 0) / total * 100) : 0
    },

    getDeptPendingRate(stats) {
      const total = (stats.completed || 0) + (stats.pending || 0) + (stats.overdue || 0)
      return total > 0 ? Math.round((stats.pending || 0) / total * 100) : 0
    },

    getDeptOverdueRate(stats) {
      const total = (stats.completed || 0) + (stats.pending || 0) + (stats.overdue || 0)
      return total > 0 ? Math.round((stats.overdue || 0) / total * 100) : 0
    },

    exportExcel() {
      try {
        const wb = XLSX.utils.book_new()
        const data = this.getExportData()
        const ws = XLSX.utils.json_to_sheet(data)
        const reportName = this.getReportName()
        XLSX.utils.book_append_sheet(wb, ws, reportName)
        const fileName = `${reportName}_${this.formatDate(new Date())}.xlsx`
        XLSX.writeFile(wb, fileName)
        this.$message.success('导出成功')
      } catch (error) {
        this.$message.error('导出失败')
      }
    },

    getExportData() {
      const data = []
      if (this.reportType === 'weeklyRoomUsage') {
        data.push(['楼宇', '实验室名称', '房间号', '周次', '排课节数', '空闲节数', '使用率(%)'])
        this.reportData.forEach(item => {
          data.push([item.buildingName || '', item.roomName || '', item.roomNumber || '',
            item.week || '', item.scheduledCount || 0, item.freeCount || 0, item.usageRate || 0])
        })
      } else if (this.reportType === 'roomUsageByBuilding') {
        data.push(['实验室名称', '房间号', '排课次数', '预约次数', '总使用次数'])
        this.reportData.forEach(item => {
          data.push([item.roomName || '', item.roomNumber || '',
            item.scheduleCount || 0, item.reservationCount || 0, item.totalUsage || 0])
        })
      } else if (this.reportType === 'usageByMajor') {
        data.push(['专业', '使用课时数'])
        this.reportData.forEach(item => { data.push([item.major || '', item.hours || 0]) })
      } else if (this.reportType === 'usageByCourse') {
        data.push(['课程', '使用课时数'])
        this.reportData.forEach(item => { data.push([item.course || '', item.hours || 0]) })
      } else if (this.reportType === 'reservationStatistics') {
        data.push(['项目类别', '预约次数', '总时长(小时)'])
        this.reportData.forEach(item => { data.push([item.category || '', item.count || 0, item.totalDuration || 0]) })
      } else if (this.reportType === 'usageRecordCompletionRate') {
        data.push(['部门', '已登记', '待登记', '逾期', '完成率(%)'])
        this.reportData.forEach(item => { data.push([item.department || '', item.completed || 0, item.pending || 0, item.overdue || 0, item.rate || 0]) })
      }
      return data
    },

    getReportName() {
      const names = {
        'weeklyRoomUsage': '每周课室使用汇总',
        'roomUsageByBuilding': '实验室使用人次统计',
        'usageByMajor': '分专业统计',
        'usageByCourse': '分课程统计',
        'reservationStatistics': '预约使用统计',
        'usageRecordCompletionRate': '使用登记完成率'
      }
      return names[this.reportType] || '统计报表'
    },

    formatDate(date) {
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      return `${y}${m}${d}`
    },

    captureScreen() {
      const dashboardEl = document.querySelector('.statistics-page')
      if (!dashboardEl) {
        this.$message.error('未找到可截图的内容')
        return
      }
      this.$message.info('正在生成截图...')
      html2canvas(dashboardEl, {
        backgroundColor: '#f5f5f5',
        scale: 2,
        useCORS: true,
        logging: false
      }).then(canvas => {
        const link = document.createElement('a')
        link.download = `排课数据统计_${this.formatDate(new Date())}.png`
        link.href = canvas.toDataURL('image/png')
        link.click()
        this.$message.success('截图导出成功')
      }).catch(() => {
        this.$message.error('截图导出失败')
      })
    }
  },
  watch: {
    reportType() {
      this.loadReportData()
    },
    viewMode() {
      if (this.viewMode === 'daily') {
        this.startDate = null
        this.endDate = null
      }
      this.loadAllStatistics()
    }
  }
}
</script>

<style scoped>
.statistics-page {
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

.page-header h2 {
  margin: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.mode-switch {
  background: #fff;
  padding: 5px;
  border-radius: 4px;
}

.time-range-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding: 15px;
  background: #fff;
  border-radius: 4px;
}

.time-separator {
  color: #999;
}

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
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}

.stat-icon.blue { background: #409EFF; }
.stat-icon.green { background: #67C23A; }
.stat-icon.orange { background: #E6A23C; }
.stat-icon.purple { background: #909399; }

.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin: 0;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin: 5px 0 0;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.dashboard-item {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.item-header h3 {
  margin: 0;
  font-size: 16px;
}

.live-badge {
  background: #E74C3C;
  color: #fff;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.alert-badge {
  background: #E74C3C;
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.occupancy-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  max-height: 300px;
  overflow-y: auto;
}

.occupancy-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  border-radius: 6px;
  border: 1px solid #eee;
}

.occupancy-item.occupied {
  background: #fef5f5;
  border-color: #fbc6c6;
}

.occupancy-status {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #2ECC71;
  flex-shrink: 0;
}

.occupancy-status.occupied {
  background: #E74C3C;
}

.occupancy-info {
  flex: 1;
  min-width: 0;
}

.room-name {
  font-weight: bold;
  margin: 0;
  font-size: 14px;
}

.room-location {
  color: #999;
  font-size: 12px;
  margin: 2px 0;
}

.occupant, .course {
  font-size: 12px;
  margin: 2px 0;
  color: #666;
}

.occupant .label {
  color: #999;
}

.heatmap-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.heatmap-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.building-name {
  width: 80px;
  font-size: 13px;
}

.heatmap-bar {
  flex: 1;
  height: 20px;
  background: #eee;
  border-radius: 10px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 10px;
  transition: width 0.5s;
}

.heatmap-info {
  width: 80px;
  text-align: right;
  font-size: 12px;
}

.used { color: #E74C3C; font-weight: bold; }
.total { color: #666; }
.rate { color: #999; font-size: 10px; }

.chart-container {
  padding: 10px 0;
}

.line-chart {
  width: 100%;
  height: 200px;
}

.pie-chart-container {
  display: flex;
  align-items: center;
  gap: 20px;
}

.pie-chart {
  width: 150px;
  height: 150px;
}

.pie-legend {
  flex: 1;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 2px;
  flex-shrink: 0;
}

.legend-text {
  flex: 1;
  font-size: 13px;
}

.legend-ratio {
  color: #999;
  font-size: 12px;
}

.bar-chart-container {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  height: 150px;
  padding-top: 20px;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 60px;
}

.bar-label {
  font-size: 11px;
  margin-bottom: 5px;
  text-align: center;
}

.bar-wrapper {
  width: 40px;
  height: 100px;
  background: #eee;
  border-radius: 4px;
  display: flex;
  flex-direction: column-reverse;
  overflow: hidden;
}

.bar-completed {
  background: #67C23A;
  transition: height 0.5s;
}

.bar-pending {
  background: #E6A23C;
  transition: height 0.5s;
}

.bar-overdue {
  background: #E74C3C;
  transition: height 0.5s;
}

.bar-rate {
  font-size: 12px;
  font-weight: bold;
  margin-top: 5px;
}

.bar-legend {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 15px;
}

.bar-legend .legend-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
}

.bar-legend .color {
  width: 12px;
  height: 12px;
  border-radius: 2px;
  flex-shrink: 0;
}

.color.completed { background: #67C23A; }
.color.pending { background: #E6A23C; }
.color.overdue { background: #E74C3C; }

.alerts-list {
  max-height: 200px;
  overflow-y: auto;
}

.alert-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 10px;
  background: #fff3cd;
  border-left: 4px solid #f39c12;
}

.alert-item.equipment {
  background: #f8d7da;
  border-left-color: #dc3545;
}

.alert-icon {
  font-size: 18px;
  color: #f39c12;
}

.alert-item.equipment .alert-icon {
  color: #dc3545;
}

.alert-content {
  flex: 1;
}

.alert-title {
  font-weight: bold;
  margin: 0 0 5px;
  font-size: 14px;
}

.alert-desc {
  margin: 0;
  font-size: 13px;
  color: #666;
}

.empty-alerts {
  padding: 30px 0;
}

.report-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.section-header h3 {
  margin: 0;
}
</style>
