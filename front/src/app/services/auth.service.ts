import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap, catchError, of, finalize } from 'rxjs';
import { User, LoginRequest, RegisterRequest } from '../models/user.model';
import { environment } from '../../environments/environment';
import { LoggingService } from './logging.service';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly CTX = 'AuthService';
  readonly API_URL = `${environment.apiUrl}/auth`;
  private currentUser = signal<User | null>(null);

  readonly user = this.currentUser.asReadonly();
  readonly isAuthenticated = computed(() => this.currentUser() !== null);

  constructor(private http: HttpClient, private router: Router, private logger: LoggingService) {}

  checkAuthStatus(): Observable<User | null> {
    this.logger.debug(this.CTX, 'Vérification du statut d\'authentification');
    return this.http.get<User>(`${this.API_URL}/me`).pipe(
      tap(user => {
        this.logger.info(this.CTX, `Utilisateur authentifié : ${user.username}`);
        this.currentUser.set(user);
      }),
      catchError(err => {
        this.logger.warn(this.CTX, `checkAuthStatus échoué : ${err.status}`);
        this.currentUser.set(null);
        return of(null);
      })
    );
  }

  register(request: RegisterRequest): Observable<User> {
    this.logger.info(this.CTX, `Inscription : ${request.username}`);
    return this.http.post<User>(`${this.API_URL}/register`, request).pipe(
      tap(user => {
        this.logger.info(this.CTX, `Inscription réussie : ${user.username}`);
        this.currentUser.set(user);
      }),
      catchError(err => {
        this.logger.error(this.CTX, `Échec d'inscription : ${err.status} - ${err.error?.message}`);
        throw err;
      })
    );
  }

  login(request: LoginRequest): Observable<User> {
    this.logger.info(this.CTX, `Connexion : ${request.username}`);
    return this.http.post<User>(`${this.API_URL}/login`, request).pipe(
      tap(user => {
        this.logger.info(this.CTX, `Connexion réussie : ${user.username}`);
        this.currentUser.set(user);
      }),
      catchError(err => {
        this.logger.error(this.CTX, `Échec de connexion : ${err.status} - ${err.error?.message}`);
        throw err;
      })
    );
  }

  logout(): void {
    this.logger.info(this.CTX, 'Déconnexion en cours');
    this.http.post(`${this.API_URL}/logout`, {}).pipe(
      catchError(() => of(null)),
      finalize(() => {
        this.logger.info(this.CTX, 'Déconnexion terminée — redirection vers /login');
        this.currentUser.set(null);
        this.router.navigate(['/login']);
      })
    ).subscribe();
  }
}



