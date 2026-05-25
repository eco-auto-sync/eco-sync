'use client'

import type { ImpactLevel } from '@/types'

interface Category {
  code: string
  name: string
  icon: string
  sampleIndicators: string[]
}

interface AvailableCountry {
  code: string
  name: string
  flag: string
}

interface Props {
  category: Category
  selected: boolean
  impact: ImpactLevel
  selectedCountryCodes: string[]
  availableCountries: AvailableCountry[]
  onToggle: () => void
  onImpactChange: (impact: ImpactLevel) => void
  onCountryCodesChange: (codes: string[]) => void
}

const IMPACT_OPTIONS: { value: ImpactLevel; label: string; desc: string }[] = [
  { value: 'HIGH', label: 'HIGH', desc: '주요 지표만' },
  { value: 'MEDIUM', label: 'MEDIUM', desc: '주요+보통' },
  { value: 'LOW', label: 'LOW', desc: '전체' },
]

export default function IndicatorCategoryCard({
  category,
  selected,
  impact,
  selectedCountryCodes,
  availableCountries,
  onToggle,
  onImpactChange,
  onCountryCodesChange,
}: Props) {
  function toggleCountry(code: string) {
    if (selectedCountryCodes.includes(code)) {
      if (selectedCountryCodes.length === 1) return // 최소 1개 유지
      onCountryCodesChange(selectedCountryCodes.filter((c) => c !== code))
    } else {
      onCountryCodesChange([...selectedCountryCodes, code])
    }
  }

  return (
    <div
      className={`rounded-2xl border-2 p-5 transition-all ${
        selected
          ? 'border-emerald-500 bg-emerald-50'
          : 'border-zinc-200 bg-white hover:border-zinc-300 hover:shadow-sm'
      }`}
    >
      <button type="button" onClick={onToggle} className="w-full text-left">
        <div className="flex items-start justify-between">
          <span className="text-3xl">{category.icon}</span>
          {selected && (
            <span className="flex h-5 w-5 items-center justify-center rounded-full bg-emerald-500 text-xs text-white">
              ✓
            </span>
          )}
        </div>
        <p className="mt-2 font-semibold text-zinc-900">{category.name}</p>
        <div className="mt-2 flex flex-wrap gap-1">
          {category.sampleIndicators.map((indicator) => (
            <span
              key={indicator}
              className="rounded-full bg-zinc-100 px-2 py-0.5 text-xs text-zinc-500"
            >
              {indicator}
            </span>
          ))}
        </div>
      </button>

      {selected && (
        <div className="mt-4 space-y-3 border-t border-emerald-200 pt-3">
          <div>
            <p className="mb-2 text-xs font-medium text-zinc-500">중요도</p>
            <div className="flex gap-1.5">
              {IMPACT_OPTIONS.map((opt) => (
                <button
                  key={opt.value}
                  type="button"
                  onClick={() => onImpactChange(opt.value)}
                  title={opt.desc}
                  className={`flex-1 rounded-lg py-1.5 text-xs font-medium transition-colors ${
                    impact === opt.value
                      ? 'bg-emerald-500 text-white'
                      : 'bg-white text-zinc-500 hover:bg-emerald-50 hover:text-emerald-700'
                  }`}
                >
                  {opt.label}
                </button>
              ))}
            </div>
          </div>

          {availableCountries.length > 0 && (
            <div>
              <p className="mb-2 text-xs font-medium text-zinc-500">국가</p>
              <div className="flex flex-wrap gap-1.5">
                {availableCountries.map((c) => {
                  const isOn = selectedCountryCodes.includes(c.code)
                  return (
                    <button
                      key={c.code}
                      type="button"
                      onClick={() => toggleCountry(c.code)}
                      className={`rounded-full px-2.5 py-1 text-xs font-medium transition-colors ${
                        isOn
                          ? 'bg-emerald-500 text-white'
                          : 'bg-white text-zinc-400 ring-1 ring-zinc-200 hover:ring-zinc-300'
                      }`}
                    >
                      {c.flag} {c.code}
                    </button>
                  )
                })}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  )
}
