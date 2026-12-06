import { get } from '../request'

const cache = new Map()

/** 按引用业务+取值字段解析显示名，带缓存（列表中外键列展示用） */
export function resolveRef(ref, refValue, refLabel, value) {
  if (value === null || value === undefined || value === '') return Promise.resolve('')
  const key = `${ref}:${refValue}:${value}`
  if (!cache.has(key)) {
    const p = (refValue === 'id'
      ? get(`/followup/${ref}/${value}`, null, { silent: true }).then((r) => r.data)
      : get(`/followup/${ref}/list`, { [refValue]: value, pageNum: 1, pageSize: 1 }, { silent: true }).then((r) => r.data?.rows?.[0])
    ).then((row) => (row ? row[refLabel] : String(value))).catch(() => String(value))
    cache.set(key, p)
  }
  return cache.get(key)
}

export function clearRefCache(ref) {
  for (const k of cache.keys()) if (k.startsWith(ref + ':')) cache.delete(k)
}
