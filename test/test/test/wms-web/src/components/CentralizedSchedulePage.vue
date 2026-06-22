<template>
  <div class="centralized-schedule-page">
    <!-- 模式切换 -->
    <div class="mode-tabs">
      <el-tabs v-model="currentMode" @tab-change="onModeChange">
        <el-tab-pane label="新建排课" name="create"></el-tab-pane>
        <el-tab-pane label="管理已排课程" name="manage"></el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 新建排课模式 -->
    <el-card v-if="currentMode === 'create'" title="集中排课" class="main-card">
      <!-- 步骤导航 -->
      <div class="step-nav">
        <div :class="['step', { active: currentStep >= 1 }]">
          <span class="step-num">1</span>
          <span class="step-text">选择学期</span>
        </div>
        <div class="step-line" :class="{ active: currentStep >= 2 }"></div>
        <div :class="['step', { active: currentStep >= 2 }]">
          <span class="step-num">2</span>
          <span class="step-text">选择任务</span>
        </div>
        <div class="step-line" :class="{ active: currentStep >= 3 }"></div>
        <div :class="['step', { active: currentStep >= 3 }]">
          <span class="step-num">3</span>
          <span class="step-text">选择时间</span>
        </div>
        <div class="step-line" :class="{ active: currentStep >= 4 }"></div>
        <div :class="['step', { active: currentStep >= 4 }]">
          <span class="step-num">4</span>
          <span class="step-text">选择实验室</span>
        </div>
        <div class="step-line" :class="{ active: currentStep >= 5 }"></div>
        <div :class="['step', { active: currentStep >= 5 }]">
          <span class="step-num">5</span>
          <span class="step-text">确认排课</span>
        </div>
      </div>

      <!-- 步骤1：选择学期 -->
      <div v-if="currentStep === 1" class="step-content">
        <el-form label-width="120px">
          <el-form-item label="选择学期">
            <el-select v-model="form.semesterId" placeholder="请选择学期" @change="onSemesterChange">
              <el-option v-for="semester in semesters" :key="semester.id" :label="semester.name" :value="semester.id"></el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <div class="step-actions">
          <el-button type="primary" @click="nextStep" :disabled="!form.semesterId">下一步</el-button>
        </div>
      </div>

      <!-- 步骤2：选择教学任务 -->
      <div v-if="currentStep === 2" class="step-content">
        <el-form label-width="100px" class="filter-form">
          <el-row :gutter="20">
            <el-col :span="6">
              <el-form-item label="部门筛选">
                <el-select v-model="taskFilter.departmentId" placeholder="请选择部门">
                  <el-option :label="'全部'" :value="''"></el-option>
                  <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="教师筛选">
                <el-select v-model="taskFilter.teacherId" placeholder="请选择教师">
                  <el-option :label="'全部'" :value="''"></el-option>
                  <el-option v-for="teacher in teachers" :key="teacher.id" :label="teacher.name" :value="teacher.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="课程筛选">
                <el-select v-model="taskFilter.courseId" placeholder="请选择课程">
                  <el-option :label="'全部'" :value="''"></el-option>
                  <el-option v-for="course in courses" :key="course.id" :label="course.courseName" :value="course.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="任务类型">
                <el-select v-model="taskFilter.taskType" placeholder="请选择类型">
                  <el-option :label="'全部'" :value="''"></el-option>
                  <el-option :label="'实验教学任务'" :value="'experiment'"></el-option>
                  <el-option :label="'教学任务'" :value="'teaching'"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        
        <el-table :data="tasks" border @selection-change="handleTaskSelectionChange">
          <el-table-column type="selection" width="55"></el-table-column>
          <el-table-column prop="name" label="任务名称"></el-table-column>
          <el-table-column prop="courseName" label="课程名称"></el-table-column>
          <el-table-column prop="teacherName" label="授课教师"></el-table-column>
          <el-table-column prop="className" label="班级"></el-table-column>
          <el-table-column prop="studentCount" label="学生人数"></el-table-column>
          <el-table-column prop="departmentName" label="开课部门"></el-table-column>
          <el-table-column prop="taskType" label="任务类型">
            <template slot-scope="scope">{{ scope.row.taskType === 'experiment' ? '实验教学任务' : '教学任务' }}</template>
          </el-table-column>
        </el-table>
        
        <div class="step-actions">
          <el-button @click="prevStep">上一步</el-button>
          <el-button type="primary" @click="nextStep" :disabled="selectedTasks.length === 0">下一步</el-button>
        </div>
      </div>

      <!-- 步骤3：选择上课时间 -->
      <div v-if="currentStep === 3" class="step-content">
        <el-form label-width="100px">
          <el-form-item label="选择星期">
            <el-checkbox-group v-model="form.weekdays">
              <el-checkbox v-for="day in weekdays" :key="day.value" :label="day.value">{{ day.label }}</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          
          <el-form-item label="选择节次">
            <el-checkbox-group v-model="form.sections">
              <el-checkbox v-for="section in sections" :key="section.id" :label="section.id">{{ section.name }}</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          
          <el-form-item label="周次选择">
            <div class="week-selector">
              <el-input v-model="weekRangeInput" placeholder="如：3-10（回车应用）" style="width: 200px; margin-right: 10px;" @keyup.enter.native="parseWeekRange" @blur="parseWeekRange"></el-input>
              <span style="margin-right: 10px;">或直接选择周次：</span>
              <el-select v-model="form.weeks" multiple placeholder="请选择周次" style="width: 300px;">
                <el-option v-for="week in availableWeeks" :key="week" :label="'第' + week + '周'" :value="week"></el-option>
              </el-select>
            </div>
            <div style="margin-top: 10px; color: #666; font-size: 12px;">
              提示：输入周次范围后按回车或点击其他位置自动应用，也可直接从上方选择单个周次
            </div>
          </el-form-item>
          
          <el-form-item label="周次类型">
            <el-radio-group v-model="form.weekType">
              <el-radio :label="'all'">全部周</el-radio>
              <el-radio :label="'odd'">单周</el-radio>
              <el-radio :label="'even'">双周</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-form>
        
        <div class="step-actions">
          <el-button @click="prevStep">上一步</el-button>
          <el-button type="primary" @click="nextStep" :disabled="!canProceedToStep4">下一步</el-button>
        </div>
      </div>

      <!-- 步骤4：选择实验室 -->
      <div v-if="currentStep === 4" class="step-content">
        <div class="lab-info">
          <p><strong>已选择:</strong></p>
          <p>星期：{{ selectedWeekdaysText }}</p>
          <p>节次：{{ selectedSectionsText }}</p>
          <p>周次：{{ selectedWeeksText }}</p>
        </div>
        
        <el-table :data="labs" border ref="labTable" @selection-change="handleLabSelectionChange">
          <el-table-column type="selection" width="55" :selectable="checkLabSelectable"></el-table-column>
          <el-table-column prop="name" label="实验室名称"></el-table-column>
          <el-table-column prop="buildingName" label="楼宇"></el-table-column>
          <el-table-column prop="capacity" label="容纳人数"></el-table-column>
          <el-table-column prop="equipment" label="设备情况"></el-table-column>
          <el-table-column prop="status" label="状态">
            <template slot-scope="scope">
              <span :class="['status-tag', scope.row.status]">{{ scope.row.status === 'available' ? '空闲' : '已占用' }}</span>
              <span v-if="scope.row.status === 'occupied'" class="occupied-info">已被: {{ scope.row.occupiedBy }}</span>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="step-actions">
          <el-button @click="prevStep">上一步</el-button>
          <el-button type="primary" @click="checkConflictAndProceed">检测冲突并下一步</el-button>
        </div>
      </div>

      <!-- 步骤5：确认排课 -->
      <div v-if="currentStep === 5" class="step-content">
        <div v-if="conflictResult" class="conflict-result">
          <h4>冲突检测结果</h4>
          
          <div v-if="conflictResult.hardConflicts.length > 0" class="conflict-section hard">
            <h5>硬冲突（禁止排课）</h5>
            <el-alert v-for="(conflict, index) in conflictResult.hardConflicts" :key="index" type="error" :message="conflict"></el-alert>
          </div>
          
          <div v-if="conflictResult.softConflicts.length > 0" class="conflict-section soft">
            <h5>软冲突（警告）</h5>
            <el-alert v-for="(conflict, index) in conflictResult.softConflicts" :key="index" type="warning" :message="conflict"></el-alert>
            <el-checkbox v-model="forceSchedule">强制排课（忽略软冲突）</el-checkbox>
          </div>
          
          <div v-if="conflictResult.hardConflicts.length === 0 && conflictResult.softConflicts.length === 0" class="conflict-section success">
            <el-alert type="success" message="未检测到冲突，可以排课"></el-alert>
          </div>
        </div>
        
        <div class="schedule-summary">
          <h4>排课信息汇总</h4>
          <el-table :data="scheduleSummary" border>
            <el-table-column prop="taskName" label="教学任务"></el-table-column>
            <el-table-column prop="courseName" label="课程"></el-table-column>
            <el-table-column prop="teacherName" label="教师"></el-table-column>
            <el-table-column prop="className" label="班级"></el-table-column>
            <el-table-column prop="weekdays" label="星期"></el-table-column>
            <el-table-column prop="sections" label="节次"></el-table-column>
            <el-table-column prop="weeks" label="周次"></el-table-column>
            <el-table-column prop="labName" label="实验室"></el-table-column>
          </el-table>
        </div>
        
        <div class="step-actions">
          <el-button @click="prevStep">上一步</el-button>
          <el-button type="danger" @click="resetAll">重新开始</el-button>
          <el-button type="primary" @click="confirmSchedule" :disabled="conflictResult && conflictResult.hardConflicts.length > 0">确认排课</el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 管理已排课程模式 -->
    <el-card v-if="currentMode === 'manage'" title="管理已排课程" class="main-card">
      <!-- 筛选条件 -->
      <el-form label-width="100px" class="filter-form">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="学期">
              <el-select v-model="manageForm.semesterId" placeholder="请选择学期" @change="loadSchedules">
                <el-option v-for="semester in semesters" :key="semester.id" :label="semester.name" :value="semester.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="课程">
              <el-select v-model="manageForm.courseId" placeholder="请选择课程" @change="loadSchedules">
                <el-option :label="'全部'" :value="''"></el-option>
                <el-option v-for="course in courses" :key="course.id" :label="course.courseName" :value="course.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="教师">
              <el-select v-model="manageForm.teacherId" placeholder="请选择教师" @change="loadSchedules">
                <el-option :label="'全部'" :value="''"></el-option>
                <el-option v-for="teacher in teachers" :key="teacher.id" :label="teacher.name" :value="teacher.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="实验室">
              <el-select v-model="manageForm.roomId" placeholder="请选择实验室" @change="loadSchedules">
                <el-option :label="'全部'" :value="''"></el-option>
                <el-option v-for="room in rooms" :key="room.id" :label="room.roomNumber" :value="room.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      
      <!-- 已排课程列表 -->
      <el-table :data="schedules" border>
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="courseName" label="课程名称"></el-table-column>
        <el-table-column prop="teacherName" label="授课教师"></el-table-column>
        <el-table-column prop="className" label="班级"></el-table-column>
        <el-table-column prop="weekday" label="星期" width="80">
          <template slot-scope="scope">{{ getWeekDayLabel(scope.row.weekday) }}</template>
        </el-table-column>
        <el-table-column prop="sectionName" label="节次" width="100"></el-table-column>
        <el-table-column prop="weekRange" label="周次"></el-table-column>
        <el-table-column prop="buildingName" label="教学楼"></el-table-column>
        <el-table-column prop="roomNumber" label="实验室"></el-table-column>
        <el-table-column prop="semesterName" label="学期"></el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button size="mini" @click="editSchedule(scope.row)">修改</el-button>
            <el-button size="mini" type="danger" @click="deleteSchedule(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        @size-change="handleManagePageSizeChange"
        @current-change="handleManagePageChange"
        :current-page="managePagination.pageNum"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="managePagination.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="managePagination.total">
      </el-pagination>
    </el-card>
    
    <!-- 修改排课弹窗 -->
    <el-dialog title="修改排课" :visible.sync="editDialogVisible" width="600px">
      <el-form label-width="100px">
        <el-form-item label="选择星期">
          <el-checkbox-group v-model="editForm.weekday">
            <el-checkbox v-for="day in weekdays" :key="day.value" :label="day.value">{{ day.label }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        
        <el-form-item label="选择节次">
          <el-select v-model="editForm.sectionId" placeholder="请选择节次">
            <el-option v-for="section in sections" :key="section.id" :label="section.name" :value="section.id"></el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="周次选择">
          <div class="week-selector">
            <el-input v-model="editWeekRangeInput" placeholder="如：3-10（回车应用）" style="width: 200px; margin-right: 10px;" @keyup.enter.native="parseEditWeekRange" @blur="parseEditWeekRange"></el-input>
            <span style="margin-right: 10px;">或直接选择周次：</span>
            <el-select v-model="editForm.weeks" multiple placeholder="请选择周次" style="width: 300px;">
              <el-option v-for="week in availableWeeks" :key="week" :label="'第' + week + '周'" :value="week"></el-option>
            </el-select>
          </div>
        </el-form-item>
        
        <el-form-item label="周次类型">
          <el-radio-group v-model="editForm.weekType">
            <el-radio :label="'all'">全部周</el-radio>
            <el-radio :label="'odd'">单周</el-radio>
            <el-radio :label="'even'">双周</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="选择实验室">
          <el-select v-model="editForm.roomId" placeholder="请选择实验室">
            <el-option v-for="room in rooms" :key="room.id" :label="room.roomNumber + ' - ' + room.roomName" :value="room.id"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      
      <!-- 冲突检测结果 -->
      <div v-if="editConflictResult" class="conflict-result">
        <h4>冲突检测结果</h4>
        <div v-if="editConflictResult.hardConflicts.length > 0" class="conflict-section hard">
          <h5>硬冲突（禁止修改）</h5>
          <el-alert v-for="(conflict, index) in editConflictResult.hardConflicts" :key="index" type="error" :message="conflict"></el-alert>
        </div>
        <div v-if="editConflictResult.softConflicts.length > 0" class="conflict-section soft">
          <h5>软冲突（警告）</h5>
          <el-alert v-for="(conflict, index) in editConflictResult.softConflicts" :key="index" type="warning" :message="conflict"></el-alert>
          <el-checkbox v-model="editForceUpdate">强制修改（忽略软冲突）</el-checkbox>
        </div>
        <div v-if="editConflictResult.hardConflicts.length === 0 && editConflictResult.softConflicts.length === 0" class="conflict-section success">
          <el-alert type="success" message="未检测到冲突，可以修改"></el-alert>
        </div>
      </div>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="checkEditConflict">检测冲突</el-button>
        <el-button type="success" @click="updateSchedule" :disabled="!canUpdateSchedule">保存修改</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'CentralizedSchedulePage',
  data() {
    return {
      currentMode: 'create',
      currentStep: 1,
      form: {
        semesterId: '',
        weekdays: [],
        sections: [],
        weeks: [],
        weekType: 'all',
        labId: ''
      },
      taskFilter: {
        departmentId: '',
        teacherId: '',
        courseId: '',
        taskType: ''
      },
      weekRangeInput: '',
      selectedTasks: [],
      selectedLabs: [],
      conflictResult: null,
      forceSchedule: false,
      
      // 授课申请跳转参数
      applicationId: null,
      applicationInfo: null,
      
      // 管理模式相关
      manageForm: {
        semesterId: '',
        courseId: '',
        teacherId: '',
        roomId: ''
      },
      managePagination: {
        pageNum: 1,
        pageSize: 20,
        total: 0
      },
      schedules: [],
      rooms: [],
      
      // 修改弹窗相关
      editDialogVisible: false,
      editScheduleId: null,
      editForm: {
        weekday: [],
        sectionId: '',
        weeks: [],
        weekType: 'all',
        roomId: ''
      },
      editWeekRangeInput: '',
      editConflictResult: null,
      editForceUpdate: false,
      
      semesters: [],
      departments: [],
      teachers: [],
      courses: [],
      tasks: [],
      sections: [],
      labs: [],
      availableWeeks: Array.from({length: 20}, (_, i) => i + 1),
      
      weekdays: [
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
  computed: {
    canProceedToStep4() {
      return this.form.weekdays.length > 0 && 
             this.form.sections.length > 0 && 
             this.form.weeks.length > 0
    },
    selectedWeekdaysText() {
      const dayLabels = {1: '周一', 2: '周二', 3: '周三', 4: '周四', 5: '周五', 6: '周六', 7: '周日'}
      return this.form.weekdays.map(d => dayLabels[d]).join('、')
    },
    selectedSectionsText() {
      const sectionNames = this.sections.filter(s => this.form.sections.includes(s.id))
      return sectionNames.map(s => s.name).join('、')
    },
    selectedWeeksText() {
      const weekStr = this.form.weeks.join('、')
      const type = this.form.weekType === 'odd' ? '(单周)' : this.form.weekType === 'even' ? '(双周)' : ''
      return weekStr + type
    },
    scheduleSummary() {
      return this.selectedTasks.map(task => ({
        taskName: task.name,
        courseName: task.courseName,
        teacherName: task.teacherName,
        className: task.className,
        weekdays: this.selectedWeekdaysText,
        sections: this.selectedSectionsText,
        weeks: this.selectedWeeksText,
        labName: this.selectedLabs.map(l => l.name).join('、')
      }))
    },
    canUpdateSchedule() {
      return this.editConflictResult && 
             this.editConflictResult.hardConflicts.length === 0 &&
             this.editForm.weekday.length > 0 &&
             this.editForm.sectionId &&
             this.editForm.weeks.length > 0 &&
             this.editForm.roomId
    }
  },
  mounted() {
    this.loadSemesters()
    this.loadSections()
    this.loadDepartments()
    this.loadRooms()
    
    // 检查是否有授课申请跳转参数
    const query = this.$route.query
    if (query.applicationId) {
      this.applicationId = parseInt(query.applicationId)
      this.applicationInfo = {
        courseName: query.courseName,
        teacherName: query.teacherName,
        weeks: query.weeks,
        weekday: parseInt(query.weekday),
        sectionId: parseInt(query.sectionId),
        expectedRoomId: query.expectedRoomId ? parseInt(query.expectedRoomId) : null
      }
      
      // 预填充表单数据
      if (this.applicationInfo.weekday) {
        this.form.weekdays = [this.applicationInfo.weekday]
      }
      if (this.applicationInfo.sectionId) {
        this.form.sections = [this.applicationInfo.sectionId]
      }
      if (this.applicationInfo.weeks) {
        // 解析周次范围，如 "1-16"
        const weekMatch = this.applicationInfo.weeks.match(/(\d+)-(\d+)/)
        if (weekMatch) {
          const startWeek = parseInt(weekMatch[1])
          const endWeek = parseInt(weekMatch[2])
          this.form.weeks = []
          for (let i = startWeek; i <= endWeek; i++) {
            this.form.weeks.push(i)
          }
        }
      }
      
      // 如果有期望实验室，设置默认选中的实验室
      if (this.applicationInfo.expectedRoomId) {
        this.$nextTick(() => {
          // 在选择实验室步骤时自动选中期望的实验室
          this.$watch('currentStep', (newStep) => {
            if (newStep === 4 && this.labs.length > 0) {
              const expectedLab = this.labs.find(l => l.id === this.applicationInfo.expectedRoomId)
              if (expectedLab && expectedLab.status === 'available') {
                this.selectedLabs = [expectedLab]
              }
            }
          })
        })
      }
      
      // 显示提示信息
      this.$message.info('已加载授课申请信息，请选择实验室完成排课')
    }
  },
  methods: {
    loadSemesters() {
      this.$axios.get(this.$httpUrl + '/semester/list').then(res => {
        if (res.data.code === 200) {
          // 处理嵌套数据结构 res.data.data.data
          const semesterList = res.data.data && res.data.data.data ? res.data.data.data : []
          // 将 semesterName 映射为 name 用于下拉框显示
          this.semesters = semesterList.map(item => ({
            ...item,
            name: item.semesterName
          }))
          if (this.semesters.length > 0) {
            this.form.semesterId = this.semesters[0].id
          }
        }
      })
    },
    loadSections() {
      this.$axios.get(this.$httpUrl + '/section/list').then(res => {
        if (res.data.code === 200) {
          // 节次接口返回的数据结构不同，data直接是数组
          this.sections = res.data.data || []
        }
      })
    },
    loadDepartments() {
      this.$axios.get(this.$httpUrl + '/department/list').then(res => {
        if (res.data.code === 200) {
          // 处理嵌套数据结构 res.data.data.data
          this.departments = res.data.data && res.data.data.data ? res.data.data.data : []
        }
      })
    },
    loadTeachers() {
      this.$axios.get(this.$httpUrl + '/user/list').then(res => {
        // 用户接口直接返回数组
        if (Array.isArray(res.data)) {
          this.teachers = res.data
        } else if (res.data.code === 200) {
          this.teachers = res.data.data || []
        }
      })
    },
    loadCourses() {
      this.$axios.get(this.$httpUrl + '/course/list').then(res => {
        if (res.data.code === 200) {
          // 处理嵌套数据结构 res.data.data.data
          this.courses = res.data.data && res.data.data.data ? res.data.data.data : []
        }
      })
    },
    loadTasks() {
      this.$axios.get(this.$httpUrl + '/schedule/tasks', {
        params: {
          semesterId: this.form.semesterId,
          departmentId: this.taskFilter.departmentId || undefined,
          teacherId: this.taskFilter.teacherId || undefined,
          courseId: this.taskFilter.courseId || undefined,
          taskType: this.taskFilter.taskType || undefined
        }
      }).then(res => {
        if (res.data.code === 0) {
          // 为每个任务添加 name 字段，用于表格显示
          this.tasks = res.data.data.map(task => ({
            ...task,
            name: task.courseName || `任务${task.id}`
          }))
        }
      })
    },
    loadLabs() {
      this.$axios.get(this.$httpUrl + '/schedule/availableLabs', {
        params: {
          semesterId: this.form.semesterId,
          weekdays: this.form.weekdays.join(','),
          sections: this.form.sections.join(','),
          weeks: this.form.weeks.join(','),
          weekType: this.form.weekType
        }
      }).then(res => {
        if (res.data.code === 0) {
          this.labs = res.data.data
        }
      })
    },
    onSemesterChange() {
      this.loadTasks()
      this.loadTeachers()
      this.loadCourses()
    },
    handleTaskSelectionChange(val) {
      this.selectedTasks = val
    },
    handleLabSelectionChange(val) {
      this.selectedLabs = val
    },
    parseWeekRange() {
      const input = this.weekRangeInput.trim()
      if (!input) {
        return
      }
      const match = input.match(/^(\d+)-(\d+)$/)
      if (match) {
        const start = parseInt(match[1])
        const end = parseInt(match[2])
        if (start > 0 && end >= start && end <= 20) {
          const weeks = []
          for (let i = start; i <= end; i++) {
            if (!this.form.weeks.includes(i)) {
              weeks.push(i)
            }
          }
          this.form.weeks = [...new Set([...this.form.weeks, ...weeks])].sort((a, b) => a - b)
          this.weekRangeInput = ''
        } else {
          this.$message.error('请输入有效的周次范围（如3-10）')
        }
      } else {
        this.$message.error('请输入有效的周次范围（如3-10）')
      }
    },
    checkLabSelectable(row) {
      return row.status === 'available'
    },
    nextStep() {
      if (this.currentStep === 1) {
        // 确保有选中的学期
        if (!this.form.semesterId && this.semesters.length > 0) {
          this.form.semesterId = this.semesters[0].id
        }
        this.loadTasks()
      }
      if (this.currentStep === 2) {
        this.loadLabs()
      }
      this.currentStep++
    },
    prevStep() {
      this.currentStep--
    },
    resetAll() {
      this.currentStep = 1
      this.form = {
        semesterId: this.semesters.length > 0 ? this.semesters[0].id : '',
        weekdays: [],
        sections: [],
        weeks: [],
        weekType: 'all',
        labId: ''
      }
      this.selectedTasks = []
      this.selectedLabs = []
      this.conflictResult = null
      this.forceSchedule = false
    },
    checkConflictAndProceed() {
      const labIds = this.selectedLabs.map(l => l.id)
      
      if (labIds.length === 0) {
        this.$message.error('请选择至少一个实验室')
        return
      }
      
      this.$axios.post(this.$httpUrl + '/schedule/checkConflict', {
        semesterId: this.form.semesterId,
        weekdays: this.form.weekdays,
        sections: this.form.sections,
        weeks: this.form.weeks,
        weekType: this.form.weekType,
        labIds: labIds,
        taskIds: this.selectedTasks.map(t => t.id)
      }).then(res => {
        if (res.data.code === 0) {
          this.conflictResult = res.data.data
          this.currentStep++
        } else {
          this.$message.error(res.data.msg)
        }
      })
    },
    confirmSchedule() {
      if (this.conflictResult && this.conflictResult.softConflicts.length > 0 && !this.forceSchedule) {
        this.$message.warning('存在软冲突，请勾选强制排课选项')
        return
      }
      
      // 打印传递的数据用于调试
      const requestData = {
        semesterId: this.form.semesterId,
        weekdays: this.form.weekdays,
        sections: this.form.sections,
        weeks: this.form.weeks,
        weekType: this.form.weekType,
        labIds: this.selectedLabs.map(l => l.id),
        taskIds: this.selectedTasks.map(t => t.id),
        tasks: this.selectedTasks.map(t => ({
          id: t.id,
          teacherId: t.teacherId,
          classId: t.classId,
          courseId: t.courseId,
          taskType: t.taskType || 'experiment'
        })),
        forceSchedule: this.forceSchedule
      }
      console.log('排课请求数据:', requestData)
      
      this.$axios.post(this.$httpUrl + '/schedule/batchAdd', requestData)
        .then(res => {
          console.log('后端完整响应:', res)
          if (res.data.code === 0) {
            // 如果是从授课申请跳转过来的，更新授课申请的排课ID
            if (this.applicationId && res.data.newScheduleIds && res.data.newScheduleIds.length > 0) {
              const scheduleId = res.data.newScheduleIds[0]
              this.$axios.post(this.$httpUrl + '/teachingApplication/updateScheduleId', {
                applicationId: this.applicationId,
                scheduleId: scheduleId
              }).then(updateRes => {
                if (updateRes.data.code === 200) {
                  this.$message.success('排课成功，授课申请已更新')
                } else {
                  this.$message.warning('排课成功，但更新授课申请状态失败')
                }
              }).catch(err => {
                console.error('更新授课申请状态失败:', err)
                this.$message.warning('排课成功，但更新授课申请状态失败')
              })
            } else {
              this.$message.success('排课成功')
            }
            // 打印后端返回的调试信息
            console.log('后端返回的调试信息:', res.data.debug)
            this.resetAll()
          } else {
            this.$message.error(res.data.msg)
          }
        })
        .catch(error => {
          console.error('排课请求失败:', error)
          console.error('错误响应:', error.response)
          this.$message.error('排课请求失败: ' + (error.response?.data?.msg || error.message))
        })
    },
    // ========== 管理模式方法 ==========
    onModeChange(mode) {
      if (mode === 'manage') {
        this.loadSchedules()
      }
    },
    loadRooms() {
      this.$axios.get(this.$httpUrl + '/room/list').then(res => {
        if (res.data.code === 200) {
          this.rooms = res.data.data || []
        }
      })
    },
    loadSchedules() {
      const params = {
        pageNum: this.managePagination.pageNum,
        pageSize: this.managePagination.pageSize,
        semesterId: this.manageForm.semesterId || undefined,
        courseId: this.manageForm.courseId || undefined,
        teacherId: this.manageForm.teacherId || undefined,
        roomId: this.manageForm.roomId || undefined,
        includeReservations: false
      }
      this.$axios.get(this.$httpUrl + '/schedule/search', { params }).then(res => {
        if (res.data.code === 0) {
          // 过滤只显示排课记录，不显示预约
          this.schedules = (res.data.data.list || []).filter(s => !s.type || s.type === 'schedule')
          this.managePagination.total = this.schedules.length
          // 打印返回的数据用于调试
          console.log('排课列表数据:', this.schedules)
        }
      })
    },
    handleManagePageSizeChange(val) {
      this.managePagination.pageSize = val
      this.loadSchedules()
    },
    handleManagePageChange(val) {
      this.managePagination.pageNum = val
      this.loadSchedules()
    },
    editSchedule(schedule) {
      this.editScheduleId = schedule.id
      this.editForm = {
        weekday: [schedule.weekday],
        sectionId: schedule.sectionId,
        weeks: schedule.weekRange ? schedule.weekRange.split(',').map(w => parseInt(w)) : [],
        weekType: 'all',
        roomId: schedule.roomId
      }
      this.editWeekRangeInput = ''
      this.editConflictResult = null
      this.editForceUpdate = false
      this.editDialogVisible = true
    },
    deleteSchedule(schedule) {
      this.$confirm('确定要删除这条记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 判断是排课还是预约记录，分别调用不同的接口
        if (schedule.type === 'reservation') {
          this.$axios.post(this.$httpUrl + '/labReservation/delete/' + schedule.id).then(res => {
            if (res.data.code === 0 || res.data.code === 200) {
              this.$message.success('删除成功')
              this.loadSchedules()
            } else {
              this.$message.error(res.data.msg)
            }
          })
        } else {
          this.$axios.post(this.$httpUrl + '/schedule/delete/' + schedule.id).then(res => {
            if (res.data.code === 0) {
              this.$message.success('删除成功')
              this.loadSchedules()
            } else {
              this.$message.error(res.data.msg)
            }
          })
        }
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    },
    parseEditWeekRange() {
      const input = this.editWeekRangeInput.trim()
      if (!input) {
        return
      }
      const match = input.match(/^(\d+)-(\d+)$/)
      if (match) {
        const start = parseInt(match[1])
        const end = parseInt(match[2])
        if (start > 0 && end >= start && end <= 20) {
          const weeks = []
          for (let i = start; i <= end; i++) {
            if (!this.editForm.weeks.includes(i)) {
              weeks.push(i)
            }
          }
          this.editForm.weeks = [...new Set([...this.editForm.weeks, ...weeks])].sort((a, b) => a - b)
          this.editWeekRangeInput = ''
        } else {
          this.$message.error('请输入有效的周次范围（如3-10）')
        }
      } else {
        this.$message.error('请输入有效的周次范围（如3-10）')
      }
    },
    checkEditConflict() {
      if (!this.editForm.roomId) {
        this.$message.error('请选择实验室')
        return
      }
      
      this.$axios.post(this.$httpUrl + '/schedule/checkConflict', {
        semesterId: this.manageForm.semesterId,
        weekdays: this.editForm.weekday,
        sections: [this.editForm.sectionId],
        weeks: this.editForm.weeks,
        weekType: this.editForm.weekType,
        labIds: [this.editForm.roomId],
        excludeScheduleId: this.editScheduleId
      }).then(res => {
        if (res.data.code === 0) {
          this.editConflictResult = res.data.data
        } else {
          this.$message.error(res.data.msg)
        }
      })
    },
    updateSchedule() {
      if (!this.canUpdateSchedule) {
        return
      }
      
      if (this.editConflictResult.softConflicts.length > 0 && !this.editForceUpdate) {
        this.$message.warning('存在软冲突，请勾选强制修改选项')
        return
      }
      
      this.$axios.post(this.$httpUrl + '/schedule/update', {
        id: this.editScheduleId,
        weekday: this.editForm.weekday[0],
        sectionId: this.editForm.sectionId,
        weekRange: this.editForm.weeks.join(','),
        roomId: this.editForm.roomId,
        weekType: this.editForm.weekType
      }).then(res => {
        if (res.data.code === 0) {
          this.$message.success('修改成功')
          this.editDialogVisible = false
          this.loadSchedules()
        } else {
          this.$message.error(res.data.msg)
        }
      })
    },
    getWeekDayLabel(value) {
      const dayLabels = {1: '周一', 2: '周二', 3: '周三', 4: '周四', 5: '周五', 6: '周六', 7: '周日'}
      return dayLabels[value] || value
    }
  }
}
</script>

<style scoped>
.centralized-schedule-page {
  padding: 20px;
}

.main-card {
  min-height: 600px;
}

.step-nav {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 30px;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 8px;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 1;
}

.step-num {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #ccc;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-bottom: 5px;
  transition: all 0.3s;
}

.step-text {
  font-size: 12px;
  color: #666;
}

.step.active .step-num {
  background: #409EFF;
}

.step.active .step-text {
  color: #409EFF;
  font-weight: bold;
}

.step-line {
  width: 60px;
  height: 3px;
  background: #ccc;
  margin: 0 10px;
  transition: all 0.3s;
}

.step-line.active {
  background: #409EFF;
}

.step-content {
  min-height: 400px;
}

.filter-form {
  margin-bottom: 20px;
}

.step-actions {
  margin-top: 20px;
  text-align: right;
}

.step-actions button {
  margin-left: 10px;
}

.week-selector {
  display: flex;
  align-items: center;
}

.lab-info {
  margin-bottom: 20px;
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.status-tag.available {
  background: #e8f5e9;
  color: #2e7d32;
}

.status-tag.occupied {
  background: #ffebee;
  color: #c62828;
}

.occupied-info {
  display: block;
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.conflict-result {
  margin-bottom: 20px;
}

.conflict-section {
  margin-bottom: 15px;
}

.conflict-section h5 {
  margin-bottom: 10px;
  font-size: 14px;
}

.schedule-summary {
  margin-top: 20px;
}
</style>