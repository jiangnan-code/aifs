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
      <CrudPage ref="varCrud" biz="formVariable" :fixed="{ formId: current.id }" embedded :readonly="current.status === '1'" :action-width="260">
        <template #toolbar>
          <el-button type="success" plain icon="View" @click="openPreview">预览表单</el-button>
          <span class="hint">选项填 JSON 数组如 ["是","否"]；显示条件如 #sym == '口渴'；计算公式如 #weight / ((#height / 100) ^ 2)；排序可用上移/下移。</span>
        </template>
        <template v-if="current.status !== '1'" #actions="{ row }">
          <el-button link icon="Top" @click="move(row, -1)" />
          <el-button link icon="Bottom" @click="move(row, 1)" />
        </template>
      </CrudPage>
    </template>
  </el-drawer>

  <el-dialog v-model="preview.open" :title="current?.formName + ' - 预览'" width="760px" append-to-body destroy-on-close>
    <FormRenderer :variables="preview.vars" :data="preview.data" />
    <el-collapse><el-collapse-item title="当前数据（调试显示条件/公式）"><pre>{{ preview.data }}</pre></el-collapse-item></el-collapse>
  </el-dialog>

  <el-dialog v-model="copyOpen" title="从平台表单库复制到项目" width="420px" append-to-body>
    <RefSelect v-model="projectId" :field="{ label: '目标项目', ref: 'project', refLabel: 'projectName', refValue: 'id' }" />
    <template #footer><el-button type="primary" :disabled="!projectId" @click="copyOpen = false; picker.show()">选择表单</el-button></template>
  </el-dialog>
  <CandidatePicker ref="picker" title="平台已发布表单" searchable :loader="loader" :on-confirm="copy" />
</template>
<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { get, post, put } from '../../request'
import CrudPage from '../../components/CrudPage.vue'
import RefSelect from '../../components/RefSelect.vue'
import CandidatePicker from '../../components/CandidatePicker.vue'
import FormRenderer from '../../components/FormRenderer.vue'

const crud = ref()
const drawer = ref(false)
const current = ref(null)
const copyOpen = ref(false)
const projectId = ref()
const picker = ref()
const varCrud = ref()
const preview = reactive({ open: false, vars: [], data: {} })

async function allVars() {
  return (await get(`/followup/formVariable/all/${current.value.id}`)).data || []
}
async function openPreview() {
  preview.vars = await allVars()
  preview.data = {}
  preview.open = true
}
/** 与相邻变量交换排序号（排序号相同或为空时按当前顺序重排） */
async function move(row, dir) {
  const list = await allVars()
  const i = list.findIndex((x) => x.id === row.id)
  const j = i + dir
  if (i < 0 || j < 0 || j >= list.length) return
  ;[list[i], list[j]] = [list[j], list[i]]
  const changed = list.map((x, idx) => ({ ...x, orderNum: (idx + 1) * 10 })).filter((x, idx) => list[idx].orderNum !== (idx + 1) * 10 || idx === i || idx === j)
  for (const x of changed) await put('/followup/formVariable', x)
  varCrud.value.reload()
}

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
