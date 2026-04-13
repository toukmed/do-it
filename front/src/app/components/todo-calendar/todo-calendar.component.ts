import { Component, DestroyRef, inject, OnInit, signal, ViewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { CalendarOptions, EventInput } from '@fullcalendar/core';
import { FullCalendarModule, FullCalendarComponent } from '@fullcalendar/angular';
import dayGridPlugin from '@fullcalendar/daygrid';
import timeGridPlugin from '@fullcalendar/timegrid';
import interactionPlugin from '@fullcalendar/interaction';

import { TodoService } from '../../services/todo.service';
import { ToastService } from '../../services/toast.service';
import { Todo, TodoOccurrence } from '../../models/todo.model';
import { SpinnerComponent } from '../spinner/spinner.component';
import { getCriticalityColor } from '../../config/criticality-colors.config';

@Component({
  selector: 'app-todo-calendar',
  standalone: true,
  imports: [CommonModule, FullCalendarModule, SpinnerComponent],
  template: `
    <div style="display:flex;flex-direction:column;gap:16px">
      <!-- View selector -->
      <div class="calendar-view-tabs">
        <button (click)="changeView('timeGridDay')"
                class="calendar-view-tab" [class.active]="currentView() === 'timeGridDay'">
          📅 Jour
        </button>
        <button (click)="changeView('timeGridWeek')"
                class="calendar-view-tab" [class.active]="currentView() === 'timeGridWeek'">
          📆 Semaine
        </button>
        <button (click)="changeView('dayGridMonth')"
                class="calendar-view-tab" [class.active]="currentView() === 'dayGridMonth'">
          📊 Mois
        </button>
      </div>

      @if (loading()) { <app-spinner [centered]="true" /> }

      @if (!loading()) {
        <div class="card-padded">
          <full-calendar #calendar [options]="calendarOptions" />
        </div>
      }
    </div>
  `,
  styles: []
})
export class TodoCalendarComponent implements OnInit {
  @ViewChild('calendar') calendarComponent!: FullCalendarComponent;

  todos: Todo[] = [];
  loading = signal(true);
  currentView = signal<'timeGridDay' | 'timeGridWeek' | 'dayGridMonth'>('timeGridWeek');

  private readonly todoService = inject(TodoService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly router = inject(Router);

   calendarOptions: CalendarOptions = {
     initialView: 'timeGridWeek',
     headerToolbar: {
       left: 'prev,next today',
       center: 'title',
       right: ''
     },
     plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
     events: [],
     eventClick: (info) => this.onEventClick(info.event),
     slotMinTime: '08:00:00',
     slotMaxTime: '24:00:00',
     height: 'auto',
     contentHeight: 'auto',
     locale: 'fr'
   };

  ngOnInit(): void {
    this.loadTodos();
  }

  loadTodos(): void {
    this.loading.set(true);
    this.todoService.getAllTodos().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (todos) => {
        this.todos = todos;
        this.calendarOptions = {
          ...this.calendarOptions,
          events: this.generateEvents()
        };
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.toastService.error('Erreur lors du chargement des tâches');
      }
    });
  }

  changeView(view: 'timeGridDay' | 'timeGridWeek' | 'dayGridMonth'): void {
    this.currentView.set(view);
    const calendarApi = this.calendarComponent?.getApi();
    if (calendarApi) {
      calendarApi.changeView(view);
    }
  }

   private generateEvents(): EventInput[] {
     const events: EventInput[] = [];

     for (const todo of this.todos) {
       // Todos récurrents : afficher chaque occurrence
       if (todo.occurrences && todo.occurrences.length > 0) {
         for (const occ of todo.occurrences) {
           events.push(this.createOccurrenceEvent(todo, occ));
         }
       } else if (todo.startTime) {
         events.push(this.createTimedEvent(todo));
       } else if (todo.dueDate) {
         events.push(this.createAllDayEvent(todo));
       }
     }

     return events;
   }

   private createOccurrenceEvent(todo: Todo, occ: TodoOccurrence): EventInput {
     const icon = occ.isCompleted === true
       ? '✅'
       : occ.isCompleted === false
         ? '❌'
         : this.getStatusIcon(occ.currentStatus ?? todo.status);

     let start: string;
     let end: string | undefined;
     let allDay = false;

     if (todo.startTime) {
       // Combiner la date de l'occurrence avec l'heure du startTime original
       const timePart = todo.startTime.split('T')[1]; // HH:mm:ss[.sss][Z|+offset]
       start = `${occ.occurrenceDate}T${timePart}`;
       if (todo.estimatedDuration) {
         end = new Date(new Date(start).getTime() + todo.estimatedDuration * 60000).toISOString();
       }
     } else {
       start = occ.occurrenceDate;
       allDay = true;
     }

     const color = this.getTodoColor(todo);

     return {
       id: `todo-${todo.id}-occ-${occ.id}`,
       title: `${icon} ${todo.title}`,
       start,
       end,
       allDay,
       backgroundColor: occ.isCompleted === true ? '#6b7280' : color,
       borderColor: occ.isCompleted === true ? '#6b7280' : color,
       classNames: ['fc-event-custom', occ.isCompleted === true ? 'fc-event-done' : occ.isCompleted === false ? 'fc-event-missed' : ''],
       extendedProps: {
         todoId: todo.id,
         occurrenceId: occ.id,
         criticality: todo.criticality,
         labels: todo.labels ?? []
       }
     };
   }

   private createTimedEvent(todo: Todo): EventInput {
     const endTime = todo.startTime && todo.estimatedDuration
       ? new Date(new Date(todo.startTime).getTime() + todo.estimatedDuration * 60000).toISOString()
       : undefined;

     return {
       id: `todo-${todo.id}`,
       title: `${this.getStatusIcon(todo.status)} ${todo.title}`,
       start: todo.startTime!,
       end: endTime,
       backgroundColor: this.getTodoColor(todo),
       borderColor: this.getTodoColor(todo),
       classNames: ['fc-event-custom'],
       extendedProps: {
         todoId: todo.id,
         criticality: todo.criticality,
         labels: todo.labels ?? []
       }
     };
   }

   private createAllDayEvent(todo: Todo): EventInput {
     return {
       id: `todo-${todo.id}`,
       title: `${this.getStatusIcon(todo.status)} ${todo.title}`,
       allDay: true,
       start: todo.dueDate!,
       backgroundColor: this.getTodoColor(todo),
       borderColor: this.getTodoColor(todo),
       classNames: ['fc-event-custom'],
       extendedProps: {
         todoId: todo.id,
         criticality: todo.criticality,
         labels: todo.labels ?? []
       }
     };
   }

  private getTodoColor(todo: Todo): string {
    // Priorité: premier label > criticité
    if (todo.labels && todo.labels.length > 0) {
      return todo.labels[0].color;
    }
    return getCriticalityColor(todo.criticality);
  }

  private getStatusIcon(status: string): string {
    switch (status) {
      case 'TODO':
        return '⭕';
      case 'IN_PROGRESS':
        return '🔄';
      case 'PAUSED':
        return '⏸';
      case 'DONE':
        return '✅';
      default:
        return '📋';
    }
  }

  private onEventClick(event: any): void {
    const todoId = event.extendedProps?.todoId;
    const occurrenceId = event.extendedProps?.occurrenceId;
    if (todoId) {
      if (occurrenceId) {
        this.router.navigate(['/todos', todoId], { queryParams: { occurrenceId } });
      } else {
        this.router.navigate(['/todos', todoId]);
      }
    }
  }
}

