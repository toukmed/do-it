import { Component, DestroyRef, inject, OnInit } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CdkDragDrop, DragDropModule, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { TodoService } from '../../services/todo.service';
import { ToastService } from '../../services/toast.service';
import { CelebrationService } from '../../services/celebration.service';
import { Todo, TodoStatus, TodoRequest } from '../../models/todo.model';
import { TodoFormComponent } from '../todo-form/todo-form.component';
import { SpinnerComponent } from '../spinner/spinner.component';
import { ProgressColorPipe } from '../../pipes/progress-color.pipe';
import { CriticityColorPipe, CriticityLabelPipe } from '../../pipes/criticality.pipe';
import { ConfirmDialogComponent } from '../confirm-dialog/confirm-dialog.component';

interface KanbanColumn {
  status: TodoStatus;
  label: string;
  color: string;
  headerBg: string;
  todos: Todo[];
}

@Component({
  selector: 'app-kanban-board',
  standalone: true,
  imports: [CommonModule, DragDropModule, RouterLink, TodoFormComponent, SpinnerComponent, ProgressColorPipe, CriticityColorPipe, CriticityLabelPipe, ConfirmDialogComponent],
  templateUrl: './kanban-board.component.html',
  styleUrl: './kanban-board.component.scss'
})
export class KanbanBoardComponent implements OnInit {
  columns: KanbanColumn[] = [
    { status: 'TODO',        label: 'À faire',   color: 'kanban-col--todo',        headerBg: 'kanban-col-header--todo',        todos: [] },
    { status: 'IN_PROGRESS', label: 'En cours',  color: 'kanban-col--in-progress', headerBg: 'kanban-col-header--in-progress', todos: [] },
    { status: 'PAUSED',      label: 'En pause',  color: 'kanban-col--paused',      headerBg: 'kanban-col-header--paused',      todos: [] },
    { status: 'DONE',        label: 'Terminé',   color: 'kanban-col--done',        headerBg: 'kanban-col-header--done',        todos: [] }
  ];
  loading = true;
  connectedLists: string[] = [];
  showForm = false;
  editingTodo: Todo | null = null;
  showDeleteConfirm = false;
  todoToDeleteId: number | null = null;

  private readonly todoService      = inject(TodoService);
  private readonly toastService     = inject(ToastService);
  private readonly celebrationService = inject(CelebrationService);
  private readonly destroyRef       = inject(DestroyRef);

  constructor() {}

  ngOnInit(): void {
    this.connectedLists = this.columns.map((_, i) => 'column-' + i);
    this.loadTodos();
  }

  loadTodos(): void {
    this.loading = true;
    this.todoService.getAllTodos().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (todos) => {
        this.columns.forEach(col => col.todos = []);
        todos.forEach(todo => {
          const col = this.columns.find(c => c.status === todo.status);
          if (col) col.todos.push(todo);
        });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.toastService.error('Erreur lors du chargement');
      }
    });
  }

  openCreateForm(): void {
    this.editingTodo = null;
    this.showForm = true;
  }

  openEditForm(todo: Todo): void {
    this.editingTodo = todo;
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.editingTodo = null;
  }

  onSave(request: TodoRequest): void {
    if (this.editingTodo) {
      this.todoService.updateTodo(this.editingTodo.id, request).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          this.closeForm();
          this.loadTodos();
          this.toastService.success('Tâche mise à jour');
        },
        error: () => this.toastService.error('Erreur lors de la mise à jour')
      });
    } else {
      this.todoService.createTodo(request).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          this.closeForm();
          this.loadTodos();
          this.toastService.success('Tâche créée');
        },
        error: () => this.toastService.error('Erreur lors de la création')
      });
    }
  }

  deleteTodo(id: number): void {
    this.todoToDeleteId = id;
    this.showDeleteConfirm = true;
  }

  confirmDelete(): void {
    if (this.todoToDeleteId === null) return;
    this.todoService.deleteTodo(this.todoToDeleteId).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.loadTodos();
        this.toastService.success('Tâche supprimée');
      },
      error: () => this.toastService.error('Erreur lors de la suppression')
    });
    this.closeDeleteConfirm();
  }

  closeDeleteConfirm(): void {
    this.showDeleteConfirm = false;
    this.todoToDeleteId = null;
  }

  drop(event: CdkDragDrop<Todo[]>, targetColumn: KanbanColumn): void {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      const todo = event.previousContainer.data[event.previousIndex];
      const wasNotDone = todo.status !== 'DONE';
      transferArrayItem(event.previousContainer.data, event.container.data, event.previousIndex, event.currentIndex);

      if (targetColumn.status === 'DONE' && wasNotDone) {
        const cardEl = event.item.element.nativeElement as HTMLElement;
        this.triggerCelebration(cardEl);
      }

      // Update status on the backend
      this.todoService.updateTodoStatus(todo.id, targetColumn.status).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          todo.status = targetColumn.status;
          this.toastService.success(`Déplacé vers "${targetColumn.label}"`);
        },
        error: () => {
          this.toastService.error('Erreur lors du déplacement');
          this.loadTodos(); // Revert
        }
      });
    }
  }

  getAllStatuses(): { value: TodoStatus; label: string }[] {
    return [
      { value: 'TODO',        label: '⬜ À faire'   },
      { value: 'IN_PROGRESS', label: '🔵 En cours'  },
      { value: 'PAUSED',      label: '🟡 En pause'  },
      { value: 'DONE',        label: '✅ Terminé'   }
    ];
  }

  getNextStatuses(current: TodoStatus): { value: TodoStatus; label: string }[] {
    return this.getAllStatuses().filter(s => s.value !== current);
  }

  changeStatus(todo: Todo, status: TodoStatus, trigger?: EventTarget): void {
    const wasNotDone = todo.status !== 'DONE';

    if (status === 'DONE' && wasNotDone) {
      const cardEl = (trigger as HTMLElement)?.closest?.('.kanban-card') as HTMLElement | null;
      this.triggerCelebration(cardEl);
    }

    this.todoService.updateTodoStatus(todo.id, status).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.loadTodos();
        this.toastService.success('Statut mis à jour');
      },
      error: () => this.toastService.error('Erreur lors de la mise à jour')
    });
  }

  /** Fires confetti + card bounce animation */
  private triggerCelebration(cardEl: HTMLElement | null): void {
    this.celebrationService.celebrate(cardEl ?? undefined);

    if (cardEl) {
      cardEl.classList.add('kanban-card--celebrating');
      setTimeout(() => cardEl.classList.remove('kanban-card--celebrating'), 900);
    }
  }
}
