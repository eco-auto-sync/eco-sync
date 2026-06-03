'use client'

import { useState, useEffect, Suspense } from 'react'
import { useRouter, useSearchParams } from 'next/navigation'
import IndicatorCategoryCard from '@/components/ui/IndicatorCategoryCard'
import { api } from '@/lib/api'
import { useIndicatorCategories } from '@/hooks/useIndicatorCategories'
import type { ImpactLevel, IndicatorCategorySelection } from '@/types'

// URL 인코딩: "INFLATION:HIGH,EMPLOYMENT:MEDIUM"
function parseCategoriesParam(raw: string): IndicatorCategorySelection[] {
  if (!raw) return []
  return raw
    .split(',')
    .map((entry) => {
      const [code, impact] = entry.split(':')
      if (!code || !impact) return null
      return { code, impact: impact as ImpactLevel }
    })
    .filter((x): x is IndicatorCategorySelection => x !== null)
}

function serializeCategoriesParam(selections: IndicatorCategorySelection[]): string {
  return selections.map((s) => `${s.code}:${s.impact}`).join(',')
}

function IndicatorsContent() {
  const router = useRouter()
  const params = useSearchParams()

  const editId = params.get('id') ? Number(params.get('id')) : null
  const email = params.get('email') ?? ''
  const countryCodes = (params.get('countries') ?? '').split(',').filter(Boolean)
  const initialCategories = parseCategoriesParam(params.get('categories') ?? '')

  const { categories, loading: categoriesLoading, error: categoriesError } = useIndicatorCategories()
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

  function toggleCategory(code: string) {
    setSelections((prev) => {
      if (prev.some((s) => s.code === code)) {
        return prev.filter((s) => s.code !== code)
      }
      return [...prev, { code, impact: 'MEDIUM' }]
    })
  }

  function setImpact(code: string, impact: ImpactLevel) {
    setSelections((prev) => prev.map((s) => (s.code === code ? { ...s, impact } : s)))
  }

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    setSubmitting(true)
    setError('')

    try {
      let id: number
      let calendarUrl: string

      if (editId) {
        const res = await api.put<{ id: number; calendarUrl: string }>(
          `/api/subscriptions/${editId}`,
          { countryCodes, indicatorCategories: selections },
        )
        id = res.id
        calendarUrl = res.calendarUrl
      } else {
        const res = await api.post<{ id: number; calendarUrl: string }>('/api/subscriptions', {
          email,
          countryCodes,
          indicatorCategories: selections,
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
          {categoriesLoading ? (
            <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
              {Array.from({ length: 6 }).map((_, i) => (
                <div
                  key={i}
                  className="h-[120px] animate-pulse rounded-2xl border-2 border-zinc-200 bg-zinc-100"
                />
              ))}
            </div>
          ) : categoriesError ? (
            <p className="text-sm text-red-500">카테고리 목록을 불러오지 못했어요. 페이지를 새로고침해 주세요.</p>
          ) : (
            <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
              {categories.map((cat) => (
                <IndicatorCategoryCard
                  key={cat.code}
                  category={cat}
                  selected={isSelected(cat.code)}
                  impact={getImpact(cat.code)}
                  onToggle={() => toggleCategory(cat.code)}
                  onImpactChange={(impact) => setImpact(cat.code, impact)}
                />
              ))}
            </div>
          )}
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
