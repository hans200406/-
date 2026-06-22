<template>
  <div style="padding: 20px;">
    <!-- 顶部当前学期显示 -->
    <div style="margin-bottom: 20px; text-align: center;">
      <h2>当前学期：{{ currentSemester }}</h2>
    </div>
    
    <!-- 筛选区域 -->
    <div style="margin-bottom: 20px; display: flex; justify-content: center; align-items: center;">
      <el-select v-model="selectedSemesterId" placeholder="选择学期" style="width: 200px; margin-right: 10px;" @change="handleSemesterChange">
        <el-option v-for="semester in semesters" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
      </el-select>
      <el-button type="primary" @click="jumpToSemester">点击跳转</el-button>
    </div>
    
    <!-- 三个预留按钮 -->
    <div style="margin-bottom: 20px; display: flex; justify-content: center; align-items: center;">
      <el-button type="danger" @click="handleButtonClick('holiday')">节假日</el-button>
      <el-button type="warning" @click="handleButtonClick('workday')" style="margin-left: 10px;">调休</el-button>
      <el-button type="primary" @click="handleButtonClick('exam')" style="margin-left: 10px;">考试</el-button>
    </div>
    
    <!-- 节假日安排显示区域 -->
    <div v-if="showHolidaySchedule" style="margin-bottom: 20px; padding: 20px; background-color: #f5f7fa; border-radius: 4px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
        <h3>节假日安排</h3>
        <el-button type="primary" size="small" @click="openAddHolidayDialog">新增</el-button>
      </div>
      <el-table :data="holidaySchedule.filter(item => item.type === '法定节假日')" style="width: 100%">
        <el-table-column prop="name" label="名称" width="180"></el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="180"></el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="180"></el-table-column>
        <el-table-column prop="type" label="类型"></el-table-column>
        <el-table-column prop="isWorkday" label="调休" width="100">
          <template slot-scope="scope">
            {{ scope.row.isWorkday ? '是' : '否' }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="small" @click="openEditHolidayDialog(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="deleteHoliday(scope.row.id)" style="margin-left: 10px;">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 调休安排显示区域 -->
    <div v-if="showWorkdaySchedule" style="margin-bottom: 20px; padding: 20px; background-color: #f5f7fa; border-radius: 4px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
        <h3>调休安排</h3>
        <el-button type="warning" size="small" @click="openAddWorkdayDialog">新增</el-button>
      </div>
      <el-table :data="holidaySchedule.filter(item => item.type === '调休')" style="width: 100%">
        <el-table-column prop="name" label="名称" width="180"></el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="180"></el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="180"></el-table-column>
        <el-table-column prop="type" label="类型"></el-table-column>
        <el-table-column prop="isWorkday" label="调休" width="100">
          <template slot-scope="scope">
            {{ scope.row.isWorkday ? '是' : '否' }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="small" @click="openEditHolidayDialog(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="deleteHoliday(scope.row.id)" style="margin-left: 10px;">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 考试安排显示区域 -->
    <div v-if="showExamSchedule" style="margin-bottom: 20px; padding: 20px; background-color: #f5f7fa; border-radius: 4px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px;">
        <h3>考试安排</h3>
        <el-button type="primary" size="small" @click="openAddExamDialog">新增</el-button>
      </div>
      <el-table :data="holidaySchedule.filter(item => item.type === '考试')" style="width: 100%">
        <el-table-column prop="name" label="名称" width="180"></el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="180"></el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="180"></el-table-column>
        <el-table-column prop="type" label="类型"></el-table-column>
        <el-table-column prop="isWorkday" label="调休" width="100">
          <template slot-scope="scope">
            {{ scope.row.isWorkday ? '是' : '否' }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="small" @click="openEditHolidayDialog(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="deleteHoliday(scope.row.id)" style="margin-left: 10px;">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 新增/编辑节假日对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="currentHoliday" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="currentHoliday.name" placeholder="请输入名称"></el-input>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="currentHoliday.startDate" type="date" placeholder="选择开始日期" style="width: 100%"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="currentHoliday.endDate" type="date" placeholder="选择结束日期" style="width: 100%"></el-date-picker>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="currentHoliday.type" placeholder="选择类型" style="width: 100%">
            <el-option label="法定节假日" value="法定节假日"></el-option>
            <el-option label="调休" value="调休"></el-option>
            <el-option label="考试" value="考试"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="调休">
          <el-switch v-model="currentHoliday.isWorkday" active-text="是" inactive-text="否"></el-switch>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="currentHoliday.remark" type="textarea" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveHoliday">确定</el-button>
      </div>
    </el-dialog>
    
    <!-- 日历显示区域 -->
    <div style="margin-top: 20px; padding: 20px; background-color: #f5f7fa; border-radius: 4px;">
      <h3>{{ currentSemester }} 校历</h3>
      <div v-if="calendarData.length > 0" class="semester-calendar">
        <!-- 星期头部 -->
        <div class="calendar-header">
          <div class="week-number-header">周数</div>
          <div v-for="weekday in ['周一', '周二', '周三', '周四', '周五', '周六', '周日']" :key="weekday" class="weekday-header">
            {{ weekday }}
          </div>
        </div>
        <!-- 日历内容 -->
        <div v-for="(week, index) in calendarData" :key="index" class="week-row">
          <div class="week-number-cell">第 {{ week.weekNum }} 周</div>
          <div v-for="day in week.days" :key="day.date" :class="['day-cell', { 'holiday-cell': day.type === 'holiday', 'workday-cell': day.type === 'workday', 'exam-cell': day.type === 'exam' }]">
            <div class="day-date">{{ day.date }}</div>
            <div class="day-content">{{ day.content || '无' }}</div>
          </div>
        </div>
      </div>
      <div v-else style="text-align: center; padding: 40px;">
        <el-empty description="暂无校历数据"></el-empty>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "CalendarPage",
  data() {
    return {
      currentSemester: '',
      selectedSemesterId: null,
      totalWeeks: 20,
      semesters: [],
      currentSemesterData: null,
      calendarData: [],
      showHolidaySchedule: false,
      showWorkdaySchedule: false,
      showExamSchedule: false,
      holidaySchedule: [
        {
          id: 1,
          name: '元旦',
          startDate: '2024-01-01',
          endDate: '2024-01-03',
          type: '法定节假日',
          isWorkday: 0,
          remark: '元旦假期'
        },
        {
          id: 2,
          name: '春节',
          startDate: '2024-02-10',
          endDate: '2024-02-17',
          type: '法定节假日',
          isWorkday: 0,
          remark: '春节假期'
        },
        {
          id: 3,
          name: '清明节',
          startDate: '2024-04-04',
          endDate: '2024-04-06',
          type: '法定节假日',
          isWorkday: 0,
          remark: '清明节假期'
        },
        {
          id: 4,
          name: '劳动节',
          startDate: '2024-05-01',
          endDate: '2024-05-05',
          type: '法定节假日',
          isWorkday: 0,
          remark: '劳动节假期'
        },
        {
          id: 5,
          name: '端午节',
          startDate: '2024-06-10',
          endDate: '2024-06-12',
          type: '法定节假日',
          isWorkday: 0,
          remark: '端午节假期'
        },
        {
          id: 6,
          name: '中秋节',
          startDate: '2024-09-17',
          endDate: '2024-09-19',
          type: '法定节假日',
          isWorkday: 0,
          remark: '中秋节假期'
        },
        {
          id: 7,
          name: '国庆节',
          startDate: '2024-10-01',
          endDate: '2024-10-07',
          type: '法定节假日',
          isWorkday: 0,
          remark: '国庆节假期'
        },
        {
          id: 8,
          name: '调休',
          startDate: '2024-02-03',
          endDate: '2024-02-03',
          type: '调休',
          isWorkday: 1,
          remark: '春节调休'
        },
        {
          id: 9,
          name: '调休',
          startDate: '2024-02-18',
          endDate: '2024-02-18',
          type: '调休',
          isWorkday: 1,
          remark: '春节调休'
        },
        {
          id: 10,
          name: '期末考试',
          startDate: '2024-01-15',
          endDate: '2024-01-20',
          type: '考试',
          isWorkday: 0,
          remark: '期末考试'
        }
      ],
      dialogVisible: false,
      dialogTitle: '',
      currentHoliday: {}
    }
  },
  mounted() {
    // 从后端获取学期列表
    this.getSemesterList()
    // 从后端获取节假日数据
    this.getHolidayList()
  },
  methods: {
    // 从后端获取学期列表
    getSemesterList() {
      this.$axios.get(this.$httpUrl + '/semester/list')
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.semesters = res.data.data
            // 查找当前学期
            const currentSemester = this.semesters.find(s => s.currentSemester === 'Y')
            if (currentSemester) {
              this.selectedSemesterId = currentSemester.id
              this.currentSemester = currentSemester.semesterName
              this.currentSemesterData = currentSemester
            } else if (this.semesters.length > 0) {
              // 如果没有当前学期，默认选择第一个
              this.selectedSemesterId = this.semesters[0].id
              this.currentSemester = this.semesters[0].semesterName
              this.currentSemesterData = this.semesters[0]
            }
            // 生成日历数据
            this.generateCalendarData()
          } else {
            this.$message.error('获取学期列表失败')
          }
        })
        .catch(error => {
          console.error('获取学期列表失败', error)
          this.$message.error('获取学期列表失败：' + error.message)
        })
    },
    // 从后端获取节假日数据
    getHolidayList() {
      this.$axios.get(this.$httpUrl + '/holiday/list')
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.holidaySchedule = res.data
            // 生成日历数据
            this.generateCalendarData()
          } else {
            this.$message.error('获取节假日数据失败')
          }
        })
        .catch(error => {
          console.error('获取节假日数据失败', error)
          this.$message.error('获取节假日数据失败：' + error.message)
        })
    },
    generateCalendarData() {
      if (!this.currentSemesterData || !this.currentSemesterData.startDate) {
        console.warn('当前学期数据不完整，无法生成日历')
        this.calendarData = []
        return
      }

      const data = []
      const weeks = this.currentSemesterData.totalWeeks || 20
      const startDate = new Date(this.currentSemesterData.startDate)

      for (let i = 1; i <= weeks; i++) {
        // 计算每周的开始日期
        let startDayOffset = (i - 1) * 7
        let weekStartDate = new Date(startDate)
        weekStartDate.setDate(startDate.getDate() + startDayOffset)

        // 调整到周一
        const dayOfWeek = weekStartDate.getDay()
        if (dayOfWeek !== 1) {
          // 如果不是周一，调整到上一个周一
          const adjustDays = dayOfWeek === 0 ? -6 : -(dayOfWeek - 1)
          weekStartDate.setDate(weekStartDate.getDate() + adjustDays)
        }

        const week = {
          weekNum: i,
          startDate: `${weekStartDate.getFullYear()}-${(weekStartDate.getMonth() + 1).toString().padStart(2, '0')}-${weekStartDate.getDate().toString().padStart(2, '0')}`,
          endDate: '',
          days: []
        }

        // 计算周日日期
        const weekEndDate = new Date(weekStartDate)
        weekEndDate.setDate(weekStartDate.getDate() + 6)
        week.endDate = `${weekEndDate.getFullYear()}-${(weekEndDate.getMonth() + 1).toString().padStart(2, '0')}-${weekEndDate.getDate().toString().padStart(2, '0')}`

        // 生成一周的日期，从周一到周日
        for (let j = 0; j < 7; j++) {
          const date = new Date(weekStartDate)
          date.setDate(weekStartDate.getDate() + j)
          const dateStr = `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`

          // 检查日期类型
          const dateType = this.checkDateType(dateStr)

          // 获取节假日名称
          let holidayName = ''
          for (let holiday of this.holidaySchedule) {
            if (dateStr >= holiday.startDate && dateStr <= holiday.endDate) {
              holidayName = holiday.name
              break
            }
          }

          week.days.push({
            date: dateStr,
            weekday: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'][j],
            content: i === 1 && j === 0 ? '开学' : holidayName,
            type: dateType
          })
        }

        data.push(week)
      }

      this.calendarData = data
    },

    jumpToSemester() {
      // 跳转到选中的学期
      console.log('跳转到学期ID', this.selectedSemesterId)
      const semester = this.semesters.find(s => s.id === this.selectedSemesterId)
      if (semester) {
        this.currentSemester = semester.semesterName
        this.currentSemesterData = semester
        // 重新生成日历数据
        this.generateCalendarData()
        this.$message.success(`已切换到${semester.semesterName}`)
      } else {
        this.$message.error('未找到选中的学期')
      }
    },
    handleSemesterChange(semesterId) {
      // 处理学期选择变化
      console.log('选择了学期ID', semesterId)
      const semester = this.semesters.find(s => s.id === semesterId)
      if (semester) {
        this.currentSemester = semester.semesterName
        this.currentSemesterData = semester
        // 重新生成日历数据
        this.generateCalendarData()
      }
    },
    handleButtonClick(buttonId) {
      // 处理按钮点击事件
      console.log('点击了按钮', buttonId)
      
      // 根据按钮ID显示或收起不同的内容
      switch(buttonId) {
        case 'holiday':
          // 切换节假日安排的显示状态
          this.showHolidaySchedule = !this.showHolidaySchedule
          this.showWorkdaySchedule = false
          this.showExamSchedule = false
          break
        case 'workday':
          // 切换调休安排的显示状态
          this.showWorkdaySchedule = !this.showWorkdaySchedule
          this.showHolidaySchedule = false
          this.showExamSchedule = false
          break
        case 'exam':
          // 切换考试安排的显示状态
          this.showExamSchedule = !this.showExamSchedule
          this.showHolidaySchedule = false
          this.showWorkdaySchedule = false
          break
      }
      
      // 重新生成日历数据，以便显示颜色标记
      this.generateCalendarData()
    },
    
    // 打开新增节假日对话框
    openAddHolidayDialog() {
      this.dialogVisible = true
      this.currentHoliday = {
        id: null,
        name: '',
        startDate: '',
        endDate: '',
        type: '法定节假日',
        isWorkday: 0,
        remark: ''
      }
      this.dialogTitle = '新增节假日'
    },
    
    // 打开新增调休对话框
    openAddWorkdayDialog() {
      this.dialogVisible = true
      this.currentHoliday = {
        id: null,
        name: '',
        startDate: '',
        endDate: '',
        type: '调休',
        isWorkday: 1,
        remark: ''
      }
      this.dialogTitle = '新增调休'
    },
    
    // 打开新增考试对话框
    openAddExamDialog() {
      this.dialogVisible = true
      this.currentHoliday = {
        id: null,
        name: '',
        startDate: '',
        endDate: '',
        type: '考试',
        isWorkday: 0,
        remark: ''
      }
      this.dialogTitle = '新增考试'
    },
    
    // 打开编辑节假日对话框
    openEditHolidayDialog(holiday) {
      this.dialogVisible = true
      this.currentHoliday = JSON.parse(JSON.stringify(holiday))
      this.dialogTitle = '编辑节假日'
    },
    
    // 保存节假日
    saveHoliday() {
      if (!this.currentHoliday.name || !this.currentHoliday.startDate || !this.currentHoliday.endDate) {
        this.$message.warning('请填写必要信息')
        return
      }
      
      // 转换日期格式为yyyy-MM-dd，并将isWorkday从布尔值转换为整数
      const holidayData = {
        ...this.currentHoliday,
        startDate: this.formatDate(this.currentHoliday.startDate),
        endDate: this.formatDate(this.currentHoliday.endDate),
        isWorkday: this.currentHoliday.isWorkday ? 1 : 0
      }
      console.log('发送的请求数据:', holidayData)
      
      if (this.currentHoliday.id) {
        // 编辑现有节假日
        this.$axios.post(this.$httpUrl + '/holiday/update', holidayData)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('编辑成功')
              // 重新获取节假日数据
              this.getHolidayList()
            } else {
              this.$message.error('编辑失败')
            }
          })
          .catch(error => {
            console.error('编辑节假日失败', error)
            this.$message.error('编辑失败：' + error.message)
          })
      } else {
        // 新增节假日
        this.$axios.post(this.$httpUrl + '/holiday/add', holidayData)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('新增成功')
              // 重新获取节假日数据
              this.getHolidayList()
            } else {
              this.$message.error('新增失败')
            }
          })
          .catch(error => {
            console.error('新增节假日失败', error)
            this.$message.error('新增失败：' + error.message)
          })
      }
      
      this.dialogVisible = false
    },
    // 格式化日期为yyyy-MM-dd
    formatDate(date) {
      if (!date) return ''
      if (typeof date === 'string') {
        // 如果是字符串，检查是否已经是yyyy-MM-dd格式
        if (/^\d{4}-\d{2}-\d{2}$/.test(date)) {
          return date
        }
        // 如果是ISO 8601格式的字符串，转换为Date对象
        date = new Date(date)
      }
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    
    // 删除节假日
    deleteHoliday(id) {
      this.$confirm('确定要删除这个节假日吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + `/holiday/delete/${id}`)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('删除成功')
              // 重新获取节假日数据
              this.getHolidayList()
            } else {
              this.$message.error('删除失败')
            }
          })
          .catch(error => {
            console.error('删除节假日失败', error)
            this.$message.error('删除失败：' + error.message)
          })
      }).catch(() => {
        // 取消删除
      })
    },
    
    // 检查日期是否为节假日、调休或考试
    checkDateType(date) {
      // 遍历节假日安排，检查当前日期是否在范围内
      for (let holiday of this.holidaySchedule) {
        if (date >= holiday.startDate && date <= holiday.endDate) {
          if (holiday.type === '调休') {
            return 'workday'
          } else if (holiday.type === '考试') {
            return 'exam'
          } else {
            return 'holiday'
          }
        }
      }
      return ''
    }
  }
}
</script>

