import { Component, DestroyRef, inject, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SettingsService } from '../../services/settings.service';
import { ToastService } from '../../services/toast.service';
import { AuthService } from '../../services/auth.service';
import { PomodoroService } from '../../services/pomodoro.service';
import { UserSettings } from '../../models/user.model';
import { SpinnerComponent } from '../spinner/spinner.component';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [CommonModule, FormsModule, SpinnerComponent],
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.scss'
})
export class SettingsComponent implements OnInit {
  pomodoroDuration = 25;
  shortBreakDuration = 5;
  longBreakDuration = 15;
  saving = false;
  loading = true;

  private readonly settingsService = inject(SettingsService);
  private readonly toastService = inject(ToastService);
  private readonly authService = inject(AuthService);
  private readonly pomodoroService = inject(PomodoroService);
  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.loadSettings();
  }

  loadSettings(): void {
    this.loading = true;
    this.settingsService.getSettings().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (settings) => {
        this.pomodoroDuration = settings.pomodoroDuration;
        this.shortBreakDuration = settings.shortBreakDuration;
        this.longBreakDuration = settings.longBreakDuration;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.toastService.error('Erreur lors du chargement des paramètres');
      }
    });
  }

  save(): void {
    if (this.pomodoroDuration < 1 || this.pomodoroDuration > 120) {
      this.toastService.warning('La durée Pomodoro doit être entre 1 et 120 minutes');
      return;
    }
    if (this.shortBreakDuration < 1 || this.shortBreakDuration > 60) {
      this.toastService.warning('La durée de pause courte doit être entre 1 et 60 minutes');
      return;
    }
    if (this.longBreakDuration < 1 || this.longBreakDuration > 60) {
      this.toastService.warning('La durée de pause longue doit être entre 1 et 60 minutes');
      return;
    }

    this.saving = true;
    const request: UserSettings = {
      pomodoroDuration: this.pomodoroDuration,
      shortBreakDuration: this.shortBreakDuration,
      longBreakDuration: this.longBreakDuration
    };

    this.settingsService.updateSettings(request).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving = false;
        this.toastService.success('Paramètres sauvegardés ✓');
        // Refresh auth user to propagate new settings
        this.authService.checkAuthStatus().pipe(takeUntilDestroyed(this.destroyRef)).subscribe();
        // Refresh pomodoro durations
        this.pomodoroService.refreshDurations();
      },
      error: () => {
        this.saving = false;
        this.toastService.error('Erreur lors de la sauvegarde');
      }
    });
  }
}
