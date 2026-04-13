import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { LoggingService } from '../services/logging.service';

const CTX = 'AuthGuard';

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const logger = inject(LoggingService);

  if (authService.isAuthenticated()) {
    logger.debug(CTX, 'Accès accordé');
    return true;
  }

  logger.warn(CTX, 'Accès refusé — redirection vers /login');
  router.navigate(['/login']);
  return false;
};



