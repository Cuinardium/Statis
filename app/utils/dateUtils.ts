export type DateParts = { day: number; month: number; year: number };

export const clamp = (n: number, min: number, max: number) =>
  Math.min(Math.max(n, min), max);

export const isLeapYear = (y: number) =>
  (y % 4 === 0 && y % 100 !== 0) || y % 400 === 0;

export const daysInMonth = (y: number, m: number) => {
  if (m < 1 || m > 12) return 0;
  return [31, isLeapYear(y) ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31][
    m - 1
  ];
};

export const parseDMY = (val: string): DateParts | null => {
  if (!val || !val.includes("/")) return null;
  const [dStr, mStr, yStr] = val.split("/");
  const d = Number(dStr),
    m = Number(mStr),
    y = Number(yStr);
  if (!Number.isInteger(d) || !Number.isInteger(m) || !Number.isInteger(y))
    return null;
  return { day: d, month: m, year: y };
};

export const parseISODate = (val: string): DateParts | null => {
  if (!val || !val.includes("-")) return null;
  const [yStr, mStr, dStr] = val.split("-");
  const d = Number(dStr),
    m = Number(mStr),
    y = Number(yStr);
  if (!Number.isInteger(d) || !Number.isInteger(m) || !Number.isInteger(y))
    return null;
  return { day: d, month: m, year: y };
};

export const isValidDateParts = ({ day, month, year }: DateParts) => {
  if (!(year >= 1900 && year <= 2100)) return false;
  if (!(month >= 1 && month <= 12)) return false;
  const dim = daysInMonth(year, month);
  return day >= 1 && day <= dim;
};

export const partsToISO = ({ year, month, day }: DateParts) =>
  `${year}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;

export const partsToDMY = ({ year, month, day }: DateParts) =>
  `${String(day).padStart(2, "0")}/${String(month).padStart(2, "0")}/${year}`;

export const isPastOrToday = ({ year, month, day }: DateParts) => {
  const now = new Date();
  const today = {
    year: now.getFullYear(),
    month: now.getMonth() + 1,
    day: now.getDate(),
  };
  const a = Number(partsToISO({ year, month, day }).replaceAll("-", ""));
  const b = Number(partsToISO(today).replaceAll("-", ""));
  return a <= b;
};

export const normalizeAnyToISO = (val: string): string | null => {
  const parts = val.includes("/") ? parseDMY(val) : parseISODate(val);
  if (!parts || !isValidDateParts(parts)) return null;
  return partsToISO(parts);
};

export const formatDateToString = (date: Date): string => {
  const day = date.getDate().toString().padStart(2, '0');
  const month = (date.getMonth() + 1).toString().padStart(2, '0');
  const year = date.getFullYear().toString();
  return `${day}/${month}/${year}`;
};

export const parseDateFromString = (dateString: string): Date => {
  const parts = parseDMY(dateString);
  if (!parts) return new Date();
  return new Date(parts.year, parts.month - 1, parts.day);
};

/**
 * Converts a date string from DD/MM/YYYY format to ISO format (YYYY-MM-DD)
 * for API calls to the backend
 */
export const convertDMYToISO = (dmyString: string): string | null => {
  const parts = parseDMY(dmyString);
  if (!parts || !isValidDateParts(parts)) return null;
  return partsToISO(parts);
};
