<template>
  <el-config-provider :locale="zhCn"><router-view /></el-config-provider>
</template>
<script setup>
import zhCn from 'element-plus/es/locale/lang/zh-cn'
</script>
<style>
html, body, #app { margin: 0; height: 100%; font-family: -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif; }
.page { padding: 16px; }
.toolbar { margin-bottom: 12px; display: flex; gap: 8px; flex-wrap: wrap; align-items: center; }
.hint { color: #909399; font-size: 12px; line-height: 1.4; }
</style>
