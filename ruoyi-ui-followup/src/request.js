import axios from 'axios'
import { ElMessage } from 'element-plus'
import { store, clearAuth } from './store'
import { encryptEnabled, encryptRequest, decryptResponse, ENCRYPT_HEADER } from './crypto'

// 同一提示 1.5 秒内只弹一次，避免业务错误与网络错误重复提示
let lastMsg = ''
let lastAt = 0
function showError(msg) {
  const now = Date.now()
  if (msg === lastMsg && now - lastAt < 1500) return
  lastMsg = msg
  lastAt = now
  ElMessage.error(msg)
}

const clientId = import.meta.env.VITE_CLIENT_ID
const service = axios.create({ baseURL: import.meta.env.VITE_API_BASE || '/dev-api', timeout: 30000 })

service.interceptors.request.use((config) => {
  config.headers.clientid = clientId
  if (store.token) config.headers.Authorization = 'Bearer ' + store.token
  const method = (config.method || 'get').toLowerCase()
  const plain = config.data instanceof FormData || config.data instanceof URLSearchParams
  if (encryptEnabled && config.encrypt !== false && (method === 'post' || method === 'put') && config.data !== undefined && !plain) {
    const { header, body } = encryptRequest(config.data)
    config.headers[ENCRYPT_HEADER] = header
    config.headers['Content-Type'] = 'application/json;charset=utf-8'
    config.data = body
  }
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
    let d = res.data
    const key = res.headers[ENCRYPT_HEADER]
    if (key && typeof d === 'string' && d) d = decryptResponse(key, d)
    if (d && typeof d.code === 'number' && d.code !== 200) {
      if (d.code === 401) {
        clearAuth()
        location.hash = '#/login'
      }
      if (!res.config.silent) showError(d.msg || '请求失败')
      return Promise.reject(new Error(d.msg))
    }
    return d
  },
  (err) => {
    if (!err.config?.silent) showError(err.response?.data?.msg || (err.code === 'ECONNABORTED' ? '请求超时' : err.message))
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
    showError(j.msg || '导出失败')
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
