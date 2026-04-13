export type PomodoroPhase = 'WORK' | 'SHORT_BREAK' | 'LONG_BREAK';

export interface PomodoroSessionRequest {
  type: PomodoroPhase;
  durationMinutes: number;
}

export interface PomodoroSessionResponse {
  id: number;
  type: PomodoroPhase;
  durationMinutes: number;
  startedAt: string;
  completedAt: string;
}

