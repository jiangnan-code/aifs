<template>
  <CrudPage ref="crud" biz="followupTask" readonly :action-width="120" :hide="['patientPlanId', 'planFollowupId']">
    <template #actions="{ row }">
      <el-button v-if="row.status !== '2'" v-hasPermi="'followup:followupTask:query'" link type="primary" @click="fill.show(row.id)">{{ row.status === '0' ? '填写' : '查看' }}</el-button>
    </template>
  </CrudPage>
  <TaskFill ref="fill" @done="crud.reload()" />
</template>
<script setup>
import { ref } from 'vue'
import CrudPage from '../../components/CrudPage.vue'
import TaskFill from '../../components/TaskFill.vue'

const crud = ref()
const fill = ref()
</script>
