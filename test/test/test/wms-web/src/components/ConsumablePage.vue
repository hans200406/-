<template>
  <div class="consumable-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-input v-model="searchForm.code" placeholder="耗材编号" style="width: 150px; margin-left: 5px;" @keyup.enter.native="loadData"></el-input>
      <el-input v-model="searchForm.name" placeholder="耗材名称" style="width: 150px; margin-left: 5px;" @keyup.enter.native="loadData"></el-input>
      <el-select v-model="searchForm.category" placeholder="分类" style="margin-left: 5px; width: 130px;" clearable>
        <el-option label="全部" value=""></el-option>
        <el-option label="试剂" value="试剂"></el-option>
        <el-option label="玻璃器皿" value="玻璃器皿"></el-option>
        <el-option label="防护用品" value="防护用品"></el-option>
        <el-option label="办公耗材" value="办公耗材"></el-option>
        <el-option label="其他" value="其他"></el-option>
      </el-select>
      <el-select v-model="searchForm.status" placeholder="状态" style="margin-left: 5px; width: 110px;" clearable>
        <el-option label="全部" value=""></el-option>
        <el-option label="正常" value="0"></el-option>
        <el-option label="停用" value="1"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增耗材</el-button>
      <el-button type="success" style="margin-left: 5px" @click="downloadTemplate">下载模板</el-button>
      <el-upload
        style="display: inline-block; margin-left: 5px;"
        :show-file-list="false"
        :http-request="handleUpload"
        :accept="'.xlsx,.xls'"
        action="#">
        <el-button type="warning">批量导入</el-button>
      </el-upload>
    </div>

    <div class="table-area" style="margin-top: 10px; margin-left: -13px;">
      <el-table :data="consumableList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border
                :row-class-name="lowStockRowClass">
        <el-table-column prop="code" label="耗材编号" width="120"></el-table-column>
        <el-table-column prop="name" label="耗材名称" width="140"></el-table-column>
        <el-table-column prop="category" label="分类" width="100"></el-table-column>
        <el-table-column prop="specification" label="规格" width="100"></el-table-column>
        <el-table-column prop="unit" label="单位" width="80"></el-table-column>
        <el-table-column prop="currentStock" label="当前库存" width="80">
          <template slot-scope="scope">
            <span :style="{color: scope.row.currentStock <= scope.row.safetyStock && scope.row.safetyStock > 0 ? '#F56C6C' : '#67C23A', fontWeight: 'bold'}">
              {{ scope.row.currentStock }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="safetyStock" label="安全库存" width="80"></el-table-column>
        <el-table-column prop="location" label="存放位置" width="200"></el-table-column>
        <el-table-column prop="brand" label="品牌" width="200"></el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'info'">
              {{ scope.row.status === 0 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除该耗材吗？" @confirm="deleteConsumable(scope.row.id)">
              <el-button slot="reference" type="danger" size="mini" style="margin-left: 4px;">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

    </div>

    <div class="pagination-area" style="margin-top: 15px; margin-left: -13px;">
      <el-pagination
        background
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px" top="5vh">
      <el-form :model="currentConsumable" :rules="rules" ref="consumableForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="耗材编号" prop="code">
              <el-input v-model="currentConsumable.code" placeholder="请输入编号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="耗材名称" prop="name">
              <el-input v-model="currentConsumable.name" placeholder="请输入名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="currentConsumable.category" placeholder="请选择" style="width: 100%;">
                <el-option label="试剂" value="试剂"></el-option>
                <el-option label="玻璃器皿" value="玻璃器皿"></el-option>
                <el-option label="防护用品" value="防护用品"></el-option>
                <el-option label="办公耗材" value="办公耗材"></el-option>
                <el-option label="其他" value="其他"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="currentConsumable.specification" placeholder="请输入规格"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-select v-model="currentConsumable.unit" placeholder="请选择" style="width: 100%;">
                <el-option label="瓶" value="瓶"></el-option>
                <el-option label="盒" value="盒"></el-option>
                <el-option label="支" value="支"></el-option>
                <el-option label="包" value="包"></el-option>
                <el-option label="箱" value="箱"></el-option>
                <el-option label="卷" value="卷"></el-option>
                <el-option label="个" value="个"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="currentConsumable.brand" placeholder="请输入品牌"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="安全库存">
              <el-input-number v-model="currentConsumable.safetyStock" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="当前库存">
              <el-input-number v-model="currentConsumable.currentStock" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="存放位置">
              <el-input v-model="currentConsumable.location" placeholder="请输入存放位置"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="参考单价">
              <el-input-number v-model="currentConsumable.price" :precision="2" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="currentConsumable.status" style="width: 100%;">
                <el-option label="正常" :value="0"></el-option>
                <el-option label="停用" :value="1"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="附件">
          <el-upload
            :http-request="handleAttachmentUpload"
            :file-list="fileList"
            :on-remove="handleFileRemove"
            :accept="'.jpg,.jpeg,.png,.gif,.pdf,.doc,.docx'"
            action="#"
            list-type="text">
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="currentConsumable.description" type="textarea" :rows="2" placeholder="请输入描述"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveConsumable">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      consumableList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: { code: '', name: '', category: '', status: '' },
      dialogVisible: false,
      dialogTitle: '',
      currentConsumable: { id: null, code: '', name: '', category: '', specification: '', unit: '瓶', brand: '', safetyStock: 0, currentStock: 0, location: '', price: null, status: 0, attachments: '', description: '' },
      fileList: [],
      rules: {
        code: [{ required: true, message: '请输入耗材编号', trigger: 'blur' }],
        name: [{ required: true, message: '请输入耗材名称', trigger: 'blur' }],
        unit: [{ required: true, message: '请选择单位', trigger: 'change' }]
      }
    };
  },
  created() {
    this.loadData();
  },
  methods: {
    loadData() {
      this.$axios.post(this.$httpUrl + '/consumable/listPage', {
        pageNum: this.currentPage,
        pageSize: this.pageSize,
        param: this.searchForm
      }).then(res => {
        if (res.data.code === 200) {
          this.consumableList = res.data.data;
          this.total = res.data.total;
        } else {
          this.$message.error(res.data.msg || '查询失败');
        }
      }).catch(() => this.$message.error('网络错误'));
    },
    resetSearch() {
      this.searchForm = { code: '', name: '', category: '', status: '' };
      this.currentPage = 1;
      this.loadData();
    },
    openAddDialog() {
      this.dialogTitle = '新增耗材';
      this.currentConsumable = { id: null, code: '', name: '', category: '', specification: '', unit: '瓶', brand: '', safetyStock: 0, currentStock: 0, location: '', price: null, status: 0, attachments: '', description: '' };
      this.fileList = [];
      this.dialogVisible = true;
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑耗材';
      this.currentConsumable = Object.assign({}, row);
      this.fileList = row.attachments ? row.attachments.split(',').filter(f => f).map(f => ({ name: f.split('/').pop(), url: f })) : [];
      this.dialogVisible = true;
    },
    saveConsumable() {
      this.$refs.consumableForm.validate(valid => {
        if (!valid) return;
        const isAdd = !this.currentConsumable.id;
        if (isAdd) {
          this.$axios.get(this.$httpUrl + '/consumable/checkCode', { params: { code: this.currentConsumable.code } }).then(res => {
            if (res.data.code === 200 && res.data.data) {
              this.$message.warning('耗材编号已存在');
            } else {
              this.doSave();
            }
          });
        } else {
          this.doSave();
        }
      });
    },
    doSave() {
      const url = this.currentConsumable.id ? '/consumable/update' : '/consumable/save';
      this.$axios.post(this.$httpUrl + url, this.currentConsumable).then(res => {
        if (res.data.code === 200) {
          this.$message.success('操作成功');
          this.dialogVisible = false;
          this.loadData();
        } else {
          this.$message.error(res.data.msg || '操作失败');
        }
      }).catch(() => this.$message.error('网络错误'));
    },
    deleteConsumable(id) {
      this.$axios.get(this.$httpUrl + '/consumable/delete/' + id).then(res => {
        if (res.data.code === 200) {
          this.$message.success('删除成功');
          this.loadData();
        } else {
          this.$message.error(res.data.msg || '删除失败');
        }
      }).catch(() => this.$message.error('网络错误'));
    },
    handleSizeChange(val) { this.pageSize = val; this.loadData(); },
    handleCurrentChange(val) { this.currentPage = val; this.loadData(); },
    lowStockRowClass({ row }) {
      if (row.currentStock <= row.safetyStock && row.safetyStock > 0) {
        return 'low-stock-row';
      }
      return '';
    },
    handleAttachmentUpload(param) {
      const formData = new FormData();
      formData.append('file', param.file);
      this.$axios.post(this.$httpUrl + '/file/upload', formData).then(res => {
        if (res.data.code === 200) {
          const url = res.data.data || res.data.value;
          if (url) {
            const attachments = this.currentConsumable.attachments || '';
            this.currentConsumable.attachments = attachments ? attachments + ',' + url : url;
            this.fileList.push({ name: param.file.name, url: url });
            this.$message.success('上传成功');
          }
        } else {
          this.$message.error('上传失败');
        }
      });
    },
    handleFileRemove(file) {
      const attachments = this.currentConsumable.attachments || '';
      const files = attachments.split(',').filter(f => f && f !== file.url);
      this.currentConsumable.attachments = files.join(',');
    },
    downloadTemplate() {
      this.$axios.get(this.$httpUrl + '/consumable/downloadTemplate', { responseType: 'blob' }).then(res => {
        const url = window.URL.createObjectURL(new Blob([res.data]));
        const link = document.createElement('a');
        link.href = url;
        link.download = '耗材导入模板.xlsx';
        link.click();
        window.URL.revokeObjectURL(url);
      });
    },
    handleUpload(param) {
      const formData = new FormData();
      formData.append('file', param.file);
      this.$axios.post(this.$httpUrl + '/consumable/import', formData).then(res => {
        if (res.data.code === 200) {
          this.$message.success(res.data.msg || res.data.data || '导入成功');
          this.loadData();
        } else {
          this.$message.error(res.data.msg || '导入失败');
        }
      });
    }
  }
};
</script>

<style scoped>
.consumable-page {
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

.low-stock-row {
  background-color: #fef0f0 !important;
}
</style>
