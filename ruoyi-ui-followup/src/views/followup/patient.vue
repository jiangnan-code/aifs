<template>
  <CrudPage ref="crud" biz="patient" :action-width="230" show-time>
    <template #actions="{ row }"><el-button link type="primary" icon="View" @click="openDetail(row)">详情</el-button></template>
  </CrudPage>
  <el-drawer v-model="drawer" :title="current?.name + ' - 患者详情'" size="85%" destroy-on-close>
    <el-tabs v-if="current" v-model="tab">
      <el-tab-pane label="健康档案" name="archive">
        <el-form :model="archive" label-width="100px" style="max-width: 720px">
          <el-form-item v-for="f in archiveFields" :key="f.prop" :label="f.label"><FieldInput v-model="archive[f.prop]" :field="f" /></el-form-item>
          <el-form-item><el-button v-hasPermi="'followup:patientArchive:edit'" type="primary" @click="saveArchive">保存档案</el-button></el-form-item>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="健康方案" name="plan" lazy><PatientPlans :patient-id="current.id" /></el-tab-pane>
      <el-tab-pane label="随访任务" name="task" lazy>
        <CrudPage ref="taskCrud" biz="followupTask" :fixed="{ patientId: current.id }" embedded readonly :action-width="100" :hide="['patientPlanId', 'planFollowupId']">
          <template #actions="{ row }"><el-button v-if="row.status !== '2'" link type="primary" @click="fill.show(row.id)">{{ row.status === '0' ? '填写' : '查看' }}</el-button></template>
        </CrudPage>
      </el-tab-pane>
      <el-tab-pane label="就诊记录" name="visit" lazy><CrudPage biz="visitRecord" :fixed="{ patientId: current.id }" embedded /></el-tab-pane>
      <el-tab-pane label="绑定医生" name="doctor" lazy><CrudPage biz="patientDoctor" :fixed="{ patientId: current.id }" embedded /></el-tab-pane>
      <el-tab-pane label="填写记录" name="record" lazy><CrudPage biz="formRecord" :fixed="{ patientId: current.id }" embedded readonly :hide="['data']" /></el-tab-pane>
      <el-tab-pane label="随访摘要" name="summary" lazy>
        <template v-if="summary">
          <p>{{ summary.summary }}</p>
          <el-table :data="summary.items" border>
            <el-table-column label="指标" prop="varName" /><el-table-column label="次数" prop="count" width="70" />
            <el-table-column label="首次" prop="first" /><el-table-column label="最近" prop="latest" />
            <el-table-column label="趋势" prop="trend" width="80" />
            <el-table-column label="序列"><template #default="{ row }">{{ row.series.join(' → ') }}</template></el-table-column>
          </el-table>
        </template>
      </el-tab-pane>
    </el-tabs>
  </el-drawer>
  <TaskFill ref="fill" @done="taskCrud?.reload()" />
</template>
<script setup>
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { get, put } from '../../request'
import meta from '../../meta'
import CrudPage from '../../components/CrudPage.vue'
import FieldInput from '../../components/FieldInput.vue'
import PatientPlans from '../../components/PatientPlans.vue'
import TaskFill from '../../components/TaskFill.vue'

const drawer = ref(false)
const current = ref(null)
const tab = ref('archive')
const archive = ref({})
const summary = ref(null)
const fill = ref()
const taskCrud = ref()
const archiveFields = meta.patientArchive.fields.filter((f) => f.prop !== 'patientId' && f.prop !== 'extData')

async function openDetail(row) {
  current.value = row
  tab.value = 'archive'
  summary.value = null
  drawer.value = true
  const r = await get(`/followup/patientArchive/patient/${row.id}`)
  archive.value = r.data || {}
}
async function saveArchive() {
  await put('/followup/patientArchive/patient', { ...archive.value, patientId: current.value.id })
  ElMessage.success('档案已保存')
}
watch(tab, async (t) => {
  if (t === 'summary' && !summary.value) summary.value = (await get(`/followup/govern/summary/${current.value.id}`)).data
})
</script>
