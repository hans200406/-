<template>
  <div style="padding: 20px;">
    <!-- 顶部筛选区 -->
    <div style="margin-bottom: 10px; display: flex; align-items: center; flex-wrap: wrap;">
      <el-input
        v-model="searchForm.userNo"
        placeholder="账户/模块/URL"
        size="small"
        clearable
        style="width: 180px; margin-right: 10px;"
      ></el-input>
      <el-select
        v-model="searchForm.module"
        placeholder="全部模块"
        size="small"
        clearable
        style="width: 180px; margin-right: 10px;"
      >
        <el-option
          v-for="item in moduleList"
          :key="item"
          :label="item"
          :value="item"
        ></el-option>
      </el-select>
      <el-date-picker
        v-model="searchForm.startTime"
        type="datetime"
        placeholder="开始时间"
        size="small"
        format="yyyy-MM-dd HH:mm:ss"
        value-format="yyyy-MM-dd HH:mm:ss"
        style="width: 200px; margin-right: 10px;"
      ></el-date-picker>
      <el-date-picker
        v-model="searchForm.endTime"
        type="datetime"
        placeholder="结束时间"
        size="small"
        format="yyyy-MM-dd HH:mm:ss"
        value-format="yyyy-MM-dd HH:mm:ss"
        style="width: 200px; margin-right: 10px;"
      ></el-date-picker>
      <el-button type="success" size="small" @click="handleSearch">搜索</el-button>
      <el-button size="small" @click="handleReset">重置</el-button>
      <el-button type="danger" size="small" @click="handleClear" style="margin-left: auto;">清空日志</el-button>
    </div>

    <!-- 日志表格 -->
    <el-table
      :data="tableData"
      style="width: 100%; margin-top: 5px;"
      border
      :header-cell-style="{background:'#f3f6fd',color:'#555'}"
      @sort-change="handleSortChange"
    >
      <el-table-column prop="id" label="ID" width="80" align="center" sortable></el-table-column>
      <el-table-column prop="userNo" label="操作用户" width="120" align="center"></el-table-column>
      <el-table-column prop="module" label="功能模块" width="160" align="center"></el-table-column>
      <el-table-column prop="operationType" label="操作类型" width="100" align="center">
        <template slot-scope="scope">
          <el-tag size="small" :type="getOperationTypeTag(scope.row.operationType)">
            {{ scope.row.operationType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="requestMethod" label="请求方法" width="100" align="center">
        <template slot-scope="scope">
          <el-tag size="small" :type="getMethodTag(scope.row.requestMethod)">
            {{ scope.row.requestMethod }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="requestUrl" label="请求URL" min-width="200"></el-table-column>
      <el-table-column prop="ipAddress" label="IP地址" width="140" align="center"></el-table-column>
      <el-table-column prop="operateTime" label="操作时间" width="180" align="center"></el-table-column>

    </el-table>

    <!-- 分页 -->
    <el-pagination
      style="margin-top: 10px; text-align: right;"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="pageNum"
      :page-sizes="[10, 20, 50]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    ></el-pagination>
  </div>
</template>

<script>
export default {
  name: 'LogPage',
  data() {
    return {
      tableData: [],
      moduleList: [],
      total: 0,
      pageNum: 1,
      pageSize: 10,
      searchForm: {
        userNo: '',
        module: '',
        startTime: '',
        endTime: ''
      },
      sortField: '',
      sortOrder: ''
    }
  },
  methods: {
    loadData() {
      this.$axios.post(this.$httpUrl + '/operationLog/listPage', {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        param: {
          userNo: this.searchForm.userNo || null,
          module: this.searchForm.module || null,
          startTime: this.searchForm.startTime || null,
          endTime: this.searchForm.endTime || null
        },
        sortField: this.sortField,
        sortOrder: this.sortOrder
      }).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.tableData = res.value || res.data || []
          this.total = res.total || 0
        }
      })
    },
    handleSortChange({ prop, order }) {
      if (order) {
        this.sortField = prop
        this.sortOrder = order
      } else {
        this.sortField = ''
        this.sortOrder = ''
      }
      this.loadData()
    },
    loadModuleList() {
      this.$axios.get(this.$httpUrl + '/operationLog/moduleList').then(res => res.data).then(res => {
        if (res.code === 200) {
          this.moduleList = res.value || res.data || []
        }
      })
    },
    handleSearch() {
      this.pageNum = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        userNo: '',
        module: '',
        startTime: '',
        endTime: ''
      }
      this.pageNum = 1
      this.loadData()
    },
    handleClear() {
      this.$confirm('确定要清空所有操作日志吗？此操作不可恢复！', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + '/operationLog/clear').then(res => res.data).then(res => {
          if (res.code === 200) {
            this.$message.success('清空成功')
            this.pageNum = 1
            this.loadData()
            this.loadModuleList()
          } else {
            this.$message.error('清空失败')
          }
        })
      }).catch(() => {})
    },

    handleSizeChange(val) {
      this.pageSize = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pageNum = val
      this.loadData()
    },
    getOperationTypeTag(type) {
      const map = {
        '新增': 'success',
        '更新': 'primary',
        '删除': 'danger',
        '查询': 'info',
        '登录': 'warning',
        '退出': ''
      }
      return map[type] || 'info'
    },
    getMethodTag(method) {
      const map = {
        'GET': 'success',
        'POST': 'primary',
        'PUT': 'warning',
        'DELETE': 'danger'
      }
      return map[method] || 'info'
    }
  },
  mounted() {
    this.loadData()
    this.loadModuleList()
  }
}
</script>

<style scoped>
</style>