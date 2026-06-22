<template>
  <div style="padding: 0px;">
    <div style="margin-bottom: 20px; display: flex; align-items: center; justify-content: space-between;">
      <div style="display: flex; align-items: center;">
        <el-input v-model="configKey" placeholder="请输入配置Key" suffix-icon="el-icon-search" style="width: 200px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="configName" placeholder="请输入配置名称" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-input v-model="configGroup" placeholder="请输入分组" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px" @keyup.enter.native="loadData"></el-input>
        <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
        <el-button type="success" style="margin-left: 5px" @click="resetParam">重置</el-button>
      </div>
      <div>
        <el-button type="primary" @click="openAddDialog">新增配置</el-button>
        <el-button @click="loadData" style="margin-left: 5px;">刷新</el-button>
      </div>
    </div>
    
    <el-table :data="tableData" border style="width: 100%; margin-top: -13.5px;" :header-cell-style="{background:' #f3f6fd',color:'#555'}">
      <el-table-column prop="id" label="ID" width="80">
      </el-table-column>
      <el-table-column prop="configKey" label="配置Key" width="200">
      </el-table-column>
      <el-table-column prop="configValue" label="配置值" width="200">
      </el-table-column>
      <el-table-column prop="configName" label="配置名称" width="200">
      </el-table-column>
      <el-table-column prop="configGroup" label="分组" width="200">
      </el-table-column>
      <el-table-column prop="remark" label="备注">
      </el-table-column>
      <el-table-column prop="operate" label="操作" width="200">
        <template slot-scope="scope">
          <el-button size="small" type="success" @click="editConfig(scope.row)">编辑</el-button>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="deleteConfig(scope.row)"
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
    
    <!-- 编辑配置弹窗 -->
    <el-dialog
      title="编辑配置"
      :visible.sync="dialogVisible"
      width="500px"
    >
      <el-form ref="form" :model="form" label-width="80px">
        <el-form-item label="配置Key">
          <el-input v-model="form.configKey" placeholder="请输入配置Key"></el-input>
        </el-form-item>
        <el-form-item label="配置值">
          <el-input v-model="form.configValue" placeholder="请输入配置值"></el-input>
        </el-form-item>
        <el-form-item label="配置名称">
          <el-input v-model="form.configName" placeholder="请输入配置名称"></el-input>
        </el-form-item>
        <el-form-item label="分组">
          <el-input v-model="form.configGroup" placeholder="请输入分组"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="form.remark" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="updateConfig">确定</el-button>
      </span>
    </el-dialog>
    
    <!-- 新增配置弹窗 -->
    <el-dialog
      title="新增配置"
      :visible.sync="addDialogVisible"
      width="500px"
    >
      <el-form ref="addForm" :model="addForm" label-width="80px">
        <el-form-item label="配置Key">
          <el-input v-model="addForm.configKey" placeholder="请输入配置Key"></el-input>
        </el-form-item>
        <el-form-item label="配置值">
          <el-input v-model="addForm.configValue" placeholder="请输入配置值"></el-input>
        </el-form-item>
        <el-form-item label="配置名称">
          <el-input v-model="addForm.configName" placeholder="请输入配置名称"></el-input>
        </el-form-item>
        <el-form-item label="分组">
          <el-input v-model="addForm.configGroup" placeholder="请输入分组"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="addForm.remark" placeholder="请输入备注"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveConfig">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "SystemConfigPage",
  data() {
    return {
      tableData: [],
      dialogVisible: false,
      addDialogVisible: false,
      configKey: '',
      configName: '',
      configGroup: '',
      pageSize: 10,
      pageNum: 1,
      total: 0,
      form: {
        id: '',
        configKey: '',
        configValue: '',
        configName: '',
        configGroup: '',
        remark: ''
      },
      addForm: {
        configKey: '',
        configValue: '',
        configName: '',
        configGroup: '',
        remark: ''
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
        configKey: this.configKey,
        configName: this.configName,
        configGroup: this.configGroup,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }
      
      this.$axios.get(this.$httpUrl + '/system/config/list', { params }).then(res => res.data).then(res => {
        console.log('系统配置数据:', res)
        // 确保tableData始终是一个数组
        let configList = []
        let totalCount = 0
        if (res && typeof res === 'object') {
          if (Array.isArray(res)) {
            // 如果res是数组，直接使用
            configList = res
            totalCount = res.length
          } else if (res.data) {
            if (Array.isArray(res.data)) {
              // 如果res.data是数组，直接使用
              configList = res.data
              totalCount = res.total || res.data.length
            } else if (typeof res.data === 'object' && res.data.data && Array.isArray(res.data.data)) {
              // 如果res.data是对象且有data字段，使用res.data.data
              configList = res.data.data
              totalCount = res.data.total || res.data.data.length
            } else {
              console.error('res.data不是数组:', res.data)
            }
          } else if (res.value) {
            // 如果res是对象且有value字段，使用value字段
            if (Array.isArray(res.value)) {
              configList = res.value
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
        
        console.log('处理后系统配置数据:', configList)
        this.tableData = configList
        this.total = totalCount
      })
    },
    resetParam() {
      this.configKey = ''
      this.configName = ''
      this.configGroup = ''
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
    editConfig(config) {
      this.form = {...config}
      this.dialogVisible = true
    },
    updateConfig() {
      this.$axios.put(this.$httpUrl + '/system/config/update', this.form).then(res => res.data).then(res => {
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
        configKey: '',
        configValue: '',
        configName: '',
        configGroup: '',
        remark: ''
      }
      this.addDialogVisible = true
    },
    saveConfig() {
      this.$axios.post(this.$httpUrl + '/system/config/save', this.addForm).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.addDialogVisible = false
          this.loadData()
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    deleteConfig(config) {
      this.$axios.delete(this.$httpUrl + '/system/config/delete/' + config.id).then(res => res.data).then(res => {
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