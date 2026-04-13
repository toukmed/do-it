import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-pomodoro-conflict-modal',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="modal-overlay">
      <div class="modal-content">
        <h3 class="modal-title">🍅 Pomodoro actif</h3>
        <p class="modal-body">
          Un Pomodoro est déjà en cours sur la tâche <strong>{{ currentTodoTitle }}</strong>.
          Voulez-vous le remplacer par un nouveau Pomodoro sur cette tâche ?
        </p>
        <div class="modal-actions">
          <button (click)="onNo()" class="btn-secondary">Non, garder l'autre</button>
          <button (click)="onYes()" class="btn-primary">Oui, remplacer</button>
        </div>
      </div>
    </div>
  `,
})
export class PomodoroConflictModalComponent {
  @Input() currentTodoTitle: string = '';
  @Output() confirm = new EventEmitter<boolean>();

  onYes(): void { this.confirm.emit(true); }
  onNo():  void { this.confirm.emit(false); }
}

