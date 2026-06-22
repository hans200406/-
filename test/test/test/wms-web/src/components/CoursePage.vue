<template>
  <div style="padding: 0px;">
    <div style="margin-bottom: 20px; display: flex; align-items: center; justify-content: space-between;">
      <div style="display: flex; align-items: center;">
        <el-input v-model="courseCode" placeholder="请输入课程编码" suffix-icon="el-icon-search" style="width: 200px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="courseName" placeholder="请输入课程名称" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="nature" placeholder="请输入修读性质" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="semester" placeholder="请输入开课学期" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="status" placeholder="请输入状态(正常/禁用)" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
        <el-button type="success" style="margin-left: 5px" @click="resetParam">重置</el-button>
      </div>
      <div>
        <el-button type="primary" @click="openAddDialog">新增课程</el-button>
        <el-button @click="loadData" style="margin-left: 5px;">刷新</el-button>
      </div>
    </div>
    
    <el-table :data="tableData" border style="width: 100%; margin-top: -13.5px;" :header-cell-style="{background:' #f3f6fd',color:'#555'}">
      <el-table-column prop="id" label="ID" width="80">
      </el-table-column>
      <el-table-column prop="courseCode" label="课程编码" width="150">
      </el-table-column>
      <el-table-column prop="courseName" label="课程名称" width="200">
      </el-table-column>
      <el-table-column prop="nature" label="修读性质" width="120">
      </el-table-column>
      <el-table-column prop="credit" label="学分" width="80">
      </el-table-column>
      <el-table-column prop="totalHours" label="总学时" width="100">
      </el-table-column>
      <el-table-column prop="lectureHours" label="讲授" width="80">
      </el-table-column>
      <el-table-column prop="practiceHours" label="实践" width="80">
      </el-table-column>
      <el-table-column prop="experimentHours" label="实验" width="80">
      </el-table-column>
      <el-table-column prop="networkHours" label="网络" width="80">
      </el-table-column>
      <el-table-column prop="semester" label="开课学期" width="80">
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status === 'Y'" type="success">正常</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operate" label="操作">
        <template slot-scope="scope">
          <el-button size="small" type="success" @click="editCourse(scope.row)">编辑</el-button>
          <el-button size="small" type="primary" @click="toggleStatus(scope.row)">{{ scope.row.status === 'Y' ? '禁用' : '启用' }}</el-button>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="deleteCourse(scope.row)"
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
    
    <!-- 编辑课程弹窗 -->
    <el-dialog
      title="编辑课程"
      :visible.sync="dialogVisible"
      width="600px"
    >
      <el-form ref="form" :model="form" label-width="80px">
        <el-form-item label="课程编码">
          <el-input v-model="form.courseCode" placeholder="请输入课程编码"></el-input>
        </el-form-item>
        <el-form-item label="课程名称">
          <el-input v-model="form.courseName" placeholder="请输入课程名称"></el-input>
        </el-form-item>
        <el-form-item label="修读性质">
          <el-input v-model="form.nature" placeholder="请输入修读性质"></el-input>
        </el-form-item>
        <el-form-item label="学分">
          <el-input v-model="form.credit" type="number" step="0.5" placeholder="请输入学分"></el-input>
        </el-form-item>
        <el-form-item label="总学时">
          <el-input v-model="form.totalHours" type="number" placeholder="请输入总学时"></el-input>
        </el-form-item>
        <el-form-item label="讲授">
          <el-input v-model="form.lectureHours" type="number" placeholder="请输入讲授学时"></el-input>
        </el-form-item>
        <el-form-item label="实践">
          <el-input v-model="form.practiceHours" type="number" placeholder="请输入实践学时"></el-input>
        </el-form-item>
        <el-form-item label="实验">
          <el-input v-model="form.experimentHours" type="number" placeholder="请输入实验学时"></el-input>
        </el-form-item>
        <el-form-item label="网络">
          <el-input v-model="form.networkHours" type="number" placeholder="请输入网络学时"></el-input>
        </el-form-item>
        <el-form-item label="开课学期">
          <el-input v-model="form.semester" placeholder="请输入开课学期"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="updateCourse">确定</el-button>
      </span>
    </el-dialog>
    
    <!-- 新增课程弹窗 -->
    <el-dialog
      title="新增课程"
      :visible.sync="addDialogVisible"
      width="600px"
    >
      <el-form ref="addForm" :model="addForm" label-width="80px">
        <el-form-item label="课程编码">
          <el-input v-model="addForm.courseCode" placeholder="请输入课程编码"></el-input>
        </el-form-item>
        <el-form-item label="课程名称">
          <el-input v-model="addForm.courseName" placeholder="请输入课程名称"></el-input>
        </el-form-item>
        <el-form-item label="修读性质">
          <el-input v-model="addForm.nature" placeholder="请输入修读性质"></el-input>
        </el-form-item>
        <el-form-item label="学分">
          <el-input v-model="addForm.credit" type="number" step="0.5" placeholder="请输入学分"></el-input>
        </el-form-item>
        <el-form-item label="总学时">
          <el-input v-model="addForm.totalHours" type="number" placeholder="请输入总学时"></el-input>
        </el-form-item>
        <el-form-item label="讲授">
          <el-input v-model="addForm.lectureHours" type="number" placeholder="请输入讲授学时"></el-input>
        </el-form-item>
        <el-form-item label="实践">
          <el-input v-model="addForm.practiceHours" type="number" placeholder="请输入实践学时"></el-input>
        </el-form-item>
        <el-form-item label="实验">
          <el-input v-model="addForm.experimentHours" type="number" placeholder="请输入实验学时"></el-input>
        </el-form-item>
        <el-form-item label="网络">
          <el-input v-model="addForm.networkHours" type="number" placeholder="请输入网络学时"></el-input>
        </el-form-item>
        <el-form-item label="开课学期">
          <el-input v-model="addForm.semester" placeholder="请输入开课学期"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCourse">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "CoursePage",
  data() {
    return {
      tableData: [],
      dialogVisible: false,
      addDialogVisible: false,
      courseCode: '',
      courseName: '',
      nature: '',
      semester: '',
      status: '',
      pageSize: 10,
      pageNum: 1,
      total: 0,
      form: {
        id: '',
        courseCode: '',
        courseName: '',
        nature: '',
        credit: '',
        totalHours: '',
        lectureHours: '',
        practiceHours: '',
        experimentHours: '',
        networkHours: '',
        semester: '',
        status: ''
      },
      addForm: {
        courseCode: '',
        courseName: '',
        nature: '',
        credit: '',
        totalHours: '',
        lectureHours: '',
        practiceHours: '',
        experimentHours: '',
        networkHours: '',
        semester: '',
        status: 'Y'
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      // 构建查询参数
      const params = {
        courseCode: this.courseCode,
        courseName: this.courseName,
        nature: this.nature,
        semester: this.semester,
        status: this.status,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      
      this.$axios.get(this.$httpUrl + '/course/list', { params }).then(res => res.data).then(res => {
        console.log('课程数据:', res)
        // 确保tableData始终是一个数组
        let courseList = []
        let totalCount = 0
        if (res && typeof res === 'object') {
          if (Array.isArray(res)) {
            // 如果res是数组，直接使用
            courseList = res
            totalCount = res.length
          } else if (res.data) {
            if (Array.isArray(res.data)) {
              // 如果res.data是数组，直接使用
              courseList = res.data
              totalCount = res.total || res.data.length
            } else if (typeof res.data === 'object' && res.data.data && Array.isArray(res.data.data)) {
              // 如果res.data是对象且有data字段，使用res.data.data
              courseList = res.data.data
              totalCount = res.data.total || res.data.data.length
            } else {
              console.error('res.data不是数组:', res.data)
            }
          } else if (res.value) {
            // 如果res是对象且有value字段，使用value字段
            if (Array.isArray(res.value)) {
              courseList = res.value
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
        
        console.log('处理后课程数据:', courseList)
        this.tableData = courseList
        this.total = totalCount
      })
    },
    resetParam() {
      this.courseCode = ''
      this.courseName = ''
      this.nature = ''
      this.semester = ''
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
    editCourse(course) {
      this.form = {...course}
      this.dialogVisible = true
    },
    updateCourse() {
      this.$axios.put(this.$httpUrl + '/course/update', this.form).then(res => res.data).then(res => {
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
        courseCode: '',
        courseName: '',
        nature: '',
        credit: '',
        totalHours: '',
        lectureHours: '',
        practiceHours: '',
        experimentHours: '',
        networkHours: '',
        semester: '',
        status: 'Y'
      }
      this.addDialogVisible = true
    },
    saveCourse() {
      this.$axios.post(this.$httpUrl + '/course/save', this.addForm).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.addDialogVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    deleteCourse(course) {
      this.$axios.delete(this.$httpUrl + '/course/delete/' + course.id).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    toggleStatus(course) {
      this.$axios.put(this.$httpUrl + '/course/status/' + course.id).then(res => res.data).then(res => {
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