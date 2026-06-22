<template>
  <div class="export-page">
    <div class="page-header">
      <h2>数据导出</h2>
      <div class="header-actions">
        <el-button type="primary" @click="openAddTemplateDialog">新增模板</el-button>
      </div>
    </div>

    <div class="export-section">
      <h3>选择模板导出</h3>
      <div class="export-panel">
        <el-select v-model="selectedTemplateId" placeholder="请选择导出模板" style="width: 300px;">
          <el-option v-for="template in templateList" :key="template.id" :label="template.templateName" :value="template.id"></el-option>
        </el-select>
        <el-select v-model="selectedSemester" placeholder="请选择学期" style="width: 200px; margin-left: 10px;">
          <el-option v-for="semester in semesterList" :key="semester.id" :label="semester.semesterName" :value="semester.id"></el-option>
        </el-select>
        <el-button type="success" @click="exportData" :disabled="!selectedTemplateId">导出Word</el-button>
      </div>
    </div>

    <div class="template-section">
      <h3>模板管理</h3>
      <el-table :data="templateList" border style="width: 100%;">
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="templateName" label="模板名称" width="200"></el-table-column>
        <el-table-column prop="dataSource" label="数据源" width="150">
          <template slot-scope="scope">
            {{ getDataSourceLabel(scope.row.dataSource) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" width="300"></el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button size="small" @click="previewTemplate(scope.row)">预览</el-button>
            <el-button size="small" type="primary" @click="editTemplate(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteTemplate(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog :title="isEdit ? '编辑模板' : '新增模板'" :visible.sync="showAddDialog" width="900px">
      <el-form :model="currentTemplate" label-width="100px">
        <el-form-item label="模板名称">
          <el-input v-model="currentTemplate.templateName" placeholder="请输入模板名称" style="width: 400px;"></el-input>
        </el-form-item>
        <el-form-item label="数据源">
          <el-select v-model="currentTemplate.dataSource" placeholder="请选择数据源" style="width: 400px;" @change="onDataSourceChange">
            <el-option label="实验教学任务" value="experimentTask"></el-option>
            <el-option label="实验项目库" value="projectLibrary"></el-option>
            <el-option label="实训教学计划" value="trainingPlan"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="模板描述">
          <el-input type="textarea" v-model="currentTemplate.description" placeholder="请输入模板描述" :rows="2" style="width: 400px;"></el-input>
        </el-form-item>
        <el-form-item label="参考图片">
          <div class="image-upload-container">
            <el-upload
              class="template-image-uploader"
              :action="this.$httpUrl + '/api/upload'"
              :show-file-list="false"
              :on-success="handleImageUploadSuccess"
              :on-error="handleImageUploadError"
              :before-upload="beforeImageUpload">
              <img v-if="currentTemplate.referenceImage" :src="currentTemplate.referenceImage" class="template-image">
              <i v-else class="el-icon-plus template-image-icon"></i>
            </el-upload>
            <div class="image-tip">支持JPG、PNG格式，建议尺寸 800x600</div>
          </div>
        </el-form-item>
        <el-form-item label="预设模板">
          <div class="preset-templates">
            <el-button v-for="preset in presetTemplates" :key="preset.key" size="small" @click="applyPresetTemplate(preset)">
              {{ preset.name }}
            </el-button>
            <el-button type="primary" size="small" @click="openPresetEditor">管理预设模板</el-button>
          </div>
        </el-form-item>
        <el-form-item label="字段配置">
          <el-button type="success" size="small" @click="addField">添加字段</el-button>
          <el-table :data="currentTemplate.fields" border style="width: 100%; margin-top: 10px;">
            <el-table-column prop="fieldName" label="字段名称" width="150">
              <template slot-scope="scope">
                <el-input v-model="scope.row.fieldName" placeholder="字段名称" size="small"></el-input>
              </template>
            </el-table-column>
            <el-table-column prop="dataKey" label="数据键" width="180">
              <template slot-scope="scope">
                <el-select v-model="scope.row.dataKey" placeholder="选择数据键" size="small" style="width: 100%;">
                  <el-option v-for="key in availableFields" :key="key" :label="key" :value="key"></el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="width" label="宽度" width="150">
              <template slot-scope="scope">
                <el-input-number v-model="scope.row.width" :min="50" :max="5000" size="small" style="width: 100%;"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column prop="fieldType" label="类型" width="100">
              <template slot-scope="scope">
                <el-select v-model="scope.row.fieldType" placeholder="类型" size="small">
                  <el-option label="文本" value="text"></el-option>
                  <el-option label="数字" value="number"></el-option>
                  <el-option label="日期" value="date"></el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template slot-scope="scope">
                <el-button type="danger" size="mini" @click="removeField(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTemplate">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="模板预览" :visible.sync="showPreviewDialog" width="800px">
      <div v-if="previewTemplateData" class="preview-content">
        <h4>{{ previewTemplateData.templateName }}</h4>
        <p>{{ previewTemplateData.description }}</p>
        <div v-if="previewTemplateData.referenceImage" class="preview-image">
          <p>参考图片：</p>
          <img :src="previewTemplateData.referenceImage" />
        </div>
        <div class="preview-fields">
          <h5>字段配置预览：</h5>
          <el-table :data="previewFields" border style="width: 100%;">
            <el-table-column prop="fieldName" label="字段名称"></el-table-column>
            <el-table-column prop="dataKey" label="数据键"></el-table-column>
            <el-table-column prop="width" label="宽度"></el-table-column>
            <el-table-column prop="fieldType" label="类型"></el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>

    <el-dialog title="管理预设模板" :visible.sync="showPresetEditorDialog" width="900px">
      <div class="preset-editor">
        <div class="preset-list">
          <h4>预设模板列表</h4>
          <el-button type="primary" size="small" @click="addPresetTemplate" style="margin-bottom: 10px;">新增预设模板</el-button>
          <el-table :data="presetTemplates" border size="small">
            <el-table-column prop="name" label="模板名称" width="250"></el-table-column>
            <el-table-column prop="dataSource" label="数据源" width="250">
              <template slot-scope="scope">
                {{ getDataSourceLabel(scope.row.dataSource) }}
              </template>
            </el-table-column>
            <el-table-column prop="fields.length" label="字段数" width="80"></el-table-column>
            <el-table-column label="操作">
              <template slot-scope="scope">
                <el-button type="primary" size="mini" @click="editPresetTemplate(scope.$index, scope.row)">编辑</el-button>
                <el-button type="danger" size="mini" @click="deletePresetTemplate(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        <div v-if="currentPreset" class="preset-edit-form">
          <h4>{{ currentPreset.isNew ? '新增预设模板' : '编辑预设模板' }}</h4>
          <el-form label-width="100px" size="small">
            <el-form-item label="模板名称">
              <el-input v-model="currentPreset.name" placeholder="请输入模板名称"></el-input>
            </el-form-item>
            <el-form-item label="数据源">
              <el-select v-model="currentPreset.dataSource" placeholder="请选择数据源" style="width: 100%;">
                <el-option label="实验教学任务" value="experimentTask"></el-option>
                <el-option label="实验项目库" value="projectLibrary"></el-option>
                <el-option label="实训教学计划" value="trainingPlan"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="字段配置">
              <el-button type="success" size="mini" @click="addPresetField">添加字段</el-button>
              <el-table :data="currentPreset.fields" border size="small" style="margin-top: 10px;">
                <el-table-column prop="fieldName" label="字段名称" width="150">
                  <template slot-scope="scope">
                    <el-input v-model="scope.row.fieldName" placeholder="字段名称" size="mini"></el-input>
                  </template>
                </el-table-column>
                <el-table-column prop="dataKey" label="数据键" width="200">
                  <template slot-scope="scope">
                    <el-select v-model="scope.row.dataKey" placeholder="选择数据键" size="mini" style="width: 100%;">
                      <el-option v-for="key in availableFields" :key="key" :label="key" :value="key"></el-option>
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column prop="width" label="宽度" width="150">
                  <template slot-scope="scope">
                    <el-input-number v-model="scope.row.width" :min="50" :max="5000" size="mini" style="width: 100%;"></el-input-number>
                  </template>
                </el-table-column>
                <el-table-column prop="fieldType" label="类型" width="100">
                  <template slot-scope="scope">
                    <el-select v-model="scope.row.fieldType" placeholder="类型" size="mini">
                      <el-option label="文本" value="text"></el-option>
                      <el-option label="数字" value="number"></el-option>
                      <el-option label="日期" value="date"></el-option>
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column label="操作">
                  <template slot-scope="scope">
                    <el-button type="danger" size="mini" @click="removePresetField(scope.$index)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-form-item>
          </el-form>
          <div style="margin-top: 20px; text-align: right;">
            <el-button @click="cancelPresetEdit">取消</el-button>
            <el-button type="primary" @click="savePresetTemplate">保存</el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ExportPage',
  data() {
    return {
      templateList: [],
      semesterList: [],
      selectedTemplateId: null,
      selectedSemester: null,
      showAddDialog: false,
      showPreviewDialog: false,
      isEdit: false,
      currentTemplate: {
        id: null,
        templateName: '',
        templateType: '',
        dataSource: '',
        description: '',
        referenceImage: '',
        fields: []
      },
      previewTemplateData: null,
      previewFields: [],
      showPresetEditorDialog: false,
      currentPreset: null,
      currentPresetIndex: -1,
      availableFields: [
        'id', 'className', 'studentCount', 'studentLevel', 'courseName',
        'totalExpHours', 'semesterExpHours', 'totalPracticeHours', 'semesterPracticeHours',
        'totalTrainingHours', 'semesterTrainingHours', 'organizationName', 'departmentName',
        'teacherName', 'teacherTitle', 'technicalStaffName', 'technicalStaffTitle',
        'textbookName', 'guideBookName', 'projectName', 'experimentHours',
        'experimentCategory', 'experimentRequirement', 'organizationType', 'location',
        'purposeRequirements', 'contentSchedule', 'trainingMethod', 'assessmentMethod',
        'qualityMeasures', 'labCenterOpinion', 'departmentOpinion'
      ],
      presetTemplates: [
        {
          key: 'taskDefault',
          name: '实验教学任务表',
          dataSource: 'experimentTask',
          fields: [
            { fieldName: '专业、班级', dataKey: 'className', width: 1500, fieldType: 'text' },
            { fieldName: '学生人数', dataKey: 'studentCount', width: 1000, fieldType: 'number' },
            { fieldName: '实验课程名称', dataKey: 'courseName', width: 2000, fieldType: 'text' },
            { fieldName: '实验总学时', dataKey: 'totalExpHours', width: 1000, fieldType: 'number' },
            { fieldName: '本学期实验学时', dataKey: 'semesterExpHours', width: 1500, fieldType: 'number' },
            { fieldName: '课程承担部门', dataKey: 'organizationName', width: 1500, fieldType: 'text' },
            { fieldName: '实验指导教师', dataKey: 'teacherInfo', width: 2500, fieldType: 'text' }
          ]
        },
        {
          key: 'projectDefault',
          name: '实验项目库表',
          dataSource: 'projectLibrary',
          fields: [
            { fieldName: '项目名称', dataKey: 'projectName', width: 2000, fieldType: 'text' },
            { fieldName: '实验学时', dataKey: 'experimentHours', width: 1000, fieldType: 'number' },
            { fieldName: '实验类别', dataKey: 'experimentCategory', width: 1500, fieldType: 'text' },
            { fieldName: '实验要求', dataKey: 'experimentRequirement', width: 1500, fieldType: 'text' }
          ]
        },
        {
          key: 'trainingDefault',
          name: '实训教学计划表',
          dataSource: 'trainingPlan',
          fields: [
            { fieldName: '课程名称', dataKey: 'courseName', width: 2000, fieldType: 'text' },
            { fieldName: '实训组织方式', dataKey: 'organizationType', width: 1500, fieldType: 'text' },
            { fieldName: '实训地点', dataKey: 'location', width: 2000, fieldType: 'text' },
            { fieldName: '实训目的', dataKey: 'purposeRequirements', width: 2500, fieldType: 'text' },
            { fieldName: '教学内容及进度', dataKey: 'contentSchedule', width: 2500, fieldType: 'text' },
            { fieldName: '实训方式', dataKey: 'trainingMethod', width: 1500, fieldType: 'text' },
            { fieldName: '考核方式', dataKey: 'assessmentMethod', width: 1500, fieldType: 'text' }
          ]
        },
        {
          key: 'attachment1',
          name: '附件1格式（实验教学）',
          dataSource: 'experimentTask',
          fields: [
            { fieldName: '序号', dataKey: 'id', width: 600, fieldType: 'number' },
            { fieldName: '专业、班级', dataKey: 'className', width: 1500, fieldType: 'text' },
            { fieldName: '学生人数', dataKey: 'studentCount', width: 800, fieldType: 'number' },
            { fieldName: '实验课程名称', dataKey: 'courseName', width: 2000, fieldType: 'text' },
            { fieldName: '实验总学时', dataKey: 'totalExpHours', width: 1000, fieldType: 'number' },
            { fieldName: '本学期实验学时', dataKey: 'semesterExpHours', width: 1200, fieldType: 'number' },
            { fieldName: '课程承担部门', dataKey: 'organizationName', width: 1500, fieldType: 'text' },
            { fieldName: '实验指导教师姓名及职称', dataKey: 'teacherInfo', width: 2500, fieldType: 'text' }
          ]
        }
      ]
    }
  },
  mounted() {
    this.loadTemplates()
    this.loadSemesters()
  },
  methods: {
    loadTemplates() {
      this.$axios.get(this.$httpUrl + '/template/list').then(response => {
        if (response.data.code === 0) {
          this.templateList = response.data.data.map(template => ({
            ...template,
            fields: template.fieldsJson ? JSON.parse(template.fieldsJson) : []
          }))
        }
      }).catch(() => {
        this.$message.error('加载模板失败')
      })
    },
    loadSemesters() {
      this.$axios.get(this.$httpUrl + '/semester/list').then(response => {
        if (response.data.code === 0) {
          this.semesterList = response.data.data
        }
      }).catch(() => {
        this.$message.error('加载学期失败')
      })
    },
    openAddTemplateDialog() {
      this.isEdit = false
      this.currentTemplate = {
        id: null,
        templateName: '',
        templateType: '',
        dataSource: 'experimentTask',
        description: '',
        referenceImage: '',
        fields: []
      }
      this.showAddDialog = true
    },
    editTemplate(template) {
      this.isEdit = true
      this.currentTemplate = {
        ...template,
        fields: template.fieldsJson ? JSON.parse(template.fieldsJson) : [...template.fields]
      }
      this.showAddDialog = true
    },
    deleteTemplate(template) {
      this.$confirm('确定要删除该模板吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.post(this.$httpUrl + `/template/delete/${template.id}`).then(response => {
          if (response.data.code === 0) {
            this.$message.success('删除成功')
            this.loadTemplates()
          } else {
            this.$message.error(response.data.msg)
          }
        }).catch(() => {
          this.$message.error('删除失败')
        })
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    },
    previewTemplate(template) {
      this.previewTemplateData = template
      this.previewFields = template.fieldsJson ? JSON.parse(template.fieldsJson) : template.fields
      this.showPreviewDialog = true
    },
    onDataSourceChange(value) {
      const preset = this.presetTemplates.find(p => p.dataSource === value)
      if (preset) {
        this.currentTemplate.fields = [...preset.fields]
      }
    },
    applyPresetTemplate(preset) {
      this.currentTemplate.dataSource = preset.dataSource
      this.currentTemplate.fields = [...preset.fields]
      this.$message.success(`已应用预设模板：${preset.name}`)
    },
    addField() {
      this.currentTemplate.fields.push({
        fieldName: '',
        dataKey: '',
        width: 100,
        fieldType: 'text'
      })
    },
    removeField(index) {
      this.currentTemplate.fields.splice(index, 1)
    },
    handleImageUploadSuccess(response) {
      if (response.code === 0) {
        this.currentTemplate.referenceImage = response.data.url
        this.$message.success('图片上传成功')
      } else {
        this.$message.error(response.msg || '上传失败')
      }
    },
    handleImageUploadError() {
      this.$message.error('图片上传失败')
    },
    beforeImageUpload(file) {
      const isImage = file.type.startsWith('image/')
      if (!isImage) {
        this.$message.error('请上传图片文件')
        return false
      }
      const isLt2M = file.size / 1024 / 1024 < 2
      if (!isLt2M) {
        this.$message.error('图片大小不能超过2MB')
        return false
      }
      return true
    },
    saveTemplate() {
      if (!this.currentTemplate.templateName) {
        this.$message.warning('请输入模板名称')
        return
      }
      if (!this.currentTemplate.dataSource) {
        this.$message.warning('请选择数据源')
        return
      }
      if (this.currentTemplate.fields.length === 0) {
        this.$message.warning('请至少添加一个字段')
        return
      }

      const templateData = {
        ...this.currentTemplate,
        fieldsJson: JSON.stringify(this.currentTemplate.fields)
      }

      if (this.isEdit) {
        this.$axios.post(this.$httpUrl + '/template/update', templateData).then(response => {
          if (response.data.code === 0) {
            this.$message.success('更新成功')
            this.showAddDialog = false
            this.loadTemplates()
          } else {
            this.$message.error(response.data.msg)
          }
        }).catch(() => {
          this.$message.error('更新失败')
        })
      } else {
        this.$axios.post(this.$httpUrl + '/template/add', templateData).then(response => {
          if (response.data.code === 0) {
            this.$message.success('新增成功')
            this.showAddDialog = false
            this.loadTemplates()
          } else {
            this.$message.error(response.data.msg)
          }
        }).catch(() => {
          this.$message.error('新增失败')
        })
      }
    },
    exportData() {
      const template = this.templateList.find(t => t.id === this.selectedTemplateId)
      if (!template) {
        this.$message.warning('请选择导出模板')
        return
      }

      let url = this.$httpUrl + `/export/${template.dataSource}?templateId=${template.id}`
      if (this.selectedSemester) {
        url += `&semesterId=${this.selectedSemester}`
      }

      window.open(url, '_blank')
    },
    getDataSourceLabel(dataSource) {
      const labels = {
        'experimentTask': '实验教学任务',
        'projectLibrary': '实验项目库',
        'trainingPlan': '实训教学计划'
      }
      return labels[dataSource] || dataSource
    },
    openPresetEditor() {
      this.currentPreset = null
      this.currentPresetIndex = -1
      this.showPresetEditorDialog = true
    },
    addPresetTemplate() {
      this.currentPreset = {
        isNew: true,
        key: 'preset_' + Date.now(),
        name: '',
        dataSource: 'experimentTask',
        fields: []
      }
      this.currentPresetIndex = -1
    },
    editPresetTemplate(index, row) {
      this.currentPreset = {
        isNew: false,
        key: row.key,
        name: row.name,
        dataSource: row.dataSource,
        fields: JSON.parse(JSON.stringify(row.fields))
      }
      this.currentPresetIndex = index
    },
    deletePresetTemplate(index) {
      this.$confirm('确定要删除该预设模板吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.presetTemplates.splice(index, 1)
        this.$message.success('删除成功')
      }).catch(() => {
        this.$message.info('已取消删除')
      })
    },
    addPresetField() {
      if (!this.currentPreset.fields) {
        this.currentPreset.fields = []
      }
      this.currentPreset.fields.push({
        fieldName: '',
        dataKey: '',
        width: 1000,
        fieldType: 'text'
      })
    },
    removePresetField(index) {
      this.currentPreset.fields.splice(index, 1)
    },
    cancelPresetEdit() {
      this.currentPreset = null
      this.currentPresetIndex = -1
    },
    savePresetTemplate() {
      if (!this.currentPreset.name) {
        this.$message.warning('请输入模板名称')
        return
      }
      if (!this.currentPreset.dataSource) {
        this.$message.warning('请选择数据源')
        return
      }
      if (this.currentPreset.fields.length === 0) {
        this.$message.warning('请至少添加一个字段')
        return
      }

      const presetData = {
        key: this.currentPreset.key,
        name: this.currentPreset.name,
        dataSource: this.currentPreset.dataSource,
        fields: this.currentPreset.fields
      }

      if (this.currentPreset.isNew) {
        this.presetTemplates.push(presetData)
        this.$message.success('新增预设模板成功')
      } else {
        this.presetTemplates.splice(this.currentPresetIndex, 1, presetData)
        this.$message.success('更新预设模板成功')
      }
      this.currentPreset = null
      this.currentPresetIndex = -1
    }
  }
}
</script>

<style scoped>
.export-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.page-header h2 {
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.export-section, .template-section {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.export-section h3, .template-section h3 {
  margin-top: 0;
  margin-bottom: 20px;
}

.export-panel {
  display: flex;
  align-items: center;
  gap: 15px;
}

.image-upload-container {
  display: flex;
  align-items: flex-start;
  gap: 15px;
}

.template-image-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 200px;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.template-image-uploader:hover {
  border-color: #409EFF;
}

.template-image-icon {
  font-size: 32px;
  color: #999;
}

.template-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.image-tip {
  color: #999;
  font-size: 12px;
  line-height: 1.5;
}

.preset-templates {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.preview-content {
  padding: 10px;
}

.preview-image img {
  max-width: 100%;
  max-height: 300px;
  margin-top: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

.preview-fields {
  margin-top: 20px;
}

.dialog-footer {
  text-align: right;
}
</style>
