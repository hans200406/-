<template>
  <div class="major-page">

    <!-- 查询区域 -->
    <div style="display: flex; align-items: center; margin-bottom: 10px; flex-wrap: wrap; padding: 0; margin-top: -13px; margin-left: -13px;">
      <el-input v-model="searchForm.code" placeholder="专业编码" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.name" placeholder="专业名称" style="width: 160px; margin-right: 8px;"></el-input>
      <el-input v-model="searchForm.department" placeholder="所属部门" style="width: 160px; margin-right: 8px;"></el-input>
      <el-select v-model="searchForm.status" placeholder="状态" style="width: 100px; margin-right: 8px;">
        <el-option label="正常" value="1"></el-option>
        <el-option label="禁用" value="0"></el-option>
      </el-select>
      <el-button type="primary" @click="loadData">查询</el-button>
      <el-button type="info" style="margin-left: 8px;" @click="resetSearch">重置</el-button>
      <el-button type="success" style="margin-left: 8px;" @click="openAddDialog">新增专业</el-button>
    </div>
    
    <!-- 表格区域 -->
    <el-table :data="tableData" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border style="width: 100%; margin: 0; margin-left: -13px;">
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="code" label="专业编码"></el-table-column>
      <el-table-column prop="name" label="专业名称"></el-table-column>
      <el-table-column prop="department" label="所属部门"></el-table-column>
      <el-table-column prop="level" label="层次"></el-table-column>
      <el-table-column prop="length" label="学制"></el-table-column>
      <el-table-column prop="degree" label="授予学位"></el-table-column>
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
              @confirm="deleteMajor(scope.row.id)"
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
      <el-form :model="currentMajor" label-width="100px">
        <el-form-item label="专业编码">
          <el-input v-model="currentMajor.code" placeholder="请输入专业编码"></el-input>
        </el-form-item>
        <el-form-item label="专业名称">
          <el-input v-model="currentMajor.name" placeholder="请输入专业名称"></el-input>
        </el-form-item>
        <el-form-item label="所属部门">
          <el-input v-model="currentMajor.department" placeholder="请输入所属部门"></el-input>
        </el-form-item>
        <el-form-item label="层次">
          <el-input v-model="currentMajor.level" placeholder="请输入层次"></el-input>
        </el-form-item>
        <el-form-item label="学制">
          <el-input v-model="currentMajor.length" type="number" placeholder="请输入学制"></el-input>
        </el-form-item>
        <el-form-item label="授予学位">
          <el-input v-model="currentMajor.degree" placeholder="请输入授予学位"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="currentMajor.status" active-text="正常" inactive-text="禁用"></el-switch>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMajor">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'MajorPage',
  data() {
    return {
      searchForm: {
        code: '',
        name: '',
        department: '',
        status: ''
      },
      tableData: [],
      pageNum: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '新增专业',
      currentMajor: {
        id: null,
        code: '',
        name: '',
        department: '',
        level: '',
        length: 4,
        degree: '',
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
      this.$axios.get(this.$httpUrl + '/major/list', {
        params: {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          code: this.searchForm.code,
          name: this.searchForm.name,
          department: this.searchForm.department,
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
        console.error('获取专业数据失败', error)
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
      this.currentMajor = {
        id: null,
        code: '',
        name: '',
        department: '',
        level: '',
        length: 4,
        degree: '',
        status: 1
      }
      this.dialogTitle = '新增专业'
    },
    
    // 打开编辑对话框
    openEditDialog(major) {
      this.dialogVisible = true
      this.currentMajor = JSON.parse(JSON.stringify(major))
      this.dialogTitle = '编辑专业'
    },
    
    // 保存专业
    saveMajor() {
      if (!this.currentMajor.code || !this.currentMajor.name || !this.currentMajor.department || !this.currentMajor.level || !this.currentMajor.length || !this.currentMajor.degree) {
        this.$message.warning('请填写必要信息')
        return
      }
      
      if (this.currentMajor.id) {
        // 编辑现有专业
        // 转换status字段为整数
        const majorData = {
          ...this.currentMajor,
          status: this.currentMajor.status ? 1 : 0
        }
        this.$axios.post(this.$httpUrl + '/major/update', majorData)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('编辑成功')
              // 重新获取专业数据
              this.loadData()
            } else {
              this.$message.error('编辑失败')
            }
          })
          .catch(error => {
            console.error('编辑专业失败', error)
            this.$message.error('编辑失败：' + error.message)
          })
      } else {
        // 新增专业
        // 转换status字段为整数
        const majorData = {
          ...this.currentMajor,
          status: this.currentMajor.status ? 1 : 0
        }
        this.$axios.post(this.$httpUrl + '/major/add', majorData)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('新增成功')
              // 重新获取专业数据
              this.loadData()
            } else {
              this.$message.error('新增失败')
            }
          })
          .catch(error => {
            console.error('新增专业失败', error)
            console.error('错误详情：', error.response ? error.response.data : '无响应数据')
            this.$message.error('新增失败：' + (error.response ? error.response.data.msg || error.message : error.message))
          })
      }
      
      this.dialogVisible = false
    },
    
    // 删除专业
    deleteMajor(id) {
      this.$confirm('确定要删除这个专业吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + `/major/delete/${id}`)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('删除成功')
              // 重新获取专业数据
              this.loadData()
            } else {
              this.$message.error('删除失败')
            }
          })
          .catch(error => {
            console.error('删除专业失败', error)
            this.$message.error('删除失败：' + error.message)
          })
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    },
    
    // 改变专业状态
    changeStatus(id, status) {
      this.$confirm(`确定要${status === 1 ? '禁用' : '启用'}这个专业吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + `/major/status/${id}`)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('操作成功')
              // 重新获取专业数据
              this.loadData()
            } else {
              this.$message.error('操作失败')
            }
          })
          .catch(error => {
            console.error('改变专业状态失败', error)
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
        department: '',
        status: ''
      }
      this.loadData()
    }
  }
}
</script>

<style scoped>
.major-page {
  padding: 20px;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 20px;
}
</style>