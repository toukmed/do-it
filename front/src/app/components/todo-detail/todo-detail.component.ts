import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TodoService } from '../../services/todo.service';
import { MilestoneService } from '../../services/milestone.service';
import { ToastService } from '../../services/toast.service';
import { Todo, TodoStatus, TodoOccurrence, Milestone, MilestoneRequest } from '../../models/todo.model';
import { SpinnerComponent } from '../spinner/spinner.component';
import { ProgressColorPipe } from '../../pipes/progress-color.pipe';
import { StatusBadgePipe } from '../../pipes/status-badge.pipe';
import { StatusLabelPipe } from '../../pipes/status-label.pipe';
import { ConfirmDialogComponent } from '../confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-todo-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, SpinnerComponent, ProgressColorPipe, StatusBadgePipe, StatusLabelPipe, ConfirmDialogComponent],
  templateUrl: './todo-detail.component.html',
  styleUrl: './todo-detail.component.scss'
})
export class TodoDetailComponent implements OnInit {
  todo: Todo | null = null;
  loading = true;
  newMilestoneTitle = '';
  addingMilestone = false;
  /** occurrenceId passed from calendar via query param */
  selectedOccurrenceId: number | null = null;
  showDeleteMilestoneConfirm = false;
  milestoneToDeleteId: number | null = null;

  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly todoService = inject(TodoService);
  private readonly milestoneService = inject(MilestoneService);
  private readonly toastService = inject(ToastService);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.selectedOccurrenceId = Number(this.route.snapshot.queryParamMap.get('occurrenceId')) || null;
    if (id) {
      this.loadTodo(id);
    }
  }

  loadTodo(id: number): void {
    this.loading = true;
    this.todoService.getTodoById(id).subscribe({
      next: (todo) => {
        this.todo = todo;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.toastService.error('Tâche introuvable');
        this.router.navigate(['/todos']);
      }
    });
  }

  addMilestone(): void {
    if (!this.todo || !this.newMilestoneTitle.trim()) return;
    this.addingMilestone = true;
    const request: MilestoneRequest = {
      title: this.newMilestoneTitle.trim(),
      completed: false
    };
    this.milestoneService.addMilestone(this.todo.id, request).subscribe({
      next: () => {
        this.newMilestoneTitle = '';
        this.addingMilestone = false;
        this.loadTodo(this.todo!.id);
        this.toastService.success('Jalon ajouté');
      },
      error: () => {
        this.addingMilestone = false;
        this.toastService.error('Erreur lors de l\'ajout du jalon');
      }
    });
  }

  toggleMilestone(milestone: Milestone): void {
    const request: MilestoneRequest = {
      title: milestone.title,
      completed: !milestone.completed
    };
    this.milestoneService.updateMilestone(milestone.id, request).subscribe({
      next: () => {
        this.loadTodo(this.todo!.id);
        this.toastService.success(request.completed ? 'Jalon complété ✓' : 'Jalon réouvert');
      },
      error: () => this.toastService.error('Erreur lors de la mise à jour')
    });
  }

  deleteMilestone(milestoneId: number): void {
    this.milestoneToDeleteId = milestoneId;
    this.showDeleteMilestoneConfirm = true;
  }

  confirmDeleteMilestone(): void {
    if (this.milestoneToDeleteId === null) return;
    this.milestoneService.deleteMilestone(this.milestoneToDeleteId).subscribe({
      next: () => {
        this.loadTodo(this.todo!.id);
        this.toastService.success('Jalon supprimé');
      },
      error: () => this.toastService.error('Erreur lors de la suppression')
    });
    this.closeDeleteMilestoneConfirm();
  }

  closeDeleteMilestoneConfirm(): void {
    this.showDeleteMilestoneConfirm = false;
    this.milestoneToDeleteId = null;
  }

  changeStatus(status: TodoStatus): void {
    if (!this.todo) return;
    this.todoService.updateTodoStatus(this.todo.id, status).subscribe({
      next: () => {
        this.loadTodo(this.todo!.id);
        this.toastService.success('Statut mis à jour');
      },
      error: () => this.toastService.error('Erreur lors de la mise à jour du statut')
    });
  }

  changeOccurrenceStatus(occurrence: TodoOccurrence, status: TodoStatus): void {
    if (!this.todo) return;
    this.todoService.updateOccurrenceStatus(this.todo.id, occurrence.id, status).subscribe({
      next: (updated) => {
        this.todo = updated;
        this.toastService.success('Statut de l\'occurrence mis à jour');
      },
      error: () => this.toastService.error('Erreur lors de la mise à jour du statut de l\'occurrence')
    });
  }

  getOccurrenceStatus(occ: TodoOccurrence): TodoStatus {
    return occ.currentStatus ?? 'TODO';
  }

  getOccurrenceStatusIcon(occ: TodoOccurrence): string {
    if (occ.isCompleted === true) return '✅';
    if (occ.isCompleted === false) return '❌';
    const s = occ.currentStatus ?? 'TODO';
    const icons: Record<string, string> = { TODO: '⭕', IN_PROGRESS: '🔄', PAUSED: '⏸', DONE: '✅' };
    return icons[s] ?? '⭕';
  }

  isSelectedOccurrence(occ: TodoOccurrence): boolean {
    return this.selectedOccurrenceId !== null && occ.id === this.selectedOccurrenceId;
  }

  isRecurring(): boolean {
    return !!this.todo && this.todo.recurrenceType !== 'NONE';
  }

  getAllStatuses(): { value: TodoStatus; label: string }[] {
    return [
      { value: 'TODO', label: 'À faire' },
      { value: 'IN_PROGRESS', label: 'En cours' },
      { value: 'PAUSED', label: 'En pause' },
      { value: 'DONE', label: 'Terminé' }
    ];
  }

  getCompletedCount(): number {
    if (!this.todo?.milestones) return 0;
    return this.todo.milestones.filter(m => m.completed).length;
  }
}
