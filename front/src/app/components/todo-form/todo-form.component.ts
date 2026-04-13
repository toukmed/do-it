import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Todo, TodoRequest, TodoStatus, Criticality, RecurrenceType } from '../../models/todo.model';

@Component({
  selector: 'app-todo-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './todo-form.component.html',
  styleUrl: './todo-form.component.scss'
})
export class TodoFormComponent implements OnInit {
  @Input() todo: Todo | null = null;
  @Output() save = new EventEmitter<TodoRequest>();
  @Output() cancel = new EventEmitter<void>();

  todoForm!: FormGroup;
  statuses: { value: TodoStatus; label: string }[] = [
    { value: 'TODO', label: 'À faire' },
    { value: 'IN_PROGRESS', label: 'En cours' },
    { value: 'PAUSED', label: 'En pause' },
    { value: 'DONE', label: 'Terminé' }
  ];

  criticalities: { value: Criticality; label: string }[] = [
    { value: 'LOW', label: 'Faible' },
    { value: 'MEDIUM', label: 'Moyen' },
    { value: 'HIGH', label: 'Élevé' },
    { value: 'CRITICAL', label: 'Critique' }
  ];

  recurrenceTypes: { value: RecurrenceType; label: string }[] = [
    { value: 'NONE', label: 'Aucune' },
    { value: 'DAILY', label: 'Quotidien' },
    { value: 'WEEKLY', label: 'Hebdomadaire' },
    { value: 'MONTHLY', label: 'Mensuel' },
    { value: 'CUSTOM_DAYS', label: 'Jours personnalisés' }
  ];

  dayLabels = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];

  constructor(private fb: FormBuilder) {}

  ngOnInit(): void {
    this.todoForm = this.fb.group({
      title: [this.todo?.title || '', [Validators.required, Validators.maxLength(255)]],
      description: [this.todo?.description || '', [Validators.maxLength(2000)]],
      status: [this.todo?.status || 'TODO'],
      dueDate: [this.todo?.dueDate || ''],
      criticality: [this.todo?.criticality || 'MEDIUM'],
      startTime: [this.todo?.startTime || ''],
      estimatedDuration: [this.todo?.estimatedDuration || null],
      recurrenceType: [this.todo?.recurrenceType || 'NONE'],
      recurrenceDays: [this.todo?.recurrenceDays || []],
      recurrenceEndDate: [this.todo?.recurrenceEndDate || '']
    });
  }

  onSubmit(): void {
    if (this.todoForm.invalid) return;

    const formValue = this.todoForm.value;
    const request: TodoRequest = {
      title: formValue.title,
      description: formValue.description,
      status: formValue.status,
      dueDate: formValue.dueDate || null,
      criticality: formValue.criticality,
      startTime: formValue.startTime || null,
      estimatedDuration: formValue.estimatedDuration ? parseInt(formValue.estimatedDuration) : null,
      recurrenceType: formValue.recurrenceType || 'NONE',
      recurrenceDays: formValue.recurrenceDays || [],
      recurrenceEndDate: formValue.recurrenceEndDate || null
    };

    this.save.emit(request);
  }

  onCancel(): void {
    this.cancel.emit();
  }

  toggleRecurrenceDay(day: number): void {
    const days = this.todoForm.get('recurrenceDays')?.value || [];
    if (days.includes(day)) {
      this.todoForm.patchValue({
        recurrenceDays: days.filter((d: number) => d !== day)
      });
    } else {
      this.todoForm.patchValue({
        recurrenceDays: [...days, day]
      });
    }
  }

  isRecurrenceDaySelected(day: number): boolean {
    const days = this.todoForm.get('recurrenceDays')?.value || [];
    return days.includes(day);
  }

  canShowRecurrenceFields(): boolean {
    return this.todoForm.get('recurrenceType')?.value !== 'NONE';
  }

  isRecurrenceTypeCustomDays(): boolean {
    return this.todoForm.get('recurrenceType')?.value === 'CUSTOM_DAYS';
  }
}

