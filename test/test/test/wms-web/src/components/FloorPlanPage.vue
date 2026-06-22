<template>
  <div class="floor-plan-page">
    <!-- 顶部筛选区 -->
    <div class="header-area">
      <div class="filter-section">
        <span class="filter-label">楼宇：</span>
        <el-select v-model="selectedBuildingId" placeholder="请选择楼宇" size="small" style="width: 200px;" @change="onBuildingChange">
          <el-option v-for="building in buildingList" :key="building.id" :label="building.buildingName" :value="building.id"></el-option>
        </el-select>

        <div class="status-legend">
          <div class="legend-item">
            <span class="legend-color status-idle"></span>
            <span class="legend-text">空闲</span>
          </div>
          <div class="legend-item">
            <span class="legend-color status-in-use"></span>
            <span class="legend-text">使用中</span>
          </div>
          <div class="legend-item">
            <span class="legend-color status-full"></span>
            <span class="legend-text">已满</span>
          </div>
        </div>
      </div>

      <div class="action-section">
        <el-button type="primary" size="small" icon="el-icon-plus" @click="openAddFloorDialog">新增楼层</el-button>
        <el-button :type="isEditMode ? 'warning' : 'primary'" size="small" :icon="isEditMode ? 'el-icon-close' : 'el-icon-edit'" @click="toggleEditMode">
          {{ isEditMode ? '退出编辑' : '编辑布局' }}
        </el-button>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 左侧楼层列表 -->
      <div class="floor-list-panel">
        <div class="panel-header">
          <span>楼层列表</span>
        </div>
        <div class="floor-list">
          <div v-if="floorList.length === 0" class="empty-tip">
            暂无楼层数据
          </div>
          <div
            v-for="floor in floorList"
            :key="floor.floor"
            class="floor-item"
            :class="{ 'active': selectedFloor === floor.floor }"
            @click="selectFloor(floor.floor)"
          >
            <div class="floor-info">
              <span class="floor-number">{{ floor.floor }}楼</span>
              <span class="room-count">{{ floor.roomCount }}个房间</span>
            </div>
            <div class="floor-status-summary">
              <span class="status-dot status-idle" :title="'空闲: ' + floor.idleCount"></span>
              <span class="status-dot status-in-use" :title="'使用中: ' + floor.inUseCount"></span>
              <span class="status-dot status-full" :title="'已满: ' + floor.fullCount"></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧平面图区域 -->
      <div class="floor-plan-panel">
        <div class="panel-header">
          <span>楼层平面图</span>
          <span v-if="selectedFloor" class="current-floor">{{ selectedFloor }}楼</span>
        </div>
        <div class="floor-plan-container" v-if="selectedFloor">
          <div
            class="floor-plan-canvas"
            :style="{ width: canvasWidth + 'px', height: canvasHeight + 'px' }"
            @mousedown="onCanvasMouseDown"
            @mousemove="onCanvasMouseMove"
            @mouseup="onCanvasMouseUp"
          >
            <!-- 背景网格 -->
            <div class="grid-background"></div>

            <!-- 房间元素 -->
            <div
              v-for="room in roomList"
              :key="room.id"
              class="room-element"
              :class="['status-' + getRoomStatusClass(room), { 'selected': selectedRoomId === room.id, 'dragging': draggingRoomId === room.id, 'resizing': resizingRoomId === room.id }]"
              :style="{ left: room.x + 'px', top: room.y + 'px', width: room.width + 'px', height: room.height + 'px' }"
              @click.stop="onRoomClick(room)"
              @mousedown.stop="onRoomMouseDown($event, room)"
            >
              <div class="room-content">
                <div class="room-code">{{ room.roomCode }}</div>
                <div class="room-status">{{ getRoomStatusText(room.available) }}</div>
              </div>
              <!-- 大小调节手柄 -->
              <div 
                v-if="isEditMode && selectedRoomId === room.id"
                class="resize-handle resize-handle-se"
                @mousedown.stop="onResizeMouseDown($event, room)"
              ></div>
            </div>

            <!-- 拖动预览 -->
            <div
              v-if="draggingRoomId && dragPreview"
              class="room-element dragging-preview"
              :class="'status-' + getRoomStatusClass(dragPreview)"
              :style="{ left: dragPreview.x + 'px', top: dragPreview.y + 'px', width: dragPreview.width + 'px', height: dragPreview.height + 'px' }"
            ></div>
          </div>
        </div>
        <div v-else class="empty-plan">
          <div class="empty-tip">请选择楼层查看平面图</div>
        </div>

        <!-- 房间编辑对话框 -->
        <div v-if="showRoomDialog" class="room-dialog-overlay" @click="closeRoomDialog">
          <div class="room-dialog" @click.stop>
            <div class="dialog-header">
              <span>{{ editingRoom.id ? '编辑房间' : '新增房间' }}</span>
              <el-button type="text" icon="el-icon-close" @click="closeRoomDialog"></el-button>
            </div>
            <el-form :model="editingRoom" label-width="100px" size="small">
              <el-form-item label="房间编码">
                <el-input v-model="editingRoom.roomCode" placeholder="请输入房间编码"></el-input>
              </el-form-item>
              <el-form-item label="类型">
                <el-select v-model="editingRoom.type" placeholder="请选择类型" style="width: 100%;">
                  <el-option label="教室" value="教室"></el-option>
                  <el-option label="实验室" value="实验室"></el-option>
                  <el-option label="办公室" value="办公室"></el-option>
                  <el-option label="会议室" value="会议室"></el-option>
                  <el-option label="其他" value="其他"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="座位数">
                <el-input-number v-model="editingRoom.seatCount" :min="0" style="width: 100%;"></el-input-number>
              </el-form-item>
              <el-form-item label="状态">
                <el-select v-model="editingRoom.available" placeholder="请选择状态" style="width: 100%;">
                  <el-option label="可用" :value="1"></el-option>
                  <el-option label="不可用" :value="0"></el-option>
                </el-select>
              </el-form-item>
            </el-form>
            <div class="dialog-footer">
              <el-button @click="closeRoomDialog">取消</el-button>
              <el-button type="primary" @click="saveRoom">确定</el-button>
              <el-button v-if="editingRoom.id" type="danger" @click="deleteRoom">删除</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增楼层对话框 -->
    <el-dialog title="新增楼层" :visible.sync="addFloorDialogVisible" width="400px" center>
      <el-form :model="newFloorForm" label-width="100px">
        <el-form-item label="所属楼宇">
          <el-select v-model="newFloorForm.buildingId" placeholder="请选择楼宇" style="width: 100%;">
            <el-option v-for="building in buildingList" :key="building.id" :label="building.buildingName" :value="building.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="楼层">
          <el-input-number v-model="newFloorForm.floor" :min="1" :max="newFloorForm.maxFloor || 100" style="width: 100%;"></el-input-number>
          <div v-if="newFloorForm.maxFloor" style="color: #909399; font-size: 12px; margin-top: 5px;">
            该楼宇最多 {{ newFloorForm.maxFloor }} 层
          </div>
        </el-form-item>
        <el-form-item label="楼层面积">
          <el-input v-model="newFloorForm.floorArea" placeholder="如：50×30"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addFloorDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveNewFloor">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      buildingList: [],
      selectedBuildingId: null,
      floorList: [],
      selectedFloor: null,
      roomList: [],
      isEditMode: false,
      showRoomDialog: false,
      editingRoom: {
        id: null,
        roomCode: '',
        type: '教室',
        seatCount: 0,
        available: 1
      },
      canvasWidth: 800,
      canvasHeight: 600,
      refreshInterval: null,
      draggingRoomId: null,
      dragStartX: 0,
      dragStartY: 0,
      dragPreview: null,
      selectedRoomId: null,
      resizingRoomId: null,
      resizeStartX: 0,
      resizeStartY: 0,
      resizeStartWidth: 0,
      resizeStartHeight: 0,
      addFloorDialogVisible: false,
      newFloorForm: {
        buildingId: null,
        floor: 1,
        floorArea: '50×30',
        maxFloor: null
      }
    }
  },
  watch: {
    'newFloorForm.buildingId': {
      handler(newVal) {
        if (newVal) {
          const selectedBuilding = this.buildingList.find(b => b.id === newVal)
          if (selectedBuilding) {
            this.newFloorForm.maxFloor = selectedBuilding.floorCount
            // 如果当前楼层超过新的限制，重置为1
            if (this.newFloorForm.floor > selectedBuilding.floorCount) {
              this.newFloorForm.floor = 1
            }
          }
        }
      }
    }
  },
  mounted() {
    this.loadBuildingList()
    // 启动定时刷新，每5秒刷新一次房间数据（非编辑模式下）
    this.refreshInterval = setInterval(() => {
      if (this.selectedBuildingId && this.selectedFloor && !this.isEditMode) {
        this.loadRoomList()
      }
    }, 5000)
  },
  beforeDestroy() {
    // 停止定时刷新
    if (this.refreshInterval) {
      clearInterval(this.refreshInterval)
    }
  },
  methods: {
    loadBuildingList() {
      this.$axios.get(this.$httpUrl + '/building/list')
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.buildingList = res.data || []
            // 如果有楼宇数据且当前没有选择楼宇，则默认选择第一个
            if (this.buildingList.length > 0 && !this.selectedBuildingId) {
              this.selectedBuildingId = this.buildingList[0].id
              this.loadFloorList()
            }
          }
        })
    },

    onBuildingChange() {
      this.selectedFloor = null
      this.roomList = []
      if (this.selectedBuildingId) {
        this.loadFloorList()
      } else {
        this.floorList = []
      }
    },

    loadFloorList() {
      this.$axios.get(this.$httpUrl + '/floorplan/floorList', {
        params: { buildingId: this.selectedBuildingId }
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.floorList = res.data || []
          }
        })
    },

    selectFloor(floor) {
      this.selectedFloor = floor
      this.loadRoomList()
    },

    loadRoomList() {
      // 从房间管理API加载房间数据，确保与房间管理页面同步
      this.$axios.get(this.$httpUrl + '/room/list', {
        params: {
          pageNum: 1,
          pageSize: 1000,
          buildingId: this.selectedBuildingId,
          floor: this.selectedFloor
        }
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.roomList = (res.data || []).map(room => {
              // 解析房间的布局信息
              let layout = { x: 50, y: 50, width: 120, height: 80 }
              if (room.layout) {
                try {
                  layout = JSON.parse(room.layout)
                } catch (e) {
                  // 使用默认布局
                }
              }
              
              // 如果没有布局位置，使用默认位置
              if (layout.x === undefined) layout.x = 50
              if (layout.y === undefined) layout.y = 50
              if (layout.width === undefined || layout.width === 0) layout.width = 120
              if (layout.height === undefined || layout.height === 0) layout.height = 80
              
              // 根据房间面积计算矩形大小
              const roomSize = this.calculateRoomSize(room.area, layout.width, layout.height)
              
              return {
                ...room,
                ...layout,
                width: roomSize.width,
                height: roomSize.height
              }
            })
          }
        })
    },
    
    calculateRoomSize(area, defaultWidth, defaultHeight) {
      if (!area) {
        return { width: defaultWidth, height: defaultHeight }
      }
      
      // 如果是"长度×宽度"格式，转换为像素
      if (typeof area === 'string' && area.includes('×')) {
        const parts = area.split('×')
        const length = parseFloat(parts[0]) || 0
        const width = parseFloat(parts[1]) || 0
        if (length > 0 && width > 0) {
          // 假设1米 = 10像素
          return {
            width: Math.max(40, Math.round(length * 10)),
            height: Math.max(40, Math.round(width * 10))
          }
        }
      }
      
      // 如果是纯数字面积，计算平方根后分配长宽
      const areaNum = parseFloat(area)
      if (!isNaN(areaNum) && areaNum > 0) {
        const sqrt = Math.sqrt(areaNum)
        let length = Math.round(sqrt * 10) / 10
        let width = Math.round((areaNum / length) * 10) / 10
        if (length < width) {
          [length, width] = [width, length]
        }
        return {
          width: Math.max(40, Math.round(length * 10)),
          height: Math.max(40, Math.round(width * 10))
        }
      }
      
      return { width: defaultWidth, height: defaultHeight }
    },

    toggleEditMode() {
      this.isEditMode = !this.isEditMode
      if (!this.isEditMode) {
        this.draggingRoomId = null
        this.dragPreview = null
        this.selectedRoomId = null
        this.resizingRoomId = null
      }
    },

    getRoomStatusClass(room) {
      // 使用available字段判断房间状态
      if (room.available === 1) {
        return 'idle' // 可用 - 绿色
      } else if (room.available === 2) {
        return 'in-use' // 使用中 - 橙色
      } else if (room.available === 0) {
        return 'full' // 不可用 - 红色
      }
      return 'idle'
    },

    getRoomStatusText(available) {
      if (available === 1) {
        return '可用'
      } else if (available === 2) {
        return '使用中'
      } else if (available === 0) {
        return '不可用'
      }
      return '可用'
    },

    onRoomClick(room) {
      if (!this.isEditMode) return
      this.selectedRoomId = room.id
    },

    onCanvasMouseDown(e) {
      if (!this.isEditMode) return
      if (e.target.classList.contains('floor-plan-canvas') || e.target.classList.contains('grid-background')) {
        this.selectedRoomId = null
      }
    },

    onRoomMouseDown(e, room) {
      if (!this.isEditMode) return
      e.preventDefault()
      this.selectedRoomId = room.id
      this.draggingRoomId = room.id
      
      // 获取画布元素
      const canvasEl = e.target.closest('.floor-plan-canvas')
      const canvasRect = canvasEl.getBoundingClientRect()
      
      // 计算鼠标相对于画布的位置
      const mouseX = e.clientX - canvasRect.left
      const mouseY = e.clientY - canvasRect.top
      
      // 记录偏移量（鼠标位置与房间左上角的差值）
      this.dragOffsetX = mouseX - room.x
      this.dragOffsetY = mouseY - room.y
      
      this.dragPreview = { ...room }
    },

    onResizeMouseDown(e, room) {
      if (!this.isEditMode) return
      e.preventDefault()
      this.selectedRoomId = room.id
      this.resizingRoomId = room.id
      this.resizeStartX = e.clientX
      this.resizeStartY = e.clientY
      this.resizeStartWidth = room.width
      this.resizeStartHeight = room.height
    },

    onCanvasMouseMove(e) {
      if (this.resizingRoomId && this.isEditMode) {
        const room = this.roomList.find(r => r.id === this.resizingRoomId)
        if (room) {
          const deltaX = e.clientX - this.resizeStartX
          const deltaY = e.clientY - this.resizeStartY
          
          // 计算新的宽度和高度，最小为40px
          let newWidth = Math.max(40, this.resizeStartWidth + deltaX)
          let newHeight = Math.max(40, this.resizeStartHeight + deltaY)
          
          // 确保不超出画布范围
          newWidth = Math.min(newWidth, this.canvasWidth - room.x)
          newHeight = Math.min(newHeight, this.canvasHeight - room.y)
          
          // 四舍五入到最近的10px
          newWidth = Math.round(newWidth / 10) * 10
          newHeight = Math.round(newHeight / 10) * 10
          
          room.width = newWidth
          room.height = newHeight
        }
      } else if (this.draggingRoomId && this.isEditMode) {
        // 获取画布元素
        const canvasEl = document.querySelector('.floor-plan-canvas')
        if (canvasEl) {
          const canvasRect = canvasEl.getBoundingClientRect()
          // 计算鼠标相对于画布的位置
          const mouseX = e.clientX - canvasRect.left
          const mouseY = e.clientY - canvasRect.top
          
          // 计算新的位置（鼠标位置减去偏移量）
          let newX = mouseX - this.dragOffsetX
          let newY = mouseY - this.dragOffsetY
          
          // 确保不超出画布范围
          newX = Math.max(0, Math.min(newX, this.canvasWidth - this.dragPreview.width))
          newY = Math.max(0, Math.min(newY, this.canvasHeight - this.dragPreview.height))
          
          // 四舍五入到最近的10px
          newX = Math.round(newX / 10) * 10
          newY = Math.round(newY / 10) * 10
          
          this.dragPreview.x = newX
          this.dragPreview.y = newY

          const room = this.roomList.find(r => r.id === this.draggingRoomId)
          if (room) {
            room.x = this.dragPreview.x
            room.y = this.dragPreview.y
          }
        }
      }
    },

    onCanvasMouseUp() {
      if (this.draggingRoomId && this.isEditMode) {
        const room = this.roomList.find(r => r.id === this.draggingRoomId)
        if (room) {
          this.updateRoomLayout(room)
        }
      } else if (this.resizingRoomId && this.isEditMode) {
        const room = this.roomList.find(r => r.id === this.resizingRoomId)
        if (room) {
          this.updateRoomLayout(room)
        }
      }
      this.draggingRoomId = null
      this.dragPreview = null
      this.resizingRoomId = null
    },

    updateRoomLayout(room) {
      const layout = {
        x: room.x,
        y: room.y,
        width: room.width,
        height: room.height
      }
      
      // 计算新的面积（像素转换为米，1像素 = 0.1米）
      const lengthInMeters = Math.round((room.width / 10) * 10) / 10
      const widthInMeters = Math.round((room.height / 10) * 10) / 10
      const newArea = `${lengthInMeters}×${widthInMeters}`
      
      // 同时更新布局和房间面积
      Promise.all([
        this.$axios.post(this.$httpUrl + '/floorplan/updateLayout', {
          id: room.id,
          layout: JSON.stringify(layout)
        }),
        this.$axios.post(this.$httpUrl + '/room/update', {
          id: room.id,
          area: newArea,
          layout: JSON.stringify(layout)
        })
      ])
        .then(results => {
          const layoutRes = results[0].data
          const areaRes = results[1].data
          if (layoutRes.code !== 200) {
            this.$message.error('保存布局失败')
          }
          if (areaRes.code !== 200) {
            this.$message.error('更新房间面积失败')
          }
        })
        .catch(error => {
          console.error('保存失败', error)
          this.$message.error('保存失败')
        })
    },

    openAddFloorDialog() {
      if (!this.selectedBuildingId) {
        this.$message.warning('请先选择楼宇')
        return
      }
      // 获取所选楼宇的信息
      const selectedBuilding = this.buildingList.find(b => b.id === this.selectedBuildingId)
      if (selectedBuilding) {
        this.newFloorForm.buildingId = this.selectedBuildingId
        // 默认从1楼开始，让用户自由输入想要的楼层
        this.newFloorForm.floor = 1
        this.newFloorForm.floorArea = selectedBuilding.totalArea || '50×30'
        this.newFloorForm.maxFloor = selectedBuilding.floorCount
        this.addFloorDialogVisible = true
      }
    },

    saveNewFloor() {
      if (!this.newFloorForm.buildingId) {
        this.$message.error('请选择楼宇')
        return
      }
      
      // 获取所选楼宇的信息，验证楼层数限制
      const selectedBuilding = this.buildingList.find(b => b.id === this.newFloorForm.buildingId)
      if (selectedBuilding && this.newFloorForm.floor > selectedBuilding.floorCount) {
        this.$message.error(`该楼宇最多只能添加${selectedBuilding.floorCount}层`)
        return
      }
      
      // 检查该楼层是否已存在
      const existingFloor = this.floorList.find(f => f.floor === this.newFloorForm.floor)
      if (existingFloor) {
        this.$message.error('该楼层已存在')
        return
      }
      
      this.$axios.post(this.$httpUrl + '/floorplan/addFloor', this.newFloorForm)
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.$message.success('新增成功')
            this.addFloorDialogVisible = false
            this.loadFloorList()
            this.selectedFloor = this.newFloorForm.floor
            this.loadRoomList()
          } else {
            this.$message.error(res.message || '新增失败')
          }
        })
    },

    closeRoomDialog() {
      this.showRoomDialog = false
      this.editingRoom = {
        id: null,
        roomCode: '',
        type: '教室',
        seatCount: 0,
        available: 1
      }
    },

    saveRoom() {
      if (!this.editingRoom.roomCode) {
        this.$message.error('请输入房间编码')
        return
      }
      // 使用房间管理API保存数据，确保与房间管理页面同步
      const url = this.editingRoom.id
        ? this.$httpUrl + '/room/update'
        : this.$httpUrl + '/room/add'
      const data = {
        ...this.editingRoom,
        buildingId: this.selectedBuildingId,
        floor: this.selectedFloor
      }
      this.$axios.post(url, data)
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.$message.success('保存成功')
            this.closeRoomDialog()
            this.loadRoomList()
          } else {
            this.$message.error(res.message || '保存失败')
          }
        })
    },

    deleteRoom() {
      if (!this.editingRoom.id) return
      this.$confirm('确定要删除该房间吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + '/floorplan/delete/' + this.editingRoom.id)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('删除成功')
              this.closeRoomDialog()
              this.loadRoomList()
            } else {
              this.$message.error('删除失败')
            }
          })
      }).catch(() => {})
    },

    handleCanvasDoubleClick(e) {
      if (!this.isEditMode) return
      if (e.target.classList.contains('floor-plan-canvas') || e.target.classList.contains('grid-background')) {
        const rect = e.target.closest('.floor-plan-canvas').getBoundingClientRect()
        const x = Math.round((e.clientX - rect.left) / 10) * 10
        const y = Math.round((e.clientY - rect.top) / 10) * 10
        this.editingRoom = {
          id: null,
          roomCode: '',
          type: '教室',
          seatCount: 0,
          available: 1,
          x: x,
          y: y
        }
        this.showRoomDialog = true
      }
    }
  }
}
</script>

