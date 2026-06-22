<template>
  <div class="experiment-project-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-input v-model="searchForm.projectName" placeholder="请输入实验项目名称" style="width: 200px;"></el-input>
      <el-select v-model="searchForm.courseId" placeholder="请选择课程" style="width: 150px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.experimentCategory" placeholder="实验类别" style="width: 120px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option label="基础" value="基础"></el-option>
        <el-option label="综合" value="综合"></el-option>
        <el-option label="设计" value="设计"></el-option>
      </el-select>
      <el-select v-model="searchForm.experimentRequirement" placeholder="实验要求" style="width: 120px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option label="必做" value="必做"></el-option>
        <el-option label="选做" value="选做"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增项目</el-button>
    </div>

    <div class="table-area" style="margin-top: 15px;">
      <el-table :data="projectList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="courseCode" label="课程编号" width="100"></el-table-column>
        <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
        <el-table-column prop="projectName" label="实验项目名称" min-width="200"></el-table-column>
        <el-table-column prop="experimentHours" label="实验学时" width="80"></el-table-column>
        <el-table-column prop="experimentCategory" label="实验类别" width="80">
          <template slot-scope="scope">
            <el-tag :type="getCategoryType(scope.row.experimentCategory)" disable-transitions>
              {{ scope.row.experimentCategory }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="experimentRequirement" label="实验要求" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.experimentRequirement === '必做' ? 'danger' : 'warning'" disable-transitions>
              {{ scope.row.experimentRequirement }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" disable-transitions>
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button size="small" type="success" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="deleteProject(scope.row.id)">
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px" center>
      <el-form :model="currentProject" label-width="120px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="课程">
              <el-select v-model="currentProject.courseId" placeholder="请选择课程" style="width: 100%;">
                <el-option v-for="course in courseList" :key="course.id" :label="course.courseCode + ' - ' + course.courseName" :value="course.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="实验项目名称">
              <el-input v-model="currentProject.projectName" placeholder="请输入实验项目名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="实验学时">
              <el-input-number v-model="currentProject.experimentHours" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="currentProject.status" style="width: 100%;">
                <el-option label="正常" :value="1"></el-option>
                <el-option label="禁用" :value="0"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="实验类别">
              <el-select v-model="currentProject.experimentCategory" placeholder="请选择" style="width: 100%;">
                <el-option label="基础" value="基础"></el-option>
                <el-option label="综合" value="综合"></el-option>
                <el-option label="设计" value="设计"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实验要求">
              <el-select v-model="currentProject.experimentRequirement" placeholder="请选择" style="width: 100%;">
                <el-option label="必做" value="必做"></el-option>
                <el-option label="选做" value="选做"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveProject">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ExperimentProjectPage',
  data() {
    return {
      searchForm: {
        projectName: '',
        courseId: '',
        experimentCategory: '',
        experimentRequirement: ''
      },
      projectList: [],
      courseList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '',
      currentProject: {
        id: null,
        courseId: null,
        projectName: '',
        experimentHours: 0,
        experimentCategory: '基础',
        experimentRequirement: '必做',
        status: 1
      }
    }
  },
  mounted() {
    this.loadCourseList()
    this.loadData()
  },
  methods: {
    getCategoryType(category) {
      switch (category) {
        case '基础': return ''
        case '综合': return 'success'
        case '设计': return 'warning'
        default: return ''
      }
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
    loadData() {
      const params = {
        pageNum: this.currentPage,
        pageSize: this.pageSize
      }
      if (this.searchForm.projectName) {
        params.projectName = this.searchForm.projectName
      }
      if (this.searchForm.courseId) {
        params.courseId = this.searchForm.courseId
      }
      if (this.searchForm.experimentCategory) {
        params.experimentCategory = this.searchForm.experimentCategory
      }
      if (this.searchForm.experimentRequirement) {
        params.experimentRequirement = this.searchForm.experimentRequirement
      }
      
      this.$axios.get(this.$httpUrl + '/experimentProject/list', { params }).then(res => {
        if (res.data.code === 200) {
          this.projectList = res.data.data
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
        projectName: '',
        courseId: '',
        experimentCategory: '',
        experimentRequirement: ''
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
      this.dialogTitle = '新增实验项目'
      this.currentProject = {
        id: null,
        courseId: null,
        projectName: '',
        experimentHours: 0,
        experimentCategory: '基础',
        experimentRequirement: '必做',
        status: 1
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑实验项目'
      this.currentProject = { ...row }
      this.dialogVisible = true
    },
    saveProject() {
      if (!this.currentProject.courseId) {
        this.$message.warning('请选择课程')
        return
      }
      if (!this.currentProject.projectName) {
        this.$message.warning('请输入实验项目名称')
        return
      }
      
      const url = this.currentProject.id 
        ? this.$httpUrl + '/experimentProject/update'
        : this.$httpUrl + '/experimentProject/add'
      
      this.$axios.post(url, this.currentProject).then(res => {
        if (res.data.code === 200) {
          this.$message.success(this.currentProject.id ? '更新成功' : '新增成功')
          this.dialogVisible = false
          this.loadData()
        } else {
          this.$message.error(res.data.msg || '操作失败')
        }
      }).catch(err => {
        console.error('保存失败:', err)
        this.$message.error('保存失败')
      })
    },
    deleteProject(id) {
      this.$axios.post(this.$httpUrl + '/experimentProject/delete/' + id).then(res => {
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
.experiment-project-page {
  padding: 20px;
}
</style>
