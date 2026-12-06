<template>
  <CrudPage ref="crud" biz="project" :action-width="330">
    <template #actions="{ row, reload }">
      <el-button v-if="row.status !== '1'" v-hasPermi="'followup:project:edit'" link type="success" @click="change(row, '1', reload)">发布</el-button>
      <el-button v-if="row.status === '1'" v-hasPermi="'followup:project:edit'" link type="warning" @click="change(row, '2', reload)">关闭</el-button>
      <el-button link type="primary" @click="openManage(row)">人员与组别</el-button>
    </template>
  </CrudPage>
  <el-drawer v-model="drawer" :title="current?.projectName + ' - 人员与组别'" size="80%" destroy-on-close>
    <el-tabs v-if="current">
      <el-tab-pane label="项目组别"><CrudPage biz="projectGroup" :fixed="{ projectId: current.id }" embedded /></el-tab-pane>
      <el-tab-pane label="项目人员"><ProjectMembers :project-id="current.id" /></el-tab-pane>
    </el-tabs>
  </el-drawer>
</template>
<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { put } from '../../request'
import CrudPage from '../../components/CrudPage.vue'
import ProjectMembers from '../../components/ProjectMembers.vue'

const drawer = ref(false)
const current = ref(null)
async function change(row, status, reload) {
  await ElMessageBox.confirm(`确认${status === '1' ? '发布' : '关闭'}项目【${row.projectName}】？`, '提示', { type: 'warning' })
  await put(`/followup/project/changeStatus/${row.id}/${status}`)
  ElMessage.success('操作成功')
  reload()
}
function openManage(row) { current.value = row; drawer.value = true }
</script>
