'use client'

import { useState, useEffect, Suspense } from 'react'
import { useSearchParams, useRouter } from 'next/navigation'
import Link from 'next/link'
import { api } from '@/lib/api'
import { useCountries } from '@/hooks/useCountries'
import { MOCK_INDICATOR_CATEGORIES, COUNTRIES } from '@/lib/mock-data'
import type { ImpactLevel, IndicatorCategorySelection } from '@/types'

// 형식: "INFLATION:HIGH:US-KR,EMPLOYMENT:MEDIUM:US"
function parseCategoriesParam(raw: string): IndicatorCategorySelection[] {
  if (!raw) return []
  return raw
    .split(',')
    .map((entry) => {
      const parts = entry.split(':')
      const code = parts[0]
      const impact = parts[1] as ImpactLevel
      const countryCodes = parts[2] ? parts[2].split('-') : []
      if (!code || !impact) return null
      return { code, impact, countryCodes }
    })
    .filter((x): x is IndicatorCategorySelection => x !== null)
}

const IMPACT_LABEL: Record<ImpactLevel, string> = {
  HIGH: 'High만',
  MEDIUM: 'High+Medium',
  LOW: '전체',
}

function CompleteContent() {
  const params = useSearchParams()
  const router = useRouter()

  const id = params.get('id') ? Number(params.get('id')) : null
  const email = params.get('email') ?? ''
  const countryCodes = (params.get('countries') ?? '').split(',').filter(Boolean)
  const calendarUrl = params.get('calendarUrl') ?? ''
  const selectedCategories = parseCategoriesParam(params.get('categories') ?? '')

  const { countries } = useCountries()
  const [copied, setCopied] = useState(false)
  const [cancelling, setCancelling] = useState(false)

  useEffect(() => {
    if (!id || !calendarUrl) router.replace('/subscribe')
  }, [id, calendarUrl, router])

  const selectedCountries = countries.length > 0
    ? countries.filter((c) => countryCodes.includes(c.code))
    : countryCodes.map((code) => ({ code, name: code, exchange: '', flag: '' }))

  async function copyUrl() {
    try {
      await navigator.clipboard.writeText(calendarUrl)
      setCopied(true)
      setTimeout(() => setCopied(false), 2000)
    } catch {
      // fallback
    }
  }

  async function handleCancel() {
    if (!id) return
    if (!confirm('구독을 취소하시겠어요?')) return
    setCancelling(true)
    try {
      await api.delete(`/api/subscriptions/${id}`)
      router.push('/')
    } catch {
      alert('구독 취소 중 오류가 발생했어요.')
      setCancelling(false)
    }
  }

  const googleCalendarUrl = `https://calendar.google.com/calendar/r?cid=${encodeURIComponent(calendarUrl)}`
  const categoriesParam = selectedCategories
    .map((s) => `${s.code}:${s.impact}:${s.countryCodes.join('-')}`)
    .join(',')
  const editUrl = `/subscribe?id=${id}&email=${encodeURIComponent(email)}&countries=${countryCodes.join(',')}${categoriesParam ? `&categories=${categoriesParam}` : ''}`

  return (
    <main className="mx-auto w-full max-w-2xl px-6 py-16">
      <div className="text-center">
        <span className="text-5xl">🎉</span>
        <h1 className="mt-4 text-3xl font-bold text-zinc-900">구독 URL이 발급되었어요!</h1>
        <p className="mt-2 text-zinc-500">
          <span className="font-medium text-zinc-700">{email}</span> 으로 등록된 구독이에요.
        </p>
      </div>

      <div className="mt-10 rounded-2xl border border-zinc-200 bg-white p-6 shadow-sm">
        <p className="mb-2 text-sm font-medium text-zinc-700">구독 국가</p>
        <div className="flex flex-wrap gap-2">
          {selectedCountries.map((c) => (
            <span
              key={c.code}
              className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-3 py-1 text-sm text-emerald-700"
            >
              {c.flag && `${c.flag} `}{c.name}
            </span>
          ))}
        </div>

        <p className="mb-2 mt-6 text-sm font-medium text-zinc-700">경제지표</p>
        {selectedCategories.length === 0 ? (
          <p className="text-sm text-zinc-400">휴장일만 구독</p>
        ) : (
          <div className="space-y-2">
            {selectedCategories.map((sel) => {
              const cat = MOCK_INDICATOR_CATEGORIES.find((c) => c.code === sel.code)
              const catCountries = COUNTRIES.filter((c) => sel.countryCodes.includes(c.code))
              return (
                <div key={sel.code} className="flex flex-wrap items-center gap-1.5">
                  <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-3 py-1 text-sm text-emerald-700">
                    {cat?.icon} {cat?.name ?? sel.code}
                    <span className="rounded-full bg-emerald-100 px-1.5 py-0.5 text-xs">
                      {IMPACT_LABEL[sel.impact]}
                    </span>
                  </span>
                  {catCountries.length > 0 && (
                    <span className="text-xs text-zinc-400">
                      {catCountries.map((c) => `${c.flag} ${c.code}`).join(' ')}
                    </span>
                  )}
                </div>
              )
            })}
          </div>
        )}

        <p className="mb-2 mt-6 text-sm font-medium text-zinc-700">캘린더 구독 URL</p>
        <div className="flex items-stretch gap-2">
          <code className="flex-1 overflow-hidden rounded-xl border border-zinc-200 bg-zinc-50 px-4 py-3 text-xs font-mono text-zinc-600 truncate">
            {calendarUrl}
          </code>
          <button
            onClick={copyUrl}
            className="shrink-0 rounded-xl border border-zinc-200 bg-white px-4 py-3 text-sm font-medium text-zinc-700 transition-colors hover:bg-zinc-50"
          >
            {copied ? '복사됨 ✓' : '복사'}
          </button>
        </div>

        <a
          href={googleCalendarUrl}
          target="_blank"
          rel="noopener noreferrer"
          className="mt-4 flex w-full items-center justify-center gap-2 rounded-xl bg-blue-600 py-3.5 text-sm font-semibold text-white transition-colors hover:bg-blue-700"
        >
          Google Calendar에 추가하기
        </a>
      </div>

      <div className="mt-6 rounded-2xl border border-zinc-200 bg-white p-6">
        <h2 className="font-semibold text-zinc-900">📅 캘린더 등록 방법</h2>
        <ol className="mt-3 list-inside list-decimal space-y-2 text-sm text-zinc-600">
          <li>위 버튼을 누르거나, URL을 복사해 Google Calendar에 붙여넣기</li>
          <li>Google Calendar → 다른 캘린더 → URL로 구독</li>
          <li>
            iOS/macOS 기본 캘린더도 동일하게{' '}
            <code className="rounded bg-zinc-100 px-1 py-0.5 text-xs">webcal://</code>{' '}
            URL 붙여넣기로 추가 가능해요
          </li>
        </ol>
      </div>

      <div className="mt-6 flex gap-3">
        <Link
          href={editUrl}
          className="flex-1 rounded-full border border-zinc-300 bg-white py-3 text-center text-sm font-medium text-zinc-700 transition-colors hover:bg-zinc-50"
        >
          구독 수정
        </Link>
        <button
          onClick={handleCancel}
          disabled={cancelling}
          className="flex-1 rounded-full border border-red-200 py-3 text-sm font-medium text-red-500 transition-colors hover:bg-red-50 disabled:opacity-40"
        >
          {cancelling ? '취소 중...' : '구독 취소'}
        </button>
      </div>
    </main>
  )
}

export default function CompletePage() {
  return (
    <Suspense>
      <CompleteContent />
    </Suspense>
  )
}
