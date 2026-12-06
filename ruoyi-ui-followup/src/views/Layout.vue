<template>
  <el-container style="height: 100%">
    <el-aside width="210px" class="aside">
      <div class="logo">随访平台</div>
      <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409eff">
        <el-menu-item v-for="m in visibleMenus" :key="m.path" :index="'/followup/' + m.path">
          <el-icon><Document /></el-icon><span>{{ m.meta?.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>{{ currentTitle }}</span>
        <el-dropdown @command="logout">
          <span class="user">{{ store.user?.nickName || store.user?.userName }} <el-icon><ArrowDown /></el-icon></span>
          <template #dropdown><el-dropdown-menu><el-dropdown-item command="logout">退出登录</el-dropdown-item></el-dropdown-menu></template>
        </el-dropdown>
      </el-header>
      <el-main style="padding: 0; background: #f5f7fa"><router-view :key="$route.fullPath" /></el-main>
    </el-container>
  </el-container>
</template>
<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { store, clearAuth } from '../store'
import { post } from '../request'

const route = useRoute()
const router = useRouter()
const visibleMenus = computed(() => store.menus.filter((m) => !m.hidden))
const currentTitle = computed(() => store.menus.find((m) => '/followup/' + m.path === route.path)?.meta?.title || '')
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
