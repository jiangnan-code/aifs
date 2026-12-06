import axios from 'axios'
import { ElMessage } from 'element-plus'
import { store, clearAuth } from './store'

const clientId = import.meta.env.VITE_CLIENT_ID
const service = axios.create({ baseURL: import.meta.env.VITE_API_BASE || '/dev-api', timeout: 30000 })

service.interceptors.request.use((config) => {
  config.headers.clientid = clientId
  if (store.token) config.headers.Authorization = 'Bearer ' + store.token
  // GET 参数去掉空值，避免后端把空串当作查询条件
  if (config.params) {
    Object.keys(config.params).forEach((k) => {
      const v = config.params[k]
      if (v === '' || v === null || v === undefined) delete config.params[k]
    })
  }
  return config
})

service.interceptors.response.use(
  (res) => {
    if (res.config.responseType === 'blob') return res
    const d = res.data
    if (d && typeof d.code === 'number' && d.code !== 200) {
      if (d.code === 401) {
        clearAuth()
        location.hash = '#/login'
      }
      if (!res.config.silent) ElMessage.error(d.msg || '请求失败')
      return Promise.reject(new Error(d.msg))
    }
    return d
  },
  (err) => {
    ElMessage.error(err.response?.data?.msg || err.message)
    return Promise.reject(err)
  }
)

export default service
export const get = (url, params, cfg) => service.get(url, { params, ...cfg })
export const post = (url, data, cfg) => service.post(url, data, cfg)
export const put = (url, data, cfg) => service.put(url, data, cfg)
export const del = (url, cfg) => service.delete(url, cfg)

/** 以 POST 下载文件（导出类接口） */
export async function download(url, params, filename) {
  const body = new URLSearchParams()
  Object.entries(params || {}).forEach(([k, v]) => v !== '' && v !== null && v !== undefined && body.append(k, v))
  const res = await service.post(url, body, { responseType: 'blob', headers: { 'Content-Type': 'application/x-www-form-urlencoded' } })
  const blob = res.data
  if (blob.type && blob.type.includes('json')) {
    const j = JSON.parse(await blob.text())
    ElMessage.error(j.msg || '导出失败')
    return
  }
  // 优先使用调用方给定的可读文件名（后端文件名带 UUID 前缀）
  const cd = res.headers['content-disposition'] || ''
  const m = cd.match(/filename\*=utf-8''([^;]+)/i)
  const stamp = new Date().toISOString().slice(0, 10).replace(/-/g, '')
  const name = filename ? filename.replace(/(\.xlsx)?$/, `_${stamp}.xlsx`) : m ? decodeURIComponent(m[1]) : 'export.xlsx'
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = name
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  setTimeout(() => URL.revokeObjectURL(a.href), 1000)
}
