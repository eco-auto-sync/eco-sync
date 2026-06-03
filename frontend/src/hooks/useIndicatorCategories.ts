'use client'

import { useState, useEffect } from 'react'
import { api } from '@/lib/api'
import type { IndicatorCategory } from '@/types'

const CATEGORY_ICONS: Record<string, string> = {
  MONETARY_POLICY: '🏦',
  INFLATION: '📈',
  EMPLOYMENT: '👷',
  GROWTH: '🌱',
  LEADING: '🔭',
  HOUSING: '🏠',
}

export type IndicatorCategoryWithIcon = IndicatorCategory & { icon: string }

export function useIndicatorCategories() {
  const [categories, setCategories] = useState<IndicatorCategoryWithIcon[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)

  useEffect(() => {
    api
      .get<IndicatorCategory[]>('/api/indicator-categories')
      .then((data) =>
        setCategories(data.map((c) => ({ ...c, icon: CATEGORY_ICONS[c.code] ?? '' }))),
      )
      .catch(() => setError(true))
      .finally(() => setLoading(false))
  }, [])

  return { categories, loading, error }
}
