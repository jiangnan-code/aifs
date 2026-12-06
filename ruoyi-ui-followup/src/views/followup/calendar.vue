<template>
  <div class="page">
    <el-card shadow="never">
      <div class="toolbar">
        <el-radio-group v-model="status" @change="load">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="todo">待执行</el-radio-button>
          <el-radio-button value="overdue">已逾期</el-radio-button>
          <el-radio-button value="done">已完成</el-radio-button>
        </el-radio-group>
        <span class="hint">共 {{ items.length }} 个随访任务，点击任务进行填写</span>
      </div>
      <el-calendar v-model="day">
        <template #date-cell="{ data }">
          <div class="cell">
            <div>{{ data.day.slice(8) }}</div>
            <div v-for="t in byDay[data.day] || []" :key="t.taskId" :class="['task', t.displayStatus]" @click.stop="fill.show(t.taskId)">
              {{ t.title }}
            </div>
          </div>
        </template>
      </el-calendar>
    </el-card>
    <TaskFill ref="fill" @done="load" />
  </div>
</template>
<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { get } from '../../request'
import TaskFill from '../../components/TaskFill.vue'

const day = ref(new Date())
const status = ref('')
const items = ref([])
const fill = ref()
const fmt = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
const byDay = computed(() => {
  const m = {}
  items.value.forEach((t) => (m[String(t.time).slice(0, 10)] ||= []).push(t))
  return m
})
let month = ''
async function load() {
  const d = day.value
  // 覆盖日历面板前后补齐的日期
  const start = new Date(d.getFullYear(), d.getMonth(), -6)
  const end = new Date(d.getFullYear(), d.getMonth() + 1, 7)
  items.value = (await get('/followup/followupTask/calendar', { start: fmt(start), end: fmt(end), displayStatus: status.value })).data || []
}
watch(day, (d) => {
  const m = `${d.getFullYear()}-${d.getMonth()}`
  if (m !== month) { month = m; load() }
})
onMounted(() => { month = `${day.value.getFullYear()}-${day.value.getMonth()}`; load() })
</script>
<style scoped>
.cell { height: 100%; overflow: auto; font-size: 12px; }
.task { margin-top: 2px; padding: 1px 4px; border-radius: 3px; cursor: pointer; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.task.todo { background: #ecf5ff; color: #409eff; }
.task.overdue { background: #fef0f0; color: #f56c6c; }
.task.done { background: #f0f9eb; color: #67c23a; }
:deep(.el-calendar-table .el-calendar-day) { height: 96px; }
</style>
