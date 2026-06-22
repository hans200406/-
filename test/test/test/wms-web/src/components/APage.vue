<script>
export default {
  data(){
    return{
      currentUser: null,
      userMenus: []
    }
  },
  props:{
    isCollapse:Boolean
  },
  computed: {
    isAdmin() {
      return this.currentUser && this.currentUser.roleId === 1
    },
    isTeacher() {
      return this.currentUser && this.currentUser.roleId === 2
    },
    // 将菜单列表按父级分组，构建树形结构
    menuTree() {
      const menus = this.userMenus;
      if (!menus || menus.length === 0) return [];
      
      const parents = [];
      const childrenMap = {};
      
      menus.forEach(menu => {
        const path = menu.path || '';
        const firstSlash = path.indexOf('/');
        const lastSlash = path.lastIndexOf('/');
        if (path === '' || firstSlash === lastSlash) {
          // 顶级菜单（只有一个 /，如 /IndexPage, /One, /Two）
          parents.push({ ...menu, children: [] });
        } else {
          const parentPath = path.substring(0, lastSlash);
          if (!childrenMap[parentPath]) {
            childrenMap[parentPath] = [];
          }
          childrenMap[parentPath].push(menu);
        }
      });
      
      // 将子菜单挂到父菜单下
      parents.forEach(parent => {
        parent.children = childrenMap[parent.path] || [];
      });
      
      return parents;
    }
  },
  mounted(){
    this.loadCurrentUser();
    this.loadUserMenus();
  },
  methods: {
    loadCurrentUser() {
      const userStr = sessionStorage.getItem('CurUser')
      if (userStr) {
        try {
          this.currentUser = JSON.parse(userStr)
        } catch (e) {
          console.error('解析用户信息失败', e)
        }
      }
    },
    loadUserMenus() {
      const menusStr = sessionStorage.getItem('UserMenus')
      if (menusStr) {
        try {
          this.userMenus = JSON.parse(menusStr)
        } catch (e) {
          console.error('解析菜单信息失败', e)
          this.userMenus = []
        }
      }
    },
    getMenuIcon(code) {
      const iconMap = {
        '/IndexPage': 'el-icon-s-home',
        '/IndexPage/user': 'el-icon-user',
        '/IndexPage/role': 'el-icon-user-solid',
        '/IndexPage/permission': 'el-icon-lock',
        '/IndexPage/menu': 'el-icon-menu',
        '/IndexPage/organization': 'el-icon-office-building',
        '/IndexPage/department': 'el-icon-s-grid',
        '/IndexPage/log': 'el-icon-notebook-2',
        '/IndexPage/config': 'el-icon-setting',
        '/One': 'el-icon-s-flag',
        '/One/course': 'el-icon-notebook-2',
        '/One/semester': 'el-icon-s-order',
        '/One/calendar': 'el-icon-date',
        '/One/major': 'el-icon-collection-tag',
        '/One/class': 'el-icon-s-grid',
        '/One/task': 'el-icon-document',
        '/One/section': 'el-icon-time',
        '/Two': 'el-icon-location',
        '/Two/campus': 'el-icon-school',
        '/Two/building': 'el-icon-office-building',
        '/Two/room': 'el-icon-house',
        '/Two/floorplan': 'el-icon-picture',
        '/Three': 'el-icon-s-platform',
        '/Three/experimentTask': 'el-icon-document',
        '/Three/experimentProject': 'el-icon-suitcase',
        '/Three/experimentProjectOffering': 'el-icon-notebook-2',
        '/Three/experimentCourseQuality': 'el-icon-data-line',
        '/Three/trainingPlan': 'el-icon-s-cooperation',
        '/Three/trainingPlanApproval': 'el-icon-s-claim',
        '/Three/export': 'el-icon-download',
        '/Four': 'el-icon-date',
        '/Four/scheduleSearch': 'el-icon-search',
        '/Four/centralizedSchedule': 'el-icon-notebook-2',
        '/Four/labReservation': 'el-icon-edit',
        '/Four/reservationManagement': 'el-icon-s-check',
        '/Four/teachingApplication': 'el-icon-s-claim',
        '/Four/teachingApplicationManagement': 'el-icon-s-check',
        '/Four/usageRecord': 'el-icon-document',
        '/Four/statistics': 'el-icon-pie-chart',
        '/Five': 'el-icon-s-goods',
        '/Five/consumable': 'el-icon-document',
        '/Five/consumableApply': 'el-icon-s-claim',
        '/Five/consumableRecord': 'el-icon-s-order',
        '/Five/consumableApproval': 'el-icon-s-check',
        '/Five/consumableStatistics': 'el-icon-pie-chart',
        '/Six': 'el-icon-s-tools',
        '/Six/equipment': 'el-icon-document',
        '/Six/equipmentManagement': 'el-icon-setting',
        '/Six/equipmentBorrow': 'el-icon-shopping-cart-2',
        '/Six/equipmentBorrowAdvisor': 'el-icon-s-check',
        '/Six/equipmentBorrowManagement': 'el-icon-s-check',
        '/Six/equipmentQuery': 'el-icon-search',
        '/Six/equipmentStatistics': 'el-icon-pie-chart',
        '/Seven': 'el-icon-s-marketing',
        '/Seven/teachingCourseManagement': 'el-icon-notebook-2',
        '/Seven/teachingGradeImport': 'el-icon-upload2',
        '/Seven/myGrade': 'el-icon-trophy',
        '/Seven/myCourse': 'el-icon-notebook-1',
        '/Seven/studentCourseDetail': 'el-icon-document',
        '/Seven/teacherCourseDetail': 'el-icon-document'
      };
      return iconMap[code] || 'el-icon-menu';
    }
  }
};
</script>

<template>
  <el-menu
      ref="menu"
      background-color="#545c64"
      text-color="#fff"
      active-text-color="#ffd04b"
      style="height: 100vh"
      :default-active="$route.path"
      :collapse="isCollapse"
      :collapse-transition="false"
      router>
    <template v-for="parent in menuTree">
      <el-submenu :index="parent.path" :key="parent.id">
        <template slot="title">
          <i :class="getMenuIcon(parent.path)"></i>
          <span slot="title">{{ parent.name }}</span>
        </template>
        <el-menu-item
          v-for="child in parent.children"
          :key="child.id"
          :index="child.path">
          <i :class="getMenuIcon(child.path)"></i>
          <span slot="title">{{ child.name }}</span>
        </el-menu-item>
      </el-submenu>
    </template>
  </el-menu>
</template>

<style scoped>

</style>