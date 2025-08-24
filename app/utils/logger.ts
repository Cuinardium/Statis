// utils/logger.ts
const isDev = __DEV__;

export const logger = {
  debug: (...args: any[]) => isDev && console.log(...args),
  warn:  (...args: any[]) => console.warn(...args),
  error: (...args: any[]) => console.error(...args),
};
