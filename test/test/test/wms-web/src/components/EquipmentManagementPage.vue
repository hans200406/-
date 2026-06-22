<template>
  <div class="equipment-management">
    <div class="search-bar">
      <el-row :gutter="20">
        <el-col :span="4">
          <el-input v-model="searchForm.assetNo" placeholder="编号" clearable></el-input>
        </el-col>
        <el-col :span="4">
          <el-input v-model="searchForm.name" placeholder="名称" clearable></el-input>
        </el-col>
        <el-col :span="3">
          <el-select v-model="searchForm.category" placeholder="类别" clearable>
            <el-option label="计算机设备" value="计算机设备"></el-option>
            <el-option label="多媒体设备" value="多媒体设备"></el-option>
            <el-option label="测量仪器" value="测量仪器"></el-option>
            <el-option label="实验设备" value="实验设备"></el-option>
            <el-option label="办公设备" value="办公设备"></el-option>
          </el-select>
        </el-col>
        <el-col :span="3">
          <el-select v-model="searchForm.location" placeholder="位置" clearable>
            <el-option label="实验室101" value="实验室101"></el-option>
            <el-option label="实验室102" value="实验室102"></el-option>
            <el-option label="多功能厅" value="多功能厅"></el-option>
            <el-option label="仓库A" value="仓库A"></el-option>
          </el-select>
        </el-col>
        <el-col :span="3">
          <el-select v-model="searchForm.status" placeholder="状态" clearable>
            <el-option label="在库-可用" :value="0"></el-option>
            <el-option label="在库-待维修" :value="1"></el-option>
            <el-option label="在库-已预约" :value="2"></el-option>
            <el-option label="借出" :value="3"></el-option>
            <el-option label="送修" :value="4"></el-option>
            <el-option label="报废" :value="5"></el-option>
            <el-option label="丢失" :value="6"></el-option>
          </el-select>
        </el-col>
        <el-col :span="3">
          <el-input v-model="searchForm.responsiblePerson" placeholder="责任人" clearable></el-input>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-col>
      </el-row>
    </div>

    <el-table :data="equipmentList" border stripe :loading="loading">
      <el-table-column prop="id" label="ID" width="60"></el-table-column>
      <el-table-column prop="assetNo" label="编号" width="100"></el-table-column>
      <el-table-column prop="name" label="名称" width="140"></el-table-column>
      <el-table-column prop="category" label="类别" width="140"></el-table-column>
      <el-table-column prop="quantity" label="库存数量" width="80"></el-table-column>
      <el-table-column prop="location" label="位置" width="140"></el-table-column>
      <el-table-column label="状态" width="140">
        <template slot-scope="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="responsiblePerson" label="责任人" width="100"></el-table-column>
      <el-table-column label="检定提醒" width="200">
        <template slot-scope="scope">
          <div style="font-size: 12px;">
            <div v-if="scope.row.reminderEnabled">
              <div>上次：{{ formatDate(scope.row.lastCalibrationDate) }}</div>
              <div>下次：{{ formatDate(scope.row.nextVerificationDate) }}</div>
              <span style="color: #E6A23C;">提前{{ scope.row.reminderDaysBefore || 30 }}天</span>
            </div>
            <div v-else style="color: #999;">
              <span>-</span>
              <div style="font-size: 10px; color: #ccc;">提醒未启用</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="附件" width="120">
        <template slot-scope="scope">
          <el-button v-if="scope.row.attachments" size="small" type="text" @click="viewAttachments(scope.row)">查看</el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template slot-scope="scope">
          <el-button size="mini" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="mini" type="warning" @click="openVerificationDialog(scope.row)">
            {{ scope.row.reminderEnabled ? '修改检定提醒' : '设置检定提醒' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="currentPage"
      :page-sizes="[10, 20, 50, 100]"
      :page-size="pageSize"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
    ></el-pagination>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="currentEquipment" label-width="80px">
        <el-form-item label="编号">
          <el-input v-model="currentEquipment.assetNo" disabled></el-input>
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="currentEquipment.name" disabled></el-input>
        </el-form-item>
        <el-form-item label="类别">
          <el-input v-model="currentEquipment.category" disabled></el-input>
        </el-form-item>
        <el-form-item label="位置">
          <el-select v-model="currentEquipment.location" placeholder="请选择位置" style="width: 100%;">
            <el-option label="实验室101" value="实验室101"></el-option>
            <el-option label="实验室102" value="实验室102"></el-option>
            <el-option label="多功能厅" value="多功能厅"></el-option>
            <el-option label="仓库A" value="仓库A"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="库存数量">
          <el-input-number v-model="currentEquipment.quantity" :min="0" :max="9999" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="currentEquipment.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="在库-可用" :value="0"></el-option>
            <el-option label="在库-待维修" :value="1"></el-option>
            <el-option label="在库-已预约" :value="2"></el-option>
            <el-option label="借出" :value="3"></el-option>
            <el-option label="送修" :value="4"></el-option>
            <el-option label="报废" :value="5"></el-option>
            <el-option label="丢失" :value="6"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="责任人">
          <el-input v-model="currentEquipment.responsiblePerson" placeholder="请输入责任人"></el-input>
        </el-form-item>
        <el-form-item label="附件">
          <el-upload
            class="upload-demo"
            :file-list="fileList"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :http-request="handleAttachmentUpload"
            multiple
            accept=".jpg,.jpeg,.png,.gif,.pdf,.doc,.docx,.xls,.xlsx"
            action="#"
          >
            <el-button size="small" type="primary">点击上传</el-button>
            <div slot="tip" class="el-upload__tip">支持上传图片、文档等文件</div>
          </el-upload>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEquipment">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="附件列表" :visible.sync="attachmentDialogVisible" width="600px">
      <div v-if="currentAttachments && currentAttachments.length > 0" style="max-height: 400px; overflow-y: auto;">
        <div v-for="(file, index) in currentAttachments" :key="index" style="padding: 10px; border-bottom: 1px solid #eee; display: flex; align-items: center;">
          <el-tag size="small">{{ typeof file === 'string' ? file.split('/').pop() : (file.name || file) }}</el-tag>
          <el-button size="mini" type="text" style="margin-left: 10px;" @click="downloadFile(file)">下载</el-button>
        </div>
      </div>
      <div v-else>
        <p>暂无附件</p>
      </div>
    </el-dialog>

    <el-dialog :title="verificationDialogTitle" :visible.sync="verificationDialogVisible" width="550px">
      <el-form :model="verificationForm" label-width="120px">
        <el-form-item label="设备编号">
          <el-input :value="currentVerificationEquipment.assetNo" disabled></el-input>
        </el-form-item>
        <el-form-item label="设备名称">
          <el-input :value="currentVerificationEquipment.name" disabled></el-input>
        </el-form-item>
        <el-form-item label="启用提醒">
          <el-switch v-model="verificationForm.reminderEnabled"></el-switch>
        </el-form-item>
        <el-form-item label="下次检定日期" v-if="verificationForm.reminderEnabled">
          <el-date-picker
            v-model="verificationForm.nextVerificationDate"
            type="date"
            placeholder="选择下次检定日期"
            style="width: 100%;"
            value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="提前提醒天数" v-if="verificationForm.reminderEnabled">
          <el-input-number v-model="verificationForm.reminderDaysBefore" :min="1" :max="365" style="width: 100%;"></el-input-number>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="verificationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveVerificationReminder">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'EquipmentManagement',
  data() {
    return {
      equipmentList: [],
      loading: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: {
        assetNo: '',
        name: '',
        category: '',
        location: '',
        status: '',
        responsiblePerson: ''
      },
      dialogVisible: false,
      dialogTitle: '',
      currentEquipment: {
        id: null,
        equipmentId: null,
        assetNo: '',
        name: '',
        category: '',
        location: '',
        status: 0,
        responsiblePerson: '',
        attachments: ''
      },
      fileList: [],
      attachmentDialogVisible: false,
      currentAttachments: [],
      verificationDialogVisible: false,
      verificationDialogTitle: '',
      currentVerificationEquipment: {
        id: null,
        equipmentId: null,
        assetNo: '',
        name: ''
      },
      verificationForm: {
        assetNo: null,
        lastCalibrationDate: null,
        nextVerificationDate: null,
        reminderEnabled: false,
        reminderDaysBefore: 30
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      this.loading = true
      this.$axios.post(this.$httpUrl + '/equipmentManagement/listPage', {
        pageNum: this.currentPage,
        pageSize: this.pageSize,
        param: this.searchForm
      }).then(res => {
        if (res.data.code === 200) {
          this.equipmentList = res.data.data
          this.total = res.data.total
        }
        this.loading = false
      }).catch(() => {
        console.error('获取设备数据失败')
        this.loading = false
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
    resetForm() {
      this.searchForm = {
        assetNo: '',
        name: '',
        category: '',
        location: '',
        status: '',
        responsiblePerson: ''
      }
      this.loadData()
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑设备'
      this.currentEquipment = Object.assign({}, row)
      this.fileList = row.attachments ? row.attachments.split(',').map(url => ({ name: url.split('/').pop(), url })) : []
      this.dialogVisible = true
    },
    saveEquipment() {
      const data = {
        id: this.currentEquipment.id,
        equipmentId: this.currentEquipment.equipmentId,
        status: this.currentEquipment.status,
        quantity: this.currentEquipment.quantity,
        location: this.currentEquipment.location,
        responsiblePerson: this.currentEquipment.responsiblePerson,
        attachments: this.currentEquipment.attachments,
        nextVerificationDate: this.currentEquipment.nextVerificationDate,
        verificationReminderEnabled: this.currentEquipment.verificationReminderEnabled,
        reminderDaysBefore: this.currentEquipment.reminderDaysBefore
      }
      
      this.$axios.post(this.$httpUrl + '/equipmentManagement/update', data).then(res => {
        if (res.data.code === 200) {
          this.$message.success('更新成功')
          this.dialogVisible = false
          this.loadData()
        } else {
          this.$message.error(res.data.msg || '更新失败')
        }
      }).catch(() => {
        this.$message.error('更新失败')
      })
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
      this.currentEquipment.attachments = fileList.map(f => f.url || f.name).join(',')
    },
    handleFileRemove(file, fileList) {
      this.fileList = fileList
      this.currentEquipment.attachments = fileList.map(f => f.url || f.name).join(',')
    },
    handleAttachmentUpload(param) {
      const formData = new FormData()
      formData.append('file', param.file)

      this.$axios.post(this.$httpUrl + '/file/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }).then(res => {
        if (res.data.code === 200) {
          const url = res.data.data
          if (this.currentEquipment.attachments) {
            this.currentEquipment.attachments += ',' + url
          } else {
            this.currentEquipment.attachments = url
          }
          this.$message.success('上传成功')
        } else {
          this.$message.error('上传失败')
        }
      }).catch(error => {
        console.error('上传文件失败', error)
        this.$message.error('上传失败：' + error.message)
      })
    },
    openVerificationDialog(row) {
      this.currentVerificationEquipment = {
        id: row.id,
        equipmentId: row.equipmentId,
        assetNo: row.assetNo,
        name: row.name
      }
      this.verificationForm = {
        assetNo: row.assetNo,
        lastCalibrationDate: row.lastCalibrationDate,
        nextVerificationDate: row.nextVerificationDate,
        reminderEnabled: row.reminderEnabled || false,
        reminderDaysBefore: row.reminderDaysBefore || 30
      }
      this.verificationDialogTitle = row.reminderEnabled ? '修改检定提醒' : '设置检定提醒'
      this.verificationDialogVisible = true
    },
    saveVerificationReminder() {
      const data = {
        assetNo: this.verificationForm.assetNo,
        nextVerificationDate: this.verificationForm.nextVerificationDate,
        reminderEnabled: this.verificationForm.reminderEnabled,
        reminderDaysBefore: this.verificationForm.reminderDaysBefore
      }
      
      this.$axios.post(this.$httpUrl + '/equipmentVerification/save', data).then(res => {
        if (res.data.code === 200) {
          this.$message.success('设置成功')
          this.verificationDialogVisible = false
          this.loadData()
        } else {
          this.$message.error(res.data.msg || '设置失败')
        }
      }).catch(() => {
        this.$message.error('设置失败')
      })
    },
    formatDate(date) {
      if (!date) return '-'
      const d = new Date(date)
      return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
    }
  }
}
</script>

<style scoped>
.equipment-management {
  padding: 20px;
}

.search-bar {
  margin-bottom: 20px;
}
</style>