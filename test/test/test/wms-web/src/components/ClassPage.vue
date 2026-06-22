<template>
  <div class="class-page">

    <!-- 查询区域 -->
    <div style="display: flex; align-items: center; margin-bottom: 10px; flex-wrap: wrap; padding: 0; margin-top: -13px; margin-left: -13px;">
      <el-input v-model="searchForm.code" placeholder="班级编码" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.name" placeholder="班级名称" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.organization" placeholder="所属机构" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.department" placeholder="所属部门" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.major" placeholder="专业" style="width: 160px; margin-right: 8px;"></el-input>
      <el-select v-model="searchForm.status" placeholder="状态" style="width: 100px; margin-right: 8px;">
        <el-option label="正常" value="1"></el-option>
        <el-option label="禁用" value="0"></el-option>
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button type="info" style="margin-left: 8px;" @click="resetSearch">重置</el-button>
      <el-button type="success" style="margin-left: 8px;" @click="openAddDialog">新增班级</el-button>
    </div>
    
    <!-- 表格区域 -->
    <el-table :data="tableData" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border style="width: 100%; margin: 0; margin-left: -13px;">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="code" label="班级编码"></el-table-column>
      <el-table-column prop="grade" label="年级"></el-table-column>
      <el-table-column prop="name" label="班级名称"></el-table-column>
      <el-table-column prop="organization" label="所属机构"></el-table-column>
      <el-table-column prop="department" label="所属部门"></el-table-column>
      <el-table-column prop="major" label="专业" width="150"></el-table-column>
      <el-table-column prop="monitor" label="班长"></el-table-column>
      <el-table-column prop="headTeacher" label="班主任"></el-table-column>
      <el-table-column prop="studentCount" label="人数"></el-table-column>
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
              @confirm="deleteClass(scope.row.id)"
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
      <el-form :model="currentClass" label-width="100px">
        <el-form-item label="班级编码">
          <el-input v-model="currentClass.code" placeholder="请输入班级编码"></el-input>
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="currentClass.grade" placeholder="请输入年级"></el-input>
        </el-form-item>
        <el-form-item label="班级名称">
          <el-input v-model="currentClass.name" placeholder="请输入班级名称"></el-input>
        </el-form-item>
        <el-form-item label="所属机构">
          <el-input v-model="currentClass.organization" placeholder="请输入所属机构"></el-input>
        </el-form-item>
        <el-form-item label="所属部门">
          <el-input v-model="currentClass.department" placeholder="请输入所属部门"></el-input>
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="currentClass.major" placeholder="请输入专业"></el-input>
        </el-form-item>
        <el-form-item label="班长">
          <el-input v-model="currentClass.monitor" placeholder="请输入班长"></el-input>
        </el-form-item>
        <el-form-item label="班主任">
          <el-input v-model="currentClass.headTeacher" placeholder="请输入班主任"></el-input>
        </el-form-item>
        <el-form-item label="人数">
          <el-input v-model="currentClass.studentCount" type="number" placeholder="请输入人数"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="currentClass.status" active-text="正常" inactive-text="禁用"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveClass">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ClassPage',
  data() {
    return {
      searchForm: {
        code: '',
        name: '',
        organization: '',
        department: '',
        major: '',
        status: ''
      },
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '新增班级',
      currentClass: {
        id: null,
        code: '',
        grade: '',
        name: '',
        organization: '',
        department: '',
        major: '',
        monitor: '',
        headTeacher: '',
        studentCount: 0,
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
      this.$axios.get(this.$httpUrl + '/class/list', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          code: this.searchForm.code,
          name: this.searchForm.name,
          organization: this.searchForm.organization,
          department: this.searchForm.department,
          major: this.searchForm.major,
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
        console.error('获取班级数据失败', error)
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
      this.currentClass = {
        id: null,
        code: '',
        grade: '',
        name: '',
        organization: '',
        department: '',
        major: '',
        monitor: '',
        headTeacher: '',
        studentCount: 0,
        status: 1
      }
      this.dialogTitle = '新增班级'
    },
    
    // 打开编辑对话框
    openEditDialog(clazz) {
      this.dialogVisible = true
      this.currentClass = JSON.parse(JSON.stringify(clazz))
      this.dialogTitle = '编辑班级'
    },
    
    // 保存班级
    saveClass() {
      if (!this.currentClass.code || !this.currentClass.grade || !this.currentClass.name || !this.currentClass.organization || !this.currentClass.department || !this.currentClass.major) {
        this.$message.warning('请填写必要信息')
        return
      }
      
      if (this.currentClass.id) {
        // 编辑现有班级
        // 转换status字段为整数
        const classData = {
          ...this.currentClass,
          status: this.currentClass.status ? 1 : 0
        }
        this.$axios.post(this.$httpUrl + '/class/update', classData)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('编辑成功')
              // 重新获取班级数据
              this.loadData()
            } else {
              this.$message.error('编辑失败')
            }
          })
          .catch(error => {
            console.error('编辑班级失败', error)
            this.$message.error('编辑失败：' + error.message)
          })
      } else {
        // 新增班级
        // 转换status字段为整数
        const classData = {
          ...this.currentClass,
          status: this.currentClass.status ? 1 : 0
        }
        this.$axios.post(this.$httpUrl + '/class/add', classData)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('新增成功')
              // 重新获取班级数据
              this.loadData()
            } else {
              this.$message.error('新增失败')
            }
          })
          .catch(error => {
            console.error('新增班级失败', error)
            console.error('错误详情：', error.response ? error.response.data : '无响应数据')
            this.$message.error('新增失败：' + (error.response ? error.response.data.msg || error.message : error.message))
          })
      }
      
      this.dialogVisible = false
    },
    
    // 删除班级
    deleteClass(id) {
      this.$confirm('确定要删除这个班级吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + `/class/delete/${id}`)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('删除成功')
              // 重新获取班级数据
              this.loadData()
            } else {
              this.$message.error('删除失败')
            }
          })
          .catch(error => {
            console.error('删除班级失败', error)
            this.$message.error('删除失败：' + error.message)
          })
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    },
    
    // 改变班级状态
    changeStatus(id, status) {
      this.$confirm(`确定要${status === 1 ? '禁用' : '启用'}这个班级吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + `/class/status/${id}`)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('操作成功')
              // 重新获取班级数据
              this.loadData()
            } else {
              this.$message.error('操作失败')
            }
          })
          .catch(error => {
            console.error('改变班级状态失败', error)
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
        name: '',
        organization: '',
        department: '',
        major: '',
        status: ''
      }
      this.loadData()
    }
  }
}
</script>

<style scoped>
.class-page {
  padding: 20px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 20px;
}
</style>