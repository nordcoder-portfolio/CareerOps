const DEFAULT_CURRENCY = "USD";
const DEFAULT_CURRENCY_LOCALE = "en-US";

export function formatCurrency(
  value: number,
  currency = DEFAULT_CURRENCY,
  locale = DEFAULT_CURRENCY_LOCALE,
) {
  return new Intl.NumberFormat(locale, {
    currency,
    style: "currency",
  }).format(value);
}
