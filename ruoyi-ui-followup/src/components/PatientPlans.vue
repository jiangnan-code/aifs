<template>
  <CrudPage ref="crud" biz="patientPlan" readonly :fixed="patientId ? { patientId } : {}" :embedded="!!patientId" :action-width="150" :hide="['prevPlanId']">
    <template #toolbar>
      <el-button v-hasPermi="'followup:patientPlan:add'" type="primary" plain icon="Plus" @click="assign.show(patientId ? { patientId } : {})">分配方案</el-button>
    </template>
    <template #actions="{ row }">
      <template v-if="row.status === '0'">
        <el-button v-hasPermi="'followup:patientPlan:edit'" link type="primary" @click="assign.show({ patientId: row.patientId, projectId: row.projectId, doctorId: row.doctorId }, row.id)">切换</el-button>
        <el-button v-hasPermi="'followup:patientPlan:edit'" link type="danger" @click="cancel(row)">取消</el-button>
      </template>
    </template>
  </CrudPage>
  <PlanAssign ref="assign" @saved="crud.reload()" />
</template>
<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { put } from '../request'
import CrudPage from './CrudPage.vue'
import PlanAssign from './PlanAssign.vue'

defineProps({ patientId: [String, Number] })
const crud = ref()
const assign = ref()
async function cancel(row) {
  const { value } = await ElMessageBox.prompt('取消原因', '取消健康方案', { inputValue: '' })
  await put(`/followup/patientPlan/cancel/${row.id}`, null, { params: { reason: value } })
  ElMessage.success('已取消，未执行任务已作废')
  crud.value.reload()
}
</script>
