<template>
  <div class="experiment-task-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-select v-model="searchForm.semesterId" placeholder="请选择学期" style="width: 150px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.majorId" placeholder="请选择专业" style="width: 150px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="major in majorList" :key="major.id" :label="major.name" :value="major.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.classId" placeholder="请选择班级" style="width: 150px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="cls in classList" :key="cls.id" :label="cls.name" :value="cls.id"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增任务</el-button>
    </div>

    <div class="table-area" style="margin-top: 15px;">
      <el-table :data="taskList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="semesterName" label="学期" width="120"></el-table-column>
        <el-table-column prop="majorName" label="专业" width="120"></el-table-column>
        <el-table-column prop="className" label="班级" width="120"></el-table-column>
        <el-table-column prop="studentCount" label="学生人数" width="80"></el-table-column>
        <el-table-column prop="studentLevel" label="学生层次" width="80"></el-table-column>
        <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
        <el-table-column prop="courseCategory" label="课程类别" width="120"></el-table-column>
        <el-table-column label="是否独立设课" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.isIndependent === 1 ? 'success' : 'info'" disable-transitions>
              {{ scope.row.isIndependent === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="semesterExpHours" label="实验学时" width="80"></el-table-column>
        <el-table-column prop="organizationName" label="开课机构" width="120"></el-table-column>
        <el-table-column prop="teacherName" label="授课教师" width="100"></el-table-column>
        <el-table-column prop="teacherTitle" label="教师职称" width="100"></el-table-column>
        <el-table-column prop="technicianName" label="技术人员" width="100"></el-table-column>
        <el-table-column prop="technicianTitle" label="技术职称" width="100"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button size="small" type="success" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="deleteTask(scope.row.id)">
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="800px" center>
      <el-form :model="currentTask" label-width="120px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="学期">
              <el-select v-model="currentTask.semesterId" placeholder="请选择学期" style="width: 100%;">
                <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业">
              <el-select v-model="currentTask.majorId" placeholder="请选择专业" style="width: 100%;" @change="onMajorChange">
                <el-option v-for="major in majorList" :key="major.id" :label="major.name" :value="major.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="班级">
              <el-select v-model="currentTask.classId" placeholder="请选择班级" style="width: 100%;" @change="onClassChange">
                <el-option v-for="cls in filteredClassList" :key="cls.id" :label="cls.name" :value="cls.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学生人数">
              <el-input v-model="currentTask.studentCount" placeholder="学生人数"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="学生层次">
              <el-select v-model="currentTask.studentLevel" placeholder="请选择学生层次" style="width: 100%;">
                <el-option label="专科" value="专科"></el-option>
                <el-option label="本科" value="本科"></el-option>
                <el-option label="研究生" value="研究生"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程">
              <el-select v-model="currentTask.courseId" placeholder="请选择课程" style="width: 100%;" @change="onCourseChange">
                <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="课程类别">
              <el-select v-model="currentTask.courseCategory" placeholder="请选择课程类别" style="width: 100%;">
                <el-option label="公共必修课" value="公共必修课"></el-option>
                <el-option label="专业基础必修课" value="专业基础必修课"></el-option>
                <el-option label="专业必修课" value="专业必修课"></el-option>
                <el-option label="专业选修课" value="专业选修课"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否独立设课">
              <el-switch v-model="currentTask.isIndependent" :active-value="1" :inactive-value="0"></el-switch>
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">学时信息</el-divider>
        <el-row>
          <el-col :span="8">
            <el-form-item label="实验总学时">
              <el-input-number v-model="currentTask.totalExpHours" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="本学期实验">
              <el-input-number v-model="currentTask.semesterExpHours" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="实践总学时">
              <el-input-number v-model="currentTask.totalPracticeHours" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="本学期实践">
              <el-input-number v-model="currentTask.semesterPracticeHours" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="实训总学时">
              <el-input-number v-model="currentTask.totalTrainingHours" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="本学期实训">
              <el-input-number v-model="currentTask.semesterTrainingHours" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">开课信息</el-divider>
        <el-row>
          <el-col :span="12">
            <el-form-item label="开课机构">
              <el-select v-model="currentTask.organizationId" placeholder="请选择开课机构" style="width: 100%;">
                <el-option v-for="org in organizationList" :key="org.id" :label="org.name" :value="org.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开课部门">
              <el-select v-model="currentTask.departmentId" placeholder="请选择开课部门" style="width: 100%;">
                <el-option v-for="dept in departmentList" :key="dept.id" :label="dept.name" :value="dept.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="授课教师">
              <el-select v-model="currentTask.teacherId" placeholder="请选择授课教师" style="width: 100%;" @change="onTeacherChange">
                <el-option v-for="teacher in teacherList" :key="teacher.id" :label="teacher.name" :value="teacher.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教师职称">
              <el-input v-model="currentTask.teacherTitle" placeholder="教师职称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="技术人员">
              <el-select v-model="currentTask.technicianId" placeholder="请选择技术人员" style="width: 100%;" @change="onTechnicianChange">
                <el-option v-for="tech in teacherList" :key="tech.id" :label="tech.name" :value="tech.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="技术职称">
              <el-input v-model="currentTask.technicianTitle" placeholder="技术人员职称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left">教材信息</el-divider>
        <el-row>
          <el-col :span="12">
            <el-form-item label="教材名称">
              <el-input v-model="currentTask.textbookName" placeholder="请输入教材名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实验指导书">
              <el-input v-model="currentTask.guidebookName" placeholder="请输入实验指导书名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTask">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ExperimentTaskPage',
  data() {
    return {
      searchForm: {
        semesterId: '',
        majorId: '',
        classId: ''
      },
      taskList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '',
      currentTask: {
        id: null,
        semesterId: null,
        majorId: null,
        classId: null,
        studentCount: 0,
        studentLevel: '',
        courseId: null,
        courseCategory: '',
        isIndependent: 0,
        totalExpHours: 0,
        semesterExpHours: 0,
        totalPracticeHours: 0,
        semesterPracticeHours: 0,
        totalTrainingHours: 0,
        semesterTrainingHours: 0,
        organizationId: null,
        departmentId: null,
        teacherId: null,
        teacherTitle: '',
        technicianId: null,
        technicianTitle: '',
        textbookName: '',
        guidebookName: '',
        status: 1
      },
      semesterList: [],
      majorList: [],
      classList: [],
      courseList: [],
      departmentList: [],
      organizationList: [],
      teacherList: []
    }
  },
  computed: {
    filteredClassList() {
      if (!this.currentTask.majorId) {
        return this.classList
      }
      return this.classList.filter(cls => cls.major === this.getMajorName(this.currentTask.majorId))
    }
  },
  mounted() {
    this.loadBaseData()
    this.loadData()
  },
  methods: {
    loadBaseData() {
      this.$axios.get(this.$httpUrl + '/semester/list').then(res => {
        console.log('学期数据:', res.data)
        let semesterList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            semesterList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              semesterList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              semesterList = res.data.data.data
            }
          } else if (res.data.value) {
            if (Array.isArray(res.data.value)) {
              semesterList = res.data.value
            }
          }
        }
        this.semesterList = semesterList
      })
      this.$axios.get(this.$httpUrl + '/major/list').then(res => {
        console.log('专业数据:', res.data)
        let majorList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            majorList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              majorList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              majorList = res.data.data.data
            }
          } else if (res.data.value) {
            if (Array.isArray(res.data.value)) {
              majorList = res.data.value
            }
          }
        }
        this.majorList = majorList
      })
      this.$axios.get(this.$httpUrl + '/class/list').then(res => {
        console.log('班级数据:', res.data)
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
          } else if (res.data.value) {
            if (Array.isArray(res.data.value)) {
              classList = res.data.value
            }
          }
        }
        this.classList = classList
      })
      this.$axios.get(this.$httpUrl + '/course/list').then(res => {
        console.log('课程数据:', res.data)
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
          } else if (res.data.value) {
            if (Array.isArray(res.data.value)) {
              courseList = res.data.value
            }
          }
        }
        this.courseList = courseList
      })
      this.$axios.get(this.$httpUrl + '/department/list').then(res => {
        console.log('部门数据:', res.data)
        let departmentList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            departmentList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              departmentList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              departmentList = res.data.data.data
            }
          } else if (res.data.value) {
            if (Array.isArray(res.data.value)) {
              departmentList = res.data.value
            }
          }
        }
        this.departmentList = departmentList
      })
      this.$axios.get(this.$httpUrl + '/organization/list').then(res => {
        console.log('机构数据:', res.data)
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
          } else if (res.data.value) {
            if (Array.isArray(res.data.value)) {
              organizationList = res.data.value
            }
          }
        }
        this.organizationList = organizationList
      })
      this.$axios.get(this.$httpUrl + '/user/list').then(res => {
        console.log('用户数据:', res.data)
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
          } else if (res.data.value) {
            if (Array.isArray(res.data.value)) {
              teacherList = res.data.value
            }
          }
        }
        this.teacherList = teacherList
      })
    },
    loadData() {
      this.$axios.get(this.$httpUrl + '/experimentTask/list', {
        params: {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          ...this.searchForm
        }
      }).then(res => {
        if (res.data.code === 200) {
          this.taskList = res.data.data || []
          this.total = res.data.total || 0
        }
      })
    },
    resetSearch() {
      this.searchForm = {
        semesterId: '',
        majorId: '',
        classId: ''
      }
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
      this.dialogTitle = '新增实验教学任务'
      this.currentTask = {
        id: null,
        semesterId: null,
        majorId: null,
        classId: null,
        studentCount: 0,
        studentLevel: '',
        courseId: null,
        courseCategory: '',
        isIndependent: 0,
        totalExpHours: 0,
        semesterExpHours: 0,
        totalPracticeHours: 0,
        semesterPracticeHours: 0,
        totalTrainingHours: 0,
        semesterTrainingHours: 0,
        openInstitution: '',
        departmentId: null,
        teacherId: null,
        teacherTitle: '',
        technicianId: null,
        technicianTitle: '',
        textbookName: '',
        guidebookName: '',
        status: 1
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑实验教学任务'
      this.currentTask = { ...row }
      this.dialogVisible = true
    },
    saveTask() {
      if (!this.currentTask.semesterId) {
        this.$message.error('请选择学期')
        return
      }
      if (!this.currentTask.courseId) {
        this.$message.error('请选择课程')
        return
      }
      
      if (this.currentTask.id) {
        this.$axios.post(this.$httpUrl + '/experimentTask/update', this.currentTask)
          .then(res => {
            if (res.data.code === 200) {
              this.$message.success('编辑成功')
              this.loadData()
            } else {
              this.$message.error('编辑失败')
            }
            this.dialogVisible = false
          })
      } else {
        this.$axios.post(this.$httpUrl + '/experimentTask/add', this.currentTask)
          .then(res => {
            if (res.data.code === 200) {
              this.$message.success('新增成功')
              this.loadData()
            } else {
              this.$message.error('新增失败')
            }
            this.dialogVisible = false
          })
      }
    },
    deleteTask(id) {
      this.$axios.post(this.$httpUrl + '/experimentTask/delete/' + id)
        .then(res => {
          if (res.data.code === 200) {
            this.$message.success('删除成功')
            this.loadData()
          } else {
            this.$message.error('删除失败')
          }
        })
    },
    onMajorChange(val) {
      this.currentTask.classId = null
      const major = this.majorList.find(m => m.id === val)
      if (major) {
        this.currentTask.studentLevel = major.level
      }
    },
    onClassChange(val) {
      const cls = this.classList.find(c => c.id === val)
      if (cls) {
        this.currentTask.studentCount = cls.studentCount
      }
    },
    onCourseChange(val) {
      const course = this.courseList.find(c => c.id === val)
      if (course) {
        this.currentTask.semesterExpHours = course.experimentHours
      }
    },
    onTeacherChange(val) {
      const teacher = this.teacherList.find(t => t.id === val)
      if (teacher) {
        this.currentTask.teacherTitle = teacher.title
      }
    },
    onTechnicianChange(val) {
      const tech = this.teacherList.find(t => t.id === val)
      if (tech) {
        this.currentTask.technicianTitle = tech.title
      }
    },
    getMajorName(id) {
      const major = this.majorList.find(m => m.id === id)
      return major ? major.name : ''
    }
  }
}
</script>

<style scoped>
.experiment-task-page {
  padding: 20px;
}
</style>
