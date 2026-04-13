import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';

export type LogLevel = 'debug' | 'info' | 'warn' | 'error';

const LOG_LEVEL_ORDER: Record<LogLevel, number> = {
  debug: 0,
  info: 1,
  warn: 2,
  error: 3
};

@Injectable({
  providedIn: 'root'
})
export class LoggingService {
  private readonly minLevel: LogLevel = (environment as any).logLevel ?? 'debug';

  private shouldLog(level: LogLevel): boolean {
    return LOG_LEVEL_ORDER[level] >= LOG_LEVEL_ORDER[this.minLevel];
  }

  private format(level: LogLevel, context: string, message: string): string {
    const ts = new Date().toISOString();
    return `[${ts}] [${level.toUpperCase()}] [${context}] ${message}`;
  }

  debug(context: string, message: string, ...args: unknown[]): void {
    if (this.shouldLog('debug')) {
      console.debug(this.format('debug', context, message), ...args);
    }
  }

  info(context: string, message: string, ...args: unknown[]): void {
    if (this.shouldLog('info')) {
      console.info(this.format('info', context, message), ...args);
    }
  }

  warn(context: string, message: string, ...args: unknown[]): void {
    if (this.shouldLog('warn')) {
      console.warn(this.format('warn', context, message), ...args);
    }
  }

  error(context: string, message: string, ...args: unknown[]): void {
    if (this.shouldLog('error')) {
      console.error(this.format('error', context, message), ...args);
    }
  }
}

