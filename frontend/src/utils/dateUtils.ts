/**
 * 日期工具：一律以「使用者本地時區」處理 YYYY-MM-DD 字串。
 * 不要用 toISOString() 取日期，它回傳的是 UTC，台灣早上 8 點前會變成前一天。
 */

function formatLocalDate(d: Date): string {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

/** 今天（本地時區），格式 YYYY-MM-DD */
export function todayLocal(): string {
  return formatLocalDate(new Date())
}

/** 在 YYYY-MM-DD 日期上加減天數，以本地時區計算，回傳 YYYY-MM-DD */
export function addDays(date: string, days: number): string {
  const [y, m, d] = date.slice(0, 10).split('-').map(Number)
  return formatLocalDate(new Date(y!, m! - 1, d! + days))
}
