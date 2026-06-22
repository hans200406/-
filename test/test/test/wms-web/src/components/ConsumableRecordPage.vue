<template>
  <div class="consumable-record-page">
    <div style="margin-top: 2px;">
      <el-input v-model="inboundSearch.inboundNo" placeholder="入库单号" style="width: 150px; margin-left: 5px;"></el-input>
      <el-input v-model="inboundSearch.startDate" placeholder="开始日期" style="width: 130px; margin-left: 5px;" @focus="dateFocus"></el-input>
      <el-input v-model="inboundSearch.endDate" placeholder="结束日期" style="width: 130px; margin-left: 5px;" @focus="dateFocus"></el-input>
      <el-button type="primary" style="margin-left: 5px" @click="loadInbound">查询</el-button>
      <el-button type="success" style="margin-left: 5px" @click="openInboundDialog">新增入库</el-button>
    </div>

    <el-table :data="inboundList" :header-cell-style="{background:'#f3f6fd',color:'#555'}" border style="margin-top: 10px;">
      <el-table-column prop="inboundNo" label="入库单号" width="140"></el-table-column>
      <el-table-column label="耗材名称" width="130">
        <template slot-scope="scope">{{ consumableNameMap[scope.row.consumableId] || '未知' }}</template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="70"></el-table-column>
      <el-table-column prop="unitPrice" label="单价" width="80"></el-table-column>
      <el-table-column prop="supplier" label="供应商" width="120"></el-table-column>
      <el-table-column prop="batchNo" label="批号" width="100"></el-table-column>
      <el-table-column prop="expiryDate" label="有效期至" width="100"></el-table-column>
      <el-table-column prop="operator" label="经办人" width="100"></el-table-column>
      <el-table-column prop="remark" label="备注" min-width="120"></el-table-column>
      <el-table-column label="入库时间" width="140">
        <template slot-scope="scope">{{ scope.row.createTime }}</template>
      </el-table-column>
    </el-table>

    <el-pagination style="margin-top: 10px;" background
      @size-change="(v) => { inboundPageSize = v; loadInbound(); }"
      @current-change="(v) => { inboundPage = v; loadInbound(); }"
      :current-page="inboundPage" :page-size="inboundPageSize"
      :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next" :total="inboundTotal">
    </el-pagination>

    <!-- 入库弹窗 -->
    <el-dialog title="新增入库" :visible.sync="inboundDialogVisible" width="500px">
      <el-form :model="inboundForm" ref="inboundForm" label-width="100px" :rules="inboundRules">
        <el-form-item label="耗材" prop="consumableId">
          <el-select v-model="inboundForm.consumableId" placeholder="请选择耗材" style="width: 100%;" filterable>
            <el-option v-for="c in consumableOptions" :key="c.id" :label="c.name + ' (' + c.unit + ')'" :value="c.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="入库数量" prop="quantity">
          <el-input-number v-model="inboundForm.quantity" :min="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="采购单价">
          <el-input-number v-model="inboundForm.unitPrice" :precision="2" :min="0" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="inboundForm.supplier"></el-input>
        </el-form-item>
        <el-form-item label="批号">
          <el-input v-model="inboundForm.batchNo"></el-input>
        </el-form-item>
        <el-form-item label="生产日期">
          <el-date-picker v-model="inboundForm.productionDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="有效期至">
          <el-date-picker v-model="inboundForm.expiryDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期" style="width: 100%;"></el-date-picker>
        </el-form-item>
        <el-form-item label="经办人">
          <el-input v-model="inboundForm.operator"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="inboundForm.remark" type="textarea" :rows="2"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="inboundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveInbound">确定入库</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    const curUser = JSON.parse(sessionStorage.getItem('CurUser') || '{}');
    return {
      curUser,
      inboundList: [],
      inboundPage: 1,
      inboundPageSize: 10,
      inboundTotal: 0,
      inboundSearch: { inboundNo: '', startDate: '', endDate: '' },
      inboundDialogVisible: false,
      inboundForm: { consumableId: null, quantity: 1, unitPrice: null, supplier: '', batchNo: '', productionDate: '', expiryDate: '', operator: curUser.name || '', remark: '' },
      inboundRules: {
        consumableId: [{ required: true, message: '请选择耗材', trigger: 'change' }],
        quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
      },
      consumableOptions: [],
      consumableNameMap: {}
    };
  },
  created() {
    this.loadInbound();
    this.loadConsumableOptions();
  },
  methods: {
    loadInbound() {
      this.$axios.post(this.$httpUrl + '/consumableRecord/inbound/listPage', {
        pageNum: this.inboundPage,
        pageSize: this.inboundPageSize,
        param: this.inboundSearch
      }).then(res => {
        if (res.data.code === 200) {
          this.inboundList = res.data.data.records;
          this.inboundTotal = res.data.total;
          this.consumableNameMap = res.data.data.consumableNames || {};
        }
      });
    },
    loadConsumableOptions() {
      this.$axios.get(this.$httpUrl + '/consumable/list').then(res => {
        if (res.data.code === 200) {
          this.consumableOptions = res.data.data;
        }
      });
    },
    openInboundDialog() {
      this.inboundForm = { consumableId: null, quantity: 1, unitPrice: null, supplier: '', batchNo: '', productionDate: '', expiryDate: '', operator: this.curUser.name || '', remark: '' };
      this.inboundDialogVisible = true;
    },
    saveInbound() {
      this.$refs.inboundForm.validate(valid => {
        if (!valid) return;
        this.$axios.post(this.$httpUrl + '/consumableRecord/inbound/save', this.inboundForm).then(res => {
          if (res.data.code === 200) {
            this.$message.success('入库成功');
            this.inboundDialogVisible = false;
            this.loadInbound();
            this.loadConsumableOptions();
          } else {
            this.$message.error(res.data.msg || '入库失败');
          }
        });
      });
    },
    dateFocus(e) { e.target.type = 'date'; }
  }
};
</script>

<style scoped>
.consumable-record-page {
  padding: 20px;
}
</style>