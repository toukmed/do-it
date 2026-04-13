import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./components/login/login.component').then(m => m.LoginComponent) },
  { path: 'register', loadComponent: () => import('./components/register/register.component').then(m => m.RegisterComponent) },
  {
    path: '',
    loadComponent: () => import('./components/layout/layout.component').then(m => m.LayoutComponent),
    canActivate: [authGuard],
    children: [
      { path: 'calendar', loadComponent: () => import('./components/todo-calendar/todo-calendar.component').then(m => m.TodoCalendarComponent) },
      { path: 'todos/:id', loadComponent: () => import('./components/todo-detail/todo-detail.component').then(m => m.TodoDetailComponent) },
      { path: 'kanban', loadComponent: () => import('./components/kanban-board/kanban-board.component').then(m => m.KanbanBoardComponent) },
      { path: 'pomodoro', loadComponent: () => import('./components/pomodoro/pomodoro.component').then(m => m.PomodoroComponent) },
      { path: 'learning', loadComponent: () => import('./components/learning-hub/learning-hub.component').then(m => m.LearningHubComponent) },
      { path: 'settings', loadComponent: () => import('./components/settings/settings.component').then(m => m.SettingsComponent) },
      { path: '', redirectTo: 'calendar', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'calendar' }
];
