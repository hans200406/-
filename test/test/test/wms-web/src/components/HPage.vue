<script>
export default {
  props:{
    icon:String
  },
  data(){
    return{
      userName:''
    }
  },
  mounted(){
    const userInfo = sessionStorage.getItem('CurUser');
    if(userInfo){
      try{
        const parsedUser = JSON.parse(userInfo);
        this.userName = parsedUser.name || parsedUser.username || parsedUser.no || '未知用户';
      }catch(e){
        console.error('解析用户信息失败:', e);
      }
    }
  },
  methods:{
    toUser(){
      console.log('to_user')
    },
    logoout(){
      this.$axios.post(this.$httpUrl + '/user/logout').then(res => res.data).then(res => {
        if(res.code == 200){
          sessionStorage.removeItem('CurUser');
          this.$router.replace('/');
        }
      })
    },
    collapse(){
      this.$emit('doCollapse')
    }
  }
};
</script>

<template>
  <div style="display: flex;line-height: 60px">
    <div style="cursor:pointer">
      <i :class="icon" style="font-size: 20px;line-height: 60px" @click="collapse"></i>
    </div>
    <div style="flex: 1;text-align: center;font-size: 28px">
      <span>欢迎来到高校实验室信息管理系统</span>
    </div>
    <el-dropdown>
      <span>{{ userName }}</span><i class="el-icon-arrow-down" style="margin-left: 5px"></i>
      <el-dropdown-menu slot="dropdown">
        <el-dropdown-item @click.native="toUser">个人中心</el-dropdown-item>
        <el-dropdown-item @click.native="logoout">退出登录</el-dropdown-item>
      </el-dropdown-menu>
    </el-dropdown>
  </div>
</template>

<style scoped>

</style>