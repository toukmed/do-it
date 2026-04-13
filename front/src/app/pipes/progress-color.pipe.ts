import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'progressColor',
  standalone: true
})
export class ProgressColorPipe implements PipeTransform {
  transform(percentage: number): string {
    if (percentage >= 100) return 'progress-bar__fill--success';
    if (percentage >= 60)  return 'progress-bar__fill--info';
    if (percentage >= 30)  return 'progress-bar__fill--warning';
    return 'progress-bar__fill--primary';
  }
}
