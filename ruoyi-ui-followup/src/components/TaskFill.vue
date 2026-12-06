<template>
  <el-drawer v-model="open" :title="detail?.task?.taskName || '随访填写'" size="760px" append-to-body destroy-on-close>
    <div v-if="detail" v-loading="loading">
      <el-descriptions :column="3" border size="small" style="margin-bottom: 12px">
        <el-descriptions-item label="第几次">{{ detail.task.seqNo }}</el-descriptions-item>
        <el-descriptions-item label="计划时间">{{ detail.task.planTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ { 0: '待执行', 1: '已执行', 2: '已取消' }[detail.task.status] }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-if="!detail.forms.length" description="该任务未关联表单" />
      <el-tabs v-else v-model="active">
        <el-tab-pane v-for="item in detail.forms" :key="item.form.id" :name="String(item.form.id)"
                     :label="item.form.formName + (item.status === '2' || item.submitTime ? '（已提交）' : '')">
          <el-form label-width="150px" :disabled="readonly">
            <template v-for="(vars, g) in grouped(item.variables)" :key="g">
              <el-divider v-if="g" content-position="left">{{ g }}</el-divider>
              <el-form-item v-for="v in vars" :key="v.varCode" :label="v.varName + (v.unit ? `(${v.unit})` : '')" :required="v.required === '1'">
                <el-input-number v-if="v.varType === 'number'" v-model="item.data[v.varCode]" :min="v.minValue ?? undefined" :max="v.maxValue ?? undefined" controls-position="right" style="width: 240px" />
                <el-radio-group v-else-if="v.varType === 'radio'" v-model="item.data[v.varCode]">
                  <el-radio v-for="o in opts(v)" :key="o" :value="o">{{ o }}</el-radio>
                </el-radio-group>
                <el-checkbox-group v-else-if="v.varType === 'checkbox'" v-model="item.data[v.varCode]">
                  <el-checkbox v-for="o in opts(v)" :key="o" :value="o">{{ o }}</el-checkbox>
                </el-checkbox-group>
                <el-date-picker v-else-if="v.varType === 'date'" v-model="item.data[v.varCode]" type="date" value-format="YYYY-MM-DD" />
                <el-date-picker v-else-if="v.varType === 'datetime'" v-model="item.data[v.varCode]" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
                <el-input v-else-if="v.varType === 'textarea'" v-model="item.data[v.varCode]" type="textarea" :rows="3" />
                <el-input v-else v-model="item.data[v.varCode]" />
              </el-form-item>
            </template>
          </el-form>
          <div v-if="!readonly" style="text-align: right">
            <el-button @click="save(item, false)">暂存</el-button>
            <el-button type="primary" @click="save(item, true)">提交本表单</el-button>
          </div>
        </el-tab-pane>
      </el-tabs>
      <div v-if="!readonly && detail.task.status === '0'" style="margin-top: 16px; text-align: right">
        <el-button type="success" icon="Check" @click="complete">完成随访任务</el-button>
      </div>
    </div>
  </el-drawer>
</template>
<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post, put } from '../request'

const emit = defineEmits(['done'])
const open = ref(false)
const loading = ref(false)
const detail = ref(null)
const active = ref('')
const readonly = computed(() => detail.value?.task?.status === '2')

function opts(v) {
  try { return JSON.parse(v.options || '[]') } catch (e) { return String(v.options || '').split(/[,，]/).filter(Boolean) }
}
function grouped(vars) {
  const m = {}
  vars.forEach((v) => (m[v.groupName || ''] ||= []).push(v))
  return m
}
async function load(taskId) {
  loading.value = true
  try {
    const r = await get(`/followup/taskFill/${taskId}`)
    r.data.forms.forEach((it) => {
      it.data = it.data || {}
      it.variables.forEach((v) => { if (v.varType === 'checkbox' && !Array.isArray(it.data[v.varCode])) it.data[v.varCode] = [] })
    })
    detail.value = r.data
    if (!active.value && r.data.forms.length) active.value = String(r.data.forms[0].form.id)
  } finally { loading.value = false }
}
async function show(taskId) { detail.value = null; active.value = ''; open.value = true; await load(taskId) }
async function save(item, submit) {
  await post('/followup/taskFill/save', { taskId: detail.value.task.id, formId: item.form.id, data: item.data, submit })
  ElMessage.success(submit ? '已提交' : '已暂存')
  await load(detail.value.task.id)
}
async function complete() {
  await put(`/followup/taskFill/complete/${detail.value.task.id}`)
  ElMessage.success('随访任务已完成')
  await load(detail.value.task.id)
  emit('done')
}
defineExpose({ show })
</script>
