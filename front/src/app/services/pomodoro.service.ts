import { Injectable, signal, computed, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { PomodoroPhase, PomodoroSessionRequest } from '../models/pomodoro.model';
import { NotificationService } from './notification.service';
import { ToastService } from './toast.service';
import { AuthService } from './auth.service';
import { LoggingService } from './logging.service';
import { environment } from '../../environments/environment';

interface PersistedState {
  phase: PomodoroPhase;
  endTime: number; // epoch ms
  totalTime: number; // seconds
  isRunning: boolean;
  sessionsCompleted: number;
  pausedRemaining: number | null; // seconds remaining when paused
}

const STORAGE_KEY = 'pomodoro-state';
const API_URL = `${environment.apiUrl}/pomodoro/sessions`;

@Injectable({
  providedIn: 'root'
})
export class PomodoroService implements OnDestroy {
  private readonly CTX = 'PomodoroService';
  // Core state signals
  private _phase = signal<PomodoroPhase>('WORK');
  private _timeRemaining = signal<number>(25 * 60);
  private _totalTime = signal<number>(25 * 60);
  private _isRunning = signal<boolean>(false);
  private _sessionsCompleted = signal<number>(0);
  private _focusMode = signal<boolean>(false);

  // Public readonly signals
  readonly phase = this._phase.asReadonly();
  readonly timeRemaining = this._timeRemaining.asReadonly();
  readonly totalTime = this._totalTime.asReadonly();
  readonly isRunning = this._isRunning.asReadonly();
  readonly sessionsCompleted = this._sessionsCompleted.asReadonly();
  readonly focusMode = this._focusMode.asReadonly();

  readonly progress = computed(() => {
    const total = this._totalTime();
    const remaining = this._timeRemaining();
    if (total === 0) return 0;
    return Math.round(((total - remaining) / total) * 100);
  });

  readonly formattedTime = computed(() => {
    const seconds = this._timeRemaining();
    const m = Math.floor(seconds / 60);
    const s = seconds % 60;
    return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;
  });

  readonly phaseLabel = computed(() => {
    switch (this._phase()) {
      case 'WORK': return 'Travail';
      case 'SHORT_BREAK': return 'Pause courte';
      case 'LONG_BREAK': return 'Pause longue';
    }
  });

  readonly sessionsUntilLongBreak = computed(() => {
    return 4 - (this._sessionsCompleted() % 4);
  });

  readonly hasActiveSession = computed(() => {
    return this._isRunning() || this._timeRemaining() < this._totalTime();
  });

  private intervalId: any = null;
  private audio: HTMLAudioElement | null = null;

  constructor(
    private http: HttpClient,
    private notificationService: NotificationService,
    private toastService: ToastService,
    private authService: AuthService,
    private logger: LoggingService
  ) {
    this.restoreState();
    this.initAudio();
  }

  ngOnDestroy(): void {
    this.clearInterval();
  }

  private initAudio(): void {
    try {
      this.audio = new Audio();
      this.audio.src = '/bell.wav';
      this.audio.load();
    } catch {
      this.logger.warn(this.CTX, 'Impossible de charger le son (audio non disponible)');
    }
  }

  private playSound(): void {
    if (this.audio) {
      this.audio.currentTime = 0;
      this.audio.play().catch(() => {});
    }
  }

  private getDuration(phase: PomodoroPhase): number {
    const user = this.authService.user();
    switch (phase) {
      case 'WORK': return (user?.pomodoroDuration || 25) * 60;
      case 'SHORT_BREAK': return (user?.shortBreakDuration || 5) * 60;
      case 'LONG_BREAK': return (user?.longBreakDuration || 15) * 60;
    }
  }

  start(): void {
    if (this._isRunning()) return;
    this.logger.info(this.CTX, `Démarrage du timer — phase: ${this._phase()}`);
    this.notificationService.requestPermission();
    this._isRunning.set(true);
    this.persistState();
    this.startTicking();
  }

  pause(): void {
    this.logger.info(this.CTX, `Pause — phase: ${this._phase()}, temps restant: ${this._timeRemaining()}s`);
    this._isRunning.set(false);
    this.clearInterval();
    this.persistState();
  }

  reset(): void {
    this.logger.info(this.CTX, `Réinitialisation — phase: ${this._phase()}`);
    this.clearInterval();
    const duration = this.getDuration(this._phase());
    this._timeRemaining.set(duration);
    this._totalTime.set(duration);
    this._isRunning.set(false);
    this.persistState();
  }

  skip(): void {
    this.logger.info(this.CTX, `Phase ignorée : ${this._phase()}`);
    this.clearInterval();
    this.advancePhase();
  }

  setPhase(phase: PomodoroPhase): void {
    this.logger.info(this.CTX, `Changement de phase manuel → ${phase}`);
    this.clearInterval();
    this._phase.set(phase);
    const duration = this.getDuration(phase);
    this._timeRemaining.set(duration);
    this._totalTime.set(duration);
    this._isRunning.set(false);
    this.persistState();
  }

   toggleFocusMode(): void {
    this._focusMode.update(v => !v);
    this.logger.debug(this.CTX, `Mode focus : ${this._focusMode()}`);
  }

  exitFocusMode(): void {
    this._focusMode.set(false);
  }

  /** Called when settings change — update durations if timer is reset */
  refreshDurations(): void {
    if (!this._isRunning() && this._timeRemaining() === this._totalTime()) {
      const duration = this.getDuration(this._phase());
      this._timeRemaining.set(duration);
      this._totalTime.set(duration);
      this.persistState();
    }
  }

  private startTicking(): void {
    this.clearInterval();
    this.intervalId = setInterval(() => {
      const remaining = this._timeRemaining();
      if (remaining <= 1) {
        this._timeRemaining.set(0);
        this.onPhaseComplete();
      } else {
        this._timeRemaining.set(remaining - 1);
      }
    }, 1000);
  }

  private onPhaseComplete(): void {
    this.clearInterval();
    this._isRunning.set(false);
    this.playSound();

    const completedPhase = this._phase();
    this.logger.info(this.CTX, `Phase terminée : ${completedPhase} (sessions: ${this._sessionsCompleted()})`);

     // Log session to backend
     const request: PomodoroSessionRequest = {
       type: completedPhase,
       durationMinutes: Math.round(this._totalTime() / 60)
     };
     this.http.post(API_URL, request).subscribe({
       next: () => this.logger.debug(this.CTX, 'Session Pomodoro sauvegardée en base'),
       error: err => this.logger.error(this.CTX, `Erreur sauvegarde session Pomodoro : ${err.status}`)
     });

    // Desktop notification
    const phaseLabel = this.phaseLabel();
    if (completedPhase === 'WORK') {
      this._sessionsCompleted.update(n => n + 1);
      this.notificationService.notify('🍅 Pomodoro terminé !', `Session de travail terminée. C'est l'heure de la pause !`);
      this.toastService.success('Pomodoro terminé ! Prenez une pause 🎉');
    } else {
      this.notificationService.notify('⏰ Pause terminée !', `${phaseLabel} terminée. Prêt à travailler !`);
      this.toastService.info('Pause terminée ! Au travail 💪');
    }

    this.advancePhase();
  }

  private advancePhase(): void {
    const current = this._phase();
    let next: PomodoroPhase;

    if (current === 'WORK') {
      next = (this._sessionsCompleted() % 4 === 0 && this._sessionsCompleted() > 0)
        ? 'LONG_BREAK' : 'SHORT_BREAK';
    } else {
      next = 'WORK';
    }

    this.logger.debug(this.CTX, `Avancement de phase : ${current} → ${next}`);
    this._phase.set(next);
    const duration = this.getDuration(next);
    this._timeRemaining.set(duration);
    this._totalTime.set(duration);
    this._isRunning.set(false);
    this.persistState();
  }

   private persistState(): void {
     const state: PersistedState = {
       phase: this._phase(),
       endTime: this._isRunning() ? Date.now() + this._timeRemaining() * 1000 : 0,
       totalTime: this._totalTime(),
       isRunning: this._isRunning(),
       sessionsCompleted: this._sessionsCompleted(),
       pausedRemaining: this._isRunning() ? null : this._timeRemaining()
     };
     localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
   }

   private restoreState(): void {
     try {
       const raw = localStorage.getItem(STORAGE_KEY);
       if (!raw) {
         this.logger.debug(this.CTX, 'Aucun état Pomodoro persisté — démarrage à zéro');
         return;
       }

       const state: PersistedState = JSON.parse(raw);
       this.logger.debug(this.CTX, `Restauration de l'état Pomodoro — phase: ${state.phase}, running: ${state.isRunning}`);
       this._phase.set(state.phase);
       this._totalTime.set(state.totalTime);
       this._sessionsCompleted.set(state.sessionsCompleted);

       if (state.isRunning) {
         const remaining = Math.round((state.endTime - Date.now()) / 1000);
         if (remaining > 0) {
           this.logger.info(this.CTX, `Timer repris — ${remaining}s restantes`);
           this._timeRemaining.set(remaining);
           this._isRunning.set(true);
           this.startTicking();
         } else {
           this.logger.info(this.CTX, "Timer expiré pendant l'absence — complétion automatique");
           this._timeRemaining.set(0);
           this.onPhaseComplete();
         }
       } else {
         this._timeRemaining.set(state.pausedRemaining ?? state.totalTime);
         this._isRunning.set(false);
       }
     } catch (err) {
       this.logger.warn(this.CTX, `Erreur restauration état Pomodoro : ${err}`);
       localStorage.removeItem(STORAGE_KEY);
     }
   }

  private clearInterval(): void {
    if (this.intervalId) {
      clearInterval(this.intervalId);
      this.intervalId = null;
    }
  }
}

