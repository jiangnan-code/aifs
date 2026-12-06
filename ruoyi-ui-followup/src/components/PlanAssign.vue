<template>
  <el-dialog v-model="open" :title="switchId ? '切换健康方案' : '分配健康方案'" width="520px" append-to-body>
    <el-form :model="form" label-width="100px">
      <el-form-item label="患者" required><RefSelect v-model="form.patientId" :field="refs.patient" :disabled="!!fixedPatient" /></el-form-item>
      <el-form-item label="随访项目" required><RefSelect v-model="form.projectId" :field="refs.project" @update:model-value="suggest" /></el-form-item>
      <el-form-item label="项目组别">
        <RefSelect v-model="form.groupId" :field="refs.group" :dep-value="form.projectId" />
        <div class="hint">{{ suggestion }}</div>
      </el-form-item>
      <el-form-item label="负责医生"><RefSelect v-model="form.doctorId" :field="refs.doctor" /></el-form-item>
      <el-form-item label="开始日期"><el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      <el-form-item label="按规则分组"><el-switch v-model="form.auto" /><span class="hint" style="margin-left: 8px">开启后按组别自动分组规则匹配</span></el-form-item>
      <el-form-item v-if="switchId" label="切换原因"><el-input v-model="form.reason" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="open = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">确定</el-button>
    </template>
  </el-dialog>
</template>
<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post, put } from '../request'
import RefSelect from './RefSelect.vue'

const emit = defineEmits(['saved'])
const refs = {
  patient: { label: '患者', ref: 'patient', refLabel: 'name', refValue: 'id' },
  project: { label: '项目', ref: 'project', refLabel: 'projectName', refValue: 'id' },
  group: { label: '组别', ref: 'projectGroup', refLabel: 'groupName', refValue: 'id', dependsOn: 'projectId' },
  doctor: { label: '医生', ref: 'doctor', refLabel: 'name', refValue: 'userId' }
}
const open = ref(false)
const saving = ref(false)
const form = ref({})
const switchId = ref(null)
const fixedPatient = ref(false)
const suggestion = ref('')

function show(init = {}, planId = null) {
  form.value = { auto: false, ...init }
  fixedPatient.value = !!init.patientId
  switchId.value = planId
  suggestion.value = ''
  open.value = true
  if (form.value.projectId) suggest()
}
async function suggest() {
  suggestion.value = ''
  if (!form.value.patientId || !form.value.projectId) return
  const r = await get('/followup/patientPlan/suggestGroup', { patientId: form.value.patientId, projectId: form.value.projectId }, { silent: true }).catch(() => null)
  if (r?.data) {
    suggestion.value = '规则推荐组别：' + r.data.groupName
    if (!form.value.groupId) form.value.groupId = String(r.data.id)
  } else suggestion.value = '未匹配到自动分组规则，请手动选择或留空（待分配）'
}
async function save() {
  if (!form.value.patientId || !form.value.projectId) return ElMessage.warning('请选择患者和项目')
  saving.value = true
  try {
    await (switchId.value ? put(`/followup/patientPlan/switch/${switchId.value}`, form.value) : post('/followup/patientPlan/assign', form.value))
    ElMessage.success('操作成功，已生成随访任务')
    open.value = false
    emit('saved')
  } finally { saving.value = false }
}
defineExpose({ show })
</script>
