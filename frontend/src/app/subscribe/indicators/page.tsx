'use client'

import { useState, useEffect, Suspense } from 'react'
import { useRouter, useSearchParams } from 'next/navigation'
import IndicatorCategoryCard from '@/components/ui/IndicatorCategoryCard'
import { api } from '@/lib/api'
import { MOCK_INDICATOR_CATEGORIES, COUNTRIES } from '@/lib/mock-data'
import type { ImpactLevel, IndicatorCategorySelection } from '@/types'

// URL 인코딩: "INFLATION:HIGH:US-KR,EMPLOYMENT:MEDIUM:US"
function parseCategoriesParam(
  raw: string,
  fallbackCountryCodes: string[],
): IndicatorCategorySelection[] {
  if (!raw) return []
  return raw
    .split(',')
    .map((entry) => {
      const parts = entry.split(':')
      const code = parts[0]
      const impact = parts[1] as ImpactLevel
      const countries = parts[2] ? parts[2].split('-') : fallbackCountryCodes
      if (!code || !impact) return null
      return { code, impact, countryCodes: countries }
    })
    .filter((x): x is IndicatorCategorySelection => x !== null)
}

function serializeCategoriesParam(selections: IndicatorCategorySelection[]): string {
  return selections.map((s) => `${s.code}:${s.impact}:${s.countryCodes.join('-')}`).join(',')
}

function IndicatorsContent() {
  const router = useRouter()
  const params = useSearchParams()

  const editId = params.get('id') ? Number(params.get('id')) : null
  const email = params.get('email') ?? ''
  const countryCodes = (params.get('countries') ?? '').split(',').filter(Boolean)
  const initialCategories = parseCategoriesParam(
    params.get('categories') ?? '',
    countryCodes,
  )

  const availableCountries = COUNTRIES.filter((c) => countryCodes.includes(c.code))

  const [selections, setSelections] = useState<IndicatorCategorySelection[]>(initialCategories)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!email || countryCodes.length === 0) router.replace('/subscribe')
  }, [email, countryCodes.length, router])

  function isSelected(code: string) {
    return selections.some((s) => s.code === code)
  }

  function getImpact(code: string): ImpactLevel {
    return selections.find((s) => s.code === code)?.impact ?? 'MEDIUM'
  }

  function getCountryCodes(code: string): string[] {
    return selections.find((s) => s.code === code)?.countryCodes ?? countryCodes
  }

  function toggleCategory(code: string) {
    setSelections((prev) => {
      if (prev.some((s) => s.code === code)) {
        return prev.filter((s) => s.code !== code)
      }
      return [...prev, { code, impact: 'MEDIUM', countryCodes }]
    })
  }

  function setImpact(code: string, impact: ImpactLevel) {
    setSelections((prev) => prev.map((s) => (s.code === code ? { ...s, impact } : s)))
  }

  function setCategoryCodes(code: string, codes: string[]) {
    setSelections((prev) => prev.map((s) => (s.code === code ? { ...s, countryCodes: codes } : s)))
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    setSubmitting(true)
    setError('')

    try {
      let id: number
      let calendarUrl: string

      const indicatorCategories = selections.map((s) => ({
        code: s.code,
        impact: s.impact,
        countryCodes: s.countryCodes,
      }))

      if (editId) {
        const res = await api.put<{ id: number; calendarUrl: string }>(
          `/api/subscriptions/${editId}`,
          { countryCodes, indicatorCategories },
        )
        id = res.id
        calendarUrl = res.calendarUrl
      } else {
        const res = await api.post<{ id: number; calendarUrl: string }>('/api/subscriptions', {
          email,
          countryCodes,
          indicatorCategories,
        })
        id = res.id
        calendarUrl = res.calendarUrl
      }

      const query = new URLSearchParams({
        id: String(id),
        email,
        countries: countryCodes.join(','),
        categories: serializeCategoriesParam(selections),
        calendarUrl,
      })
      router.push(`/subscribe/complete?${query}`)
    } catch {
      setError('구독 처리 중 오류가 발생했어요. 다시 시도해주세요.')
    } finally {
      setSubmitting(false)
    }
  }

  const backQuery = new URLSearchParams({
    email,
    countries: countryCodes.join(','),
    ...(editId ? { id: String(editId) } : {}),
    ...(selections.length > 0 ? { categories: serializeCategoriesParam(selections) } : {}),
  })

  return (
    <main className="mx-auto w-full max-w-2xl px-6 py-16">
      <button
        type="button"
        onClick={() => router.push(`/subscribe?${backQuery}`)}
        className="mb-6 flex items-center gap-1.5 text-sm text-zinc-500 hover:text-zinc-700"
      >
        ← 국가 선택으로
      </button>

      <h1 className="text-3xl font-bold text-zinc-900">
        {editId ? '구독 수정 — 경제지표' : '경제지표 선택'}
      </h1>
      <p className="mt-2 text-zinc-500">
        관심 있는 경제지표 카테고리를 선택하세요.{' '}
        <span className="text-zinc-400">0개 선택 시 증시 휴장일만 구독됩니다.</span>
      </p>

      <form onSubmit={handleSubmit} className="mt-10 space-y-8">
        <div>
          <p className="mb-3 text-sm font-medium text-zinc-700">
            카테고리 선택{' '}
            <span className="font-normal text-zinc-400">(선택사항)</span>
            {selections.length > 0 && (
              <span className="ml-2 rounded-full bg-emerald-100 px-2 py-0.5 text-xs text-emerald-700">
                {selections.length}개 선택됨
              </span>
            )}
          </p>
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            {MOCK_INDICATOR_CATEGORIES.map((cat) => (
              <IndicatorCategoryCard
                key={cat.code}
                category={cat}
                selected={isSelected(cat.code)}
                impact={getImpact(cat.code)}
                selectedCountryCodes={getCountryCodes(cat.code)}
                availableCountries={availableCountries}
                onToggle={() => toggleCategory(cat.code)}
                onImpactChange={(impact) => setImpact(cat.code, impact)}
                onCountryCodesChange={(codes) => setCategoryCodes(cat.code, codes)}
              />
            ))}
          </div>
        </div>

        {error && <p className="text-sm text-red-500">{error}</p>}

        <button
          type="submit"
          disabled={submitting}
          className="w-full rounded-full bg-zinc-900 py-3.5 text-sm font-semibold text-white transition-colors hover:bg-zinc-700 disabled:cursor-not-allowed disabled:opacity-40"
        >
          {submitting ? '처리 중...' : editId ? '구독 수정하기' : '구독 URL 발급받기'}
        </button>
      </form>
    </main>
  )
}

export default function IndicatorsPage() {
  return (
    <Suspense>
      <IndicatorsContent />
    </Suspense>
  )
}
