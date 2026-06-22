<template>
  <div class="training-plan-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-select v-model="searchForm.courseId" placeholder="请选择课程" style="width: 150px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="course in courseList" :key="course.id" :label="course.courseCode + ' - ' + course.courseName" :value="course.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.organizationType" placeholder="请选择组织方式" style="width: 150px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option label="校内集中" value="校内集中"></el-option>
        <el-option label="校内分散" value="校内分散"></el-option>
        <el-option label="校外集中" value="校外集中"></el-option>
        <el-option label="校外分散" value="校外分散"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增实训计划</el-button>
    </div>

    <div class="table-area" style="margin-top: 15px;">
      <el-table :data="planList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="courseCode" label="课程编号" width="120"></el-table-column>
        <el-table-column prop="courseName" label="课程名称" width="150"></el-table-column>
        <el-table-column prop="organizationType" label="组织方式" width="120"></el-table-column>
        <el-table-column prop="location" label="实训地点" width="150"></el-table-column>
        <el-table-column prop="purposeRequirements" label="目的和要求" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="contentSchedule" label="教学内容及进度" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="trainingMethod" label="实训方式" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="assessmentMethod" label="考核方式" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="qualityMeasures" label="质量保障措施" width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="labCenterOpinion" label="实验中心意见" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="departmentOpinion" label="院系意见" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="approvalStatus" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.approvalStatus)" disable-transitions>
              {{ getStatusText(scope.row.approvalStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="150"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button size="small" type="success" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="deletePlan(scope.row.id)">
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
        <el-form :model="currentPlan" label-width="140px" class="form-container">
          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="12">
              <el-form-item label="课程编号">
                <el-select v-model="currentPlan.courseId" placeholder="请选择课程" style="width: 100%;">
                  <el-option v-for="course in courseList" :key="course.id" :label="course.courseCode + ' - ' + course.courseName" :value="course.id"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="实训教学组织方式">
                <el-select v-model="currentPlan.organizationType" placeholder="请选择组织方式" style="width: 100%;">
                  <el-option label="校内集中" value="校内集中"></el-option>
                  <el-option label="校内分散" value="校内分散"></el-option>
                  <el-option label="校外集中" value="校外集中"></el-option>
                  <el-option label="校外分散" value="校外分散"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="24">
              <el-form-item label="实训教学地点">
                <el-input v-model="currentPlan.location" placeholder="请输入实训教学地点" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="24">
              <el-form-item label="实训教学目的和要求">
                <el-input type="textarea" v-model="currentPlan.purposeRequirements" placeholder="请输入实训教学目的和要求" :rows="3" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="24">
              <el-form-item label="教学内容及进度安排">
                <el-input type="textarea" v-model="currentPlan.contentSchedule" placeholder="请输入教学内容及进度安排" :rows="3" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="24">
              <el-form-item label="实训方式（含循环分组情况）">
                <el-input type="textarea" v-model="currentPlan.trainingMethod" placeholder="请输入实训方式（含循环分组情况）" :rows="3" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="24">
              <el-form-item label="课程考核方式">
                <el-input type="textarea" v-model="currentPlan.assessmentMethod" placeholder="请输入课程考核方式" :rows="3" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20" style="margin-bottom: 15px;">
            <el-col :span="24">
              <el-form-item label="实训教学质量保障措施">
                <el-input type="textarea" v-model="currentPlan.qualityMeasures" placeholder="请输入实训教学质量保障措施" :rows="3" style="width: 100%;"></el-input>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="savePlan">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'TrainingPlanPage',
  data() {
    return {
      searchForm: {
        courseId: '',
        organizationType: ''
      },
      planList: [],
      courseList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '新增实训教学计划',
      currentPlan: {
        id: null,
        courseId: null,
        organizationType: '',
        location: '',
        purposeRequirements: '',
        contentSchedule: '',
        trainingMethod: '',
        assessmentMethod: '',
        qualityMeasures: '',
        labCenterOpinion: '',
        departmentOpinion: '',
        approvalStatus: 'pending',
        status: 1
      }
    }
  },
  mounted() {
    this.loadData()
    this.loadCourseList()
  },
  methods: {
    loadData() {
      this.$axios.get(this.$httpUrl + '/trainingPlan/list', {
        params: {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          courseId: this.searchForm.courseId,
          organizationType: this.searchForm.organizationType
        }
      }).then(res => {
        if (res.data.code === 200) {
          this.planList = res.data.data
          this.total = res.data.total
        } else {
          this.$message.error(res.data.msg || '获取列表失败')
        }
      }).catch(err => {
        console.error('获取列表失败:', err)
        this.$message.error('获取列表失败')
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
    openAddDialog() {
      this.dialogTitle = '新增实训教学计划'
      this.currentPlan = {
        id: null,
        courseId: null,
        organizationType: '',
        location: '',
        purposeRequirements: '',
        contentSchedule: '',
        trainingMethod: '',
        assessmentMethod: '',
        qualityMeasures: '',
        labCenterOpinion: '',
        departmentOpinion: '',
        approvalStatus: 'pending',
        status: 1
      }
      this.dialogVisible = true
    },
    getStatusType(status) {
      switch (status) {
        case 'approved': return 'success'
        case 'rejected': return 'danger'
        default: return 'info'
      }
    },
    getStatusText(status) {
      switch (status) {
        case 'approved': return '已通过'
        case 'rejected': return '未通过'
        default: return '待审核'
      }
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑实训教学计划'
      this.currentPlan = {
        id: row.id,
        courseId: row.courseId,
        organizationType: row.organizationType,
        location: row.location,
        purposeRequirements: row.purposeRequirements,
        contentSchedule: row.contentSchedule,
        trainingMethod: row.trainingMethod,
        assessmentMethod: row.assessmentMethod,
        qualityMeasures: row.qualityMeasures,
        labCenterOpinion: row.labCenterOpinion,
        departmentOpinion: row.departmentOpinion,
        approvalStatus: row.approvalStatus,
        status: row.status
      }
      this.dialogVisible = true
    },
    savePlan() {
      if (!this.currentPlan.courseId) {
        this.$message.warning('请选择课程')
        return
      }
      if (!this.currentPlan.organizationType) {
        this.$message.warning('请选择实训教学组织方式')
        return
      }
      
      if (this.currentPlan.id) {
        this.$axios.post(this.$httpUrl + '/trainingPlan/update', this.currentPlan).then(res => {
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
        this.$axios.post(this.$httpUrl + '/trainingPlan/add', this.currentPlan).then(res => {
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
    deletePlan(id) {
      this.$axios.post(this.$httpUrl + '/trainingPlan/delete/' + id).then(res => {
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
    },
    resetSearch() {
      this.searchForm = {
        courseId: '',
        organizationType: ''
      }
      this.currentPage = 1
      this.loadData()
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.currentPage = 1
      this.loadData()
    },
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadData()
    }
  }
}
</script>

<style scoped>
.training-plan-page {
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
