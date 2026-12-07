import { createApp } from 'vue'
import 'element-plus/dist/index.css'
// 组件按需引入（vite.config.js 中 unplugin-vue-components），图标只注册实际用到的
import {
  ArrowDown, Bottom, Calendar, Check, Collection, CopyDocument, DataAnalysis, Delete, Document, Download, Edit, Files,
  FirstAidKit, Key, List, Lock, Notebook, OfficeBuilding, Odometer, Plus, Promotion, Refresh, Search, Share, SwitchButton,
  Top, Upload, User, UserFilled, View, Warning
} from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { hasPermi } from './store'

const icons = {
  ArrowDown, Bottom, Calendar, Check, Collection, CopyDocument, DataAnalysis, Delete, Document, Download, Edit, Files,
  FirstAidKit, Key, List, Lock, Notebook, OfficeBuilding, Odometer, Plus, Promotion, Refresh, Search, Share, SwitchButton,
  Top, Upload, User, UserFilled, View, Warning
}
const app = createApp(App)
Object.entries(icons).forEach(([k, c]) => app.component(k, c))
app.directive('hasPermi', {
  mounted(el, binding) {
    if (!hasPermi(binding.value)) el.parentNode && el.parentNode.removeChild(el)
  }
})
app.use(router).mount('#app')
