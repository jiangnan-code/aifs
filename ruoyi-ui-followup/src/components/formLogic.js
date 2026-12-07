/**
 * 表单逻辑（与后端 FormValidator.applyLogic 保持一致）：
 * 显示条件 / 计算公式使用 SpEL 子集，#变量编码 引用变量，支持 + - * / ^ 比较、and/or/not、== !=、字符串字面量。
 */
const cache = new Map()

function compile(expr) {
  if (cache.has(expr)) return cache.get(expr)
  let fn = null
  // 只允许变量、数字、字符串、运算符与括号，其他字符一律不编译
  const safe = /^([\s\d.()+\-*/^<>=!,]|#\w+|'[^']*'|\b(and|or|not|true|false|null)\b)*$/
  if (safe.test(expr)) {
    const js = expr
      .replace(/#(\w+)/g, 'v["$1"]')
      .replace(/\band\b/g, '&&').replace(/\bor\b/g, '||').replace(/\bnot\b/g, '!')
      .replace(/\^/g, '**')
    try {
      // eslint-disable-next-line no-new-func
      fn = new Function('v', `"use strict"; return (${js});`)
    } catch (e) {
      fn = null
    }
  }
  cache.set(expr, fn)
  return fn
}

function operand(x) {
  if (typeof x === 'string' && /^-?\d+(\.\d+)?$/.test(x)) return Number(x)
  return x
}

export function evaluate(expr, data) {
  if (!expr || !String(expr).trim()) return undefined
  const fn = compile(String(expr))
  if (!fn) return undefined
  const v = {}
  Object.keys(data || {}).forEach((k) => (v[k] = operand(data[k])))
  try {
    return fn(new Proxy(v, { get: (t, k) => (k in t ? t[k] : null) }))
  } catch (e) {
    return undefined
  }
}

/** 计算公式字段并返回隐藏的变量编码集合（会修改 data） */
export function applyLogic(variables, data) {
  variables.forEach((x) => {
    if (x.formula) {
      const r = evaluate(x.formula, data)
      if (typeof r === 'number' && isFinite(r)) data[x.varCode] = Math.round(r * 100) / 100
      else delete data[x.varCode]
    }
  })
  const hidden = new Set()
  variables.forEach((x) => {
    if (x.showIf && evaluate(x.showIf, data) !== true) hidden.add(x.varCode)
  })
  return hidden
}
