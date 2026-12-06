<template>
  <el-dialog v-model="open" :title="title" width="560px" append-to-body>
    <el-input v-if="searchable" v-model="keyword" placeholder="关键字" clearable style="margin-bottom: 10px" @change="load" />
    <el-table ref="table" v-loading="loading" :data="list" :empty-text="emptyText || '暂无数据'" max-height="420" border @selection-change="(s) => (sel = s)">
      <el-table-column type="selection" width="45" :selectable="(r) => preselect || !r.selected" />
      <el-table-column label="名称" prop="name" />
      <el-table-column label="说明" prop="extra" show-overflow-tooltip />
      <el-table-column label="状态" width="80"><template #default="{ row }"><el-tag v-if="row.selected && !preselect" size="small" type="success">已添加</el-tag></template></el-table-column>
    </el-table>
    <div style="margin-top: 8px"><slot /></div>
    <template #footer>
      <el-button @click="open = false">取消</el-button>
      <el-button type="primary" :disabled="!preselect && !sel.length" :loading="saving" @click="confirm">确定（{{ sel.length }}）</el-button>
    </template>
  </el-dialog>
</template>
<script setup>
import { ref, nextTick } from 'vue'

/** 通用候选项选择框：loader(keyword) 返回 CandidateVo[]，onConfirm(ids) 提交 */
const props = defineProps({ title: String, loader: Function, onConfirm: Function, searchable: Boolean, preselect: Boolean, emptyText: String })
/** preselect：已选项默认勾选、可取消，确认时提交完整选择（覆盖式保存） */
const open = ref(false)
const list = ref([])
const sel = ref([])
const keyword = ref('')
const loading = ref(false)
const saving = ref(false)
const table = ref()

async function load() {
  loading.value = true
  try { list.value = await props.loader(keyword.value) } finally { loading.value = false }
  if (props.preselect) {
    await nextTick()
    list.value.filter((r) => r.selected).forEach((r) => table.value.toggleRowSelection(r, true))
  }
}
function show() { open.value = true; sel.value = []; keyword.value = ''; load() }
async function confirm() {
  saving.value = true
  try {
    await props.onConfirm(sel.value.map((x) => x.id))
    open.value = false
  } finally { saving.value = false }
}
defineExpose({ show })
</script>
