import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  imports: [CommonModule],
  styles: [`
    .toast-container {
      position: fixed;
      top: 16px;
      right: 16px;
      z-index: 500;
      display: flex;
      flex-direction: column;
      gap: 8px;
      max-width: 360px;
      width: 100%;
      pointer-events: none;
    }
    .toast {
      pointer-events: auto;
      border-radius: 10px;
      box-shadow: 0 10px 25px rgba(0,0,0,.15);
      padding: 12px 14px;
      display: flex;
      align-items: center;
      gap: 10px;
      animation: slideIn 0.3s ease-out;
      font-size: 13px;
      font-weight: 500;
    }
    @keyframes slideIn {
      from { transform: translateX(100%); opacity: 0; }
      to   { transform: translateX(0);    opacity: 1; }
    }
    .toast--success { background: #10b981; color: white; }
    .toast--error   { background: #ef4444; color: white; }
    .toast--warning { background: #f59e0b; color: white; }
    .toast--info    { background: #0ea5e9; color: white; }
    .toast__icon    { flex-shrink: 0; }
    .toast__msg     { flex: 1; }
    .toast__close   { flex-shrink: 0; opacity: .75; cursor: pointer; background: none; border: none; color: inherit; padding: 0; line-height: 1; }
    .toast__close:hover { opacity: 1; }
  `],
  template: `
    <div class="toast-container">
      @for (toast of toastService.allToasts(); track toast.id) {
        <div class="toast" [class]="'toast--' + toast.type">
          <div class="toast__icon">
            @switch (toast.type) {
              @case ('success') {
                <svg width="18" height="18" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M5 13l4 4L19 7"/>
                </svg>
              }
              @case ('error') {
                <svg width="18" height="18" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
                </svg>
              }
              @case ('warning') {
                <svg width="18" height="18" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L3.34 16.5c-.77.833.192 2.5 1.732 2.5z"/>
                </svg>
              }
              @default {
                <svg width="18" height="18" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
              }
            }
          </div>
          <p class="toast__msg">{{ toast.message }}</p>
          <button class="toast__close" (click)="toastService.dismiss(toast.id)">
            <svg width="14" height="14" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
            </svg>
          </button>
        </div>
      }
    </div>
  `
})
export class ToastContainerComponent {
  constructor(public toastService: ToastService) {}
}

