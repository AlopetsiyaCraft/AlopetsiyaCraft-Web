/**
 * Общие helpers витрины магазина. Используются страницей /shop и мобильным
 * API /api/mobile/shop, чтобы шансы кейсов считались одинаково.
 */

export interface CasePrizeChance {
  label: string;
  chance: number;
}

/** Шансы призов кейса в процентах (одна десятая точности) для карточки товара. */
export function casePrizeChances(raw: string): CasePrizeChance[] | undefined {
  try {
    const payload = JSON.parse(raw) as { prizes?: Array<Record<string, unknown>> };
    const prizes = Array.isArray(payload.prizes) ? payload.prizes : [];
    const valid = prizes
      .map((prize) => ({
        label:
          typeof prize.label === "string" && prize.label.trim()
            ? prize.label.trim()
            : String(prize.kind ?? "приз"),
        weight: Math.max(0, Number(prize.weight) || 0),
      }))
      .filter((prize) => prize.weight > 0);
    const total = valid.reduce((sum, prize) => sum + prize.weight, 0);
    if (total <= 0) return undefined;
    return valid.map((prize) => ({
      label: prize.label,
      chance: Math.round((prize.weight / total) * 1000) / 10,
    }));
  } catch {
    return undefined;
  }
}
