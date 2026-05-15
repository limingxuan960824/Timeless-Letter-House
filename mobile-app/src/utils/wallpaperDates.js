/** 兼容 ISO 字符串、时间戳、以及部分 JSON 序列化后的 Instant 对象 */
export function parseServerInstant(v) {
  if (v == null || v === '') return null
  if (typeof v === 'string' || typeof v === 'number') {
    const d = new Date(v)
    return Number.isNaN(d.getTime()) ? null : d
  }
  if (typeof v === 'object') {
    if (typeof v.epochSecond === 'number') {
      const d = new Date(v.epochSecond * 1000)
      return Number.isNaN(d.getTime()) ? null : d
    }
    if (typeof v.seconds === 'number') {
      const d = new Date(v.seconds * 1000)
      return Number.isNaN(d.getTime()) ? null : d
    }
  }
  const d = new Date(v)
  return Number.isNaN(d.getTime()) ? null : d
}

export function startOfLocalDay(d) {
  const x = d instanceof Date ? new Date(d.getTime()) : parseServerInstant(d)
  if (!x) return new Date(NaN)
  x.setHours(0, 0, 0, 0)
  return x
}

function toOpenDate(openInstant) {
  if (openInstant instanceof Date) return openInstant
  if (typeof openInstant === 'number' && Number.isFinite(openInstant)) {
    const d = new Date(openInstant)
    return Number.isNaN(d.getTime()) ? null : d
  }
  return parseServerInstant(openInstant)
}

/** 收信日相对「今天」的日历剩余天数（同一天为 0）；无法解析时为 0 */
export function calendarDaysUntilOpen(openInstant, now = new Date()) {
  const open = toOpenDate(openInstant)
  if (!open) return 0
  const a = startOfLocalDay(now).getTime()
  const b = startOfLocalDay(open).getTime()
  if (!Number.isFinite(a) || !Number.isFinite(b)) return 0
  return Math.round((b - a) / 86400000)
}

/**
 * 壁纸用「剩余天数」：以「日历日」差为主（跨越多日即显示相差天数）；
 * 若收信日与今天同一天但时刻仍在未来，按剩余时间向上取整天数，至少为 1。
 */
export function wallpaperCountdownDays(openInstant, now = new Date()) {
  const open = toOpenDate(openInstant)
  if (!open || open.getTime() <= now.getTime()) return 0
  const cal = calendarDaysUntilOpen(open, now)
  if (cal > 0) return cal
  const by24h = Math.ceil((open.getTime() - now.getTime()) / 86400000)
  return Math.max(1, by24h)
}

/** 例如 2026年5月15日；无效则 — */
export function formatZhDate(d) {
  let x
  if (d instanceof Date) x = d
  else if (typeof d === 'number' && Number.isFinite(d)) x = new Date(d)
  else x = parseServerInstant(d)
  if (!x || Number.isNaN(x.getTime())) return '—'
  return `${x.getFullYear()}年${x.getMonth() + 1}月${x.getDate()}日`
}

export function daySubline(days) {
  const d = Number(days)
  if (!Number.isFinite(d)) return '天后可打开'
  if (d <= 0) return '今天可打开'
  if (d === 1) return '明天可打开'
  return '天后可打开'
}
