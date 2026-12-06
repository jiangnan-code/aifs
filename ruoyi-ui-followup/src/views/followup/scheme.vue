<template>
  <div class="page" style="display: flex; gap: 12px; align-items: flex-start">
    <el-card shadow="never" style="width: 280px; flex-shrink: 0">
      <RefSelect v-model="projectId" :field="refs.project" @update:model-value="loadTree" />
      <el-tree v-if="tree.length" :data="tree" node-key="key" default-expand-all highlight-current :expand-on-click-node="false" style="margin-top: 12px" @node-click="pickNode">
        <template #default="{ data }"><span>{{ data.label }}<el-tag v-if="data.type !== 'group'" size="small" round style="margin-left: 6px">{{ data.count }}</el-tag></span></template>
      </el-tree>
      <el-empty v-else :description="projectId ? '该项目暂无组别，请先在随访项目中维护组别' : '请选择项目'" :image-size="60" />
    </el-card>
    <div style="flex: 1; min-width: 0">
      <el-empty v-if="!groupId" description="请在左侧选择组别" />
      <el-tabs v-else v-model="tab" type="border-card">
        <el-tab-pane v-for="t in types" :key="t.type" :name="t.type" :label="t.label" lazy>
          <CrudPage :ref="(el) => (cruds[t.type] = el)" :key="groupId + t.type" :biz="t.biz" :fixed="{ projectId, groupId }" embedded :action-width="t.type === 'followup' ? 240 : 170" @saved="loadTree">
            <template v-if="t.dict" #toolbar>
              <el-button v-hasPermi="'followup:projectGroup:edit'" type="success" plain icon="Collection" @click="openDict(t)">从字典批量添加</el-button>
            </template>
            <template v-else-if="t.type === 'followup'" #toolbar>
              <el-button v-hasPermi="'followup:form:add'" type="success" plain icon="CopyDocument" @click="libPicker.show()">从表单库引入表单</el-button>
            </template>
            <template v-if="t.type === 'followup'" #actions="{ row }">
              <el-button v-hasPermi="'followup:planFollowup:edit'" link type="success" @click="openForms(row)">关联表单</el-button>
            </template>
          </CrudPage>
        </el-tab-pane>
      </el-tabs>
    </div>
    <CandidatePicker ref="dictPicker" :title="'从' + (dictType?.label || '') + '字典添加'" searchable :loader="dictLoader" :on-confirm="dictConfirm" />
    <CandidatePicker ref="formPicker" title="选择随访表单（勾选即关联，仅已发布表单可生成任务）" preselect :loader="formLoader" :on-confirm="formConfirm"
                     empty-text="本项目暂无表单，请先点击“从表单库引入表单”" />
    <CandidatePicker ref="libPicker" title="平台表单库（已发布）" searchable :loader="libLoader" :on-confirm="libConfirm">
      <el-checkbox v-model="publishAfterCopy">引入后直接发布（不勾选则为草稿，可在 CRF表单 中调整变量后再发布）</el-checkbox>
    </CandidatePicker>
  </div>
</template>
<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { get, post, put } from '../../request'
import RefSelect from '../../components/RefSelect.vue'
import CrudPage from '../../components/CrudPage.vue'
import CandidatePicker from '../../components/CandidatePicker.vue'

const refs = { project: { label: '项目', ref: 'project', refLabel: 'projectName', refValue: 'id' } }
const types = [
  { type: 'followup', label: '随访方案', biz: 'planFollowup' },
  { type: 'education', label: '宣教方案', biz: 'planEducation' },
  { type: 'drug', label: '用药方案', biz: 'planDrug', dict: 'dictDrug', name: 'drugName' },
  { type: 'exercise', label: '运动方案', biz: 'planExercise', dict: 'dictExercise', name: 'exerciseName' },
  { type: 'diet', label: '饮食方案', biz: 'planDiet', dict: 'dictDiet', name: 'dietDesc' }
]
const projectId = ref()
const groupId = ref()
const tab = ref('followup')
const tree = ref([])
const cruds = reactive({})
const dictPicker = ref()
const formPicker = ref()
const libPicker = ref()
const publishAfterCopy = ref(true)
const dictType = ref(null)
const plan = ref(null)

async function loadTree() {
  if (!projectId.value) { tree.value = []; groupId.value = null; return }
  tree.value = (await get('/followup/scheme/tree', { projectId: projectId.value })).data
  if (!tree.value.some((g) => String(g.groupId) === String(groupId.value))) groupId.value = null
}
function pickNode(n) {
  groupId.value = String(n.groupId)
  if (n.type !== 'group') tab.value = n.type
}
function openDict(t) { dictType.value = t; dictPicker.value.show() }
async function dictLoader(kw) {
  const t = dictType.value
  const r = await get(`/followup/${t.dict}/list`, { pageNum: 1, pageSize: 200, status: '0', [t.name]: kw })
  return (r.data?.rows || []).map((x) => ({ id: x.id, name: x[t.name], extra: [x.spec, x.dosage, x.intensity, x.duration, x.frequency, x.mealType].filter(Boolean).join(' / ') }))
}
async function dictConfirm(ids) {
  const r = await post(`/followup/scheme/batchFromDict/${dictType.value.type}`, { projectId: projectId.value, groupId: groupId.value, ids })
  ElMessage.success(`已添加 ${r.data} 条（已存在的自动跳过）`)
  cruds[dictType.value.type]?.reload()
  loadTree()
}
function openForms(row) { plan.value = row; formPicker.value.show() }
const formLoader = async () => (await get(`/followup/scheme/followupForms/${plan.value.id}/candidates`)).data
const libLoader = async (keyword) => (await get('/followup/form/libraryCandidates', { projectId: projectId.value, keyword })).data
async function libConfirm(ids) {
  const r = await post('/followup/form/copyToProject', { projectId: projectId.value, ids })
  let published = 0
  if (publishAfterCopy.value && r.data) {
    const drafts = (await get('/followup/form/list', { projectId: projectId.value, status: '0', pageNum: 1, pageSize: 200 })).data.rows
    const targets = drafts.filter((f) => ids.map(String).includes(String(f.sourceFormId)))
    if (targets.length) published = (await put(`/followup/form/publish/${targets.map((f) => f.id).join(',')}`)).data
  }
  ElMessage.success(`已引入 ${r.data} 个表单到本项目` + (published ? `，并发布 ${published} 个` : ''))
}
async function formConfirm(ids) {
  await put(`/followup/scheme/followupForms/${plan.value.id}`, ids)
  ElMessage.success('关联表单已保存')
}
</script>
