import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, catchError, throwError } from 'rxjs';
import { UserSettings } from '../models/user.model';
import { environment } from '../../environments/environment';
import { LoggingService } from './logging.service';

@Injectable({
  providedIn: 'root'
})
export class SettingsService {
  private readonly CTX = 'SettingsService';
  private readonly API_URL = `${environment.apiUrl}/settings`;

  constructor(private http: HttpClient, private logger: LoggingService) {}

  getSettings(): Observable<UserSettings> {
    this.logger.debug(this.CTX, 'Récupération des paramètres utilisateur');
    return this.http.get<UserSettings>(this.API_URL).pipe(
      tap(s => this.logger.debug(this.CTX, `Paramètres récupérés : work=${s.pomodoroDuration}min`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getSettings : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  updateSettings(request: UserSettings): Observable<UserSettings> {
    this.logger.info(this.CTX, `Mise à jour des paramètres : work=${request.pomodoroDuration}min, short=${request.shortBreakDuration}min, long=${request.longBreakDuration}min`);
    return this.http.put<UserSettings>(this.API_URL, request).pipe(
      tap(() => this.logger.info(this.CTX, 'Paramètres mis à jour avec succès')),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur updateSettings : ${err.status}`);
        return throwError(() => err);
      })
    );
  }
}

