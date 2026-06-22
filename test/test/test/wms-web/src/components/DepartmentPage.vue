<template>
  <div style="padding: 0px;">
    <div style="margin-bottom: 20px; display: flex; align-items: center; justify-content: space-between;">
      <div style="display: flex; align-items: center;">
        <el-input v-model="code" placeholder="请输入部门编码" suffix-icon="el-icon-search" style="width: 200px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="name" placeholder="请输入部门名称" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="organization" placeholder="请输入所属机构" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="status" placeholder="请输入状态(正常/禁用)" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
        <el-button type="success" style="margin-left: 5px" @click="resetParam">重置</el-button>
      </div>
      <div>
        <el-button type="primary" @click="openAddDialog">新增部门</el-button>
        <el-button @click="loadData" style="margin-left: 5px;">刷新</el-button>
      </div>
    </div>
    
    <el-table :data="tableData" border style="width: 100%; margin-top: -13.5px;" :header-cell-style="{background:' #f3f6fd',color:'#555'}">
      <el-table-column prop="id" label="ID" width="80">
      </el-table-column>
      <el-table-column prop="code" label="部门编码" width="150">
      </el-table-column>
      <el-table-column prop="name" label="部门名称" width="200">
      </el-table-column>
      <el-table-column prop="organization" label="所属机构" width="200">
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
          <el-button size="small" type="success" @click="editDepartment(scope.row)">编辑</el-button>
          <el-popconfirm
              :title="scope.row.status === 'Y' ? '确定禁用吗？' : '确定启用吗？'"
              @confirm="toggleStatus(scope.row)"
          >
            <el-button slot="reference" size="small" :type="scope.row.status === 'Y' ? 'warning' : 'info'" style="margin-left: 5px">{{scope.row.status === 'Y' ? '禁用' : '启用'}}</el-button>
          </el-popconfirm>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="deleteDepartment(scope.row)"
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
    
    <!-- 编辑部门弹窗 -->
    <el-dialog
      title="编辑部门"
      :visible.sync="dialogVisible"
      width="500px"
    >
      <el-form ref="form" :model="form" label-width="80px">
        <el-form-item label="部门编码">
          <el-input v-model="form.code" placeholder="请输入部门编码"></el-input>
        </el-form-item>
        <el-form-item label="部门名称">
          <el-input v-model="form.name" placeholder="请输入部门名称"></el-input>
        </el-form-item>
        <el-form-item label="所属机构">
          <el-input v-model="form.organization" placeholder="请输入所属机构"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio label="Y">正常</el-radio>
            <el-radio label="N">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="form.remark" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="updateDepartment">确定</el-button>
      </span>
    </el-dialog>
    
    <!-- 新增部门弹窗 -->
    <el-dialog
      title="新增部门"
      :visible.sync="addDialogVisible"
      width="500px"
    >
      <el-form ref="addForm" :model="addForm" label-width="80px">
        <el-form-item label="部门编码">
          <el-input v-model="addForm.code" placeholder="请输入部门编码"></el-input>
        </el-form-item>
        <el-form-item label="部门名称">
          <el-input v-model="addForm.name" placeholder="请输入部门名称"></el-input>
        </el-form-item>
        <el-form-item label="所属机构">
          <el-input v-model="addForm.organization" placeholder="请输入所属机构"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="addForm.sort" :min="0" :max="9999"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="addForm.status">
            <el-radio label="Y">正常</el-radio>
            <el-radio label="N">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="addForm.remark" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveDepartment">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "DepartmentPage",
  data() {
    return {
      tableData: [],
      organizations: [],
      dialogVisible: false,
      addDialogVisible: false,
      code: '',
      name: '',
      organization: '',
      status: '',
      pageSize: 10,
      pageNum: 1,
      total: 0,
      form: {
        id: '',
        code: '',
        name: '',
        organization: '',
        sort: 0,
        status: 'Y',
        remark: ''
      },
      addForm: {
        code: '',
        name: '',
        organization: '',
        sort: 0,
        status: 'Y',
        remark: ''
      }
    }
  },
  mounted() {
    console.log('[DepartmentPage] mounted');
    this.loadData()
  },
  beforeRouteEnter(to, from, next) {
    console.log('[DepartmentPage] beforeRouteEnter, to:', to.path);
    next();
  },
  methods: {
    loadData() {
      // 构建查询参数
      const params = {
        code: this.code,
        name: this.name,
        organization: this.organization,
        status: this.status,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      
      this.$axios.get(this.$httpUrl + '/department/list', { params }).then(res => res.data).then(res => {
        console.log('部门数据:', res)
        // 确保tableData始终是一个数组
        let departmentList = []
        let totalCount = 0
        if (res && typeof res === 'object') {
          if (Array.isArray(res)) {
            // 如果res是数组，直接使用
            departmentList = res
            totalCount = res.length
          } else if (res.data) {
            if (Array.isArray(res.data)) {
              // 如果res.data是数组，直接使用
              departmentList = res.data
              totalCount = res.total || res.data.length
            } else if (typeof res.data === 'object' && res.data.data && Array.isArray(res.data.data)) {
              // 如果res.data是对象且有data字段，使用res.data.data
              departmentList = res.data.data
              totalCount = res.data.total || res.data.data.length
            } else {
              console.error('res.data不是数组:', res.data)
            }
          } else if (res.value) {
            // 如果res是对象且有value字段，使用value字段
            if (Array.isArray(res.value)) {
              departmentList = res.value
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
        
        console.log('处理后部门数据:', departmentList)
        this.tableData = departmentList
        this.total = totalCount
      })
    },
    resetParam() {
      this.code = ''
      this.name = ''
      this.organization = ''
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
    editDepartment(department) {
      this.form = {...department}
      this.dialogVisible = true
    },
    updateDepartment() {
      this.$axios.put(this.$httpUrl + '/department/update', this.form).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.dialogVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    openAddDialog() {
      this.addForm = {
        code: '',
        name: '',
        organization: '',
        sort: 0,
        status: 'Y',
        remark: ''
      }
      this.addDialogVisible = true
    },
    saveDepartment() {
      this.$axios.post(this.$httpUrl + '/department/save', this.addForm).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.addDialogVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    deleteDepartment(department) {
      this.$axios.delete(this.$httpUrl + '/department/delete/' + department.id).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    toggleStatus(department) {
      const newStatus = department.status === 'Y' ? 'N' : 'Y'
      const updatedDepartment = {...department, status: newStatus}
      this.$axios.put(this.$httpUrl + '/department/update', updatedDepartment).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    }
  }
}
</script>

<style>
</style>