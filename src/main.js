import Vue from 'vue'
import App from './App.vue'
import router from './router'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import axios from 'axios'

Vue.use(ElementUI)
axios.defaults.withCredentials = true
Vue.prototype.$http = axios
Vue.config.productionTip = false

// 统一处理未登录/会话过期：清除本地登录态并跳转登录页，避免页面白屏
function handleUnauthorized() {
  localStorage.removeItem('user')
  if (router.currentRoute.path !== '/login') {
    router.push('/login')
  }
}

axios.interceptors.response.use(
  response => {
    const body = response.data
    if (body && body.code === 401) handleUnauthorized()
    return response
  },
  error => {
    if (error.response && error.response.status === 401) handleUnauthorized()
    return Promise.reject(error)
  }
)

new Vue({
  router,
  render: h => h(App)
}).$mount('#app')
