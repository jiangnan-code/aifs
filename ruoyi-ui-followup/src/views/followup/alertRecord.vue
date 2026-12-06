<template>
  <CrudPage biz="alertRecord" readonly :hide="['ruleId', 'recordId', 'handlerId']" :action-width="160" show-time>
    <template #actions="{ row, reload }">
      <template v-if="row.handleStatus === '0'">
        <el-button v-hasPermi="'followup:alertRecord:edit'" link type="primary" @click="handle(row, '1', reload)">处理</el-button>
        <el-button v-hasPermi="'followup:alertRecord:edit'" link @click="handle(row, '2', reload)">忽略</el-button>
      </template>
      <span v-else class="hint">{{ row.handleNote }}</span>
    </template>
  </CrudPage>
</template>
<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { put } from '../../request'
import CrudPage from '../../components/CrudPage.vue'

async function handle(row, handleStatus, reload) {
  const { value } = await ElMessageBox.prompt('处理意见', handleStatus === '1' ? '处理预警' : '忽略预警', { inputValue: '' })
  await put(`/followup/alertRecord/handle/${row.id}`, null, { params: { handleStatus, note: value } })
  ElMessage.success('已处理')
  reload()
}
</script>
