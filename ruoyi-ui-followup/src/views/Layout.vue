<template>
  <el-container style="height: 100%">
    <el-aside width="210px" class="aside">
      <div class="logo">随访平台</div>
      <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item v-for="m in visibleMenus" :key="m.path" :index="'/followup/' + m.path">
          <el-icon><component :is="iconOf(m.path)" /></el-icon><span>{{ m.meta?.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>随访平台</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
        </el-breadcrumb>
        <el-dropdown @command="onCommand">
          <span class="user">{{ store.user?.nickName || store.user?.userName }} <el-icon><ArrowDown /></el-icon></span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="pwd" icon="Key">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout" icon="SwitchButton" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        <el-dialog v-model="pwd.open" title="修改密码" width="420px" append-to-body>
          <el-form ref="pwdRef" :model="pwd" :rules="pwdRules" label-width="90px">
            <el-form-item label="旧密码" prop="oldPassword"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
            <el-form-item label="新密码" prop="newPassword"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
            <el-form-item label="确认密码" prop="confirm"><el-input v-model="pwd.confirm" type="password" show-password /></el-form-item>
          </el-form>
          <template #footer><el-button type="primary" @click="savePwd">确定</el-button></template>
        </el-dialog>
      </el-header>
      <el-main style="padding: 0; background: #f5f7fa"><router-view :key="$route.fullPath" /></el-main>
    </el-container>
  </el-container>
</template>
<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { store, clearAuth } from '../store'
import { post, put } from '../request'

const route = useRoute()
const router = useRouter()
const visibleMenus = computed(() => store.menus.filter((m) => !m.hidden))
const currentTitle = computed(() => store.menus.find((m) => '/followup/' + m.path === route.path)?.meta?.title || '')
// 菜单图标按页面路径映射（后端生成菜单统一为 list 图标）
const ICONS = {
  dashboard: 'Odometer', scheme: 'Share', project: 'Files', projectMember: 'UserFilled', projectGroup: 'Collection',
  company: 'OfficeBuilding', companyUser: 'User', calendar: 'Calendar', govern: 'DataAnalysis', form: 'Document',
  formVariable: 'List', formRecord: 'Notebook', dictDrug: 'FirstAidKit', article: 'Notebook', doctor: 'UserFilled',
  patient: 'User', alertRule: 'Warning', alertRecord: 'Warning', followupTask: 'Check', patientPlan: 'Promotion'
}
const iconOf = (path) => ICONS[path] || 'Document'

const pwdRef = ref()
const pwd = reactive({ open: false, oldPassword: '', newPassword: '', confirm: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, max: 20, message: '长度 6-20 位', trigger: 'blur' }],
  confirm: [{ required: true, validator: (r, v, cb) => (v === pwd.newPassword ? cb() : cb(new Error('两次输入不一致'))), trigger: 'blur' }]
}
async function savePwd() {
  await pwdRef.value.validate()
  await put('/system/user/profile/updatePwd', { oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
  ElMessage.success('密码已修改，请重新登录')
  pwd.open = false
  await logout()
}
function onCommand(c) {
  if (c === 'pwd') Object.assign(pwd, { open: true, oldPassword: '', newPassword: '', confirm: '' })
  else logout()
}
async function logout() {
  try { await post('/auth/logout') } catch (e) { /* ignore */ }
  clearAuth()
  router.push('/login')
}
</script>
<style scoped>
.aside { background: #304156; overflow-y: auto; }
.logo { color: #fff; height: 50px; line-height: 50px; text-align: center; font-weight: 600; }
.el-menu { border-right: none; }
.header { display: flex; justify-content: space-between; align-items: center; border-bottom: 1px solid #e6e6e6; background: #fff; }
.user { cursor: pointer; display: flex; align-items: center; gap: 4px; }
</style>
