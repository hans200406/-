<script>
import APage from "@/components/APage.vue";
import HPage from "@/components/HPage.vue";

export default {
  components: {Header: HPage, Aside: APage},
  data(){
    return{
      isCollapse:false,
      aside_width:'200px',
      icon:'el-icon-s-fold'
    }
  },
  methods:{
    doCollapse(){
      console.log(1111)

      this.isCollapse=!this.isCollapse
      if(!this.isCollapse){//展开
        this.aside_width='200px'
        this.icon='el-icon-s-fold'
      }else{//关闭
        this.aside_width='64px'
        this.icon='el-icon-s-unfold'
      }
    }
  }
};
</script>

<template>
  <el-container>
    <el-aside :width="aside_width" style="background-color: rgb(238, 241, 246);margin-left: -1px">
      <Aside :isCollapse="isCollapse"></Aside>
    </el-aside>

    <el-container>
      <el-header style="border-bottom: rgba(169,169,169,0.3) 1px solid">
        <Header @doCollapse="doCollapse" :icon="icon"></Header>
      </el-header>

      <el-main>
        <router-view></router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.el-container {
  height: 100vh;
  overflow: hidden;
}
.el-header {
  background-color: #B3C0D1;
  color: #333;
  line-height: 60px;
  height: 60px;
}
.el-main{
  padding: 5px;
  overflow-y: auto;
  height: calc(100vh - 60px);
}
.el-aside {
  color: #333;
  height: 100vh;
  overflow-y: auto;
}
</style>