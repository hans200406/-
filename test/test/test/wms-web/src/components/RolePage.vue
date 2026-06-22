<template>
  <div>
    <div style="margin-bottom: 5px;">
      <el-input v-model="name" placeholder="请输入角色名称" suffix-icon="el-icon-search" style="width: 200px"
                @keyup.enter.native="loadPost"></el-input>
      <el-input v-model="code" placeholder="请输入角色编码" suffix-icon="el-icon-search" style="width: 200px; margin-left: 5px"
                @keyup.enter.native="loadPost"></el-input>
      <el-select v-model="status" placeholder="全部状态" style="margin-left: 5px">
        <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value">
        </el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadPost">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetParam">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="add">新增</el-button>
    </div>
    <el-table :data="tableData" :header-cell-style="{background:' #f3f6fd',color:'#555'}" border>
      <el-table-column prop="id" label="ID" width="100">
      </el-table-column>
      <el-table-column prop="name" label="角色名称" width="180">
      </el-table-column>
      <el-table-column prop="code" label="角色编码" width="180">
      </el-table-column>
      <el-table-column prop="description" label="描述" width="350">
      </el-table-column>
      <el-table-column prop="dataScope" label="数据范围" width="200">
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 'Y' ? 'success' : 'danger'" disable-transitions>{{scope.row.status === 'Y' ? '正常' : '禁用'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operate" label="操作">
        <template slot-scope="scope">
          <el-button size="small" type="success" @click="assignMenus(scope.row)" v-if="scope.row.code !== 'SuperAdmin'">分配菜单</el-button>
          <el-button size="small" type="primary" @click="mod(scope.row)">编辑</el-button>
          <el-popconfirm
              :title="scope.row.status === 'Y' ? '确定禁用吗？' : '确定启用吗？'"
              @confirm="toggleStatus(scope.row)"
              style="margin-left: 5px">
            <el-button size="small" type="warning" slot="reference">
              {{scope.row.status === 'Y' ? '禁用' : '启用'}}
            </el-button>
          </el-popconfirm>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="del(scope.row.id)"
              style="margin-left: 5px">
            <el-button size="small" type="danger" slot="reference">删除</el-button>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
        :title="dialogTitle"
        :visible.sync="centerDialogVisible"
        width="30%"
        center>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="角色名称" prop="name">
          <el-col :span="20">
            <el-input v-model="form.name" placeholder="请输入角色名称"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-col :span="20">
            <el-input v-model="form.code" placeholder="请输入角色编码"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-col :span="20">
            <el-input v-model="form.description" placeholder="请输入描述" type="textarea" :rows="3"></el-input>
          </el-col>
        </el-form-item>
        <el-form-item label="数据范围" prop="dataScope">
          <el-col :span="20">
            <el-select v-model="form.dataScope" placeholder="请选择数据范围">
              <el-option label="全部数据" value="全部数据"></el-option>
              <el-option label="本机构数据" value="本机构数据"></el-option>
              <el-option label="本部门数据" value="本部门数据"></el-option>
              <el-option label="个人数据" value="个人数据"></el-option>
            </el-select>
          </el-col>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-col :span="20">
            <el-input-number v-model="form.sort" :min="0" :max="999" label="排序"></el-input-number>
          </el-col>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="centerDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </span>
    </el-dialog>

    <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[2, 5, 10, 20]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
    </el-pagination>

    <!-- 分配菜单对话框 -->
    <el-dialog
        :title="'分配菜单 - ' + currentRoleName"
        :visible.sync="menuDialogVisible"
        width="800px"
        center
        :close-on-click-modal="false">
      <div class="menu-assign-container">
        <div class="menu-assign-header">
          <div class="menu-assign-info">
            <i class="el-icon-s-operation"></i>
            <span>请为角色 <strong>{{ currentRoleName }}</strong> 勾选可见的菜单项</span>
          </div>
          <div class="menu-assign-count">
            <el-tag type="success" size="medium">
              已选 <strong>{{ checkedMenuIds.length }}</strong> 个菜单
            </el-tag>
          </div>
        </div>
        <div class="menu-assign-tree">
          <el-tree
            ref="menuTree"
            :data="menuTreeData"
            show-checkbox
            node-key="id"
            :props="{ label: 'label', children: 'children' }"
            :default-checked-keys="checkedMenuIds"
            default-expand-all
            highlight-current
            @check="onMenuCheck">
            <span class="custom-tree-node" slot-scope="{ node, data }">
              <span class="tree-node-label">
                <i :class="data.children && data.children.length > 0 ? 'el-icon-folder-opened' : 'el-icon-document'"></i>
                {{ node.label }}
              </span>
            </span>
          </el-tree>
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="menuDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="saveMenuAssign" :loading="savingMenus">
          <i class="el-icon-check"></i> 保存分配
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: "RolePage",
  data() {
    return {
      tableData: [],
      pageSize: 10,
      pageNum: 1,
      total: 0,
      name: '',
      code: '',
      status: '',
      statusOptions: [
        { label: '正常', value: 'Y' },
        { label: '禁用', value: 'N' }
      ],
      centerDialogVisible: false,
      dialogTitle: '',
      form: {
        id: null,
        name: '',
        code: '',
        description: '',
        dataScope: '',
        status: 'Y',
        sort: 0
      },
      rules: {
        name: [
          { required: true, message: '请输入角色名称', trigger: 'blur' }
        ],
        code: [
          { required: true, message: '请输入角色编码', trigger: 'blur' }
        ]
      },
      // 菜单分配相关
      menuDialogVisible: false,
      menuTreeData: [],
      checkedMenuIds: [],
      currentRoleId: null,
      currentRoleName: '',
      savingMenus: false
    }
  },
  methods: {
    resetForm() {
      this.$refs.form.resetFields();
      this.form.id = null;
    },
    del(id) {
      console.log(id)
      this.$axios.get(this.$httpUrl + '/role/del?id=' + id).then(res => res.data).then(res => {
        console.log(res)
        if (res.code == 200) {
          this.$message({
            message: '操作成功！',
            type: 'success'
          });
          this.loadPost()
        } else {
          this.$message({
            message: '操作失败！',
            type: 'error'
          });
        }
      })
    },
    mod(row) {
      console.log(row)
      this.centerDialogVisible = true
      this.dialogTitle = '编辑角色'
      this.$nextTick(() => {
        this.form.id = row.id
        this.form.name = row.name
        this.form.code = row.code
        this.form.description = row.description
        this.form.dataScope = row.dataScope
        this.form.status = row.status
        this.form.sort = row.sort
      })
    },
    add() {
      this.centerDialogVisible = true
      this.dialogTitle = '新增角色'
      this.$nextTick(() => {
        this.resetForm()
      })
    },
    doSave() {
      this.$axios.post(this.$httpUrl + '/role/save', this.form).then(res => res.data).then(res => {
        console.log(res)
        if (res.code == 200) {
          this.$message({
            message: '操作成功！',
            type: 'success'
          });
          this.centerDialogVisible = false
          this.loadPost()
          this.resetForm()
        } else {
          this.$message({
            message: '操作失败！',
            type: 'error'
          });
        }
      })
    },
    toggleStatus(row) {
      const newStatus = row.status === 'Y' ? 'N' : 'Y';
      this.$axios.post(this.$httpUrl + '/role/update', {
        id: row.id,
        status: newStatus
      }).then(res => res.data).then(res => {
        console.log(res)
        if (res.code == 200) {
          this.$message({
            message: '操作成功！',
            type: 'success'
          });
          this.loadPost()
        } else {
          this.$message({
            message: '操作失败！',
            type: 'error'
          });
        }
      })
    },
    doMod() {
      this.$axios.post(this.$httpUrl + '/role/update', this.form).then(res => res.data).then(res => {
        console.log(res)
        if (res.code == 200) {
          this.$message({
            message: '操作成功！',
            type: 'success'
          });
          this.centerDialogVisible = false
          this.loadPost()
          this.resetForm()
        } else {
          this.$message({
            message: '操作失败！',
            type: 'error'
          });
        }
      })
    },
    save() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          if (this.form.id) {
            this.doMod()
          } else {
            this.doSave()
          }
        } else {
          console.log('验证失败');
          return false;
        }
      });
    },
    loadPost() {
      this.$axios.post(this.$httpUrl + '/role/listPageC1', {
        pageSize: this.pageSize,
        pageNum: this.pageNum,
        param: {
          name: this.name,
          code: this.code,
          status: this.status
        }
      }).then(res => res.data).then(res => {
        console.log(res)
        if (res.code == 200) {
          this.tableData = res.data
          this.total = res.total
        } else {
          alert('获取数据失败')
        }
      })
    },
    resetParam() {
      this.name = '';
      this.code = '';
      this.status = '';
    },
    handleSizeChange(val) {
      console.log(`每页 ${val} 条`);
      this.pageNum = 1
      this.pageSize = val
      this.loadPost()
    },
    handleCurrentChange(val) {
      console.log(`当前页: ${val}`);
      this.pageNum = val
      this.loadPost()
    },
    // 分配菜单
    assignMenus(row) {
      this.currentRoleId = row.id;
      this.currentRoleName = row.name;
      this.checkedMenuIds = [];
      
      // 并行加载菜单树和已有分配，全部加载完后再打开对话框
      Promise.all([
        this.$axios.get(this.$httpUrl + '/menu/tree'),
        this.$axios.get(this.$httpUrl + '/role/' + row.id + '/menus')
      ]).then(([treeRes, menusRes]) => {
        if (treeRes.data.code === 200) {
          this.menuTreeData = treeRes.data.data;
        }
        const allMenuIds = (menusRes.data.code === 200) ? (menusRes.data.data || []) : [];
        // 只设置叶子节点为选中（父节点状态由树自动计算）
        const leafIds = this.getLeafIds(this.menuTreeData);
        this.checkedMenuIds = allMenuIds.filter(id => leafIds.includes(id));
        // 数据就绪后打开对话框，树会在挂载时用 default-checked-keys 正确初始化
        this.menuDialogVisible = true;
      });
    },
    // 获取树中所有叶子节点的ID
    getLeafIds(treeData) {
      const ids = [];
      const walk = (nodes) => {
        if (!nodes) return;
        nodes.forEach(node => {
          if (node.children && node.children.length > 0) {
            walk(node.children);
          } else {
            ids.push(node.id);
          }
        });
      };
      walk(treeData);
      return ids;
    },
    onMenuCheck() {
      // 只统计完全勾选的节点（不包括半选状态）
      const checkedKeys = this.$refs.menuTree.getCheckedKeys();
      this.checkedMenuIds = checkedKeys;
    },
    saveMenuAssign() {
      const checkedKeys = this.$refs.menuTree.getCheckedKeys();
      
      this.savingMenus = true;
      this.$axios.post(this.$httpUrl + '/role/' + this.currentRoleId + '/menus', checkedKeys).then(res => res.data).then(res => {
        if (res.code === 200) {
          this.$message({ message: '菜单分配成功！', type: 'success' });
          this.menuDialogVisible = false;
        } else {
          this.$message({ message: '菜单分配失败！', type: 'error' });
        }
      }).finally(() => {
        this.savingMenus = false;
      });
    }
  },
  beforeMount() {
    this.loadPost();
  }
}
</script>

<style scoped>
.menu-assign-container {
  padding: 0;
}
.menu-assign-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  margin-bottom: 16px;
  color: #fff;
}
.menu-assign-info {
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.menu-assign-info i {
  font-size: 18px;
}
.menu-assign-info strong {
  color: #ffd04b;
}
.menu-assign-count {
  flex-shrink: 0;
}
.menu-assign-count .el-tag {
  background: rgba(255,255,255,0.2);
  border: 1px solid rgba(255,255,255,0.3);
  color: #fff;
}
.menu-assign-tree {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 12px;
  max-height: 450px;
  overflow-y: auto;
  background: #fafbfc;
}
.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  font-size: 14px;
}
.tree-node-label {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 2px 0;
}
.tree-node-label i {
  color: #909399;
  font-size: 14px;
}
.tree-node-label i.el-icon-folder-opened {
  color: #667eea;
}
</style>
