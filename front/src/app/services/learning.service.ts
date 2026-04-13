import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, catchError, throwError } from 'rxjs';
import {
  LearningTopic,
  LearningTopicRequest,
  LearningSource,
  LearningSourceRequest,
  LearningDigest
} from '../models/learning.model';
import { environment } from '../../environments/environment';
import { LoggingService } from './logging.service';

@Injectable({
  providedIn: 'root'
})
export class LearningService {
  private readonly CTX = 'LearningService';
  private readonly TOPICS_URL = `${environment.apiUrl}/learning/topics`;
  private readonly DIGESTS_URL = `${environment.apiUrl}/learning/digests`;

  constructor(private http: HttpClient, private logger: LoggingService) {}

  // ── Topics ──────────────────────────────────────────────────────────────────

  getAllTopics(): Observable<LearningTopic[]> {
    this.logger.debug(this.CTX, 'Récupération de tous les topics');
    return this.http.get<LearningTopic[]>(this.TOPICS_URL).pipe(
      tap(topics => this.logger.debug(this.CTX, `${topics.length} topics récupérés`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getAllTopics : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  getTopicById(id: number): Observable<LearningTopic> {
    return this.http.get<LearningTopic>(`${this.TOPICS_URL}/${id}`).pipe(
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getTopicById #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  createTopic(request: LearningTopicRequest): Observable<LearningTopic> {
    this.logger.info(this.CTX, `Création d'un topic : ${request.name}`);
    return this.http.post<LearningTopic>(this.TOPICS_URL, request).pipe(
      tap(topic => this.logger.info(this.CTX, `Topic #${topic.id} créé`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur createTopic : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  updateTopic(id: number, request: LearningTopicRequest): Observable<LearningTopic> {
    this.logger.info(this.CTX, `Mise à jour du topic #${id}`);
    return this.http.put<LearningTopic>(`${this.TOPICS_URL}/${id}`, request).pipe(
      tap(() => this.logger.info(this.CTX, `Topic #${id} mis à jour`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur updateTopic #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  deleteTopic(id: number): Observable<void> {
    this.logger.info(this.CTX, `Suppression du topic #${id}`);
    return this.http.delete<void>(`${this.TOPICS_URL}/${id}`).pipe(
      tap(() => this.logger.info(this.CTX, `Topic #${id} supprimé`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur deleteTopic #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  // ── Sources ─────────────────────────────────────────────────────────────────

  getSourcesForTopic(topicId: number): Observable<LearningSource[]> {
    return this.http.get<LearningSource[]>(`${this.TOPICS_URL}/${topicId}/sources`).pipe(
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getSources topic #${topicId} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  addSource(topicId: number, request: LearningSourceRequest): Observable<LearningSource> {
    this.logger.info(this.CTX, `Ajout d'une source au topic #${topicId}`);
    return this.http.post<LearningSource>(`${this.TOPICS_URL}/${topicId}/sources`, request).pipe(
      tap(src => this.logger.info(this.CTX, `Source #${src.id} ajoutée`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur addSource : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  deleteSource(topicId: number, sourceId: number): Observable<void> {
    this.logger.info(this.CTX, `Suppression de la source #${sourceId}`);
    return this.http.delete<void>(`${this.TOPICS_URL}/${topicId}/sources/${sourceId}`).pipe(
      tap(() => this.logger.info(this.CTX, `Source #${sourceId} supprimée`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur deleteSource #${sourceId} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  // ── Digests ─────────────────────────────────────────────────────────────────

  getTodayDigests(): Observable<LearningDigest[]> {
    return this.http.get<LearningDigest[]>(`${this.DIGESTS_URL}/today`).pipe(
      tap(digests => this.logger.debug(this.CTX, `${digests.length} digests du jour récupérés`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getTodayDigests : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  getDigestsForTopic(topicId: number): Observable<LearningDigest[]> {
    return this.http.get<LearningDigest[]>(`${this.TOPICS_URL}/${topicId}/digests`).pipe(
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getDigests topic #${topicId} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  generateDigest(topicId: number): Observable<LearningDigest> {
    this.logger.info(this.CTX, `Génération manuelle du digest pour topic #${topicId}`);
    return this.http.post<LearningDigest>(`${this.TOPICS_URL}/${topicId}/digests/generate`, {}).pipe(
      tap(d => this.logger.info(this.CTX, `Digest #${d.id} généré`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur generateDigest topic #${topicId} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  saveReflection(digestId: number, reflection: string): Observable<LearningDigest> {
    this.logger.info(this.CTX, `Sauvegarde réflexion digest #${digestId}`);
    return this.http.patch<LearningDigest>(`${this.DIGESTS_URL}/${digestId}/reflection`, { reflection }).pipe(
      tap(() => this.logger.info(this.CTX, `Réflexion du digest #${digestId} sauvegardée`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur saveReflection #${digestId} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }
}

