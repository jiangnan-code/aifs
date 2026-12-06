<template>
  <div class="login">
    <el-card class="box">
      <h2>智能患者随访平台</h2>
      <el-form :model="form" @keyup.enter="submit">
        <el-form-item><el-input v-model="form.username" placeholder="账号" prefix-icon="User" /></el-form-item>
        <el-form-item><el-input v-model="form.password" type="password" show-password placeholder="密码" prefix-icon="Lock" /></el-form-item>
        <el-form-item v-if="captcha.enabled">
          <div style="display: flex; gap: 8px; width: 100%">
            <el-input v-model="form.code" placeholder="验证码" />
            <img :src="captcha.img" style="height: 32px; cursor: pointer" @click="loadCaptcha" />
          </div>
        </el-form-item>
        <el-button type="primary" style="width: 100%" :loading="loading" @click="submit">登 录</el-button>
      </el-form>
    </el-card>
  </div>
</template>
<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { post, get } from '../request'
import { setToken, store } from '../store'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '', code: '', uuid: '' })
const captcha = reactive({ enabled: false, img: '' })

async function loadCaptcha() {
  try {
    const r = await get('/auth/code', null, { silent: true })
    captcha.enabled = r.data.captchaEnabled
    if (captcha.enabled) {
      captcha.img = 'data:image/gif;base64,' + r.data.img
      form.uuid = r.data.uuid
    }
  } catch (e) { /* 验证码接口不可用时按关闭处理 */ }
}

async function submit() {
  loading.value = true
  try {
    const r = await post('/auth/login', {
      ...form, tenantId: '000000', clientId: import.meta.env.VITE_CLIENT_ID, grantType: 'password'
    })
    setToken(r.data.access_token)
    store.user = null
    router.push('/')
  } catch (e) {
    loadCaptcha()
  } finally {
    loading.value = false
  }
}
onMounted(loadCaptcha)
</script>
<style scoped>
.login { height: 100%; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #e8f3ff, #f5f7fa); }
.box { width: 360px; }
h2 { text-align: center; color: #303133; margin: 4px 0 20px; }
</style>
