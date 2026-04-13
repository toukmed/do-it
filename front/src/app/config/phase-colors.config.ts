import { PomodoroPhase } from '../models/pomodoro.model';

export interface PhaseColorConfig {
  text: string;
  ring: string;
  ringTrack: string;
  bg: string;
  dot: string;
  activeButton: string;
  widgetBg: string;
  mobileBg: string;
}

export const PHASE_COLORS: Record<PomodoroPhase, PhaseColorConfig> = {
  WORK: {
    text:         'phase-work',
    ring:         'phase-work-ring',
    ringTrack:    'phase-work-track',
    bg:           'phase-work-bg',
    dot:          'phase-work-dot',
    activeButton: 'phase-work-btn',
    widgetBg:     'phase-work-widget',
    mobileBg:     'phase-work-bg',
  },
  SHORT_BREAK: {
    text:         'phase-short-break',
    ring:         'phase-short-break-ring',
    ringTrack:    'phase-short-break-track',
    bg:           'phase-short-break-bg',
    dot:          'phase-short-break-dot',
    activeButton: 'phase-short-break-btn',
    widgetBg:     'phase-short-break-widget',
    mobileBg:     'phase-short-break-bg',
  },
  LONG_BREAK: {
    text:         'phase-long-break',
    ring:         'phase-long-break-ring',
    ringTrack:    'phase-long-break-track',
    bg:           'phase-long-break-bg',
    dot:          'phase-long-break-dot',
    activeButton: 'phase-long-break-btn',
    widgetBg:     'phase-long-break-widget',
    mobileBg:     'phase-long-break-bg',
  },
};

