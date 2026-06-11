const DEFAULT_DATE_LOCALE = "en-US";

export function formatDate(
  value: Date | number | string,
  locale = DEFAULT_DATE_LOCALE,
) {
  return new Intl.DateTimeFormat(locale, {
    dateStyle: "medium",
  }).format(new Date(value));
}
