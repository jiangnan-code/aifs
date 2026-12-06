import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as Icons from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { hasPermi } from './store'

const app = createApp(App)
Object.entries(Icons).forEach(([k, c]) => app.component(k, c))
app.directive('hasPermi', {
  mounted(el, binding) {
    if (!hasPermi(binding.value)) el.parentNode && el.parentNode.removeChild(el)
  }
})
app.use(ElementPlus, { locale: zhCn }).use(router).mount('#app')