<style scoped>
.floor-plan-page {
  padding: 20px;
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
}

.header-area {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  margin-bottom: 15px;
}

.filter-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.filter-label {
  font-weight: 500;
  color: #333;
}

.status-legend {
  display: flex;
  gap: 15px;
  margin-left: 30px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 3px;
}

.legend-text {
  font-size: 14px;
  color: #666;
}

.status-idle {
  background: #67C23A;
}

.status-in-use {
  background: #E6A23C;
}

.status-full {
  background: #F56C6C;
}

.action-section {
  display: flex;
  gap: 10px;
}

.main-content {
  display: flex;
  gap: 15px;
  flex: 1;
  min-height: 0;
}

.floor-list-panel {
  width: 250px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  display: flex;
  flex-direction: column;
}

.panel-header {
  padding: 15px;
  border-bottom: 1px solid #eee;
  font-weight: 500;
  color: #333;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.current-floor {
  color: #409EFF;
  font-weight: normal;
}

.floor-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.empty-tip {
  text-align: center;
  color: #999;
  padding: 20px;
}

.floor-item {
  padding: 12px 15px;
  margin-bottom: 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid transparent;
}

.floor-item:hover {
  background: #f5f7fa;
}

.floor-item.active {
  background: #ecf5ff;
  border-color: #409EFF;
}

