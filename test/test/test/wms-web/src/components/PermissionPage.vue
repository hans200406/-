<template>
  <div style="padding: 20px;">
    <div style="margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center;">
      <div>
        <el-button type="primary" size="small" @click="expandAll">全部展开</el-button>
        <el-button type="primary" size="small" @click="collapseAll" style="margin-left: 5px;">全部折叠</el-button>
      </div>
      <div>
        <el-button type="primary" size="small" @click="loadData">刷新</el-button>
        <el-button type="success" size="small" @click="openAddDialog" style="margin-left: 5px;">新增权限</el-button>
      </div>
    </div>

    <el-table
      ref="permissionTable"
      :data="tableData"
      style="width: 100%"
      border
      row-key="id"
      :tree-props="{children: 'children'}"
      :header-cell-style="{background:'#f3f6fd',color:'#555'}"
    >
      <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
      <el-table-column prop="name" label="权限名称" width="200">
        <template slot-scope="scope">
          <span>{{ scope.row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="code" label="权限编码" width="200"></el-table-column>
      <el-table-column prop="type" label="类型" width="120" align="center">
        <template slot-scope="scope">
          <el-tag size="small" :type="scope.row.type === '1' ? 'primary' : 'warning'">
            {{ scope.row.type === '1' ? '菜单权限' : '按钮权限' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="apiPath" label="API路径" width="200"></el-table-column>
      <el-table-column prop="sort" label="排序" width="80" align="center"></el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template slot-scope="scope">
          <el-tag size="small" :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="success" @click="openAddChildDialog(scope.row)">新增下级</el-button>
          <el-button size="mini" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="deletePermission(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="100px" style="padding-right: 20px;">
        <el-form-item label="权限名称" required>
          <el-input v-model="form.name" placeholder="请输入权限名称"></el-input>
        </el-form-item>
        <el-form-item label="权限编码" required>
          <el-input v-model="form.code" placeholder="如：system:user:list" :disabled="isEdit"></el-input>
        </el-form-item>
        <el-form-item label="父级权限">
          <el-select v-model="form.parentId" placeholder="请选择父级权限" style="width: 100%;" :disabled="isEdit">
            <el-option label="无（顶级权限）" :value="0"></el-option>
            <el-option
              v-for="item in parentOptions"
              :key="item.id"
              :label="item.name + ' (' + item.code + ')'"
              :value="item.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="权限类型">
          <el-select v-model="form.type" placeholder="请选择权限类型" style="width: 100%;">
            <el-option label="菜单权限" value="1"></el-option>
            <el-option label="按钮权限" value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="API路径">
          <el-input v-model="form.apiPath" placeholder="如：/api/users"></el-input>
        </el-form-item>
        <el-form-item label="HTTP方法">
          <el-select v-model="form.httpMethod" placeholder="请选择HTTP方法" style="width: 100%;">
            <el-option label="不限" value=""></el-option>
            <el-option label="GET" value="GET"></el-option>
            <el-option label="POST" value="POST"></el-option>
            <el-option label="PUT" value="PUT"></el-option>
            <el-option label="DELETE" value="DELETE"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序号">
          <el-input-number v-model="form.sort" :min="0" :max="9999" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveForm">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'PermissionPage',
  data() {
    return {
      tableData: [],
      allData: [],
      dialogVisible: false,
      dialogTitle: '新增权限',
      isEdit: false,
      parentOptions: [],
      form: {
        id: null,
        name: '',
        code: '',
        parentId: 0,
        type: '1',
        apiPath: '',
        httpMethod: '',
        sort: 0,
        status: 1
      }
    }
  },
  methods: {
    loadData() {
      this.$axios.get(this.$httpUrl + '/permission/list').then(res => res.data).then(res => {
        if (res.code === 200) {
          this.allData = res.data || []
          this.tableData = this.buildTree(this.allData)
        }
      })
    },
    buildTree(list) {
      const map = {}
      const roots = []
      list.forEach(item => {
        item.children = []
        map[item.id] = item
      })
      list.forEach(item => {
        if (item.parentId && item.parentId !== 0 && map[item.parentId]) {
          map[item.parentId].children.push(item)
        } else {
          roots.push(item)
        }
      })
      return roots
    },
    expandAll() {
      const expandAllRows = (items) => {
        items.forEach(item => {
          if (this.$refs.permissionTable) {
            this.$refs.permissionTable.toggleRowExpansion(item, true)
          }
          if (item.children && item.children.length > 0) {
            expandAllRows(item.children)
          }
        })
      }
      expandAllRows(this.tableData)
    },
    collapseAll() {
      const collapseAllRows = (items) => {
        items.forEach(item => {
          if (this.$refs.permissionTable) {
            this.$refs.permissionTable.toggleRowExpansion(item, false)
          }
          if (item.children && item.children.length > 0) {
            collapseAllRows(item.children)
          }
        })
      }
      collapseAllRows(this.tableData)
    },
    openAddDialog() {
      this.dialogTitle = '新增权限'
      this.isEdit = false
      this.form = {
        id: null,
        name: '',
        code: '',
        parentId: 0,
        type: '1',
        apiPath: '',
        httpMethod: '',
        sort: 0,
        status: 1
      }
      this.parentOptions = this.allData.filter(item => item.type === '1')
      this.dialogVisible = true
    },
    openAddChildDialog(row) {
      this.dialogTitle = '新增权限'
      this.isEdit = false
      this.form = {
        id: null,
        name: '',
        code: '',
        parentId: row.id,
        type: '1',
        apiPath: '',
        httpMethod: '',
        sort: 0,
        status: 1
      }
      this.parentOptions = this.allData.filter(item => item.type === '1')
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑权限'
      this.isEdit = true
      this.form = {
        id: row.id,
        name: row.name,
        code: row.code,
        parentId: row.parentId || 0,
        type: row.type || '1',
        apiPath: row.apiPath || '',
        httpMethod: row.httpMethod || '',
        sort: row.sort || 0,
        status: row.status
      }
      this.parentOptions = this.allData.filter(item => item.type === '1' && item.id !== row.id)
      this.dialogVisible = true
    },
    // 根据权限名称自动设置HTTP方法
    autoSetHttpMethod() {
      const name = this.form.name
      if (name.includes('查看') || name.includes('列表')) {
        this.form.httpMethod = 'GET'
      } else if (name.includes('新增')) {
        this.form.httpMethod = 'POST'
      } else if (name.includes('编辑')) {
        this.form.httpMethod = 'POST'
      } else if (name.includes('删除')) {
        this.form.httpMethod = 'DELETE'
      } else {
        this.form.httpMethod = ''
      }
    },
    saveForm() {
      if (!this.form.name || !this.form.code) {
        this.$message.warning('请填写权限名称和权限编码')
        return
      }
      // 自动设置HTTP方法
      this.autoSetHttpMethod()
      const url = this.isEdit ? '/permission/update' : '/permission/save'
      const data = { ...this.form }
      if (data.parentId === 0) {
        data.parentId = null
      }
      this.$axios.post(this.$httpUrl + url, data).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.$message.success(this.isEdit ? '编辑成功' : '新增成功')
          this.dialogVisible = false
          this.loadData()
        } else {
          this.$message.error(this.isEdit ? '编辑失败' : '新增失败')
        }
      })
    },
    deletePermission(row) {
      this.$confirm('确定要删除该权限吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.get(this.$httpUrl + '/permission/del', {
          params: { id: row.id }
        }).then(res => res.data).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            this.loadData()
          } else {
            this.$message.error('删除失败')
          }
        })
      }).catch(() => {})
    }
  },
  mounted() {
    this.loadData()
  }
}
</script>

<style scoped>
</style>
