<template>
  <el-select v-if="field.type === 'select'" v-model="model" clearable :placeholder="'请选择' + field.label" style="width: 100%">
    <el-option v-for="o in field.options" :key="o.value" :label="o.label" :value="o.value" />
  </el-select>
  <RefSelect v-else-if="field.type === 'ref'" v-model="model" :field="field" :dep-value="depValue" @picked="(r) => emit('picked', r)" />
  <el-date-picker v-else-if="field.type === 'date'" v-model="model" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
  <el-date-picker v-else-if="field.type === 'datetime'" v-model="model" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
  <el-input-number v-else-if="field.type === 'number' && !query" v-model="model" controls-position="right" style="width: 100%" />
  <el-input v-else-if="field.type === 'textarea' && !query" v-model="model" type="textarea" :rows="3" :placeholder="field.hint || ''" />
  <el-input v-else v-model="model" clearable :placeholder="field.hint || '请输入' + field.label" />
</template>
<script setup>
import { computed } from 'vue'
import RefSelect from './RefSelect.vue'

const props = defineProps({ modelValue: [String, Number, null], field: Object, depValue: [String, Number], query: Boolean })
const emit = defineEmits(['update:modelValue', 'picked'])
const model = computed({ get: () => props.modelValue, set: (v) => emit('update:modelValue', v) })
</script>
