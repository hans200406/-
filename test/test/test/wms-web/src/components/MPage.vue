<script>
export default {
  data() {
    let checkAge = (rule,value,callback) =>{
      if(value>150){
        callback(new Error('年龄输入过大'));
      }else{
        callback();
      }
    };
    let checkDuplicate =(rule,value,callback)=>{
      if(this.form.id){
        return callback();
      }
      this.$axios.get(this.$httpUrl+"/user/findByNo?no="+this.form.no).then(res=>res.data).then(res=>{
        if(res.code!=200){
          callback();
        }else{
          callback(new Error('账号已存在'));
        }
      })
    };
    return {
      tableData: [],
      pageSize:2,//每一个页面多少条
      pageNum:1,
      total:0,
      name:'',
      sex:'',
      sexs:[
        {
          value: '1',
          label: '男'
        }, {
          value: '0',
          label: '女'
        }
      ],
      orgId: '',
      orgOptions: [
        { label: '教育科学学院', value: '教育科学学院' },
        { label: '其他测试机构', value: '其他测试机构' }
      ],
      isValid: '',
      isValidOptions: [
        { label: '正常', value: 'Y' },
        { label: '禁用', value: 'N' }
      ],
      roleId: '',
      roleOptions: [],
      roleMap: {},
      centerDialogVisible:false,
      isSuperAdmin: false,
      form:{
        id:null,
        no:'',
        name:'',
        password:'',
        age:null,
        sex:1,
        phone:'',
        roleId:2,
        orgId:null,
        deptId:null,
        isValid:'Y',
      },
      rules: {
        no: [
          {required: true, message: '请输入账号', trigger: 'blur'},
          {min: 3, max: 8, message: '长度在 3 到 8 个字符', trigger: 'blur'},
          {validator:checkDuplicate,trigger: 'blur'}
        ],
        name: [
          {required: true, message: '请输入名字', trigger: 'blur'},
        ],
        password: [
          {required: true, message: '请输入密码', trigger: 'blur'},
          {min: 3, max: 8, message: '长度在 3 到 8 个字符', trigger: 'blur'}
        ],
        age: [
          {required: true, message: '请输入年龄', trigger: 'blur'},
          {min: 1, max: 3, message: '长度在 1 到 3 个字符', trigger: 'blur'},
          {pattern:/^([1-9][0-9]*){1,3}$/,message: '年龄必须为正整数字',trigger: 'blur'},
          {validator:checkAge,trigger: 'blur'}
        ],
        phone: [
          {required: true, message: '手机号不能为空', trigger: 'blur'},
          {pattern:/^1[3|4|5|6|7|8|9][0-9]\d{8}$/,message: '请输入正确的电话号码',trigger: 'blur'},
        ],
      }
    }
  },
  methods:{
    resetForm() {
      this.$refs.form.resetFields();
      this.form.id = null;
    },
    del(id){
      console.log(id)
      this.$axios.get(this.$httpUrl+'/user/del?id='+id).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code==200){
          this.$message({
            message: '操作成功！',
            type: 'success'
          });
          this.loadPost()
        }else{
          this.$message({
            message: '操作失败！',
            type: 'error'
          });
        }
      })
    },
    mod(row){
      console.log(row)
      this.isSuperAdmin = row.roleId === 1
      this.centerDialogVisible=true
      this.$nextTick(()=>{
        this.form.id=row.id
        this.form.no=row.no
        this.form.name=row.name
        this.form.password=''
        this.form.age=parseInt(row.age)
        this.form.sex=parseInt(row.sex)
        this.form.phone=row.phone
        this.form.roleId=parseInt(row.roleId)
        this.form.orgId=row.orgId
        this.form.deptId=row.deptId
        this.form.isValid=row.isValid
      })
    },
    add(){
      this.isSuperAdmin = false
      this.centerDialogVisible=true
      this.$nextTick(()=>{
        this.resetForm()
      })
    },
    doSave(){
      // 复制表单数据，删除id字段，让数据库自动生成
      const formData = {...this.form};
      delete formData.id;
      // 转换数据类型
      formData.age = parseInt(formData.age);
      formData.sex = parseInt(formData.sex);
      formData.roleId = parseInt(formData.roleId);
      this.$axios.post(this.$httpUrl+'/user/save',formData).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code==200){
          this.$message({
            message: '操作成功！',
            type: 'success'
          });
          this.centerDialogVisible=false
          this.loadPost()
          this.resetForm()
        }else{
          this.$message({
            message: '操作失败！',
            type: 'error'
          });
        }
      })
    },
    toggleStatus(row){
      const newStatus = row.isValid === 'Y' ? 'N' : 'Y';
      this.$axios.post(this.$httpUrl+'/user/update',{
        id: row.id,
        isValid: newStatus
      }).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code==200){
          this.$message({
            message: '操作成功！',
            type: 'success'
          });
          this.loadPost()
        }else{
          this.$message({
            message: '操作失败！',
            type: 'error'
          });
        }
      })
    },
    doMod(){
      this.$axios.post(this.$httpUrl+'/user/update',this.form).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code==200){
          this.$message({
            message: '操作成功！',
            type: 'success'
          });
          this.centerDialogVisible=false
          this.loadPost()
          this.resetForm()
        }else{
          this.$message({
            message: '操作失败！',
            type: 'error'
          });
        }
      })
    },
    save(){
      this.$refs.form.validate((valid) => {
        if (valid) {
          if(this.form.id){
            this.doMod();
          }else{
            this.doSave();
          }
        } else {
          console.log('error submit!!');
          return false;
        }
      });
    },
    handleSizeChange(val) {
      console.log(`每页 ${val} 条`);
      this.pageNum=1
      this.pageSize=val
      this.loadPost()
    },
    handleCurrentChange(val) {
      console.log(`当前页: ${val}`);
      this.pageNum=val
      this.loadPost()
    },
    loadGet(){
      this.$axios.get(this.$httpUrl+'/user/list').then(res=>res.data).then(res=>{
        console.log(res)
      })
    },
    resetParam(){
      this.name='';
      this.sex='';
      this.orgId='';
      this.isValid='';
      this.roleId='';
    },
    loadPost(){
      this.$axios.post(this.$httpUrl+'/user/listPageC1',{
        pageSize:this.pageSize,
        pageNum:this.pageNum,
        param:{
          name:this.name,
          sex:this.sex,
          orgId:this.orgId,
          isValid:this.isValid,
          roleId:this.roleId
        }

      }).then(res=>res.data).then(res=>{
        console.log(res)
        if(res.code==200){
          this.tableData=res.data
          this.total=res.total
        }else{
          alert('获取数据失败')
        }
      })
    },
    loadRoles() {
      this.$axios.get(this.$httpUrl + '/role/list').then(res => res.data).then(res => {
        if (Array.isArray(res)) {
          this.roleOptions = res.map(r => ({
            label: r.name,
            value: String(r.id)
          }));
          this.roleMap = {};
          res.forEach(r => {
            this.roleMap[r.id] = r.name;
          });
        }
      });
    },
    getRoleName(roleId) {
      return this.roleMap[roleId] || (roleId === 1 ? '超级管理员' : (roleId === 2 ? '教师' : '学生'));
    }
  },
  beforeMount() {
    this.loadRoles();
    this.loadPost();
  },
  mounted() {
    // 角色加载完成后刷新表格
  },
};
</script>

