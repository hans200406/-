<template>
  <div class="room-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-input v-model="searchForm.roomName" placeholder="请输入房间名称" suffix-icon="el-icon-search" style="width: 200px;"
                @keyup.enter.native="loadData"></el-input>
      <el-select v-model="searchForm.buildingId" placeholder="请选择楼宇" style="margin-left: 5px">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="building in buildingList" :key="building.id" :label="building.buildingName" :value="building.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.floor" placeholder="请选择楼层" style="margin-left: 5px">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="num in 20" :key="num" :label="num + '楼'" :value="num"></el-option>
      </el-select>
      <el-select v-model="searchForm.available" placeholder="请选择可用状态" style="margin-left: 5px">
        <el-option label="全部" value=""></el-option>
        <el-option label="可用" value="1"></el-option>
        <el-option label="使用中" value="2"></el-option>
        <el-option label="不可用" value="0"></el-option>
      </el-select>
      <el-select v-model="searchForm.status" placeholder="请选择状态" style="margin-left: 5px">
        <el-option label="全部" value=""></el-option>
        <el-option label="启用" value="1"></el-option>
        <el-option label="禁用" value="0"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增房间</el-button>
    </div>

    <div class="table-area" style="margin-top: -15px; margin-left: -13px;">
      <el-table :data="roomList" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="roomCode" label="房间编码" width="120"></el-table-column>
        <el-table-column prop="roomName" label="房间名称" width="120"></el-table-column>
        <el-table-column prop="roomNumber" label="房间号" width="100"></el-table-column>
        <el-table-column prop="buildingName" label="所属楼宇" width="150"></el-table-column>
        <el-table-column prop="floor" label="楼层" width="80"></el-table-column>
        <el-table-column prop="type" label="类型" width="120"></el-table-column>
        <el-table-column prop="seatCount" label="座位数" width="80"></el-table-column>
        <el-table-column label="面积(平方米)" width="120">
          <template slot-scope="scope">
            {{ formatArea(scope.row.area) }}
          </template>
        </el-table-column>
        <el-table-column prop="available" label="可用" width="100">
          <template slot-scope="scope">
            <el-tag :type="getAvailableTagType(scope.row.available)" disable-transitions>
              {{ getAvailableText(scope.row.available) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" disable-transitions>
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button size="small" type="success" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-popconfirm
                :title="scope.row.status === 1 ? '确定禁用吗？' : '确定启用吗？'"
                @confirm="changeStatus(scope.row.id)"
            >
              <el-button slot="reference" size="small" :type="scope.row.status === 1 ? 'warning' : 'info'" style="margin-left: 5px">{{scope.row.status === 1 ? '禁用' : '启用'}}</el-button>
            </el-popconfirm>
            <el-popconfirm
                :title="getAvailableToggleMessage(scope.row.available)"
                @confirm="changeAvailable(scope.row.id)"
            >
              <el-button slot="reference" size="small" :type="getAvailableToggleButtonType(scope.row.available)" style="margin-left: 5px">{{ getAvailableToggleText(scope.row.available) }}</el-button>
            </el-popconfirm>
            <el-popconfirm
                title="确定删除吗？"
                @confirm="deleteRoom(scope.row.id)"
            >
              <el-button slot="reference" size="small" type="danger" style="margin-left: 5px">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-area" style="margin-top: -15px; margin-left: -13px;">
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px" center>
      <el-form :model="currentRoom" label-width="100px">
        <el-form-item label="房间编码">
          <el-col :span="20">
            <el-input v-model="currentRoom.roomCode" placeholder="请输入房间编码"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="房间名称">
          <el-col :span="20">
            <el-input v-model="currentRoom.roomName" placeholder="请输入房间名称"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="房间号">
          <el-col :span="20">
            <el-input v-model="currentRoom.roomNumber" placeholder="请输入房间号"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="所属楼宇">
          <el-col :span="20">
            <el-select v-model="currentRoom.buildingId" placeholder="请选择楼宇" style="width: 100%">
              <el-option v-for="building in buildingList" :key="building.id" :label="building.buildingName" :value="building.id"></el-option>
            </el-select>
          </el-col>
        </el-form-item>
        <el-form-item label="楼层">
          <el-col :span="20">
            <el-input type="number" v-model="currentRoom.floor" placeholder="请输入楼层"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="类型">
          <el-col :span="20">
            <el-input v-model="currentRoom.type" placeholder="请输入类型"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="座位数">
          <el-col :span="20">
            <el-input type="number" v-model="currentRoom.seatCount" placeholder="请输入座位数"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="长度(米)">
          <el-col :span="20">
            <el-input type="number" step="0.1" v-model="currentRoom.length" placeholder="请输入长度"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="宽度(米)">
          <el-col :span="20">
            <el-input type="number" step="0.1" v-model="currentRoom.width" placeholder="请输入宽度"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="可用">
          <el-col :span="20">
            <el-select v-model="currentRoom.available" placeholder="请选择可用状态" style="width: 100%;">
              <el-option label="可用" :value="1"></el-option>
              <el-option label="使用中" :value="2"></el-option>
              <el-option label="不可用" :value="0"></el-option>
            </el-select>
          </el-col>
        </el-form-item>
        <el-form-item label="状态">
          <el-col :span="20">
            <el-switch v-model="currentRoom.status" :active-value="1" :inactive-value="0"></el-switch>
          </el-col>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRoom">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      roomList: [],
      buildingList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: {
        roomName: '',
        buildingId: '',
        floor: '',
        available: '',
        status: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      currentRoom: {
        id: null,
        roomCode: '',
        roomName: '',
        roomNumber: '',
        buildingId: null,
        floor: null,
        type: '',
        seatCount: null,
        length: null,
        width: null,
        area: null,
        available: 1,
        status: 1
      }
    }
  },
  mounted() {
    this.loadBuildingList()
    this.loadData()
  },
  methods: {
    loadBuildingList() {
      this.$axios.get(this.$httpUrl + '/room/buildingList')
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.buildingList = res.data
          } else {
            this.$message.error('获取楼宇列表失败')
          }
        })
        .catch(error => {
          console.error('获取楼宇列表失败', error)
          this.$message.error('获取楼宇列表失败：' + error.message)
        })
    },

    loadData() {
      this.$axios.get(this.$httpUrl + '/room/list', {
        params: {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          roomName: this.searchForm.roomName,
          buildingId: this.searchForm.buildingId,
          floor: this.searchForm.floor,
          available: this.searchForm.available,
          status: this.searchForm.status
        }
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.roomList = res.data
            this.total = res.total
          } else {
            this.$message.error('获取房间数据失败')
          }
        })
        .catch(error => {
          console.error('获取房间数据失败', error)
          this.$message.error('获取房间数据失败：' + error.message)
        })
    },

    handleSizeChange(val) {
      this.pageSize = val
      this.loadData()
    },

    handleCurrentChange(val) {
      this.currentPage = val
      this.loadData()
    },

    resetSearch() {
      this.searchForm = {
        roomName: '',
        buildingId: '',
        floor: '',
        available: '',
        status: ''
      }
      this.loadData()
    },

    openAddDialog() {
      this.dialogTitle = '新增房间'
      this.currentRoom = {
        id: null,
        roomCode: '',
        roomName: '',
        roomNumber: '',
        buildingId: null,
        floor: null,
        type: '',
        seatCount: null,
        length: null,
        width: null,
        area: null,
        available: 1,
        status: 1
      }
      this.dialogVisible = true
    },

    openEditDialog(row) {
      this.dialogTitle = '编辑房间'
      let length = null
      let width = null
      
      // 如果面积是"长度×宽度"格式，提取长度和宽度
      if (typeof row.area === 'string' && row.area.includes('×')) {
        const parts = row.area.split('×')
        length = parseFloat(parts[0]) || null
        width = parseFloat(parts[1]) || null
      }
      
      this.currentRoom = {
        id: row.id,
        roomCode: row.roomCode,
        roomName: row.roomName,
        roomNumber: row.roomNumber,
        buildingId: row.buildingId,
        floor: row.floor,
        type: row.type,
        seatCount: row.seatCount,
        length: length,
        width: width,
        area: row.area,
        available: row.available,
        status: row.status
      }
      this.dialogVisible = true
    },

    saveRoom() {
      if (!this.currentRoom.roomCode) {
        this.$message.error('请输入房间编码')
        return
      }

      if (!this.currentRoom.roomName) {
        this.$message.error('请输入房间名称')
        return
      }

      if (!this.currentRoom.roomNumber) {
        this.$message.error('请输入房间号')
        return
      }

      if (!this.currentRoom.buildingId) {
        this.$message.error('请选择所属楼宇')
        return
      }

      if (!this.currentRoom.floor) {
        this.$message.error('请输入楼层')
        return
      }

      if (this.currentRoom.length === null || this.currentRoom.width === null) {
        this.$message.error('请输入长度和宽度')
        return
      }

      // 计算面积并转换为"长度×宽度"格式字符串
      this.currentRoom.area = `${this.currentRoom.length}×${this.currentRoom.width}`

      if (this.currentRoom.id) {
        this.$axios.post(this.$httpUrl + '/room/update', this.currentRoom)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('编辑成功')
              this.loadData()
            } else {
              this.$message.error('编辑失败')
            }
            this.dialogVisible = false
          })
          .catch(error => {
            console.error('编辑房间失败', error)
            this.$message.error('编辑失败：' + error.message)
            this.dialogVisible = false
          })
      } else {
        this.$axios.post(this.$httpUrl + '/room/add', this.currentRoom)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('新增成功')
              this.loadData()
            } else {
              this.$message.error('新增失败')
            }
            this.dialogVisible = false
          })
          .catch(error => {
            console.error('新增房间失败', error)
            this.$message.error('新增失败：' + error.message)
            this.dialogVisible = false
          })
      }
    },

    deleteRoom(id) {
      this.$axios.post(this.$httpUrl + '/room/delete/' + id)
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
          console.error('删除房间失败', error)
          this.$message.error('删除失败：' + error.message)
        })
    },

    changeStatus(id) {
      this.$axios.post(this.$httpUrl + '/room/status/' + id)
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
          console.error('改变房间状态失败', error)
          this.$message.error('操作失败：' + error.message)
        })
    },

    changeAvailable(id) {
      // 循环切换状态：可用(1) -> 使用中(2) -> 不可用(0) -> 可用(1)
      const room = this.roomList.find(r => r.id === id)
      if (!room) return
      let newStatus
      if (room.available === 1) {
        newStatus = 2 // 可用 -> 使用中
      } else if (room.available === 2) {
        newStatus = 0 // 使用中 -> 不可用
      } else {
        newStatus = 1 // 不可用 -> 可用
      }
      this.$axios.post(this.$httpUrl + '/room/available/' + id, { available: newStatus })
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
          console.error('改变房间可用状态失败', error)
          this.$message.error('操作失败：' + error.message)
        })
    },

    getAvailableText(available) {
      switch (available) {
        case 1: return '可用'
        case 2: return '使用中'
        case 0: return '不可用'
        default: return '未知'
      }
    },

    getAvailableTagType(available) {
      switch (available) {
        case 1: return 'success'
        case 2: return 'warning'
        case 0: return 'danger'
        default: return 'info'
      }
    },

    getAvailableToggleText(available) {
      switch (available) {
        case 1: return '使用中'
        case 2: return '不可用'
        case 0: return '可用'
        default: return '可用'
      }
    },

    getAvailableToggleButtonType(available) {
      switch (available) {
        case 1: return 'warning'
        case 2: return 'danger'
        case 0: return 'info'
        default: return 'primary'
      }
    },

    getAvailableToggleMessage(available) {
      switch (available) {
        case 1: return '确定设为使用中吗？'
        case 2: return '确定设为不可用吗？'
        case 0: return '确定设为可用吗？'
        default: return '确定修改状态吗？'
      }
    },

    formatArea(area) {
      if (!area) return ''
      
      // 如果已经是"长度×宽度"格式，直接返回
      if (typeof area === 'string' && area.includes('×')) {
        return area
      }
      
      // 如果不是有效的数字，返回原始值
      const areaNum = parseFloat(area)
      if (isNaN(areaNum)) return area
      
      // 尝试找到合适的长宽组合
      const sqrt = Math.sqrt(areaNum)
      let length = Math.round(sqrt * 10) / 10
      let width = Math.round((areaNum / length) * 10) / 10
      
      // 确保长度大于等于宽度
      if (length < width) {
        [length, width] = [width, length]
      }
      
      return `${length}×${width}`
    }
  }
}
</script>

<style scoped>
.room-page {
  padding: 20px;
}

.query-area {
  margin-bottom: 20px;
}

.table-area {
  margin-bottom: 20px;
}

.pagination-area {
  display: flex;
  justify-content: flex-start;
}
</style>
