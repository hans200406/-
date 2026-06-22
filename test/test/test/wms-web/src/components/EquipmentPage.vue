<template>
  <div class="equipment-page">
    <div class="query-area" style="margin-top: -15px; margin-left: -13px;">
      <el-input v-model="searchForm.assetNo" placeholder="资产编号" suffix-icon="el-icon-search" style="width: 180px; margin-left: 5px;" @keyup.enter.native="loadData"></el-input>
      <el-input v-model="searchForm.name" placeholder="设备名称" suffix-icon="el-icon-search" style="width: 180px; margin-left: 5px;" @keyup.enter.native="loadData"></el-input>
      <el-input v-model="searchForm.model" placeholder="型号" suffix-icon="el-icon-search" style="width: 150px; margin-left: 5px;" @keyup.enter.native="loadData"></el-input>
      <el-select v-model="searchForm.category" placeholder="类别" style="margin-left: 5px; width: 150px;">
        <el-option label="全部" value=""></el-option>
        <el-option label="计算机设备" value="计算机设备"></el-option>
        <el-option label="多媒体设备" value="多媒体设备"></el-option>
        <el-option label="测量仪器" value="测量仪器"></el-option>
        <el-option label="实验耗材" value="实验耗材"></el-option>
        <el-option label="其他设备" value="其他设备"></el-option>
      </el-select>
      <el-select v-model="searchForm.status" placeholder="状态" style="margin-left: 5px; width: 150px;">
        <el-option label="全部" value=""></el-option>
        <el-option label="在库-可用" value="0"></el-option>
        <el-option label="在库-待维修" value="1"></el-option>
        <el-option label="在库-已预约" value="2"></el-option>
        <el-option label="借出" value="3"></el-option>
        <el-option label="送修" value="4"></el-option>
        <el-option label="报废" value="5"></el-option>
        <el-option label="丢失" value="6"></el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 5px" @click="loadData">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="resetSearch">重置</el-button>
      <el-button type="primary" style="margin-left: 5px" @click="openAddDialog">新增设备</el-button>
      <el-button type="success" style="margin-left: 5px" @click="downloadTemplate">下载模板</el-button>
      <el-upload
        class="upload-demo"
        :show-file-list="false"
        :before-upload="beforeUpload"
        :http-request="handleUpload"
        :accept="'.xlsx,.xls'"
        action="#"
        style="display: inline-block; margin-left: 5px;">
        <el-button type="warning">批量导入</el-button>
      </el-upload>
    </div>

    <div class="table-area" style="margin-top: 10px; margin-left: -13px;">
      <el-table :data="equipmentList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border>
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="assetNo" label="资产编号" width="120"></el-table-column>
        <el-table-column prop="name" label="设备名称" width="150"></el-table-column>
        <el-table-column prop="model" label="型号" width="120"></el-table-column>
        <el-table-column prop="category" label="类别" width="100"></el-table-column>
        <el-table-column prop="unit" label="计量单位" width="80"></el-table-column>
        <el-table-column prop="quantity" label="库存数量" width="80"></el-table-column>
        <el-table-column prop="brand" label="品牌" width="100"></el-table-column>
        <el-table-column prop="specification" label="规格" width="100"></el-table-column>
        <el-table-column prop="price" label="价格(元)" width="100"></el-table-column>
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusTagType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="存放位置" width="120"></el-table-column>
        <el-table-column prop="responsiblePerson" label="责任人" width="100"></el-table-column>
        <el-table-column prop="department" label="所属部门" width="120"></el-table-column>
        <el-table-column label="重要设备" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.isImportant === 1 ? 'danger' : 'info'" size="small">
              {{ scope.row.isImportant === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="附件" width="80">
          <template slot-scope="scope">
            <el-button v-if="scope.row.attachments" size="small" type="text" @click="viewAttachments(scope.row)">查看</el-button>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template slot-scope="scope">
            <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="warning" @click="changeStatus(scope.row)" style="margin-left: 5px;">状态</el-button>
            <el-popconfirm
                title="确定删除该设备吗？"
                @confirm="deleteEquipment(scope.row.id)"
                style="margin-left: 5px;">
              <el-button slot="reference" size="small" type="danger">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-area" style="margin-top: 15px; margin-left: -13px;">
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="800px" top="5vh" style="overflow: visible !important;">
      <el-form :model="currentEquipment" label-width="120px" :rules="rules" ref="equipmentForm">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="资产编号" prop="assetNo">
              <el-input v-model="currentEquipment.assetNo" placeholder="请输入资产编号（唯一）"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备名称" prop="name">
              <el-input v-model="currentEquipment.name" placeholder="请输入设备名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="currentEquipment.model" placeholder="请输入型号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类别" prop="category">
              <el-select v-model="currentEquipment.category" placeholder="请选择类别" style="width: 100%;">
                <el-option label="计算机设备" value="计算机设备"></el-option>
                <el-option label="多媒体设备" value="多媒体设备"></el-option>
                <el-option label="测量仪器" value="测量仪器"></el-option>
                <el-option label="实验耗材" value="实验耗材"></el-option>
                <el-option label="其他设备" value="其他设备"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="计量单位" prop="unit">
              <el-select v-model="currentEquipment.unit" placeholder="请选择计量单位" style="width: 100%;">
                <el-option label="台" value="台"></el-option>
                <el-option label="套" value="套"></el-option>
                <el-option label="件" value="件"></el-option>
                <el-option label="个" value="个"></el-option>
                <el-option label="箱" value="箱"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购入日期" prop="purchaseDate">
              <el-date-picker
                v-model="currentEquipment.purchaseDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%;"
                value-format="yyyy-MM-dd">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="库存数量">
              <el-input-number v-model="currentEquipment.quantity" :min="1" :max="9999" placeholder="请输入库存数量"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="currentEquipment.brand" placeholder="请输入品牌"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="序列号">
              <el-input v-model="currentEquipment.serialNumber" placeholder="请输入序列号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="currentEquipment.specification" placeholder="请输入规格"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格(元)">
              <el-input-number v-model="currentEquipment.price" :min="0" :precision="2" placeholder="请输入价格"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="经费来源">
              <el-input v-model="currentEquipment.fundSource" placeholder="请输入经费来源"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="使用年限">
              <el-input-number v-model="currentEquipment.serviceLife" :min="0" placeholder="请输入使用年限"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商">
              <el-input v-model="currentEquipment.supplier" placeholder="请输入供应商"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保修期">
              <el-input v-model="currentEquipment.warrantyPeriod" placeholder="请输入保修期"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="存放位置">
              <el-input v-model="currentEquipment.location" placeholder="请输入存放位置"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="责任人">
              <el-input v-model="currentEquipment.responsiblePerson" placeholder="请输入责任人"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属部门">
              <el-input v-model="currentEquipment.department" placeholder="请输入所属部门"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="重要设备">
              <el-switch v-model="currentEquipment.isImportant" :active-value="1" :inactive-value="0"></el-switch>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="标签">
          <el-input v-model="currentEquipment.tags" placeholder="请输入标签，多个标签用逗号分隔"></el-input>
        </el-form-item>

        <el-form-item label="附件上传">
          <el-upload
            class="upload-demo"
            :file-list="fileList"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :http-request="handleAttachmentUpload"
            multiple
            accept=".jpg,.jpeg,.png,.gif,.pdf,.doc,.docx,.xls,.xlsx"
            action="#">
            <el-button size="small" type="primary">点击上传</el-button>
            <div slot="tip" class="el-upload__tip">支持上传照片、合同、说明书、证书等文件（jpg、png、pdf、doc、xls格式）</div>
          </el-upload>
        </el-form-item>

        <el-form-item label="备注">
          <el-input type="textarea" v-model="currentEquipment.description" :rows="3" placeholder="请输入备注信息"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEquipment">确定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="附件列表" :visible.sync="attachmentDialogVisible" width="600px">
      <div v-if="currentAttachments && currentAttachments.length > 0">
        <el-list>
          <el-list-item v-for="(file, index) in currentAttachments" :key="index">
            <el-tag size="small">{{ file.name || file }}</el-tag>
            <el-button size="mini" type="text" style="margin-left: 10px;" @click="downloadFile(file)">下载</el-button>
          </el-list-item>
        </el-list>
      </div>
      <div v-else>
        <p>暂无附件</p>
      </div>
    </el-dialog>

    <el-dialog title="修改设备状态" :visible.sync="statusDialogVisible" width="400px" center>
      <el-form label-width="100px">
        <el-form-item label="当前设备">
          <span>{{ statusEquipment ? statusEquipment.name : '' }}</span>
        </el-form-item>
        <el-form-item label="当前状态">
          <el-tag :type="getStatusTagType(statusEquipment ? statusEquipment.status : 0)">
            {{ getStatusText(statusEquipment ? statusEquipment.status : 0) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="设备状态">
          <el-select v-model="newStatus" placeholder="请选择新状态" style="width: 100%;">
            <el-option label="在库-可用" :value="0"></el-option>
            <el-option label="在库-待维修" :value="1"></el-option>
            <el-option label="在库-已预约" :value="2"></el-option>
            <el-option label="借出" :value="3"></el-option>
            <el-option label="送修" :value="4"></el-option>
            <el-option label="报废" :value="5"></el-option>
            <el-option label="丢失" :value="6"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmStatusChange">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      equipmentList: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: {
        assetNo: '',
        name: '',
        model: '',
        category: '',
        status: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      currentEquipment: {
        id: null,
        assetNo: '',
        name: '',
        model: '',
        category: '',
        unit: '',
        purchaseDate: '',
        brand: '',
        serialNumber: '',
        specification: '',
        price: null,
        fundSource: '',
        serviceLife: null,
        supplier: '',
        warrantyPeriod: '',
        location: '',
        responsiblePerson: '',
        status: 0,
        quantity: 1,
        department: '',
        isImportant: 0,
        tags: '',
        attachments: '',
        description: ''
      },
      fileList: [],
      attachmentDialogVisible: false,
      currentAttachments: [],
      statusDialogVisible: false,
      statusEquipment: null,
      newStatus: 0,
      availableStatusOptions: [],
      rules: {
        assetNo: [
          { required: true, message: '请输入资产编号', trigger: 'blur' }
        ],
        name: [
          { required: true, message: '请输入设备名称', trigger: 'blur' }
        ],
        model: [
          { required: true, message: '请输入型号', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择类别', trigger: 'change' }
        ],
        unit: [
          { required: true, message: '请选择计量单位', trigger: 'change' }
        ],
        purchaseDate: [
          { required: true, message: '请选择购入日期', trigger: 'change' }
        ]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.$axios.post(this.$httpUrl + '/equipment/listPage', {
        pageNum: this.currentPage,
        pageSize: this.pageSize,
        param: this.searchForm
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.equipmentList = res.data
            this.total = res.total
          } else {
            this.$message.error('获取设备数据失败')
          }
        })
        .catch(error => {
          console.error('获取设备数据失败', error)
          this.$message.error('获取设备数据失败：' + error.message)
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
        assetNo: '',
        name: '',
        model: '',
        category: '',
        status: ''
      }
      this.currentPage = 1
      this.loadData()
    },

    openAddDialog() {
      this.dialogTitle = '新增设备'
      this.currentEquipment = {
        id: null,
        assetNo: '',
        name: '',
        model: '',
        category: '',
        unit: '',
        purchaseDate: '',
        brand: '',
        serialNumber: '',
        specification: '',
        price: null,
        fundSource: '',
        serviceLife: null,
        supplier: '',
        warrantyPeriod: '',
        location: '',
        responsiblePerson: '',
        status: 0,
        quantity: 1,
        department: '',
        isImportant: 0,
        tags: '',
        attachments: '',
        description: ''
      }
      this.fileList = []
      this.dialogVisible = true
      this.$nextTick(() => {
        const dialogWrapper = document.querySelector('.el-dialog__wrapper')
        if (dialogWrapper) {
          dialogWrapper.scrollTop = 0
        }
      })
    },

    openEditDialog(row) {
      this.dialogTitle = '编辑设备'
      this.currentEquipment = Object.assign({}, row)
      this.fileList = row.attachments ? row.attachments.split(',').map(url => ({ name: url, url: url })) : []
      this.dialogVisible = true
      this.$nextTick(() => {
        const dialogWrapper = document.querySelector('.el-dialog__wrapper')
        if (dialogWrapper) {
          dialogWrapper.scrollTop = 0
        }
      })
    },

    saveEquipment() {
      this.$refs.equipmentForm.validate((valid) => {
        if (valid) {
          if (this.currentEquipment.assetNo) {
            this.$axios.get(this.$httpUrl + '/equipment/checkAssetNo', {
              params: { assetNo: this.currentEquipment.assetNo }
            })
              .then(res => res.data)
              .then(res => {
                if (res.code === 200 && res.data && !this.currentEquipment.id) {
                  this.$message.error('资产编号已存在')
                  return
                }

                this.doSave()
              })
          } else {
            this.doSave()
          }
        }
      })
    },

    doSave() {
      const url = this.currentEquipment.id ? '/equipment/update' : '/equipment/save'
      this.$axios.post(this.$httpUrl + url, this.currentEquipment)
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            this.$message.success(this.currentEquipment.id ? '编辑成功' : '新增成功')
            this.loadData()
          } else {
            this.$message.error(res.msg || (this.currentEquipment.id ? '编辑失败' : '新增失败'))
          }
          this.dialogVisible = false
        })
        .catch(error => {
          console.error('保存设备失败', error)
          this.$message.error('保存失败：' + error.message)
          this.dialogVisible = false
        })
    },

    deleteEquipment(id) {
      this.$axios.get(this.$httpUrl + '/equipment/delete/' + id)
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
          console.error('删除设备失败', error)
          this.$message.error('删除失败：' + error.message)
        })
    },

    changeStatus(row) {
      this.statusEquipment = row
      this.newStatus = row.status
      this.statusDialogVisible = true
    },

    confirmStatusChange() {
      if (this.statusEquipment) {
        this.statusEquipment.status = this.newStatus
        this.$axios.post(this.$httpUrl + '/equipment/update', this.statusEquipment)
          .then(res => res.data)
          .then(res => {
            if (res.code === 200) {
              this.$message.success('状态修改成功')
              this.loadData()
            } else {
              this.$message.error('状态修改失败')
            }
            this.statusDialogVisible = false
          })
          .catch(error => {
            console.error('修改设备状态失败', error)
            this.$message.error('状态修改失败：' + error.message)
            this.statusDialogVisible = false
          })
      }
    },

    getStatusText(status) {
      switch (status) {
        case 0: return '在库-可用'
        case 1: return '在库-待维修'
        case 2: return '在库-已预约'
        case 3: return '借出'
        case 4: return '送修'
        case 5: return '报废'
        case 6: return '丢失'
        default: return '未知'
      }
    },

    getStatusTagType(status) {
      switch (status) {
        case 0: return 'success'
        case 1: return 'warning'
        case 2: return 'info'
        case 3: return 'primary'
        case 4: return 'danger'
        case 5: return 'info'
        case 6: return 'danger'
        default: return 'info'
      }
    },

    viewAttachments(row) {
      if (row.attachments) {
        this.currentAttachments = row.attachments.split(',')
        this.attachmentDialogVisible = true
      }
    },

    downloadFile(file) {
      window.open(this.$httpUrl + '/uploads/' + (typeof file === 'string' ? file : file.url), '_blank')
    },

    handleFileChange(file, fileList) {
      this.fileList = fileList
    },

    handleFileRemove(file, fileList) {
      this.fileList = fileList
    },

    handleAttachmentUpload(param) {
      const formData = new FormData()
      formData.append('file', param.file)

      this.$axios.post(this.$httpUrl + '/file/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === 200) {
            const url = res.data
            if (this.currentEquipment.attachments) {
              this.currentEquipment.attachments += ',' + url
            } else {
              this.currentEquipment.attachments = url
            }
            this.$message.success('上传成功')
          } else {
            this.$message.error('上传失败')
          }
        })
        .catch(error => {
          console.error('上传文件失败', error)
          this.$message.error('上传失败：' + error.message)
        })
    },

    beforeUpload(file) {
      const isLt10M = file.size / 1024 / 1024 < 10
      if (!isLt10M) {
        this.$message.error('文件大小不能超过 10MB')
        return false
      }
      return true
    },

    downloadTemplate() {
      this.$axios({
        url: this.$httpUrl + '/equipment/downloadTemplate',
        method: 'GET',
        responseType: 'blob'
      }).then(response => {
        const url = window.URL.createObjectURL(new Blob([response.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' }))
        const link = document.createElement('a')
        link.href = url
        link.download = '设备导入模板.xlsx'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        this.$message.success('模板下载成功')
      }).catch(error => {
        console.error('下载模板失败', error)
        this.$message.error('模板下载失败')
      })
    },

    handleUpload(param) {
      const formData = new FormData()
      formData.append('file', param.file)

      this.$axios.post(this.$httpUrl + '/equipment/import', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
        .then(res => res.data)
        .then(res => {
          if (res.code === '0' || res.code === 200) {
            this.$message.success(res.msg || '导入成功')
            this.loadData()
          } else {
            this.$message.error('导入失败：' + res.msg)
          }
        })
        .catch(error => {
          console.error('导入设备失败', error)
          this.$message.error('导入失败：' + error.message)
        })
    }
  }
}
</script>

<style scoped>
.equipment-page {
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

.upload-demo {
  display: inline-block;
}
</style>
