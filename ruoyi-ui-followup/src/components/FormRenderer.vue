<template>
  <el-form label-width="150px" :disabled="disabled">
    <template v-for="(vars, g) in grouped" :key="g">
      <el-divider v-if="g" content-position="left">{{ g }}</el-divider>
      <template v-for="v in vars" :key="v.varCode">
        <el-form-item v-if="!hidden.has(v.varCode)" :label="v.varName + (v.unit ? `(${v.unit})` : '')" :required="v.required === '1' && !v.formula">
          <el-input v-if="v.formula" :model-value="data[v.varCode] ?? ''" disabled placeholder="自动计算" style="width: 240px">
            <template #append>公式</template>
          </el-input>
          <el-input-number v-else-if="v.varType === 'number'" v-model="data[v.varCode]" :min="v.minValue ?? undefined" :max="v.maxValue ?? undefined" controls-position="right" style="width: 240px" />
          <el-radio-group v-else-if="v.varType === 'radio'" v-model="data[v.varCode]">
            <el-radio v-for="o in opts(v)" :key="o" :value="o">{{ o }}</el-radio>
          </el-radio-group>
          <el-checkbox-group v-else-if="v.varType === 'checkbox'" v-model="data[v.varCode]">
            <el-checkbox v-for="o in opts(v)" :key="o" :value="o">{{ o }}</el-checkbox>
          </el-checkbox-group>
          <el-date-picker v-else-if="v.varType === 'date'" v-model="data[v.varCode]" type="date" value-format="YYYY-MM-DD" />
          <el-date-picker v-else-if="v.varType === 'datetime'" v-model="data[v.varCode]" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" />
          <el-input v-else-if="v.varType === 'textarea'" v-model="data[v.varCode]" type="textarea" :rows="3" />
          <el-input v-else v-model="data[v.varCode]" />
          <div v-if="v.remark" class="hint" style="width: 100%">{{ v.remark }}</div>
        </el-form-item>
      </template>
    </template>
  </el-form>
</template>
<script setup>
import { computed, ref, watch } from 'vue'
import { applyLogic } from './formLogic'

/** CRF 表单渲染：按分组展示，支持显示条件与计算公式（data 为响应式对象，直接回写） */
const props = defineProps({ variables: { type: Array, default: () => [] }, data: { type: Object, required: true }, disabled: Boolean })
const hidden = ref(new Set())

function opts(v) {
  try {
    return JSON.parse(v.options || '[]').map((o) => (typeof o === 'object' ? o.value : o))
  } catch (e) {
    return String(v.options || '').split(/[,，|｜]/).filter(Boolean)
  }
}
const grouped = computed(() => {
  const m = {}
  props.variables.forEach((v) => (m[v.groupName || ''] ||= []).push(v))
  return m
})
props.variables.forEach((v) => { if (v.varType === 'checkbox' && !Array.isArray(props.data[v.varCode])) props.data[v.varCode] = [] })
watch(() => [props.variables, { ...props.data }], () => {
  // applyLogic 会回写计算字段，比较后再写，避免无限触发
  const copy = { ...props.data }
  hidden.value = applyLogic(props.variables, copy)
  props.variables.filter((v) => v.formula).forEach((v) => {
    if (props.data[v.varCode] !== copy[v.varCode]) props.data[v.varCode] = copy[v.varCode]
  })
}, { immediate: true, deep: true })
</script>
