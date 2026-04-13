import { Pipe, PipeTransform } from '@angular/core';
import { TodoStatus } from '../models/todo.model';

@Pipe({
  name: 'statusBadge',
  standalone: true
})
export class StatusBadgePipe implements PipeTransform {
  transform(status: TodoStatus): string {
    switch (status) {
      case 'TODO':        return 'badge badge--todo';
      case 'IN_PROGRESS': return 'badge badge--in-progress';
      case 'PAUSED':      return 'badge badge--paused';
      case 'DONE':        return 'badge badge--done';
      default:            return 'badge badge--todo';
    }
  }
}