.floor-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.floor-number {
  font-weight: 500;
  color: #333;
}

.room-count {
  font-size: 12px;
  color: #999;
}

.floor-status-summary {
  display: flex;
  gap: 8px;
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.floor-plan-panel {
  flex: 1;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.floor-plan-container {
  flex: 1;
  overflow: auto;
  padding: 20px;
}

.floor-plan-canvas {
  position: relative;
  background: #fafafa;
  border: 1px solid #ddd;
  margin: 0 auto;
}

.grid-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    linear-gradient(#e0e0e0 1px, transparent 1px),
    linear-gradient(90deg, #e0e0e0 1px, transparent 1px);
  background-size: 20px 20px;
  pointer-events: none;
}

.room-element {
  position: absolute;
  border: 2px solid;
  border-radius: 4px;
  cursor: pointer;
  transition: box-shadow 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.room-element.status-idle {
  background: rgba(103, 194, 58, 0.2);
  border-color: #67C23A;
}

.room-element.status-in-use {
  background: rgba(230, 162, 60, 0.2);
  border-color: #E6A23C;
}

.room-element.status-full {
  background: rgba(245, 108, 108, 0.2);
  border-color: #F56C6C;
}

.room-element:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.room-element.selected {
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.5);
}

.room-element.dragging {
  opacity: 0.7;
  cursor: move;
}

.room-element.dragging-preview {
  opacity: 0.5;
  border-style: dashed;
}

.room-content {
  text-align: center;
  overflow: hidden;
}

.room-code {
  font-size: 12px;
  font-weight: 500;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.room-status {
  font-size: 10px;
  color: #666;
}

/* 大小调节手柄样式 */
.resize-handle {
  position: absolute;
  width: 12px;
  height: 12px;
  background: #409EFF;
  border: 2px solid #fff;
  border-radius: 50%;
  cursor: nwse-resize;
  z-index: 10;
}

.resize-handle-se {
  bottom: -6px;
  right: -6px;
}

.room-element.resizing {
  cursor: nwse-resize;
}

.empty-plan {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.room-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.room-dialog {
  background: #fff;
  border-radius: 4px;
  width: 400px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.dialog-header {
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 500;
}

.room-dialog .el-form {
  padding: 20px;
}

.dialog-footer {
  padding: 15px 20px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>