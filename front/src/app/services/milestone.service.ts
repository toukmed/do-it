import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, catchError, throwError } from 'rxjs';
import { Milestone, MilestoneRequest } from '../models/todo.model';
import { environment } from '../../environments/environment';
import { LoggingService } from './logging.service';

@Injectable({
  providedIn: 'root'
})
export class MilestoneService {
  private readonly CTX = 'MilestoneService';
  private readonly API_URL = environment.apiUrl;

  constructor(private http: HttpClient, private logger: LoggingService) {}

  getMilestones(taskId: number): Observable<Milestone[]> {
    this.logger.debug(this.CTX, `Récupération des jalons du todo #${taskId}`);
    return this.http.get<Milestone[]>(`${this.API_URL}/tasks/${taskId}/milestones`).pipe(
      tap(m => this.logger.debug(this.CTX, `${m.length} jalons récupérés pour le todo #${taskId}`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getMilestones #${taskId} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  addMilestone(taskId: number, request: MilestoneRequest): Observable<Milestone> {
    this.logger.info(this.CTX, `Ajout d'un jalon '${request.title}' au todo #${taskId}`);
    return this.http.post<Milestone>(`${this.API_URL}/tasks/${taskId}/milestones`, request).pipe(
      tap(m => this.logger.info(this.CTX, `Jalon #${m.id} créé pour le todo #${taskId}`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur addMilestone todo #${taskId} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  updateMilestone(id: number, request: MilestoneRequest): Observable<Milestone> {
    this.logger.info(this.CTX, `Mise à jour du jalon #${id}`);
    return this.http.put<Milestone>(`${this.API_URL}/milestones/${id}`, request).pipe(
      tap(() => this.logger.info(this.CTX, `Jalon #${id} mis à jour`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur updateMilestone #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  deleteMilestone(id: number): Observable<void> {
    this.logger.info(this.CTX, `Suppression du jalon #${id}`);
    return this.http.delete<void>(`${this.API_URL}/milestones/${id}`).pipe(
      tap(() => this.logger.info(this.CTX, `Jalon #${id} supprimé`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur deleteMilestone #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }
}



