import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { PomodoroService } from '../../services/pomodoro.service';
import { PomodoroPhase } from '../../models/pomodoro.model';
import { PHASE_COLORS, PhaseColorConfig } from '../../config/phase-colors.config';

@Component({
  selector: 'app-pomodoro',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './pomodoro.component.html',
  styleUrl: './pomodoro.component.scss'
})
export class PomodoroComponent implements OnInit {
  readonly pomodoroService = inject(PomodoroService);

  ngOnInit(): void {
    // ...existing code...
  }

  startPomodoro(): void {
    if (this.pomodoroService.isRunning()) return;
    this.pomodoroService.start();
  }


  setPhase(phase: PomodoroPhase): void {
    this.pomodoroService.setPhase(phase);
  }

  get phaseColors(): PhaseColorConfig {
    return PHASE_COLORS[this.pomodoroService.phase()];
  }

  getPhaseButtonClass(phase: PomodoroPhase): string {
    const isActive = this.pomodoroService.phase() === phase;
    return isActive
      ? 'phase-tab active ' + PHASE_COLORS[phase].activeButton
      : 'phase-tab';
  }

  getStrokeDashoffset(): number {
    const circumference = 2 * Math.PI * 120;
    return circumference - (this.pomodoroService.progress() / 100) * circumference;
  }

  getCircumference(): number {
    return 2 * Math.PI * 120;
  }

  getSessionDots(): boolean[] {
    const completed = this.pomodoroService.sessionsCompleted() % 4;
    return [0, 1, 2, 3].map(i => i < completed);
  }
}
