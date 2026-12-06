<template>
  <CrudPage ref="crud" biz="projectMember" :fixed="projectId ? { projectId } : {}" :embedded="!!projectId">
    <template #toolbar>
      <el-button v-hasPermi="'followup:projectMember:add'" type="success" plain icon="User" @click="pick('2')">批量添加医生</el-button>
      <el-button v-hasPermi="'followup:projectMember:add'" type="success" plain icon="OfficeBuilding" @click="pick('1')">批量添加企业人员</el-button>
    </template>
  </CrudPage>
  <el-dialog v-model="askProject" title="选择项目" width="420px" append-to-body>
    <RefSelect v-model="pid" :field="{ label: '项目', ref: 'project', refLabel: 'projectName', refValue: 'id' }" />
    <template #footer><el-button type="primary" :disabled="!pid" @click="askProject = false; picker.show()">下一步</el-button></template>
  </el-dialog>
  <CandidatePicker ref="picker" :title="type === '2' ? '选择医生' : '选择企业人员'" searchable :loader="loader" :on-confirm="confirm" />
</template>
<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '../request'
import CrudPage from './CrudPage.vue'
import RefSelect from './RefSelect.vue'
import CandidatePicker from './CandidatePicker.vue'

const props = defineProps({ projectId: [String, Number] })
const crud = ref()
const picker = ref()
const type = ref('2')
const askProject = ref(false)
const pid = ref()
const target = () => props.projectId || pid.value

function pick(t) {
  type.value = t
  if (props.projectId) picker.value.show()
  else askProject.value = true
}
const loader = async (keyword) => (await get('/followup/projectMember/candidates', { projectId: target(), type: type.value, keyword })).data
async function confirm(ids) {
  const r = await post('/followup/projectMember/batch', { projectId: target(), type: type.value, ids })
  ElMessage.success(`已添加 ${r.data} 人`)
  crud.value.reload()
}
</script>
