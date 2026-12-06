<template>
  <div :class="embedded ? '' : 'page'">
    <el-card shadow="never">
      <el-form v-if="queryFields.length" :model="query" inline label-width="auto" @submit.prevent>
        <el-form-item v-for="f in queryFields" :key="f.prop" :label="f.label">
          <FieldInput v-model="query[f.prop]" :field="f" query :dep-value="query[f.dependsOn] || fixed[f.dependsOn]" style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="search">搜索</el-button>
          <el-button icon="Refresh" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>

      <div class="toolbar">
        <el-button v-if="!readonly" v-hasPermi="perm('add')" type="primary" plain icon="Plus" @click="openAdd">新增</el-button>
        <el-button v-if="!readonly" v-hasPermi="perm('remove')" type="danger" plain icon="Delete" :disabled="!selection.length" @click="remove(selection)">删除</el-button>
        <el-button v-if="!embedded" v-hasPermi="perm('export')" type="warning" plain icon="Download" @click="exportExcel">导出</el-button>
        <slot name="toolbar" :selection="selection" :reload="getList" />
      </div>

      <el-table v-loading="loading" :data="rows" border @selection-change="(s) => (selection = s)">
        <el-table-column type="selection" width="45" />
        <el-table-column v-for="f in columns" :key="f.prop" :label="f.label" :prop="f.prop" min-width="110" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag v-if="f.type === 'select'" size="small" :type="tagType(row[f.prop])">{{ optLabel(f, row[f.prop]) }}</el-tag>
            <span v-else-if="f.type === 'ref' && row[nameKey(f)]">{{ row[nameKey(f)] }}</span>
            <RefLabel v-else-if="f.type === 'ref'" :field="f" :value="row[f.prop]" />
            <span v-else>{{ row[f.prop] }}</span>
          </template>
        </el-table-column>
        <el-table-column v-if="showTime" label="创建时间" prop="createTime" width="160" />
        <el-table-column label="操作" :width="actionWidth" fixed="right">
          <template #default="{ row }">
            <slot name="actions" :row="row" :reload="getList" />
            <el-button v-if="!readonly" v-hasPermi="perm('edit')" link type="primary" icon="Edit" @click="openEdit(row)">修改</el-button>
            <el-button v-if="!readonly" v-hasPermi="perm('remove')" link type="danger" icon="Delete" @click="remove([row])">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="page.pageNum" v-model:page-size="page.pageSize" :total="total" :page-sizes="[10, 20, 50]"
                     layout="total, sizes, prev, pager, next" style="margin-top: 12px; justify-content: flex-end" @change="getList" />
    </el-card>

    <el-dialog v-model="dialog.open" :title="(form.id ? '修改' : '新增') + title" width="680px" append-to-body destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="140px">
        <el-form-item v-for="f in formFields" :key="f.prop" :label="f.label" :prop="f.prop">
          <FieldInput v-model="form[f.prop]" :field="f" :dep-value="form[f.dependsOn] || fixed[f.dependsOn]" @picked="(r) => onPicked(f, r)" />
          <div v-if="f.hint" class="hint">格式：{{ f.hint }}</div>
        </el-form-item>
        <slot name="form" :form="form" />
      </el-form>
      <template #footer>
        <el-button @click="dialog.open = false">取消</el-button>
        <el-button type="primary" :loading="dialog.saving" @click="save">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import meta from '../meta'
import { get, post, put, del, download } from '../request'
import FieldInput from './FieldInput.vue'
import RefLabel from './RefLabel.vue'
import { clearRefCache } from './refCache'
import { hasPermi } from '../store'

const props = defineProps({
  biz: String,
  /** 固定查询条件/新增默认值（如 projectId），对应字段在表单与查询中隐藏 */
  fixed: { type: Object, default: () => ({}) },
  embedded: Boolean,
  readonly: Boolean,
  /** 需要隐藏的字段 */
  hide: { type: Array, default: () => [] },
  actionWidth: { type: [Number, String], default: 170 },
  showTime: Boolean
})
const emit = defineEmits(['saved'])

const conf = meta[props.biz]
const title = conf.title
const fields = conf.fields.filter((f) => !(f.prop in props.fixed) && !props.hide.includes(f.prop))
// 引用字段：后端 VO 带同名 xxxName 时直接展示；无引用业务查询权限且无名称字段时隐藏，避免 403
const nameKey = (f) => f.prop.replace(/Id$/, 'Name')
const refAllowed = (f) => f.type !== 'ref' || hasPermi(`followup:${f.ref}:${f.refValue === 'id' ? 'query' : 'list'}`)
const queryFields = fields.filter((f) => f.query && (f.type !== 'ref' || hasPermi(`followup:${f.ref}:list`)))
const columns = computed(() => fields.filter((f) => f.column && (refAllowed(f) || rows.value.some((r) => r[nameKey(f)]))))
const formFields = fields
const rules = Object.fromEntries(fields.filter((f) => f.required).map((f) => [f.prop, [{ required: true, message: f.label + '不能为空', trigger: ['blur', 'change'] }]]))
const perm = (a) => `followup:${props.biz}:${a}`

const query = reactive({})
const page = reactive({ pageNum: 1, pageSize: 10 })
const rows = ref([])
const total = ref(0)
const loading = ref(false)
const selection = ref([])
const dialog = reactive({ open: false, saving: false })
const form = ref({})
const formRef = ref()

async function getList() {
  loading.value = true
  try {
    const r = await get(`/followup/${props.biz}/list`, { ...query, ...props.fixed, ...page })
    rows.value = r.data?.rows || []
    total.value = r.data?.total || 0
  } finally {
    loading.value = false
  }
}
function search() { page.pageNum = 1; getList() }
function reset() { Object.keys(query).forEach((k) => delete query[k]); search() }

function optLabel(f, v) { return f.options.find((o) => o.value === String(v ?? ''))?.label ?? v }
function tagType(v) { return { 0: 'primary', 1: 'success', 2: 'warning', 3: 'danger' }[v] || 'info' }

function openAdd() { form.value = { ...props.fixed }; dialog.open = true }
async function openEdit(row) {
  const r = await get(`/followup/${props.biz}/${row.id}`)
  form.value = { ...r.data }
  dialog.open = true
}
function onPicked(f, row) {
  if (!f.fill || !row) return
  // 从字典带出同名字段（如药物名称、剂量、频次）
  formFields.forEach((x) => { if (x.prop !== 'id' && x.prop !== f.prop && row[x.prop] !== undefined && row[x.prop] !== null) form.value[x.prop] = row[x.prop] })
}
async function save() {
  await formRef.value.validate()
  dialog.saving = true
  try {
    const data = { ...form.value, ...props.fixed }
    await (data.id ? put(`/followup/${props.biz}`, data) : post(`/followup/${props.biz}`, data))
    ElMessage.success('保存成功')
    dialog.open = false
    clearRefCache(props.biz)
    emit('saved')
    getList()
  } finally {
    dialog.saving = false
  }
}
async function remove(list) {
  await ElMessageBox.confirm(`确认删除选中的 ${list.length} 条${title}？`, '提示', { type: 'warning' })
  await del(`/followup/${props.biz}/${list.map((x) => x.id).join(',')}`)
  ElMessage.success('删除成功')
  clearRefCache(props.biz)
  getList()
}
function exportExcel() { download(`/followup/${props.biz}/export`, { ...query, ...props.fixed }, `${title}.xlsx`) }

onMounted(getList)
defineExpose({ reload: getList, openEdit })
</script>
