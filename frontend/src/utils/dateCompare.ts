const DATE_ONLY_PATTERN = /^\d{4}-\d{2}-\d{2}/

function toDateOnly(value: string): string {
  const match = value.match(DATE_ONLY_PATTERN)
  return match ? match[0] : value
}

export function isDateBefore(a: string, b: string): boolean {
  return toDateOnly(a) < toDateOnly(b)
}

export function isDateAfter(a: string, b: string): boolean {
  return toDateOnly(a) > toDateOnly(b)
}

export function isDateAfterOrEqual(a: string, b: string): boolean {
  return toDateOnly(a) >= toDateOnly(b)
}
