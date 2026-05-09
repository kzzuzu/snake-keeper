import type { SnakeData } from '@/api/snakeApi'

export function snakeOptionLabel(s: Pick<SnakeData, 'code' | 'morphEn' | 'morphZh'>): string {
  const morph = s.morphEn || s.morphZh
  return morph ? `${s.code} - ${morph}` : s.code
}
