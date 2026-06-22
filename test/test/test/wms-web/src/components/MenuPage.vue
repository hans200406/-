<template>
  <div>
    <!-- 顶部预留位置 -->
    <div>
      <el-button type="primary" @click="loadData">刷新</el-button>
      <el-button type="success" @click="openAddDialog" style="margin-left: 5px;">新增菜单</el-button>
    </div>
    
    <!-- 菜单表格 -->
    <el-table :data="tableData" style="margin-top: 5px;" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border>
      <el-table-column prop="id" label="ID" width="80">
      </el-table-column>
      <el-table-column prop="name" label="菜单名称" width="200">
        <template slot-scope="scope">
          <!-- 只有系统管理菜单显示箭头 -->
          <span v-if="scope.row.code === 'system'" style="cursor: pointer; margin-right: 8px;" @click="toggleExpand(scope.row)">
            <i class="el-icon-arrow-right" v-if="!scope.row.expanded"></i>
            <i class="el-icon-arrow-down" v-else></i>
          </span>
          {{ scope.row.name }}
        </template>
      </el-table-column>
      <el-table-column prop="code" label="菜单编码" width="150">
      </el-table-column>
      <el-table-column prop="type" label="类型" width="100">
        <template slot-scope="scope">
          <el-tag size="small" type="primary">{{scope.row.type === 'menu' ? '菜单' : '按钮'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路由路径" width="200">
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80">
      </el-table-column>
      <el-table-column prop="isShow" label="显示" width="100">
        <template slot-scope="scope">
          <el-tag size="small" :type="scope.row.isShow === 'Y' ? 'success' : 'info'">{{scope.row.isShow === 'Y' ? '显示' : '隐藏'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag size="small" :type="scope.row.status === 'Y' ? 'success' : 'danger'">{{scope.row.status === 'Y' ? '正常' : '禁用'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operate" label="操作">
        <template slot-scope="scope">
          <el-button size="mini" type="primary" @click="editMenu(scope.row)">编辑</el-button>
          <el-popconfirm
            title="确认隐藏吗？"
            placement="bottom"
            @confirm="hideMenu(scope.row)"
          >
            <el-button size="mini" type="warning" style="margin-left: 5px;" slot="reference">{{ scope.row.isShow === 'Y' ? '隐藏' : '显示' }}</el-button>
          </el-popconfirm>
          <el-popconfirm
            title="确认禁用吗？"
            placement="bottom"
            @confirm="disableMenu(scope.row)"
          >
            <el-button size="mini" type="danger" style="margin-left: 5px;" slot="reference">{{ scope.row.status === 'Y' ? '禁用' : '启用' }}</el-button>
          </el-popconfirm>
          <el-button size="mini" type="danger" style="margin-left: 5px;" @click="deleteMenu(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 二级菜单 -->
    <div v-if="expandedMenus.length > 0" style="margin-left: 0px; margin-top: 0px;">
      <el-table :data="expandedMenus" border :show-header="false" :cell-style="{padding: '12px 0'}">
        <el-table-column prop="id" width="80">
        </el-table-column>
        <el-table-column prop="name" width="200">
          <template slot-scope="scope">
            <!-- 二级菜单缩进显示 -->
            <span style="margin-left: 28px;">{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="code" width="150">
        </el-table-column>
        <el-table-column prop="type" width="100">
          <template slot-scope="scope">
            <el-tag size="small" type="primary">{{scope.row.type === 'menu' ? '菜单' : '按钮'}}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" width="200">
        </el-table-column>
        <el-table-column prop="sort" width="80">
        </el-table-column>
        <el-table-column prop="isShow" width="100">
          <template slot-scope="scope">
            <el-tag size="small" :type="scope.row.isShow === 'Y' ? 'success' : 'info'">{{scope.row.isShow === 'Y' ? '显示' : '隐藏'}}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" width="100">
          <template slot-scope="scope">
            <el-tag size="small" :type="scope.row.status === 'Y' ? 'success' : 'danger'">{{scope.row.status === 'Y' ? '正常' : '禁用'}}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operate">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="editMenu(scope.row)">编辑</el-button>
          <el-popconfirm
            title="确认隐藏吗？"
            placement="bottom"
            @confirm="hideMenu(scope.row)"
          >
            <el-button size="mini" type="warning" style="margin-left: 5px;" slot="reference">{{ scope.row.isShow === 'Y' ? '隐藏' : '显示' }}</el-button>
          </el-popconfirm>
          <el-popconfirm
            title="确认禁用吗？"
            placement="bottom"
            @confirm="disableMenu(scope.row)"
          >
            <el-button size="mini" type="danger" style="margin-left: 5px;" slot="reference">{{ scope.row.status === 'Y' ? '禁用' : '启用' }}</el-button>
          </el-popconfirm>
          <el-button size="mini" type="danger" style="margin-left: 5px;" @click="deleteMenu(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 编辑弹窗 -->
    <el-dialog
      title="编辑菜单"
      :visible.sync="dialogVisible"
      width="500px"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="菜单名称">
          <el-input v-model="form.name" placeholder="请输入菜单名称"></el-input>
        </el-form-item>
        <el-form-item label="菜单编码">
          <el-input v-model="form.code" placeholder="请输入菜单编码"></el-input>
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="form.path" placeholder="请输入路由路径"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" placeholder="请输入排序"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEdit">确定</el-button>
      </span>
    </el-dialog>
    
    <!-- 新增菜单弹窗 -->
    <el-dialog
      title="新增菜单"
      :visible.sync="addDialogVisible"
      width="500px" 
    >
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="菜单名称">
          <el-input v-model="addForm.name" placeholder="请输入菜单名称"></el-input>
        </el-form-item>
        <el-form-item label="菜单编码">
          <el-input v-model="addForm.code" placeholder="请输入菜单编码"></el-input>
        </el-form-item>
        <el-form-item label="路由路径">
          <el-input v-model="addForm.path" placeholder="请输入路由路径"></el-input>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="addForm.sort" :min="0" placeholder="请输入排序"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAdd">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "MenuPage",
  data() {
    return {
      tableData: [],
      expandedMenus: [],
      allMenus: [],
      dialogVisible: false,
      addDialogVisible: false,
      form: {
        id: '',
        name: '',
        code: '',
        path: '',
        sort: 0
      },
      addForm: {
        name: '',
        code: '',
        type: 'menu',
        path: '',
        sort: 0,
        isShow: 'Y',
        status: 'Y'
      }
    }
  },
  methods: {
    loadData() {
      this.$axios.get(this.$httpUrl + '/menu/list').then(res => res.data).then(res => {
        console.log('原始数据:', res)
        // 从value字段中获取菜单数据
        const menuList = res.value || res
        console.log('菜单数据:', menuList)
        
        // 保存所有菜单数据
        this.allMenus = menuList
        
        // 只显示系统管理菜单
        this.tableData = menuList.filter(item => item.code === 'system')
        console.log('系统管理菜单:', this.tableData)
      })
    },
    toggleExpand(menu) {
      // 切换展开状态
      menu.expanded = !menu.expanded
      
      if (menu.expanded) {
        // 展开时显示所有二级菜单
        this.expandedMenus = this.allMenus.filter(item => item.code !== 'system')
        console.log('展开二级菜单:', this.expandedMenus)
      } else {
        // 收起时清空二级菜单
        this.expandedMenus = []
      }
    },
    editMenu(menu) {
      // 打开编辑弹窗并填充表单数据
      this.form = {
        id: menu.id,
        name: menu.name,
        code: menu.code,
        path: menu.path,
        sort: menu.sort
      }
      this.dialogVisible = true
    },
    saveEdit() {
      // 保存编辑
      this.$axios.post(this.$httpUrl + '/menu/update', this.form).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.$message.success('编辑成功')
          this.dialogVisible = false
          this.loadData()
        } else {
          this.$message.error('编辑失败')
        }
      })
    },
    openAddDialog() {
      // 打开新增菜单弹窗
      // 获取现有菜单的最大id
      let maxId = 0
      if (this.allMenus.length > 0) {
        maxId = Math.max(...this.allMenus.map(item => item.id))
      }
      
      this.addForm = {
        id: maxId + 1,
        name: '',
        code: '',
        type: 'menu',
        path: '',
        sort: 0,
        isShow: 'Y',
        status: 'Y'
      }
      this.addDialogVisible = true
    },
    saveAdd() {
      // 保存新增菜单
      const url = this.$httpUrl + '/menu/save'
      const data = this.addForm
      console.log('请求URL:', url)
      console.log('请求参数:', data)
      console.log('请求参数类型:', typeof data)
      console.log('请求参数JSON:', JSON.stringify(data))
      
      this.$axios({
        url: url,
        method: 'post',
        data: data,
        headers: {
          'Content-Type': 'application/json'
        }
      })
        .then(res => {
          console.log('响应数据:', res)
          return res.data
        })
        .then(res => {
          console.log('处理后数据:', res)
          if (res.code === 200) {
            this.$message.success('新增成功')
            this.addDialogVisible = false
            this.loadData()
          } else {
            this.$message.error('新增失败')
          }
        })
        .catch(error => {
          console.error('错误信息:', error)
          console.error('错误配置:', error.config)
          console.error('错误响应:', error.response)
          this.$message.error('新增失败：' + error.message)
        })
    },
    hideMenu(menu) {
      // 隐藏/显示菜单
      const newIsShow = menu.isShow === 'Y' ? 'N' : 'Y'
      const newStatus = newIsShow === 'N' ? 'N' : 'Y'
      
      this.$axios.post(this.$httpUrl + '/menu/update', {
        id: menu.id,
        isShow: newIsShow,
        status: newStatus
      }).then(res => res.data).then(res => {
        if (res.code === 200) {
          // 更新本地数据
          menu.isShow = newIsShow
          menu.status = newStatus
          this.$message.success('操作成功')
        } else {
          this.$message.error('操作失败')
        }
      })
    },
    disableMenu(menu) {
      // 禁用/启用菜单
      const newStatus = menu.status === 'Y' ? 'N' : 'Y'
      
      this.$axios.post(this.$httpUrl + '/menu/update', {
        id: menu.id,
        status: newStatus
      }).then(res => res.data).then(res => {
        if (res.code === 200) {
          // 更新本地数据
          menu.status = newStatus
          this.$message.success('操作成功')
        } else {
          this.$message.error('操作失败')
        }
      })
    },
    deleteMenu(menu) {
      // 删除菜单
      this.$confirm('确定要删除这个菜单吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.get(this.$httpUrl + '/menu/del', {
          params: { id: menu.id }
        }).then(res => res.data).then(res => {
          if (res.code === 200) {
            this.$message.success('删除成功')
            // 重新加载数据
            this.loadData()
          } else {
            this.$message.error('删除失败')
          }
        })
      }).catch(() => {
        // 取消删除
      })
    }
  },
  mounted() {
    this.loadData();
  }
}
</script>

<style scoped>
</style>
