<template>
  <div style="padding: 0px;">
    <div style="margin-bottom: 20px; display: flex; align-items: center; justify-content: space-between;">
      <div style="display: flex; align-items: center;">
        <el-input v-model="code" placeholder="请输入机构编码" suffix-icon="el-icon-search" style="width: 200px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="name" placeholder="请输入机构名称" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="status" placeholder="请输入状态(正常/禁用)" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
        <el-button type="success" style="margin-left: 5px" @click="resetParam">重置</el-button>
      </div>
      <div>
        <el-button type="primary" @click="openAddDialog">新增机构</el-button>
        <el-button @click="loadData" style="margin-left: 5px;">刷新</el-button>
      </div>
    </div>
    
    <el-table :data="tableData" border style="width: 100%; margin-top: -13.5px;" :header-cell-style="{background:' #f3f6fd',color:'#555'}">
      <el-table-column prop="id" label="ID" width="80">
      </el-table-column>
      <el-table-column prop="code" label="机构编码" width="150">
      </el-table-column>
      <el-table-column prop="name" label="机构名称" width="200">
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="100">
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 'Y' ? 'success' : 'danger'" disable-transitions>{{scope.row.status === 'Y' ? '正常' : '禁用'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注">
      </el-table-column>
      <el-table-column prop="operate" label="操作" width="300">
        <template slot-scope="scope">
          <el-button size="small" type="success" @click="editOrganization(scope.row)">编辑</el-button>
          <el-popconfirm
              :title="scope.row.status === 'Y' ? '确定禁用吗？' : '确定启用吗？'"
              @confirm="toggleStatus(scope.row)"
          >
            <el-button slot="reference" size="small" :type="scope.row.status === 'Y' ? 'warning' : 'info'" style="margin-left: 5px">{{scope.row.status === 'Y' ? '禁用' : '启用'}}</el-button>
          </el-popconfirm>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="deleteOrganization(scope.row)"
          >
            <el-button slot="reference" size="small" type="danger" style="margin-left: 5px">删除</el-button>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[2, 5, 10, 20]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
    </el-pagination>
    
    <!-- 编辑机构弹窗 -->
    <el-dialog
      title="编辑机构"
      :visible.sync="dialogVisible"
      width="500px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="机构编码">
          <el-input v-model="form.code" placeholder="请输入机构编码"></el-input>
        </el-form-item>
        <el-form-item label="机构名称">
          <el-input v-model="form.name" placeholder="请输入机构名称"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" placeholder="请输入排序"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="正常" value="Y"></el-option>
            <el-option label="禁用" value="N"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="请输入备注" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">确定</el-button>
      </span>
    </el-dialog>
    
    <!-- 新增机构弹窗 -->
    <el-dialog
      title="新增机构"
      :visible.sync="addDialogVisible"
      width="500px"
    >
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="机构编码">
          <el-input v-model="addForm.code" placeholder="请输入机构编码"></el-input>
        </el-form-item>
        <el-form-item label="机构名称">
          <el-input v-model="addForm.name" placeholder="请输入机构名称"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="addForm.sort" :min="0" placeholder="请输入排序"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="addForm.status" placeholder="请选择状态">
            <el-option label="正常" value="Y"></el-option>
            <el-option label="禁用" value="N"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="addForm.remark" placeholder="请输入备注" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAdd">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "OrganizationPage",
  data() {
    return {
      tableData: [],
      dialogVisible: false,
      addDialogVisible: false,
      code: '',
      name: '',
      status: '',
      pageSize: 10,
      pageNum: 1,
      total: 0,
      form: {
        id: '',
        code: '',
        name: '',
        sort: 0,
        status: 'Y',
        remark: ''
      },
      addForm: {
        code: '',
        name: '',
        sort: 0,
        status: 'Y',
        remark: ''
      }
    }
  },
  mounted() {
    console.log('[OrganizationPage] mounted');
    this.loadData()
  },
  beforeRouteEnter(to, from, next) {
    console.log('[OrganizationPage] beforeRouteEnter, to:', to.path);
    next();
  },
  methods: {
    loadData() {
      // 构建查询参数
      const params = {
        code: this.code,
        name: this.name,
        status: this.status,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      
      this.$axios.get(this.$httpUrl + '/organization/list', { params })
        .then(res => res.data)
        .then(res => {
          console.log('机构数据:', res)
          // 确保tableData始终是一个数组
          let organizationList = []
          let totalCount = 0
          if (res && typeof res === 'object') {
            if (Array.isArray(res)) {
              // 如果res是数组，直接使用
              organizationList = res
              totalCount = res.length
            } else if (res.data) {
              if (Array.isArray(res.data)) {
                // 如果res.data是数组，直接使用
                organizationList = res.data
                totalCount = res.total || res.data.length
              } else if (typeof res.data === 'object' && res.data.data && Array.isArray(res.data.data)) {
                // 如果res.data是对象且有data字段，使用res.data.data
                organizationList = res.data.data
                totalCount = res.data.total || res.data.data.length
              } else {
                console.error('res.data不是数组:', res.data)
              }
            } else if (res.value) {
              // 如果res是对象且有value字段，使用value字段
              if (Array.isArray(res.value)) {
                organizationList = res.value
                totalCount = res.value.length
              } else {
                console.error('res.value不是数组:', res.value)
              }
            } else {
              console.error('res不是数组且没有data或value字段:', res)
            }
          } else {
            console.error('res不是有效的对象:', res)
          }
          console.log('处理后机构数据:', organizationList)
          this.tableData = organizationList
          this.total = totalCount
        })
        .catch(error => {
          console.error('错误信息:', error)
          this.$message.error('获取数据失败：' + error.message)
        })
    },
    resetParam() {
      this.code = ''
      this.name = ''
      this.status = ''
      this.pageNum = 1
      this.loadData()
    },
    handleSizeChange(val) {
      console.log(`每页 ${val} 条`)
      this.pageNum = 1
      this.pageSize = val
      this.loadData()
    },
    handleCurrentChange(val) {
      console.log(`当前页: ${val}`)
      this.pageNum = val
      this.loadData()
    },
    editOrganization(organization) {
      this.form = {...organization}
      this.dialogVisible = true
    },
    saveEdit() {
      this.$axios.put(this.$httpUrl + '/organization/update', this.form)
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.$message.success('编辑成功')
            this.dialogVisible = false
            this.loadData()
          } else {
            this.$message.error('编辑失败')
          }
        })
        .catch(error => {
          console.error('错误信息:', error)
          this.$message.error('编辑失败：' + error.message)
        })
    },
    openAddDialog() {
      this.addForm = {
        code: '',
        name: '',
        sort: 0,
        status: 'Y',
        remark: ''
      }
      this.addDialogVisible = true
    },
    saveAdd() {
      this.$axios.post(this.$httpUrl + '/organization/save', this.addForm)
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.$message.success('新增成功')
            this.addDialogVisible = false
            this.loadData()
          } else {
            this.$message.error('新增失败')
          }
        })
        .catch(error => {
          console.error('错误信息:', error)
          this.$message.error('新增失败：' + error.message)
        })
    },
    deleteOrganization(organization) {
      this.$axios.delete(this.$httpUrl + '/organization/delete/' + organization.id)
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadData()
          } else {
            this.$message.error('删除失败')
          }
        })
        .catch(error => {
          console.error('错误信息:', error)
          this.$message.error('删除失败：' + error.message)
        })
    },
    toggleStatus(organization) {
      const newStatus = organization.status === 'Y' ? 'N' : 'Y'
      this.$axios.put(this.$httpUrl + '/organization/update', {
        id: organization.id,
        status: newStatus
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.$message.success('操作成功')
            this.loadData()
          } else {
            this.$message.error('操作失败')
          }
        })
        .catch(error => {
          console.error('错误信息:', error)
          this.$message.error('操作失败：' + error.message)
        })
    }
  }
}
</script>

<style scoped>

</style>