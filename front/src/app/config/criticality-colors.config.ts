import { Criticality } from '../models/todo.model';

export function getCriticalityColor(criticality: Criticality | null | undefined): string {
  if (!criticality) return '#6B7280';

  switch (criticality) {
    case 'LOW':
      return '#10B981';
    case 'MEDIUM':
      return '#F59E0B';
    case 'HIGH':
      return '#F97316';
    case 'CRITICAL':
      return '#EF4444';
    default:
      return '#6B7280';
  }
}

export function getCriticalityLabel(criticality: Criticality | null | undefined): string {
  if (!criticality) return 'Moyen';

  const labels: Record<Criticality, string> = {
    'LOW': 'Faible',
    'MEDIUM': 'Moyen',
    'HIGH': 'Élevé',
    'CRITICAL': 'Critique'
  };
  return labels[criticality];
}

