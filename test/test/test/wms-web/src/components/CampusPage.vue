<template>
  <div class="campus-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-input v-model="searchForm.campusName" placeholder="请输入校区名称" suffix-icon="el-icon-search" style="width: 200px;"
                @keyup.enter.native="loadData"></el-input>
      <el-select v-model="searchForm.status" placeholder="请选择状态" style="margin-left: 5px">
        <el-option label="全部" value=""></el-option>
        <el-option label="启用" value="1"></el-option>
        <el-option label="禁用" value="0"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增校区</el-button>
    </div>

    <div class="table-area" style="margin-top: -15px; margin-left: -13px;">
      <el-table :data="campusList" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="campusCode" label="校区编码" width="150"></el-table-column>
        <el-table-column prop="campusName" label="校区名称" width="150"></el-table-column>
        <el-table-column prop="address" label="地址" width="200"></el-table-column>
        <el-table-column prop="contactPerson" label="联系人" width="120"></el-table-column>
        <el-table-column prop="contactPhone" label="联系电话" width="150"></el-table-column>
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
                @confirm="deleteCampus(scope.row.id)"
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
      <el-form :model="currentCampus" label-width="100px">
        <el-form-item label="校区编码">
          <el-col :span="20">
            <el-input v-model="currentCampus.campusCode" placeholder="请输入校区编码"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="校区名称">
          <el-col :span="20">
            <el-input v-model="currentCampus.campusName" placeholder="请输入校区名称"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="地址">
          <el-col :span="20">
            <el-input v-model="currentCampus.address" placeholder="请输入地址"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="联系人">
          <el-col :span="20">
            <el-input v-model="currentCampus.contactPerson" placeholder="请输入联系人"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-col :span="20">
            <el-input v-model="currentCampus.contactPhone" placeholder="请输入联系电话"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="状态">
          <el-col :span="20">
            <el-switch v-model="currentCampus.status" :active-value="1" :inactive-value="0"></el-switch>
          </el-col>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCampus">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      campusList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: {
        campusName: '',
        status: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      currentCampus: {
        id: null,
        campusCode: '',
        campusName: '',
        address: '',
        contactPerson: '',
        contactPhone: '',
        status: 1
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.$axios.get(this.$httpUrl + '/campus/list', {
        params: {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          campusName: this.searchForm.campusName,
          status: this.searchForm.status
        }
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.campusList = res.data
            this.total = res.total
          } else {
            this.$message.error('获取校区数据失败')
          }
        })
        .catch(error => {
          console.error('获取校区数据失败', error)
          this.$message.error('获取校区数据失败：' + error.message)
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
        campusName: '',
        status: ''
      }
      this.loadData()
    },

    openAddDialog() {
      this.dialogTitle = '新增校区'
      this.currentCampus = {
        id: null,
        campusCode: '',
        campusName: '',
        address: '',
        contactPerson: '',
        contactPhone: '',
        status: 1
      }
      this.dialogVisible = true
    },

    openEditDialog(row) {
      this.dialogTitle = '编辑校区'
      this.currentCampus = {
        id: row.id,
        campusCode: row.campusCode,
        campusName: row.campusName,
        address: row.address,
        contactPerson: row.contactPerson,
        contactPhone: row.contactPhone,
        status: row.status
      }
      this.dialogVisible = true
    },

    saveCampus() {
      if (!this.currentCampus.campusCode) {
        this.$message.error('请输入校区编码')
        return
      }

      if (!this.currentCampus.campusName) {
        this.$message.error('请输入校区名称')
        return
      }

      if (this.currentCampus.id) {
        this.$axios.post(this.$httpUrl + '/campus/update', this.currentCampus)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('编辑成功')
              this.loadData()
            } else {
              this.$message.error('编辑失败')
            }
          })
          .catch(error => {
            console.error('编辑校区失败', error)
            this.$message.error('编辑失败：' + error.message)
          })
      } else {
        this.$axios.post(this.$httpUrl + '/campus/add', this.currentCampus)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('新增成功')
              this.loadData()
            } else {
              this.$message.error('新增失败')
            }
          })
          .catch(error => {
            console.error('新增校区失败', error)
            this.$message.error('新增失败：' + error.message)
          })
      }

      this.dialogVisible = false
    },

    deleteCampus(id) {
      this.$axios.post(this.$httpUrl + '/campus/delete/' + id)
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
          console.error('删除校区失败', error)
          this.$message.error('删除失败：' + error.message)
        })
    },

    changeStatus(id) {
      this.$axios.post(this.$httpUrl + '/campus/status/' + id)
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
          console.error('改变校区状态失败', error)
          this.$message.error('操作失败：' + error.message)
        })
    }
  }
}
</script>

<style scoped>
.campus-page {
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
