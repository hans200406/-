<template>
  <div class="operation-log-page">
    <el-card>
      <div slot="header" class="clearfix">
        <span>操作日志</span>
      </div>
      <el-table
        :data="tableData"
        style="width: 100%"
        border
        :header-cell-style="{background:'#f3f6fd',color:'#555'}"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="user" label="操作用户" width="120" />
        <el-table-column prop="module" label="功能模块" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="120" />
        <el-table-column prop="requestUrl" label="请求URL" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="150" />
        <el-table-column prop="operationTime" label="操作时间" width="180">
          <template slot-scope="scope">
            {{ formatTime(scope.row.operationTime) }}
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination" v-if="total > 0">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        >
        </el-pagination>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      tableData: [],
      total: 0,
      currentPage: 1,
      pageSize: 10
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.$axios.get(this.$httpUrl + '/OperationLog/GetList').then(res => res.data).then(res => {
        if (res) {
          this.tableData = res
          this.total = res.length
        }
      })
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    handleSizeChange(val) {
      this.pageSize = val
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
.operation-log-page {
  padding: 20px;
}
.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>
