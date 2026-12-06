<template>
  <el-select :model-value="modelValue" filterable remote clearable :remote-method="search" :loading="loading"
             :placeholder="'请选择' + field.label" style="width: 100%" @update:model-value="change" @visible-change="(v) => v && search('')">
    <el-option v-for="o in options" :key="o.value" :label="o.label" :value="o.value" />
  </el-select>
</template>
<script setup>
import { ref, watch } from 'vue'
import { get } from '../request'
import { resolveRef } from './refCache'

const props = defineProps({ modelValue: [String, Number], field: Object, depValue: [String, Number] })
const emit = defineEmits(['update:modelValue', 'picked'])
const options = ref([])
const rows = ref([])
const loading = ref(false)

async function search(kw) {
  const f = props.field
  loading.value = true
  try {
    const params = { pageNum: 1, pageSize: 50, [f.refLabel]: kw || undefined }
    if (f.dependsOn && props.depValue) params[f.dependsOn] = props.depValue
    const r = await get(`/followup/${f.ref}/list`, params)
    rows.value = r.data?.rows || []
    options.value = rows.value.map((x) => ({ value: String(x[f.refValue]), label: x[f.refLabel] }))
  } finally {
    loading.value = false
  }
}

function change(v) {
  emit('update:modelValue', v)
  emit('picked', rows.value.find((x) => String(x[props.field.refValue]) === String(v)))
}

watch(() => props.modelValue, async (v) => {
  if (v === null || v === undefined || v === '') return
  if (options.value.some((o) => o.value === String(v))) return
  const f = props.field
  options.value = [...options.value, { value: String(v), label: await resolveRef(f.ref, f.refValue, f.refLabel, v) }]
}, { immediate: true })
</script>
