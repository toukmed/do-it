export type TodoStatus = 'TODO' | 'IN_PROGRESS' | 'PAUSED' | 'DONE';
export type Criticality = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type RecurrenceType = 'NONE' | 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'CUSTOM_DAYS';

export interface Label {
  id: number;
  name: string;
  color: string;
}

export interface TodoOccurrence {
  id: number;
  occurrenceDate: string; // ISO date YYYY-MM-DD
  isCompleted: boolean | null; // null = pending, true = completed, false = missed
  finalStatus: TodoStatus | null;
  currentStatus: TodoStatus | null; // live per-occurrence status (null = TODO by default)
}

export interface Milestone {
  id: number;
  title: string;
  completed: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface MilestoneRequest {
  title: string;
  completed: boolean;
}

export interface Todo {
  id: number;
  title: string;
  description: string;
  status: TodoStatus;
  dueDate: string | null;
  createdAt: string;
  updatedAt: string;
  milestones: Milestone[];
  progressPercentage: number;
  criticality: Criticality;
  startTime: string | null; // ISO datetime
  estimatedDuration: number | null; // minutes
  recurrenceType: RecurrenceType;
  recurrenceDays: number[]; // 1-7: Mon-Sun
  recurrenceEndDate: string | null; // ISO date
  labels: Label[];
  occurrences: TodoOccurrence[];
}

export interface TodoRequest {
  title: string;
  description: string;
  status: TodoStatus;
  dueDate: string | null;
  criticality: Criticality | null;
  startTime: string | null;
  estimatedDuration: number | null;
  recurrenceType: RecurrenceType;
  recurrenceDays: number[];
  recurrenceEndDate: string | null;
}
