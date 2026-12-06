<template>
  <CrudPage biz="article" :action-width="300" :hide="['auditBy', 'auditTime', 'publishTime', 'authorId']">
    <template #actions="{ row, reload }">
      <el-button v-if="row.status === '0' || row.status === '3'" v-hasPermi="'followup:article:edit'" link type="success" @click="submit(row, reload)">提交审核</el-button>
      <template v-if="row.status === '1'">
        <el-button v-hasPermi="'followup:article:audit'" link type="success" @click="audit(row, true, reload)">通过</el-button>
        <el-button v-hasPermi="'followup:article:audit'" link type="danger" @click="audit(row, false, reload)">驳回</el-button>
      </template>
    </template>
  </CrudPage>
</template>
<script setup>
import { ElMessage, ElMessageBox } from 'element-plus'
import { put } from '../../request'
import CrudPage from '../../components/CrudPage.vue'

async function submit(row, reload) {
  await put(`/followup/article/submit/${row.id}`)
  ElMessage.success('已提交审核')
  reload()
}
async function audit(row, pass, reload) {
  const { value } = await ElMessageBox.prompt(pass ? '审核意见（可选）' : '驳回原因', pass ? '审核通过' : '驳回', { inputValue: '', inputValidator: (v) => pass || !!v || '请填写驳回原因' })
  await put(`/followup/article/audit/${row.id}`, null, { params: { pass, remark: value } })
  ElMessage.success('审核完成')
  reload()
}
</script>
