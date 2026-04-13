import { Component } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { ThemeService } from '../../services/theme.service';
import { PomodoroService } from '../../services/pomodoro.service';
import { PHASE_COLORS, PhaseColorConfig } from '../../config/phase-colors.config';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, CommonModule],
  templateUrl: './layout.component.html',
  styleUrl: './layout.component.scss'
})
export class LayoutComponent {
  sidebarOpen = false;

  constructor(
    public authService: AuthService,
    public themeService: ThemeService,
    public pomodoroService: PomodoroService
  ) {}

  toggleSidebar(): void {
    this.sidebarOpen = !this.sidebarOpen;
  }

  logout(): void {
    this.authService.logout();
  }

  get phaseColors(): PhaseColorConfig {
    return PHASE_COLORS[this.pomodoroService.phase()];
  }
}
