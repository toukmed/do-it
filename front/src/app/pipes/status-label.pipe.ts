import { Pipe, PipeTransform } from '@angular/core';
import { TodoStatus } from '../models/todo.model';

@Pipe({
  name: 'statusLabel',
  standalone: true
})
export class StatusLabelPipe implements PipeTransform {
  transform(status: TodoStatus): string {
    switch (status) {
      case 'TODO': return 'À faire';
      case 'IN_PROGRESS': return 'En cours';
      case 'PAUSED': return 'En pause';
      case 'DONE': return 'Terminé';
      default: return status;
    }
  }
}
