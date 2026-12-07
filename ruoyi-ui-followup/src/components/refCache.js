import { get } from '../request'

/**
 * 外键名称解析：同一轮渲染内的请求按类型合并，调用 /followup/ref/names 批量解析并缓存
 */
const cache = new Map()
const pending = new Map()
let timer = null

const keyOf = (ref, value) => `${ref}:${value}`

function flush() {
  timer = null
  const batch = new Map(pending)
  pending.clear()
  batch.forEach((waiters, ref) => {
    const ids = [...waiters.keys()]
    for (let i = 0; i < ids.length; i += 200) {
      const chunk = ids.slice(i, i + 200)
      get('/followup/ref/names', { type: ref, ids: chunk.join(',') }, { silent: true })
        .then((r) => r.data || {})
        .catch(() => ({}))
        .then((names) => chunk.forEach((id) => waiters.get(id).forEach((resolve) => resolve(names[id] ?? String(id)))))
    }
  })
}

export function resolveRef(ref, refValue, refLabel, value) {
  if (value === null || value === undefined || value === '') return Promise.resolve('')
  const id = String(value)
  const key = keyOf(ref, id)
  if (!cache.has(key)) {
    cache.set(key, new Promise((resolve) => {
      if (!pending.has(ref)) pending.set(ref, new Map())
      const waiters = pending.get(ref)
      if (!waiters.has(id)) waiters.set(id, [])
      waiters.get(id).push(resolve)
      if (!timer) timer = setTimeout(flush, 0)
    }))
  }
  return cache.get(key)
}

export function clearRefCache(ref) {
  for (const k of cache.keys()) if (k.startsWith(ref + ':')) cache.delete(k)
}
