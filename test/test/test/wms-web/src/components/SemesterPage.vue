<template>
  <div style="padding: 0px;">
    <div style="margin-bottom: 20px; display: flex; align-items: center; justify-content: space-between;">
      <div style="display: flex; align-items: center;">
        <el-input v-model="semesterCode" placeholder="请输入学期编码" suffix-icon="el-icon-search" style="width: 200px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="semesterName" placeholder="请输入学期名称" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="academicYear" placeholder="请输入学年" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="status" placeholder="请输入状态(正常/禁用)" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
        <el-button type="success" style="margin-left: 5px" @click="resetParam">重置</el-button>
      </div>
      <div>
        <el-button type="primary" @click="openAddDialog">新增学期</el-button>
        <el-button @click="loadData" style="margin-left: 5px;">刷新</el-button>
      </div>
    </div>
    
    <el-table :data="tableData" border style="width: 100%; margin-top: -13.5px;" :header-cell-style="{background:' #f3f6fd',color:'#555'}">
      <el-table-column prop="id" label="ID" width="80">
      </el-table-column>
      <el-table-column prop="semesterCode" label="学期编码" width="150">
      </el-table-column>
      <el-table-column prop="semesterName" label="学期名称" width="200">
      </el-table-column>
      <el-table-column prop="academicYear" label="学年" width="120">
      </el-table-column>
      <el-table-column prop="semesterOrder" label="学期序号" width="80">
      </el-table-column>
      <el-table-column prop="startDate" label="开始日期" width="150">
        <template slot-scope="scope">
          {{ scope.row.startDate | formatDate }}
        </template>
      </el-table-column>
      <el-table-column prop="endDate" label="结束日期" width="150">
        <template slot-scope="scope">
          {{ scope.row.endDate | formatDate }}
        </template>
      </el-table-column>
      <el-table-column prop="totalWeeks" label="总周数" width="80">
      </el-table-column>
      <el-table-column prop="currentSemester" label="当前学期" width="80">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.currentSemester === 'Y'" type="success">是</el-tag>
          <el-tag v-else type="info">否</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status === 'Y'" type="success">正常</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operate" label="操作">
        <template slot-scope="scope">
          <el-button size="small" type="success" @click="editSemester(scope.row)">编辑</el-button>
          <el-button size="small" type="primary" @click="toggleStatus(scope.row)">{{ scope.row.status === 'Y' ? '禁用' : '启用' }}</el-button>
          <el-button size="small" type="warning" @click="setCurrent(scope.row)" v-if="scope.row.currentSemester !== 'Y'">设为当前</el-button>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="deleteSemester(scope.row)"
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
    
    <!-- 编辑学期弹窗 -->
    <el-dialog
      title="编辑学期"
      :visible.sync="dialogVisible"
      width="600px"
    >
      <el-form ref="form" :model="form" label-width="80px">
        <el-form-item label="学期编码">
          <el-input v-model="form.semesterCode" placeholder="请输入学期编码"></el-input>
        </el-form-item>
        <el-form-item label="学期名称">
          <el-input v-model="form.semesterName" placeholder="请输入学期名称"></el-input>
        </el-form-item>
        <el-form-item label="学年">
          <el-input v-model="form.academicYear" placeholder="请输入学年"></el-input>
        </el-form-item>
        <el-form-item label="学期序号">
          <el-input v-model="form.semesterOrder" type="number" placeholder="请输入学期序号"></el-input>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="form.startDate" type="date" placeholder="请选择开始日期" style="width: 100%"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="form.endDate" type="date" placeholder="请选择结束日期" style="width: 100%"></el-date-picker>
        </el-form-item>
        <el-form-item label="总周数">
          <el-input v-model="form.totalWeeks" type="number" placeholder="请输入总周数"></el-input>
        </el-form-item>
        <el-form-item label="当前学期">
          <el-radio-group v-model="form.currentSemester">
            <el-radio label="Y">是</el-radio>
            <el-radio label="N">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="updateSemester">确定</el-button>
      </span>
    </el-dialog>
    
    <!-- 新增学期弹窗 -->
    <el-dialog
      title="新增学期"
      :visible.sync="addDialogVisible"
      width="600px"
    >
      <el-form ref="addForm" :model="addForm" label-width="80px">
        <el-form-item label="学期编码">
          <el-input v-model="addForm.semesterCode" placeholder="请输入学期编码"></el-input>
        </el-form-item>
        <el-form-item label="学期名称">
          <el-input v-model="addForm.semesterName" placeholder="请输入学期名称"></el-input>
        </el-form-item>
        <el-form-item label="学年">
          <el-input v-model="addForm.academicYear" placeholder="请输入学年"></el-input>
        </el-form-item>
        <el-form-item label="学期序号">
          <el-input v-model="addForm.semesterOrder" type="number" placeholder="请输入学期序号"></el-input>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="addForm.startDate" type="date" placeholder="请选择开始日期" style="width: 100%"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="addForm.endDate" type="date" placeholder="请选择结束日期" style="width: 100%"></el-date-picker>
        </el-form-item>
        <el-form-item label="总周数">
          <el-input v-model="addForm.totalWeeks" type="number" placeholder="请输入总周数"></el-input>
        </el-form-item>
        <el-form-item label="当前学期">
          <el-radio-group v-model="addForm.currentSemester">
            <el-radio label="Y">是</el-radio>
            <el-radio label="N">否</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSemester">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "SemesterPage",
  data() {
    return {
      tableData: [],
      dialogVisible: false,
      addDialogVisible: false,
      semesterCode: '',
      semesterName: '',
      academicYear: '',
      status: '',
      pageSize: 10,
      pageNum: 1,
      total: 0,
      form: {
        id: '',
        semesterCode: '',
        semesterName: '',
        academicYear: '',
        semesterOrder: '',
        startDate: '',
        endDate: '',
        totalWeeks: '',
        currentSemester: 'N',
        status: 'Y'
      },
      addForm: {
        semesterCode: '',
        semesterName: '',
        academicYear: '',
        semesterOrder: '',
        startDate: '',
        endDate: '',
        totalWeeks: '',
        currentSemester: 'N',
        status: 'Y'
      }
    }
  },
  mounted() {
    this.loadData()
  },
  filters: {
    formatDate: function(date) {
      if (!date) return ''
      const d = new Date(date)
      const year = d.getFullYear()
      const month = (d.getMonth() + 1).toString().padStart(2, '0')
      const day = d.getDate().toString().padStart(2, '0')
      return `${year}-${month}-${day}`
    }
  },
  methods: {
    loadData() {
      // 构建查询参数
      const params = {
        semesterCode: this.semesterCode,
        semesterName: this.semesterName,
        academicYear: this.academicYear,
        status: this.status,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      
      this.$axios.get(this.$httpUrl + '/semester/list', { params }).then(res => res.data).then(res => {
        console.log('学期数据:', res)
        // 确保tableData始终是一个数组
        let semesterList = []
        let totalCount = 0
        if (res && typeof res === 'object') {
          if (Array.isArray(res)) {
            // 如果res是数组，直接使用
            semesterList = res
            totalCount = res.length
          } else if (res.data) {
            if (Array.isArray(res.data)) {
              // 如果res.data是数组，直接使用
              semesterList = res.data
              totalCount = res.total || res.data.length
            } else if (typeof res.data === 'object' && res.data.data && Array.isArray(res.data.data)) {
              // 如果res.data是对象且有data字段，使用res.data.data
              semesterList = res.data.data
              totalCount = res.data.total || res.data.data.length
            } else {
              console.error('res.data不是数组:', res.data)
            }
          } else if (res.value) {
            // 如果res是对象且有value字段，使用value字段
            if (Array.isArray(res.value)) {
              semesterList = res.value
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
        
        console.log('处理后学期数据:', semesterList)
        this.tableData = semesterList
        this.total = totalCount
      })
    },
    resetParam() {
      this.semesterCode = ''
      this.semesterName = ''
      this.academicYear = ''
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
    editSemester(semester) {
      this.form = {...semester}
      // 处理日期格式
      if (semester.startDate) {
        this.form.startDate = new Date(semester.startDate)
      }
      if (semester.endDate) {
        this.form.endDate = new Date(semester.endDate)
      }
      this.dialogVisible = true
    },
    updateSemester() {
      this.$axios.put(this.$httpUrl + '/semester/update', this.form).then(res => res.data).then(res => {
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
        semesterCode: '',
        semesterName: '',
        academicYear: '',
        semesterOrder: '',
        startDate: '',
        endDate: '',
        totalWeeks: '',
        currentSemester: 'N',
        status: 'Y'
      }
      this.addDialogVisible = true
    },
    saveSemester() {
      this.$axios.post(this.$httpUrl + '/semester/save', this.addForm).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.addDialogVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    deleteSemester(semester) {
      this.$axios.delete(this.$httpUrl + '/semester/delete/' + semester.id).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    toggleStatus(semester) {
      this.$axios.put(this.$httpUrl + '/semester/status/' + semester.id).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    setCurrent(semester) {
      this.$axios.put(this.$httpUrl + '/semester/setCurrent/' + semester.id).then(res => res.data).then(res => {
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