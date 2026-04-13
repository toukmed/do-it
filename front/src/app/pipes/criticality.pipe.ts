import { Pipe, PipeTransform } from '@angular/core';
import { Criticality } from '../models/todo.model';

@Pipe({
  name: 'criticityColor',
  standalone: true
})
export class CriticityColorPipe implements PipeTransform {
  transform(criticality: Criticality | null | undefined): string {
    if (!criticality) return 'badge badge--medium';
    switch (criticality) {
      case 'LOW':      return 'badge badge--low';
      case 'MEDIUM':   return 'badge badge--medium';
      case 'HIGH':     return 'badge badge--high';
      case 'CRITICAL': return 'badge badge--critical';
      default:         return 'badge badge--medium';
    }
  }
}

@Pipe({
  name: 'criticityLabel',
  standalone: true
})
export class CriticityLabelPipe implements PipeTransform {
  transform(criticality: Criticality | null | undefined): string {
    if (!criticality) return 'Moyen';
    const labels: Record<Criticality, string> = {
      'LOW': 'Faible',
      'MEDIUM': 'Moyen',
      'HIGH': 'Élevé',
      'CRITICAL': 'Critique'
    };
    return labels[criticality];
  }
}

