<template>
  <div class="section-page">
    <!-- 查询区域 -->
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-input v-model="searchForm.name" placeholder="请输入节次名称" suffix-icon="el-icon-search" style="width: 200px;"
                @keyup.enter.native="loadData"></el-input>
      <el-select v-model="searchForm.status" placeholder="请选择状态" style="margin-left: 5px">
        <el-option label="全部" value=""></el-option>
        <el-option label="启用" value="1"></el-option>
        <el-option label="禁用" value="0"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增节次</el-button>
    </div>

    <!-- 表格区域 -->
    <div class="table-area" style="margin-top: -15px; margin-left: -13px;">
      <el-table :data="sectionList" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="节次名称" width="150"></el-table-column>
        <el-table-column prop="startSection" label="开始节次" width="100"></el-table-column>
        <el-table-column prop="endSection" label="结束节次" width="100"></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="120"></el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="120"></el-table-column>
        <el-table-column prop="period" label="时段" width="100"></el-table-column>
        <el-table-column prop="sort" label="排序" width="80"></el-table-column>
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
                @confirm="deleteSection(scope.row.id)"
            >
              <el-button slot="reference" size="small" type="danger" style="margin-left: 5px">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页区域 -->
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

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px" center>
      <el-form :model="currentSection" label-width="100px">
        <el-form-item label="节次名称">
          <el-col :span="20">
            <el-input v-model="currentSection.name" placeholder="请输入节次名称"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="开始节次">
          <el-col :span="20">
            <el-input type="number" v-model="currentSection.startSection" placeholder="请输入开始节次"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="结束节次">
          <el-col :span="20">
            <el-input type="number" v-model="currentSection.endSection" placeholder="请输入结束节次"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-col :span="20">
            <el-time-picker v-model="currentSection.startTime" format="HH:mm" value-format="HH:mm:ss" placeholder="请选择开始时间"></el-time-picker>
          </el-col>
        </el-form-item>
        <el-form-item label="结束时间">
          <el-col :span="20">
            <el-time-picker v-model="currentSection.endTime" format="HH:mm" value-format="HH:mm:ss" placeholder="请选择结束时间"></el-time-picker>
          </el-col>
        </el-form-item>
        <el-form-item label="时段">
          <el-col :span="20">
            <el-input v-model="currentSection.period" placeholder="请输入时段"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="排序">
          <el-col :span="20">
            <el-input type="number" v-model="currentSection.sort" placeholder="请输入排序"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="状态">
          <el-col :span="20">
            <el-switch v-model="currentSection.status" :active-value="1" :inactive-value="0"></el-switch>
          </el-col>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSection">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      sectionList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: {
        name: '',
        status: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      currentSection: {
        id: null,
        name: '',
        startSection: 1,
        endSection: 1,
        startTime: '',
        endTime: '',
        period: '',
        sort: 0,
        status: 1
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    // 加载数据
    loadData() {
      this.$axios.get(this.$httpUrl + '/section/list', {
        params: {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          name: this.searchForm.name,
          status: this.searchForm.status
        }
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.sectionList = res.data
            this.total = res.total
          } else {
            this.$message.error('获取节次数据失败')
          }
        })
        .catch(error => {
          console.error('获取节次数据失败', error)
          this.$message.error('获取节次数据失败：' + error.message)
        })
    },

    // 处理分页大小变化
    handleSizeChange(val) {
      this.pageSize = val
      this.loadData()
    },

    // 处理分页当前页变化
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadData()
    },

    // 重置查询条件
    resetSearch() {
      this.searchForm = {
        name: '',
        status: ''
      }
      this.loadData()
    },

    // 打开新增对话框
    openAddDialog() {
      this.dialogTitle = '新增节次'
      this.currentSection = {
        id: null,
        name: '',
        startSection: 1,
        endSection: 1,
        startTime: '',
        endTime: '',
        period: '',
        sort: 0,
        status: 1
      }
      this.dialogVisible = true
    },

    // 打开编辑对话框
    openEditDialog(row) {
      this.dialogTitle = '编辑节次'
      this.currentSection = {
        id: row.id,
        name: row.name,
        startSection: row.startSection,
        endSection: row.endSection,
        startTime: row.startTime,
        endTime: row.endTime,
        period: row.period,
        sort: row.sort,
        status: row.status
      }
      this.dialogVisible = true
    },

    // 保存节次
    saveSection() {
      if (!this.currentSection.name) {
        this.$message.error('请输入节次名称')
        return
      }

      if (this.currentSection.id) {
        // 编辑节次
        this.$axios.post(this.$httpUrl + '/section/update', this.currentSection)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('编辑成功')
              // 重新获取节次数据
              this.loadData()
            } else {
              this.$message.error('编辑失败')
            }
          })
          .catch(error => {
            console.error('编辑节次失败', error)
            this.$message.error('编辑失败：' + error.message)
          })
      } else {
        // 新增节次
        this.$axios.post(this.$httpUrl + '/section/add', this.currentSection)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('新增成功')
              // 重新获取节次数据
              this.loadData()
            } else {
              this.$message.error('新增失败')
            }
          })
          .catch(error => {
            console.error('新增节次失败', error)
            this.$message.error('新增失败：' + error.message)
          })
      }

      this.dialogVisible = false
    },

    // 删除节次
    deleteSection(id) {
      this.$confirm('确定要删除这个节次吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          this.$axios.post(this.$httpUrl + '/section/delete/' + id)
            .then(res => res.data)
            .then(res => {
              if (res.code === 200) {
                this.$message.success('删除成功')
                // 重新获取节次数据
                this.loadData()
              } else {
                this.$message.error('删除失败')
              }
            })
            .catch(error => {
              console.error('删除节次失败', error)
              this.$message.error('删除失败：' + error.message)
            })
        })
        .catch(() => {
          this.$message.info('已取消删除')
        })
    },

    // 改变节次状态
    changeStatus(id) {
      this.$axios.post(this.$httpUrl + '/section/status/' + id)
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.$message.success('操作成功')
            // 重新获取节次数据
            this.loadData()
          } else {
            this.$message.error('操作失败')
          }
        })
        .catch(error => {
          console.error('改变节次状态失败', error)
          this.$message.error('操作失败：' + error.message)
        })
    }
  }
}
</script>

<style scoped>
.section-page {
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