<style scoped>
.semester-calendar {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  overflow: hidden;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.calendar-header {
  display: flex;
  background-color: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}

.week-number-header {
  width: 100px;
  padding: 10px;
  text-align: center;
  font-weight: bold;
  border-right: 1px solid #e4e7ed;
}

.weekday-header {
  flex: 1;
  padding: 10px;
  text-align: center;
  font-weight: bold;
  border-right: 1px solid #e4e7ed;
}

.weekday-header:last-child {
  border-right: none;
}

.week-row {
  display: flex;
  border-bottom: 1px solid #e4e7ed;
}

.week-row:last-child {
  border-bottom: none;
}

.week-number-cell {
  width: 100px;
  padding: 10px;
  text-align: center;
  border-right: 1px solid #e4e7ed;
  background-color: #f9f9f9;
}

.day-cell {
  flex: 1;
  padding: 10px;
  text-align: center;
  border-right: 1px solid #e4e7ed;
  min-height: 80px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.day-cell:last-child {
  border-right: none;
}

.day-date {
  font-weight: bold;
  margin-bottom: 5px;
}

.day-content {
  font-size: 12px;
  color: #606266;
  margin-top: 5px;
}

/* 节假日单元格样式 */
.holiday-cell {
  background-color: #fde2e2;
}

.holiday-cell .day-date {
  color: #f56c6c;
  font-weight: bold;
}

/* 调休单元格样式 */
.workday-cell {
  background-color: #fdf6ec;
}

.workday-cell .day-date {
  color: #e6a23c;
  font-weight: bold;
}

/* 考试单元格样式 */
.exam-cell {
  background-color: #ecf5ff;
}

.exam-cell .day-date {
  color: #409eff;
  font-weight: bold;
}

</style>