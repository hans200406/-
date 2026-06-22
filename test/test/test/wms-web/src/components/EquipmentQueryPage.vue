<template>
  <div>

    <el-card style="margin-bottom:15px">
      <el-row :gutter="15">
        <el-col :span="5">
          <el-select v-model="filter.category" placeholder="类别" clearable style="width:100%">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-input v-model="filter.location" placeholder="存放位置" clearable />
        </el-col>
        <el-col :span="5">
          <el-input v-model="filter.brand" placeholder="品牌" clearable />
        </el-col>
        <el-col :span="4">
          <el-select v-model="filter.status" placeholder="状态" clearable style="width:100%">
            <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-col>
        <el-col :span="5">
          <el-button type="primary" icon="el-icon-search" @click="fetchData">查询</el-button>
          <el-button icon="el-icon-refresh" @click="resetSearch">重置</el-button>
        </el-col>
      </el-row>
    </el-card>

    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:15px">
      <el-card style="width:220px">
        <div style="display:flex;align-items:center">
          <i class="el-icon-success" style="font-size:32px;color:#67C23A;margin-right:12px" />
          <div>
            <p style="margin:0;font-size:22px;font-weight:bold;color:#67C23A">{{ availableCount }}</p>
            <p style="margin:0;color:#999;font-size:13px">当前可用设备</p>
          </div>
        </div>
      </el-card>
      <el-radio-group v-model="viewMode" size="small">
        <el-radio-button label="table">列表</el-radio-button>
        <el-radio-button label="card">卡片</el-radio-button>
      </el-radio-group>
    </div>

    <el-table v-if="viewMode==='table'" :data="equipmentList" border stripe>
      <el-table-column prop="assetNo" label="资产编号" width="300" />
      <el-table-column prop="name" label="设备名称" width="200" />
      <el-table-column prop="model" label="型号" width="150" />
      <el-table-column prop="category" label="类别" width="150" />
      <el-table-column prop="brand" label="品牌" width="150" />
      <el-table-column prop="location" label="存放位置" width="150" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column label="状态">
        <template slot-scope="scope">
          <el-tag :type="statusTagType(scope.row.status)" size="small">{{ statusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
    </el-table>

    <el-row v-else :gutter="16">
      <el-col :span="6" v-for="eq in equipmentList" :key="eq.id" style="margin-bottom:16px">
        <el-card shadow="hover">
          <div style="text-align:center;padding:10px 0">
            <el-tag :type="statusTagType(eq.status)" size="small" style="margin-bottom:8px">{{ statusLabel(eq.status) }}</el-tag>
            <p style="font-weight:bold;font-size:15px;margin:5px 0">{{ eq.name }}</p>
            <p style="color:#999;font-size:12px;margin:3px 0">{{ eq.model }}</p>
            <p style="color:#999;font-size:12px;margin:3px 0">{{ eq.assetNo }}</p>
            <p style="color:#999;font-size:12px;margin:3px 0">{{ eq.location || '-' }}</p>
            <p style="color:#666;font-size:13px;margin:5px 0">¥{{ eq.price }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <p v-if="equipmentList.length===0" style="text-align:center;color:#999;padding:40px">暂无设备数据</p>
  </div>
</template>

<script>
export default {
  data() {
    return {
      filter: { category: '', location: '', brand: '', status: null },
      viewMode: 'table',
      equipmentList: [],
      availableCount: 0,
      categories: ['计算机设备', '仪器仪表', '机械类', '电子类', '实验器材', '办公设备'],
      statusOptions: [
        {value:0,label:'在库可用'},{value:1,label:'在库待维修'},{value:2,label:'在库已预约'},
        {value:3,label:'借出'},{value:4,label:'送修'},{value:5,label:'报废'},{value:6,label:'丢失'}
      ]
    }
  },
  mounted() {
    this.fetchData()
    this.fetchAvailableCount()
  },
  methods: {
    fetchData() {
      const params = {}
      if (this.filter.category) params.category = this.filter.category
      if (this.filter.location) params.location = this.filter.location
      if (this.filter.brand) params.brand = this.filter.brand
      if (this.filter.status !== null && this.filter.status !== '') params.status = this.filter.status
      this.$axios.get(this.$httpUrl + '/equipment/list', { params }).then(res => {
        this.equipmentList = res.data || []
      })
    },
    fetchAvailableCount() {
      const params = {}
      if (this.filter.category) params.category = this.filter.category
      if (this.filter.location) params.location = this.filter.location
      if (this.filter.brand) params.brand = this.filter.brand
      this.$axios.get(this.$httpUrl + '/equipment/availableCount', { params }).then(res => {
        if (res.data.code === 200) {
          this.availableCount = res.data.data ? res.data.data.availableCount : 0
        }
      })
    },
    resetSearch() {
      this.filter = { category: '', location: '', brand: '', status: null }
      this.fetchData()
      this.fetchAvailableCount()
    },
    statusTagType(status) {
      const map = {0:'success',1:'warning',2:'info',3:'',4:'warning',5:'danger',6:'danger'}
      return map[status] || 'info'
    },
    statusLabel(status) {
      const map = {0:'在库可用',1:'在库待维修',2:'在库已预约',3:'借出',4:'送修',5:'报废',6:'丢失'}
      return map[status] || '未知'
    }
  }
}
</script>
