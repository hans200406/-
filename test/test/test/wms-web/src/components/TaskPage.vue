<template>
  <div class="task-page">

    <!-- 查询区域 -->
    <div style="display: flex; align-items: center; margin-bottom: 10px; flex-wrap: wrap; padding: 0; margin-top: -13px; margin-left: -13px;">
      <el-input v-model="searchForm.code" placeholder="任务编码" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.semester" placeholder="学期" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.course" placeholder="课程" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.classField" placeholder="班级" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.teacher" placeholder="授课教师" style="width: 160px; margin-right: 8px;"></el-input>
      <el-select v-model="searchForm.status" placeholder="状态" style="width: 100px; margin-right: 8px;">
        <el-option label="正常" value="1"></el-option>
        <el-option label="禁用" value="0"></el-option>
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button type="info" style="margin-left: 8px;" @click="resetSearch">重置</el-button>
      <el-button type="success" style="margin-left: 8px;" @click="openAddDialog">新增任务</el-button>
    </div>
    
    <!-- 表格区域 -->
    <el-table :data="tableData" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border style="width: 100%; margin: 0; margin-left: -13px;">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="code" label="任务编码"></el-table-column>
      <el-table-column prop="semester" label="学期"></el-table-column>
      <el-table-column prop="course" label="课程" width="150"></el-table-column>
      <el-table-column prop="classField" label="班级"></el-table-column>
      <el-table-column prop="teacher" label="授课教师"></el-table-column>
      <el-table-column prop="weeklyHours" label="周学时" width="100"></el-table-column>
      <el-table-column prop="startWeek" label="开始周" width="100"></el-table-column>
      <el-table-column prop="endWeek" label="结束周" width="100"></el-table-column>
      <el-table-column prop="assessmentMethod" label="考核方式"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" disable-transitions>{{scope.row.status === 1 ? '正常' : '禁用'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-popconfirm
              :title="scope.row.status === 1 ? '确定禁用吗？' : '确定启用吗？'"
              @confirm="changeStatus(scope.row.id, scope.row.status)"
          >
            <el-button slot="reference" size="small" :type="scope.row.status === 1 ? 'warning' : 'info'" style="margin-left: 5px">{{scope.row.status === 1 ? '禁用' : '启用'}}</el-button>
          </el-popconfirm>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="deleteTask(scope.row.id)"
          >
            <el-button slot="reference" size="small" type="danger" style="margin-left: 5px">删除</el-button>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页区域 -->
    <div class="pagination" style="margin-top: 5px; display: flex; justify-content: flex-start; margin-left: -13px;">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
    </div>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="currentTask" label-width="100px">
        <el-form-item label="任务编码">
          <el-input v-model="currentTask.code" placeholder="请输入任务编码"></el-input>
        </el-form-item>
        <el-form-item label="学期">
          <el-input v-model="currentTask.semester" placeholder="请输入学期"></el-input>
        </el-form-item>
        <el-form-item label="课程">
          <el-input v-model="currentTask.course" placeholder="请输入课程"></el-input>
        </el-form-item>
        <el-form-item label="班级">
          <el-input v-model="currentTask.classField" placeholder="请输入班级"></el-input>
        </el-form-item>
        <el-form-item label="授课教师">
          <el-input v-model="currentTask.teacher" placeholder="请输入授课教师"></el-input>
        </el-form-item>
        <el-form-item label="周学时">
          <el-input v-model="currentTask.weeklyHours" type="number" placeholder="请输入周学时"></el-input>
        </el-form-item>
        <el-form-item label="开始周">
          <el-input v-model="currentTask.startWeek" type="number" placeholder="请输入开始周"></el-input>
        </el-form-item>
        <el-form-item label="结束周">
          <el-input v-model="currentTask.endWeek" type="number" placeholder="请输入结束周"></el-input>
        </el-form-item>
        <el-form-item label="考核方式">
          <el-input v-model="currentTask.assessmentMethod" placeholder="请输入考核方式"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="currentTask.status" active-text="正常" inactive-text="禁用"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTask">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'TaskPage',
  data() {
    return {
      searchForm: {
        code: '',
        semester: '',
        course: '',
        classField: '',
        teacher: '',
        status: ''
      },
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '新增任务',
      currentTask: {
        id: null,
        code: '',
        semester: '',
        course: '',
        classField: '',
        teacher: '',
        weeklyHours: 0,
        startWeek: 1,
        endWeek: 16,
        assessmentMethod: '',
        status: 1
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    // 加载数据
    loadData() {
      this.$axios.get(this.$httpUrl + '/task/list', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          code: this.searchForm.code,
          semester: this.searchForm.semester,
          course: this.searchForm.course,
          classField: this.searchForm.classField,
          teacher: this.searchForm.teacher,
          status: this.searchForm.status
        }
      })
      .then(res => res.data)
      .then(res => {
        if (res.code === 200) {
          this.tableData = res.data
          this.total = res.total
        }
      })
      .catch(error => {
        console.error('获取教学任务数据失败', error)
        this.$message.error('获取数据失败：' + error.message)
      })
    },
    
    // 分页处理
    handleSizeChange(size) {
      this.pageSize = size
      this.loadData()
    },
    handleCurrentChange(current) {
      this.pageNum = current
      this.loadData()
    },
    
    // 打开新增对话框
    openAddDialog() {
      this.dialogVisible = true
      this.currentTask = {
        id: null,
        code: '',
        semester: '',
        course: '',
        classField: '',
        teacher: '',
        weeklyHours: 0,
        startWeek: 1,
        endWeek: 16,
        assessmentMethod: '',
        status: 1
      }
      this.dialogTitle = '新增任务'
    },
    
    // 打开编辑对话框
    openEditDialog(task) {
      this.dialogVisible = true
      this.currentTask = JSON.parse(JSON.stringify(task))
      this.dialogTitle = '编辑任务'
    },
    
    // 保存教学任务
    saveTask() {
      if (!this.currentTask.code || !this.currentTask.semester || !this.currentTask.course || !this.currentTask.classField || !this.currentTask.teacher || !this.currentTask.weeklyHours || !this.currentTask.startWeek || !this.currentTask.endWeek || !this.currentTask.assessmentMethod) {
        this.$message.warning('请填写必要信息')
        return
      }
      
      if (this.currentTask.id) {
        // 编辑现有教学任务
        // 转换status字段为整数
        const taskData = {
          ...this.currentTask,
          status: this.currentTask.status ? 1 : 0
        }
        this.$axios.post(this.$httpUrl + '/task/update', taskData)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('编辑成功')
              // 重新获取教学任务数据
              this.loadData()
            } else {
              this.$message.error('编辑失败')
            }
          })
          .catch(error => {
            console.error('编辑教学任务失败', error)
            this.$message.error('编辑失败：' + error.message)
          })
      } else {
        // 新增教学任务
        // 转换status字段为整数
        const taskData = {
          ...this.currentTask,
          status: this.currentTask.status ? 1 : 0
        }
        this.$axios.post(this.$httpUrl + '/task/add', taskData)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('新增成功')
              // 重新获取教学任务数据
              this.loadData()
            } else {
              this.$message.error('新增失败')
            }
          })
          .catch(error => {
            console.error('新增教学任务失败', error)
            console.error('错误详情：', error.response ? error.response.data : '无响应数据')
            this.$message.error('新增失败：' + (error.response ? error.response.data.msg || error.message : error.message))
          })
      }
      
      this.dialogVisible = false
    },
    
    // 删除教学任务
    deleteTask(id) {
      this.$confirm('确定要删除这个教学任务吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + `/task/delete/${id}`)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('删除成功')
              // 重新获取教学任务数据
              this.loadData()
            } else {
              this.$message.error('删除失败')
            }
          })
          .catch(error => {
            console.error('删除教学任务失败', error)
            this.$message.error('删除失败：' + error.message)
          })
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    },
    
    // 改变教学任务状态
    changeStatus(id, status) {
      this.$confirm(`确定要${status === 1 ? '禁用' : '启用'}这个教学任务吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + `/task/status/${id}`)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('操作成功')
              // 重新获取教学任务数据
              this.loadData()
            } else {
              this.$message.error('操作失败')
            }
          })
          .catch(error => {
            console.error('改变教学任务状态失败', error)
            this.$message.error('操作失败：' + error.message)
          })
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },
    
    // 重置搜索
    resetSearch() {
      this.searchForm = {
        code: '',
        semester: '',
        course: '',
        classField: '',
        teacher: '',
        status: ''
      }
      this.loadData()
    }
  }
}
</script>

<style scoped>
.task-page {
  padding: 20px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 20px;
}
</style>