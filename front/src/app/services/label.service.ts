import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, catchError, throwError } from 'rxjs';
import { Label, LabelRequest } from '../models/label.model';
import { environment } from '../../environments/environment';
import { LoggingService } from './logging.service';

@Injectable({
  providedIn: 'root'
})
export class LabelService {
  private readonly CTX = 'LabelService';
  private readonly API_URL = `${environment.apiUrl}/labels`;

  constructor(private http: HttpClient, private logger: LoggingService) {}

  getAllLabels(): Observable<Label[]> {
    this.logger.debug(this.CTX, 'Récupération de tous les labels');
    return this.http.get<Label[]>(this.API_URL).pipe(
      tap(labels => this.logger.debug(this.CTX, `${labels.length} labels récupérés`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getAllLabels : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  createLabel(request: LabelRequest): Observable<Label> {
    this.logger.info(this.CTX, `Création d'un label : ${request.name}`);
    return this.http.post<Label>(this.API_URL, request).pipe(
      tap(label => this.logger.info(this.CTX, `Label #${label.id} créé`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur createLabel : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  updateLabel(id: number, request: LabelRequest): Observable<Label> {
    this.logger.info(this.CTX, `Mise à jour du label #${id}`);
    return this.http.put<Label>(`${this.API_URL}/${id}`, request).pipe(
      tap(() => this.logger.info(this.CTX, `Label #${id} mis à jour`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur updateLabel #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  deleteLabel(id: number): Observable<void> {
    this.logger.info(this.CTX, `Suppression du label #${id}`);
    return this.http.delete<void>(`${this.API_URL}/${id}`).pipe(
      tap(() => this.logger.info(this.CTX, `Label #${id} supprimé`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur deleteLabel #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  attachLabelToTodo(todoId: number, labelId: number): Observable<void> {
    this.logger.info(this.CTX, `Attachement du label #${labelId} au todo #${todoId}`);
    return this.http.post<void>(`${environment.apiUrl}/todos/${todoId}/labels/${labelId}`, {}).pipe(
      tap(() => this.logger.info(this.CTX, `Label #${labelId} attaché au todo #${todoId}`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur attachLabelToTodo : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  detachLabelFromTodo(todoId: number, labelId: number): Observable<void> {
    this.logger.info(this.CTX, `Détachement du label #${labelId} du todo #${todoId}`);
    return this.http.delete<void>(`${environment.apiUrl}/todos/${todoId}/labels/${labelId}`).pipe(
      tap(() => this.logger.info(this.CTX, `Label #${labelId} détaché du todo #${todoId}`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur detachLabelFromTodo : ${err.status}`);
        return throwError(() => err);
      })
    );
  }
}

