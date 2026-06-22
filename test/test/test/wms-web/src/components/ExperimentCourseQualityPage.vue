<template>
  <div class="experiment-course-quality-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-select v-model="searchForm.taskId" placeholder="请选择教学任务" style="width: 150px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="task in taskList" :key="task.id" :label="'任务-' + task.id" :value="task.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.courseId" placeholder="请选择课程" style="width: 150px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.organizationId" placeholder="请选择机构" style="width: 150px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="org in organizationList" :key="org.id" :label="org.name" :value="org.id"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增质量记录</el-button>
    </div>

    <div class="table-area" style="margin-top: 15px;">
      <el-table :data="qualityList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="taskName" label="教学任务" width="120"></el-table-column>
        <el-table-column prop="organizationName" label="机构" width="120"></el-table-column>
        <el-table-column prop="courseName" label="课程名" width="150"></el-table-column>
        <el-table-column prop="experimentHours" label="实验学时" width="100"></el-table-column>
        <el-table-column prop="isIndependent" label="独立设课" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.isIndependent === 1 ? 'success' : 'warning'" disable-transitions>
              {{ scope.row.isIndependent === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="teacherName" label="主讲教师" width="100"></el-table-column>
        <el-table-column prop="teacherTitle" label="教师职称" width="100"></el-table-column>
        <el-table-column prop="technicianName" label="实验技术人员" width="120"></el-table-column>
        <el-table-column prop="technicianTitle" label="技术人员职称" width="120"></el-table-column>
        <el-table-column prop="className" label="授课班级" width="100"></el-table-column>
        <el-table-column prop="studentCount" label="班级人数" width="80"></el-table-column>
        <el-table-column prop="plannedExperimentCount" label="计划实验数" width="100"></el-table-column>
        <el-table-column prop="actualExperimentCount" label="实际开出数" width="100"></el-table-column>
        <el-table-column prop="assessmentMethod" label="考核方式" width="100"></el-table-column>
        <el-table-column prop="assessmentCount" label="考核人数" width="80"></el-table-column>
        <el-table-column prop="assessmentTime" label="考核时间" width="150"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button size="small" type="success" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="deleteQuality(scope.row.id)">
              <el-button slot="reference" size="small" type="danger" style="margin-left: 5px">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-area" style="margin-top: 15px;">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
    </div>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="1000px" top="10vh" class="custom-dialog">
      <div class="dialog-content">
        <el-form :model="currentQuality" label-width="120px" class="form-container">
          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="12">
              <el-form-item label="教学任务">
                <el-select v-model="currentQuality.taskId" placeholder="请选择教学任务" style="width: 100%;">
                  <el-option v-for="task in taskList" :key="task.id" :label="'任务-' + task.id" :value="task.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="机构">
                <el-select v-model="currentQuality.organizationId" placeholder="请选择机构" style="width: 100%;">
                  <el-option v-for="org in organizationList" :key="org.id" :label="org.name" :value="org.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="12">
              <el-form-item label="课程名">
                <el-select v-model="currentQuality.courseId" placeholder="请选择课程" style="width: 100%;">
                  <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="实验学时">
                <el-input-number v-model="currentQuality.experimentHours" :min="0" style="width: 100%;"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="12">
              <el-form-item label="是否独立设课">
                <el-select v-model="currentQuality.isIndependent" style="width: 100%;">
                  <el-option label="是" :value="1"></el-option>
                  <el-option label="否" :value="0"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="授课班级">
                <el-select v-model="currentQuality.classId" placeholder="请选择班级" style="width: 100%;">
                  <el-option v-for="cls in classList" :key="cls.id" :label="cls.name" :value="cls.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="12">
              <el-form-item label="主讲教师">
                <el-select v-model="currentQuality.teacherId" placeholder="请选择教师" style="width: 100%;">
                  <el-option v-for="teacher in teacherList" :key="teacher.id" :label="teacher.name" :value="teacher.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="教师职称">
                <el-input v-model="currentQuality.teacherTitle" placeholder="请输入教师职称" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="12">
              <el-form-item label="实验技术人员">
                <el-select v-model="currentQuality.technicianId" placeholder="请选择技术人员" style="width: 100%;">
                  <el-option v-for="teacher in teacherList" :key="teacher.id" :label="teacher.name" :value="teacher.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="技术人员职称">
                <el-input v-model="currentQuality.technicianTitle" placeholder="请输入技术人员职称" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="15" style="margin-bottom: 15px;">
            <el-col :span="8">
              <el-form-item label="班级人数">
                <el-input-number v-model="currentQuality.studentCount" :min="0" style="width: 100%;"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="计划开设数量">
                <el-input-number v-model="currentQuality.plannedExperimentCount" :min="0" style="width: 100%;"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="实际开出个数">
                <el-input-number v-model="currentQuality.actualExperimentCount" :min="0" style="width: 100%;"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row style="margin-bottom: 15px;">
            <el-col :span="24">
              <el-form-item label="未开设实验项目及原因">
                <el-input type="textarea" v-model="currentQuality.notOfferedReasons" placeholder="请输入未开设实验项目及原因" :rows="3" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="15">
            <el-col :span="8">
              <el-form-item label="考核方式">
                <el-input v-model="currentQuality.assessmentMethod" placeholder="如：笔试、操作" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="考核人数">
                <el-input-number v-model="currentQuality.assessmentCount" :min="0" style="width: 100%;"></el-input-number>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="考核时间">
                <el-date-picker v-model="currentQuality.assessmentTime" type="datetime" placeholder="选择考核时间" style="width: 100%;"></el-date-picker>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveQuality">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ExperimentCourseQualityPage',
  data() {
    return {
      searchForm: {
        taskId: '',
        courseId: '',
        organizationId: ''
      },
      qualityList: [],
      taskList: [],
      courseList: [],
      organizationList: [],
      classList: [],
      teacherList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '',
      currentQuality: {
        id: null,
        taskId: null,
        organizationId: null,
        courseId: null,
        experimentHours: 0,
        isIndependent: 0,
        teacherId: null,
        teacherTitle: '',
        technicianId: null,
        technicianTitle: '',
        classId: null,
        studentCount: 0,
        plannedExperimentCount: 0,
        actualExperimentCount: 0,
        notOfferedReasons: '',
        assessmentMethod: '',
        assessmentCount: 0,
        assessmentTime: null
      }
    }
  },
  mounted() {
    this.loadTaskList()
    this.loadCourseList()
    this.loadOrganizationList()
    this.loadClassList()
    this.loadTeacherList()
    this.loadData()
  },
  methods: {
    loadTaskList() {
      this.$axios.get(this.$httpUrl + '/experimentTask/list').then(res => {
        let taskList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            taskList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              taskList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              taskList = res.data.data.data
            }
          }
        }
        this.taskList = taskList
      })
    },
    loadCourseList() {
      this.$axios.get(this.$httpUrl + '/course/list').then(res => {
        let courseList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            courseList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              courseList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              courseList = res.data.data.data
            }
          }
        }
        this.courseList = courseList
      })
    },
    loadOrganizationList() {
      this.$axios.get(this.$httpUrl + '/organization/list').then(res => {
        let organizationList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            organizationList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              organizationList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              organizationList = res.data.data.data
            }
          }
        }
        this.organizationList = organizationList
      })
    },
    loadClassList() {
      this.$axios.get(this.$httpUrl + '/class/list').then(res => {
        let classList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            classList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              classList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              classList = res.data.data.data
            }
          }
        }
        this.classList = classList
      })
    },
    loadTeacherList() {
      this.$axios.get(this.$httpUrl + '/user/list').then(res => {
        let teacherList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            teacherList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              teacherList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              teacherList = res.data.data.data
            }
          }
        }
        this.teacherList = teacherList
      })
    },
    loadData() {
      const params = {
        pageNum: this.currentPage,
        pageSize: this.pageSize
      }
      if (this.searchForm.taskId) {
        params.taskId = this.searchForm.taskId
      }
      if (this.searchForm.courseId) {
        params.courseId = this.searchForm.courseId
      }
      if (this.searchForm.organizationId) {
        params.organizationId = this.searchForm.organizationId
      }
      
      this.$axios.get(this.$httpUrl + '/experimentCourseQuality/list', { params }).then(res => {
        if (res.data.code === 200) {
          this.qualityList = res.data.data
          this.total = res.data.total
        } else {
          this.$message.error(res.data.msg || '加载数据失败')
        }
      }).catch(err => {
        console.error('加载数据失败:', err)
        this.$message.error('加载数据失败')
      })
    },
    resetSearch() {
      this.searchForm = {
        taskId: '',
        courseId: '',
        organizationId: ''
      }
      this.currentPage = 1
      this.loadData()
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadData()
    },
    openAddDialog() {
      this.dialogTitle = '新增实验课程教学质量记录'
      this.currentQuality = {
        id: null,
        taskId: null,
        organizationId: null,
        courseId: null,
        experimentHours: 0,
        isIndependent: 0,
        teacherId: null,
        teacherTitle: '',
        technicianId: null,
        technicianTitle: '',
        classId: null,
        studentCount: 0,
        plannedExperimentCount: 0,
        actualExperimentCount: 0,
        notOfferedReasons: '',
        assessmentMethod: '',
        assessmentCount: 0,
        assessmentTime: null
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑实验课程教学质量记录'
      this.currentQuality = { ...row }
      this.dialogVisible = true
    },
    saveQuality() {
      if (!this.currentQuality.taskId) {
        this.$message.error('请选择教学任务')
        return
      }
      if (!this.currentQuality.courseId) {
        this.$message.error('请选择课程')
        return
      }
      
      if (this.currentQuality.id) {
        this.$axios.post(this.$httpUrl + '/experimentCourseQuality/update', this.currentQuality).then(res => {
          if (res.data.code === 200) {
            this.$message.success('更新成功')
            this.dialogVisible = false
            this.loadData()
          } else {
            this.$message.error(res.data.msg || '更新失败')
          }
        }).catch(err => {
          console.error('更新失败:', err)
          this.$message.error('更新失败')
        })
      } else {
        this.$axios.post(this.$httpUrl + '/experimentCourseQuality/add', this.currentQuality).then(res => {
          if (res.data.code === 200) {
            this.$message.success('新增成功')
            this.dialogVisible = false
            this.loadData()
          } else {
            this.$message.error(res.data.msg || '新增失败')
          }
        }).catch(err => {
          console.error('新增失败:', err)
          this.$message.error('新增失败')
        })
      }
    },
    deleteQuality(id) {
      this.$axios.post(this.$httpUrl + '/experimentCourseQuality/delete/' + id).then(res => {
        if (res.data.code === 200) {
          this.$message.success('删除成功')
          this.loadData()
        } else {
          this.$message.error(res.data.msg || '删除失败')
        }
      }).catch(err => {
        console.error('删除失败:', err)
        this.$message.error('删除失败')
      })
    }
  }
}
</script>

<style scoped>
.experiment-course-quality-page {
  padding: 20px;
}

.custom-dialog {
  text-align: center;
}

.custom-dialog :deep(.el-dialog__header) {
  text-align: center;
}

.custom-dialog :deep(.el-dialog__title) {
  text-align: center;
  width: 100%;
}

.custom-dialog :deep(.el-dialog__footer) {
  text-align: center;
}

.dialog-content {
  padding: 10px 0;
  max-height: 60vh;
  overflow-y: auto;
}

.form-container {
  padding: 0 20px;
}

.el-form-item {
  margin-bottom: 0;
}

.el-form-item__label {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.el-row {
  display: flex;
  flex-wrap: wrap;
}

.el-col {
  margin-bottom: 0;
}
</style>