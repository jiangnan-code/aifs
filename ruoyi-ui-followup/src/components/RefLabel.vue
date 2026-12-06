<template><span>{{ text }}</span></template>
<script setup>
import { ref, watchEffect } from 'vue'
import { resolveRef } from './refCache'

const props = defineProps({ field: Object, value: [String, Number] })
const text = ref('')
watchEffect(async () => {
  const f = props.field
  text.value = await resolveRef(f.ref, f.refValue, f.refLabel, props.value)
})
</script>
