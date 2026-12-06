<template>
  <component :is="view.c" v-if="view" v-bind="view.props" />
  <el-empty v-else description="页面不存在" />
</template>
<script setup>
import { computed, defineAsyncComponent } from 'vue'
import { useRoute } from 'vue-router'
import meta from '../meta'
import CrudPage from '../components/CrudPage.vue'

// 与后端菜单 component 字段 followup/<biz>/index 对应：有定制页用定制页，否则用通用 CRUD
const custom = import.meta.glob('./followup/*.vue')
const route = useRoute()
const biz = computed(() => route.params.biz)
const view = computed(() => {
  const key = `./followup/${biz.value}.vue`
  if (custom[key]) return { c: defineAsyncComponent(custom[key]), props: {} }
  return meta[biz.value] ? { c: CrudPage, props: { biz: biz.value } } : null
})
</script>
