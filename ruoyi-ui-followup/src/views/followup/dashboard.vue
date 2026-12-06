<template>
  <div class="page">
    <el-row :gutter="12">
      <el-col v-for="c in cards" :key="c.key" :span="6" style="margin-bottom: 12px">
        <el-card shadow="hover"><div class="label">{{ c.label }}</div><div class="num">{{ data[c.key] ?? '-' }}</div></el-card>
      </el-col>
    </el-row>
    <el-card v-if="overview" shadow="never" header="平台概览" style="margin-bottom: 12px">
      <el-descriptions :column="4" border>
        <el-descriptions-item label="项目总数">{{ overview.projectCount }}</el-descriptions-item>
        <el-descriptions-item label="已发布项目">{{ overview.publishedProjectCount }}</el-descriptions-item>
        <el-descriptions-item label="医生数">{{ overview.doctorCount }}</el-descriptions-item>
        <el-descriptions-item label="患者数">{{ overview.patientCount }}</el-descriptions-item>
        <el-descriptions-item label="到期任务">{{ overview.dueTaskCount }}</el-descriptions-item>
        <el-descriptions-item label="已完成任务">{{ overview.doneTaskCount }}</el-descriptions-item>
        <el-descriptions-item label="随访完成率">{{ overview.completionRate }}%</el-descriptions-item>
        <el-descriptions-item label="待处理预警">{{ overview.pendingAlertCount }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
    <el-card v-if="isAdmin" shadow="never" header="定时任务手动触发（超级管理员）">
      <el-button @click="run('rolling', '滚动生成随访任务')">滚动生成随访任务</el-button>
      <el-button @click="run('dispatch', '发送到期提醒')">发送到期提醒</el-button>
      <el-button @click="run('dailyRemind', '生成每日用药/运动/饮食提醒')">生成每日提醒</el-button>
    </el-card>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post } from '../../request'
import { store, hasPermi } from '../../store'

const cards = [
  { key: 'patientCount', label: '我的患者' }, { key: 'monthNewCount', label: '本月新增' },
  { key: 'unassignedCount', label: '待分配方案' }, { key: 'pendingTaskCount', label: '待随访任务' },
  { key: 'overdueTaskCount', label: '已逾期任务' }, { key: 'patientFillCount', label: '患者自填记录' },
  { key: 'pendingAlertCount', label: '待处理预警' }
]
const data = ref({})
const overview = ref(null)
const isAdmin = computed(() => store.roles.includes('superadmin'))
async function load() {
  data.value = (await get('/followup/stats/dashboard')).data
  if (hasPermi('followup:stats:overview')) overview.value = (await get('/followup/stats/overview')).data
}
async function run(name, label) {
  const r = await post(`/followup/job/${name}`)
  ElMessage.success(`${label}：处理 ${r.data} 条`)
  load()
}
onMounted(load)
</script>
<style scoped>
.label { color: #909399; font-size: 13px; }
.num { font-size: 26px; font-weight: 600; margin-top: 6px; color: #303133; }
</style>
