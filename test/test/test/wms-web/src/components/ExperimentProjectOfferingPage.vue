<template>
  <div class="experiment-project-offering-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-select v-model="searchForm.taskId" placeholder="请选择教学任务" style="width: 150px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="task in taskList" :key="task.id" :label="'任务-' + task.id" :value="task.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.projectId" placeholder="请选择实验项目" style="width: 150px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="project in projectList" :key="project.id" :label="project.projectName" :value="project.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.isOffered" placeholder="是否开出" style="width: 120px; margin-left: 5px;">
        <el-option label="全部" value=""></el-option>
        <el-option label="已开出" :value="1"></el-option>
        <el-option label="未开出" :value="0"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增开出记录</el-button>
    </div>

    <div class="table-area" style="margin-top: 15px;">
      <el-table :data="offeringList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="taskName" label="教学任务" width="120"></el-table-column>
        <el-table-column prop="projectName" label="实验项目" width="150"></el-table-column>
        <el-table-column prop="weekRange" label="上课周次" width="100"></el-table-column>
        <el-table-column prop="weekDay" label="上课星期" width="80"></el-table-column>
        <el-table-column prop="section" label="上课节次" width="100"></el-table-column>
        <el-table-column prop="groupCount" label="实验组数" width="80"></el-table-column>
        <el-table-column prop="studentsPerGroup" label="每组人数" width="80"></el-table-column>
        <el-table-column prop="cycleCount" label="循环次数" width="80"></el-table-column>
        <el-table-column prop="experimentRequirement" label="实验要求" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.experimentRequirement === '必做' ? 'danger' : 'warning'" disable-transitions>
              {{ scope.row.experimentRequirement }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isOffered" label="是否开出" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.isOffered === 1 ? 'success' : 'danger'" disable-transitions>
              {{ scope.row.isOffered === 1 ? '已开出' : '未开出' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notOfferedReason" label="未开出原因" min-width="150"></el-table-column>
        <el-table-column prop="buildingName" label="楼房名称" width="120"></el-table-column>
        <el-table-column prop="roomNumber" label="房间号" width="100"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button size="small" type="success" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="deleteOffering(scope.row.id)">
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px" center>
      <el-form :model="currentOffering" label-width="120px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="教学任务">
              <el-select v-model="currentOffering.taskId" placeholder="请选择教学任务" style="width: 100%;">
                <el-option v-for="task in taskList" :key="task.id" :label="'任务-' + task.id" :value="task.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实验项目">
              <el-select v-model="currentOffering.projectId" placeholder="请选择实验项目" style="width: 100%;">
                <el-option v-for="project in projectList" :key="project.id" :label="project.projectName" :value="project.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="上课周次">
              <el-input v-model="currentOffering.weekRange" placeholder="如：1-8"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="上课星期">
              <el-select v-model="currentOffering.weekDay" placeholder="请选择" style="width: 100%;">
                <el-option label="周一" value="周一"></el-option>
                <el-option label="周二" value="周二"></el-option>
                <el-option label="周三" value="周三"></el-option>
                <el-option label="周四" value="周四"></el-option>
                <el-option label="周五" value="周五"></el-option>
                <el-option label="周六" value="周六"></el-option>
                <el-option label="周日" value="周日"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="上课节次">
              <el-input v-model="currentOffering.section" placeholder="如：1-2节"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="实验组数">
              <el-input-number v-model="currentOffering.groupCount" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="每组人数">
              <el-input-number v-model="currentOffering.studentsPerGroup" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="循环次数">
              <el-input-number v-model="currentOffering.cycleCount" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="实验要求">
              <el-select v-model="currentOffering.experimentRequirement" placeholder="请选择" style="width: 100%;">
                <el-option label="必做" value="必做"></el-option>
                <el-option label="选做" value="选做"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否开出">
              <el-select v-model="currentOffering.isOffered" style="width: 100%;">
                <el-option label="已开出" :value="1"></el-option>
                <el-option label="未开出" :value="0"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="未能开出原因" v-if="currentOffering.isOffered === 0">
              <el-input type="textarea" v-model="currentOffering.notOfferedReason" placeholder="请输入未能开出原因"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="楼房名称">
              <el-select v-model="currentOffering.buildingId" placeholder="请选择楼房（排课后确定）" style="width: 100%;">
                <el-option label="暂未安排" :value="null"></el-option>
                <el-option v-for="building in buildingList" :key="building.id" :label="building.buildingName" :value="building.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间号">
              <el-select v-model="currentOffering.roomId" placeholder="请选择房间（排课后确定）" style="width: 100%;">
                <el-option label="暂未安排" :value="null"></el-option>
                <el-option v-for="room in roomList" :key="room.id" :label="room.roomNumber" :value="room.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveOffering">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ExperimentProjectOfferingPage',
  data() {
    return {
      searchForm: {
        taskId: '',
        projectId: '',
        isOffered: ''
      },
      offeringList: [],
      taskList: [],
      projectList: [],
      buildingList: [],
      roomList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '',
      currentOffering: {
        id: null,
        taskId: null,
        projectId: null,
        weekRange: '',
        weekDay: '',
        section: '',
        groupCount: 1,
        studentsPerGroup: 1,
        cycleCount: 1,
        experimentRequirement: '必做',
        isOffered: 1,
        notOfferedReason: '',
        buildingId: null,
        roomId: null
      }
    }
  },
  mounted() {
    this.loadTaskList()
    this.loadProjectList()
    this.loadBuildingList()
    this.loadRoomList()
    this.loadData()
  },
  methods: {
    loadTaskList() {
      this.$axios.get(this.$httpUrl + '/experimentTask/list').then(res => {
        let taskList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            taskList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              taskList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              taskList = res.data.data.data
            }
          }
        }
        this.taskList = taskList
      })
    },
    loadProjectList() {
      this.$axios.get(this.$httpUrl + '/experimentProject/list').then(res => {
        let projectList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            projectList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              projectList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              projectList = res.data.data.data
            }
          }
        }
        this.projectList = projectList
      })
    },
    loadBuildingList() {
      this.$axios.get(this.$httpUrl + '/building/list').then(res => {
        let buildingList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            buildingList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              buildingList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              buildingList = res.data.data.data
            }
          }
        }
        this.buildingList = buildingList
      })
    },
    loadRoomList() {
      this.$axios.get(this.$httpUrl + '/room/list').then(res => {
        let roomList = []
        if (res.data) {
          if (Array.isArray(res.data)) {
            roomList = res.data
          } else if (res.data.code === 200) {
            if (Array.isArray(res.data.data)) {
              roomList = res.data.data
            } else if (res.data.data && Array.isArray(res.data.data.data)) {
              roomList = res.data.data.data
            }
          }
        }
        this.roomList = roomList
      })
    },
    loadData() {
      const params = {
        pageNum: this.currentPage,
        pageSize: this.pageSize
      }
      if (this.searchForm.taskId) {
        params.taskId = this.searchForm.taskId
      }
      if (this.searchForm.projectId) {
        params.projectId = this.searchForm.projectId
      }
      if (this.searchForm.isOffered !== '') {
        params.isOffered = this.searchForm.isOffered
      }
      
      this.$axios.get(this.$httpUrl + '/experimentProjectOffering/list', { params }).then(res => {
        if (res.data.code === 200) {
          this.offeringList = res.data.data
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
        taskId: '',
        projectId: '',
        isOffered: ''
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
      this.dialogTitle = '新增实验项目开出记录'
      this.currentOffering = {
        id: null,
        taskId: null,
        projectId: null,
        weekRange: '',
        weekDay: '',
        section: '',
        groupCount: 1,
        studentsPerGroup: 1,
        cycleCount: 1,
        experimentRequirement: '必做',
        isOffered: 1,
        notOfferedReason: '',
        buildingId: null,
        roomId: null
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑实验项目开出记录'
      this.currentOffering = { ...row }
      this.dialogVisible = true
    },
    saveOffering() {
      if (!this.currentOffering.taskId) {
        this.$message.error('请选择教学任务')
        return
      }
      if (!this.currentOffering.projectId) {
        this.$message.error('请选择实验项目')
        return
      }
      
      if (this.currentOffering.id) {
        this.$axios.post(this.$httpUrl + '/experimentProjectOffering/update', this.currentOffering).then(res => {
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
        this.$axios.post(this.$httpUrl + '/experimentProjectOffering/add', this.currentOffering).then(res => {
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
    deleteOffering(id) {
      this.$axios.post(this.$httpUrl + '/experimentProjectOffering/delete/' + id).then(res => {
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
.experiment-project-offering-page {
  padding: 20px;
}
</style>
