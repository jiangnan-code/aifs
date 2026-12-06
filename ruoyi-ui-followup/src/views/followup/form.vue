<template>
  <CrudPage ref="crud" biz="form" :action-width="330" :hide="['uiConfig', 'sourceFormId', 'version']">
    <template #toolbar="{ selection, reload }">
      <el-button v-hasPermi="'followup:form:edit'" type="success" plain icon="Promotion" :disabled="!selection.length" @click="publish(selection, reload)">发布</el-button>
      <el-button v-hasPermi="'followup:form:add'" plain icon="CopyDocument" @click="copyOpen = true">从表单库复制到项目</el-button>
    </template>
    <template #actions="{ row, reload }">
      <el-tag size="small" style="margin-right: 6px">v{{ row.version || 1 }}</el-tag>
      <el-button link type="primary" @click="openVars(row)">变量</el-button>
      <el-button v-if="row.status === '1'" v-hasPermi="'followup:form:edit'" link type="warning" @click="newVersion(row, reload)">新版本</el-button>
    </template>
  </CrudPage>

  <el-drawer v-model="drawer" :title="current?.formName + ' - 变量设计'" size="85%" destroy-on-close>
    <template v-if="current">
      <el-alert v-if="current.status === '1'" type="warning" :closable="false" title="已发布表单不可修改变量，请先生成新版本" style="margin-bottom: 8px" />
      <CrudPage biz="formVariable" :fixed="{ formId: current.id }" embedded :readonly="current.status === '1'">
        <template #toolbar><span class="hint">选项填写 JSON 数组，例如 ["是","否"]；数值类型可设置最小/最大值，作为预警与校验依据。</span></template>
      </CrudPage>
    </template>
  </el-drawer>

  <el-dialog v-model="copyOpen" title="从平台表单库复制到项目" width="420px" append-to-body>
    <RefSelect v-model="projectId" :field="{ label: '目标项目', ref: 'project', refLabel: 'projectName', refValue: 'id' }" />
    <template #footer><el-button type="primary" :disabled="!projectId" @click="copyOpen = false; picker.show()">选择表单</el-button></template>
  </el-dialog>
  <CandidatePicker ref="picker" title="平台已发布表单" searchable :loader="loader" :on-confirm="copy" />
</template>
<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put } from '../../request'
import CrudPage from '../../components/CrudPage.vue'
import RefSelect from '../../components/RefSelect.vue'
import CandidatePicker from '../../components/CandidatePicker.vue'

const crud = ref()
const drawer = ref(false)
const current = ref(null)
const copyOpen = ref(false)
const projectId = ref()
const picker = ref()

async function publish(list, reload) {
  const r = await put(`/followup/form/publish/${list.map((x) => x.id).join(',')}`)
  ElMessage.success(`已发布 ${r.data} 个表单`)
  reload()
}
async function newVersion(row, reload) {
  await ElMessageBox.confirm('将基于当前已发布版本生成可编辑的新版本，确认？', '提示')
  await put(`/followup/form/newVersion/${row.id}`)
  ElMessage.success('已生成新版本')
  reload()
}
function openVars(row) { current.value = row; drawer.value = true }
const loader = async (keyword) => (await get('/followup/form/libraryCandidates', { projectId: projectId.value, keyword })).data
async function copy(ids) {
  const r = await post('/followup/form/copyToProject', { projectId: projectId.value, ids })
  ElMessage.success(`已复制 ${r.data} 个表单`)
  crud.value.reload()
}
</script>
