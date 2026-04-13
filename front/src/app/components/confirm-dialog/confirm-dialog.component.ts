import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="modal-overlay" (click)="onCancel()">
      <div class="modal-content confirm-dialog" (click)="$event.stopPropagation()">
        <div class="confirm-dialog__icon">
          <svg width="28" height="28" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M12 9v2m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
          </svg>
        </div>
        <h3 class="modal-title">{{ title }}</h3>
        <p class="modal-body">{{ message }}</p>
        <div class="modal-actions">
          <button (click)="onCancel()" class="btn-secondary">Annuler</button>
          <button (click)="onConfirm()" class="btn-danger btn-danger--solid">
            <svg width="14" height="14" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
            </svg>
            Supprimer
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .confirm-dialog {
      max-width: 420px;
      text-align: center;
    }

    .confirm-dialog__icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 56px;
      height: 56px;
      border-radius: 50%;
      background: var(--color-danger-light);
      color: var(--color-danger);
      margin: 0 auto var(--space-4) auto;
    }

    .modal-title {
      text-align: center;
    }

    .modal-body {
      text-align: center;
    }

    .modal-actions {
      justify-content: center;
      gap: var(--space-3);
    }

    .btn-danger--solid {
      background: var(--color-danger) !important;
      color: #fff !important;
      border-color: transparent !important;
    }

    .btn-danger--solid:hover:not(:disabled) {
      background: #dc2626 !important;
      box-shadow: var(--shadow-md) !important;
      transform: translateY(-1px) !important;
    }
  `]
})
export class ConfirmDialogComponent {
  @Input() title = 'Confirmer la suppression';
  @Input() message = 'Cette action est irréversible. Voulez-vous vraiment supprimer cet élément ?';
  @Output() confirmed = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  onConfirm(): void { this.confirmed.emit(); }
  onCancel():  void { this.cancelled.emit(); }
}