<template>
 <div>
   <div style="margin-bottom: 5px;">
     <el-input v-model="name" placeholder="请输入名字" suffix-icon="el-icon-search" style="width: 200px"
               @keyup.enter.native="loadPost"></el-input>
     <el-select v-model="orgId" placeholder="请输入所属机构" style="margin-left: 5px">
       <el-option
           v-for="item in orgOptions"
           :key="item.value"
           :label="item.label"
           :value="item.value">
       </el-option>
     </el-select>
     <el-select v-model="isValid" placeholder="全部状态" style="margin-left: 5px">
       <el-option
           v-for="item in isValidOptions"
           :key="item.value"
           :label="item.label"
           :value="item.value">
       </el-option>
     </el-select>
     <el-select v-model="roleId" placeholder="全部类型" style="margin-left: 5px">
       <el-option
           v-for="item in roleOptions"
           :key="item.value"
           :label="item.label"
           :value="item.value">
       </el-option>
     </el-select>
     <el-select v-model="sex" filterable placeholder="请选择性别" style="margin-left: 5px">
       <el-option
           v-for="item in sexs"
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
      <el-table-column prop="no" label="账号" width="120">
      </el-table-column>
      <el-table-column prop="name" label="姓名" width="120">
      </el-table-column>
      <el-table-column prop="age" label="年龄" width="120">
      </el-table-column>
      <el-table-column prop="sex" label="性别" width="120">
        <template slot-scope="scope">
          <el-tag :type="scope.row.sex === 1 ? 'primary' : 'success'" disable-transitions>{{scope.row.sex === 1 ? '男' : '女'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="roleId" label="角色" width="120">
       <template slot-scope="scope">
         <el-tag
             :type="scope.row.roleId === 1 ? 'danger' : (scope.row.roleId === 2 ? 'primary' : 'success')" disable-transitions>{{ getRoleName(scope.row.roleId) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="电话" width="150">
      </el-table-column>
      <el-table-column prop="orgId" label="所属机构" width="150">
      </el-table-column>
      <el-table-column prop="deptId" label="所属部门" width="150">
      </el-table-column>
      <el-table-column prop="isValid" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.isValid === 'Y' ? 'success' : 'danger'" disable-transitions>{{scope.row.isValid === 'Y' ? '正常' : '禁用'}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="operate" label="操作">
        <template slot-scope="scope">
          <el-button size="small" type="success" @click="mod(scope.row)">编辑</el-button>
          <el-popconfirm
              :title="scope.row.isValid === 'Y' ? '确定禁用吗？' : '确定启用吗？'"
              @confirm="toggleStatus(scope.row)"
          >
            <el-button slot="reference" size="small" :type="scope.row.isValid === 'Y' ? 'warning' : 'info'" style="margin-left: 5px">{{scope.row.isValid === 'Y' ? '禁用' : '启用'}}</el-button>
          </el-popconfirm>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="del(scope.row.id)"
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
   <el-dialog
       title="提示"
       :visible.sync="centerDialogVisible"
       width="30%"
       center>
     <el-form ref="form" :rules="rules" :model="form" label-width="80px">
       <el-form-item label="账号" prop="no">
         <el-col :span="20">
            <el-input v-model="form.no"></el-input>
         </el-col>
       </el-form-item>
       <el-form-item label="名字" prop="name">
         <el-col :span="20">
           <el-input v-model="form.name"></el-input>
         </el-col>
       </el-form-item>
       <el-form-item label="密码" prop="password">
         <el-col :span="20">
           <el-input v-model="form.password"></el-input>
         </el-col>
       </el-form-item>
       <el-form-item label="年龄" prop="age">
         <el-col :span="20">
           <el-input v-model="form.age"></el-input>
         </el-col>
       </el-form-item>
       <el-form-item label="性别">
         <el-radio-group v-model="form.sex">
           <el-radio :label="1">男</el-radio>
           <el-radio :label="0">女</el-radio>
         </el-radio-group>
       </el-form-item>
       <el-form-item label="电话" prop="phone">
         <el-col :span="20">
           <el-input v-model="form.phone"></el-input>
         </el-col>
       </el-form-item>
       <el-form-item label="所属机构">
         <el-col :span="20">
           <el-input v-model="form.orgId" placeholder="请输入所属机构"></el-input>
         </el-col>
       </el-form-item>
       <el-form-item label="所属部门">
         <el-col :span="20">
           <el-input v-model="form.deptId" placeholder="请输入所属部门"></el-input>
         </el-col>
       </el-form-item>
       <el-form-item label="用户类型">
         <el-col :span="20">
           <el-select v-model="form.roleId" placeholder="请选择用户类型" style="width: 100%;" :disabled="isSuperAdmin">
             <el-option
                 v-for="item in roleOptions"
                 :key="item.value"
                 :label="item.label"
                 :value="parseInt(item.value)">
             </el-option>
           </el-select>
           <span v-if="isSuperAdmin" style="color: #999; font-size: 12px;">超级管理员不可更改身份</span>
         </el-col>
       </el-form-item>
     </el-form>
     <span slot="footer" class="dialog-footer">
    <el-button @click="centerDialogVisible = false">取 消</el-button>
    <el-button type="primary" @click="save">确 定</el-button>
  </span>
   </el-dialog>

 </div>

</template>

<style scoped>

</style>