import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { LoggingService } from '../services/logging.service';

const CTX = 'AuthInterceptor';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const logger = inject(LoggingService);

  const authReq = req.clone({
    withCredentials: true
  });

  return next(authReq).pipe(
    catchError(error => {
      if (error.status === 401 && !req.url.includes('/api/auth/')) {
        logger.warn(CTX, `HTTP 401 — redirection vers /login (URL: ${req.url})`);
        router.navigate(['/login']);
      } else if (error.status >= 400) {
        logger.error(CTX, `HTTP ${error.status} sur ${req.method} ${req.url}`);
      }
      return throwError(() => error);
    })
  );
};



