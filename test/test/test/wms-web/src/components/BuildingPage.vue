<template>
  <div class="building-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-input v-model="searchForm.buildingName" placeholder="请输入楼宇名称" suffix-icon="el-icon-search" style="width: 200px;"
                @keyup.enter.native="loadData"></el-input>
      <el-select v-model="searchForm.campusId" placeholder="请选择校区" style="margin-left: 5px">
        <el-option label="全部" value=""></el-option>
        <el-option v-for="campus in campusList" :key="campus.id" :label="campus.campusName" :value="campus.id"></el-option>
      </el-select>
      <el-select v-model="searchForm.status" placeholder="请选择状态" style="margin-left: 5px">
        <el-option label="全部" value=""></el-option>
        <el-option label="启用" value="1"></el-option>
        <el-option label="禁用" value="0"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增楼宇</el-button>
    </div>

    <div class="table-area" style="margin-top: -15px; margin-left: -13px;">
      <el-table :data="buildingList" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="buildingCode" label="楼宇编码" width="150"></el-table-column>
        <el-table-column prop="buildingName" label="楼宇名称" width="150"></el-table-column>
        <el-table-column prop="campusName" label="所属校区" width="150"></el-table-column>
        <el-table-column prop="floorCount" label="楼层数" width="100"></el-table-column>
        <el-table-column prop="buildingType" label="楼宇类型" width="120"></el-table-column>
        <el-table-column label="总面积" width="120">
          <template slot-scope="scope">
            {{ formatArea(scope.row.totalArea) }}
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
                title="确定删除吗？"
                @confirm="deleteBuilding(scope.row.id)"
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
      <el-form :model="currentBuilding" label-width="100px">
        <el-form-item label="楼宇编码">
          <el-col :span="20">
            <el-input v-model="currentBuilding.buildingCode" placeholder="请输入楼宇编码"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="楼宇名称">
          <el-col :span="20">
            <el-input v-model="currentBuilding.buildingName" placeholder="请输入楼宇名称"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="所属校区">
          <el-col :span="20">
            <el-select v-model="currentBuilding.campusId" placeholder="请选择校区" style="width: 100%">
              <el-option v-for="campus in campusList" :key="campus.id" :label="campus.campusName" :value="campus.id"></el-option>
            </el-select>
          </el-col>
        </el-form-item>
        <el-form-item label="楼层数">
          <el-col :span="20">
            <el-input type="number" v-model="currentBuilding.floorCount" placeholder="请输入楼层数"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="楼宇类型">
          <el-col :span="20">
            <el-input v-model="currentBuilding.buildingType" placeholder="请输入楼宇类型"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="面积">
          <el-col :span="9">
            <el-input type="number" step="0.1" v-model="currentBuilding.length" placeholder="长度"></el-input>
          </el-col>
          <el-col :span="2" style="text-align: center;">×</el-col>
          <el-col :span="9">
            <el-input type="number" step="0.1" v-model="currentBuilding.width" placeholder="宽度"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="状态">
          <el-col :span="20">
            <el-switch v-model="currentBuilding.status" :active-value="1" :inactive-value="0"></el-switch>
          </el-col>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBuilding">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      buildingList: [],
      campusList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: {
        buildingName: '',
        campusId: '',
        status: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      currentBuilding: {
        id: null,
        buildingCode: '',
        buildingName: '',
        campusId: null,
        floorCount: null,
        buildingType: '',
        totalArea: null,
        length: null,
        width: null,
        status: 1
      }
    }
  },
  mounted() {
    this.loadCampusList()
    this.loadData()
  },
  methods: {
    loadCampusList() {
      this.$axios.get(this.$httpUrl + '/building/campusList')
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.campusList = res.data
          } else {
            this.$message.error('获取校区列表失败')
          }
        })
        .catch(error => {
          console.error('获取校区列表失败', error)
          this.$message.error('获取校区列表失败：' + error.message)
        })
    },

    loadData() {
      this.$axios.get(this.$httpUrl + '/building/list', {
        params: {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          buildingName: this.searchForm.buildingName,
          campusId: this.searchForm.campusId,
          status: this.searchForm.status
        }
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.buildingList = res.data
            this.total = res.total
          } else {
            this.$message.error('获取楼宇数据失败')
          }
        })
        .catch(error => {
          console.error('获取楼宇数据失败', error)
          this.$message.error('获取楼宇数据失败：' + error.message)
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
        buildingName: '',
        campusId: '',
        status: ''
      }
      this.loadData()
    },

    openAddDialog() {
      this.dialogTitle = '新增楼宇'
      this.currentBuilding = {
        id: null,
        buildingCode: '',
        buildingName: '',
        campusId: null,
        floorCount: null,
        buildingType: '',
        totalArea: null,
        length: null,
        width: null,
        status: 1
      }
      this.dialogVisible = true
    },

    openEditDialog(row) {
      this.dialogTitle = '编辑楼宇'
      let length = 0
      let width = 0
      
      // 如果已经是"长度×宽度"格式，解析提取长度和宽度
      if (typeof row.totalArea === 'string' && row.totalArea.includes('×')) {
        const parts = row.totalArea.split('×')
        length = parseFloat(parts[0]) || 0
        width = parseFloat(parts[1]) || 0
      } else {
        // 否则按照面积计算
        const area = parseFloat(row.totalArea) || 0
        const sqrt = Math.sqrt(area)
        length = Math.round(sqrt * 10) / 10
        width = Math.round((area / length) * 10) / 10
      }
      
      this.currentBuilding = {
        id: row.id,
        buildingCode: row.buildingCode,
        buildingName: row.buildingName,
        campusId: row.campusId,
        floorCount: row.floorCount,
        buildingType: row.buildingType,
        totalArea: row.totalArea,
        length: length,
        width: width,
        status: row.status
      }
      this.dialogVisible = true
    },

    saveBuilding() {
      if (!this.currentBuilding.buildingCode) {
        this.$message.error('请输入楼宇编码')
        return
      }

      if (!this.currentBuilding.buildingName) {
        this.$message.error('请输入楼宇名称')
        return
      }

      if (!this.currentBuilding.campusId) {
        this.$message.error('请选择所属校区')
        return
      }

      if (!this.currentBuilding.floorCount) {
        this.$message.error('请输入楼层数')
        return
      }

      if (this.currentBuilding.length === null || this.currentBuilding.width === null) {
        this.$message.error('请输入长度和宽度')
        return
      }

      // 计算总面积并转换为"长度×宽度"格式字符串
      this.currentBuilding.totalArea = `${this.currentBuilding.length}×${this.currentBuilding.width}`
      console.log('编辑楼宇数据:', this.currentBuilding)

      if (this.currentBuilding.id) {
        this.$axios.post(this.$httpUrl + '/building/update', this.currentBuilding)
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
            console.error('编辑楼宇失败', error)
            this.$message.error('编辑失败：' + error.message)
            this.dialogVisible = false
          })
      } else {
        this.$axios.post(this.$httpUrl + '/building/add', this.currentBuilding)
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
            console.error('新增楼宇失败', error)
            this.$message.error('新增失败：' + error.message)
            this.dialogVisible = false
          })
      }
    },

    deleteBuilding(id) {
      this.$axios.post(this.$httpUrl + '/building/delete/' + id)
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
          console.error('删除楼宇失败', error)
          this.$message.error('删除失败：' + error.message)
        })
    },

    changeStatus(id) {
      this.$axios.post(this.$httpUrl + '/building/status/' + id)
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
          console.error('改变楼宇状态失败', error)
          this.$message.error('操作失败：' + error.message)
        })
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
.building-page {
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
