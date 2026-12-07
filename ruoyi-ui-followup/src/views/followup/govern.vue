<template>
  <div class="page">
    <el-card shadow="never" header="历史数据导入 / 科研数据导出">
      <el-form label-width="100px" style="max-width: 560px">
        <el-form-item label="随访项目"><RefSelect v-model="projectId" :field="refs.project" @update:model-value="formId = undefined" /></el-form-item>
        <el-form-item label="CRF表单" required>
          <RefSelect v-model="formId" :field="refs.form" :dep-value="projectId" />
          <div class="hint">先选择项目则只列出该项目内的表单（随访数据记录在项目表单上）；不选项目则列出全部表单</div>
        </el-form-item>
        <el-form-item>
          <el-upload v-hasPermi="'followup:govern:import'" :show-file-list="false" :http-request="doImport" accept=".xlsx,.xls" :disabled="!formId">
            <el-button type="primary" icon="Upload" :disabled="!formId">导入 Excel</el-button>
          </el-upload>
          <el-button v-hasPermi="'followup:govern:export'" icon="Download" style="margin-left: 8px" :disabled="!formId" @click="doExport">导出宽表</el-button>
        </el-form-item>
        <div class="hint">导入文件表头需包含【姓名】【手机号】列（可选：身份证号、性别、出生日期、填写日期），其余列表头为表单变量编码或名称，不存在的患者会自动建档；导出为一行一次填写记录的宽表。</div>
      </el-form>
      <el-alert v-if="result" :title="`导入完成：成功 ${result.success} 条，新建患者 ${result.newPatient} 人，重复跳过 ${result.skipped || 0} 条，错误 ${(result.errors || []).length} 条`" :type="(result.errors || []).length ? 'warning' : 'success'" show-icon :closable="false" style="margin-top: 12px">
        <div v-for="(e, i) in result.errors || []" :key="i">{{ e }}</div>
      </el-alert>
    </el-card>
    <el-card shadow="never" header="患者随访摘要" style="margin-top: 12px">
      <div style="display: flex; gap: 8px; max-width: 560px">
        <RefSelect v-model="patientId" :field="refs.patient" />
        <el-button type="primary" :disabled="!patientId" @click="loadSummary">生成摘要</el-button>
      </div>
      <template v-if="summary">
        <p>{{ summary.summary }}</p>
        <el-table :data="summary.items" border>
          <el-table-column label="指标" prop="varName" />
          <el-table-column label="次数" prop="count" width="70" />
          <el-table-column label="首次" prop="first" />
          <el-table-column label="最近" prop="latest" />
          <el-table-column label="变化" prop="change" />
          <el-table-column label="变化率(%)" prop="changeRate" />
          <el-table-column label="趋势" prop="trend" width="80" />
          <el-table-column label="序列"><template #default="{ row }">{{ row.series.join(' → ') }}</template></el-table-column>
        </el-table>
      </template>
    </el-card>
  </div>
</template>
<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import service, { get, download } from '../../request'
import RefSelect from '../../components/RefSelect.vue'

const refs = {
  project: { label: '项目', ref: 'project', refLabel: 'projectName', refValue: 'id' },
  form: { label: '表单', ref: 'form', refLabel: 'formName', refValue: 'id', dependsOn: 'projectId' },
  patient: { label: '患者', ref: 'patient', refLabel: 'name', refValue: 'id' }
}
const projectId = ref()
const formId = ref()
const patientId = ref()
const result = ref(null)
const summary = ref(null)

async function doImport({ file }) {
  const fd = new FormData()
  fd.append('file', file)
  const params = new URLSearchParams({ formId: formId.value })
  if (projectId.value) params.append('projectId', projectId.value)
  const r = await service.post('/followup/govern/import?' + params, fd)
  result.value = r.data
  ElMessage.success('导入完成')
}
function doExport() { download('/followup/govern/export', { formId: formId.value, projectId: projectId.value }, '科研数据.xlsx') }
async function loadSummary() { summary.value = (await get(`/followup/govern/summary/${patientId.value}`)).data }
</script>
