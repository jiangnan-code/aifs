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
          <el-alert v-if="item.status === '2'" type="success" :closable="false" title="该表单已提交，内容已锁定" style="margin-bottom: 8px" />
          <FormRenderer :variables="item.variables" :data="item.data" :disabled="readonly || item.status === '2'" />
          <div v-if="!readonly && item.status !== '2'" style="text-align: right">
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
import FormRenderer from './FormRenderer.vue'

const emit = defineEmits(['done'])
const open = ref(false)
const loading = ref(false)
const detail = ref(null)
const active = ref('')
const readonly = computed(() => detail.value?.task?.status === '2')

async function load(taskId) {
  loading.value = true
  try {
    const r = await get(`/followup/taskFill/${taskId}`)
    r.data.forms.forEach((it) => { it.data = { ...(it.data || {}) } })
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
