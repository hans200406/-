import Vue from 'vue'
import App from './App.vue'
import ElementUI from 'element-ui';
import 'element-ui/lib/theme-chalk/index.css';
import './assets/global.css';
import axios from "axios";
import VueRouter from 'vue-router';
import router from "./router";

// 添加请求拦截器
axios.interceptors.request.use(function (config) {
  // 从sessionStorage中获取用户信息
  const curUser = sessionStorage.getItem("CurUser");
  if (curUser) {
    // 将用户信息进行编码后添加到请求头中
    config.headers.CurUser = encodeURIComponent(curUser);
  }
  return config;
}, function (error) {
  return Promise.reject(error);
});

Vue.prototype.$axios=axios;
Vue.prototype.$httpUrl='http://localhost:8090'
Vue.config.productionTip = false
//Vue.use(ElementUI);
Vue.use(VueRouter);
Vue.use(ElementUI,{size:'small'});
new Vue({
  router,
  render: h => h(App),
}).$mount('#app')
