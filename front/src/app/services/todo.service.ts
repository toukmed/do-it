import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, catchError, throwError } from 'rxjs';
import { Todo, TodoRequest, TodoStatus } from '../models/todo.model';
import { environment } from '../../environments/environment';
import { LoggingService } from './logging.service';

@Injectable({
  providedIn: 'root'
})
export class TodoService {
  private readonly CTX = 'TodoService';
  private readonly API_URL = `${environment.apiUrl}/todos`;

  constructor(private http: HttpClient, private logger: LoggingService) {}

  getAllTodos(): Observable<Todo[]> {
    this.logger.debug(this.CTX, 'Récupération de tous les todos');
    return this.http.get<Todo[]>(this.API_URL).pipe(
      tap(todos => this.logger.debug(this.CTX, `${todos.length} todos récupérés`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getAllTodos : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  getTodoById(id: number): Observable<Todo> {
    this.logger.debug(this.CTX, `Récupération du todo #${id}`);
    return this.http.get<Todo>(`${this.API_URL}/${id}`).pipe(
      catchError(err => {
        this.logger.error(this.CTX, `Erreur getTodoById #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  createTodo(request: TodoRequest): Observable<Todo> {
    this.logger.info(this.CTX, `Création d'un todo : ${request.title}`);
    return this.http.post<Todo>(this.API_URL, request).pipe(
      tap(todo => this.logger.info(this.CTX, `Todo #${todo.id} créé`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur createTodo : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  updateTodo(id: number, request: TodoRequest): Observable<Todo> {
    this.logger.info(this.CTX, `Mise à jour du todo #${id}`);
    return this.http.put<Todo>(`${this.API_URL}/${id}`, request).pipe(
      tap(() => this.logger.info(this.CTX, `Todo #${id} mis à jour`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur updateTodo #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  deleteTodo(id: number): Observable<void> {
    this.logger.info(this.CTX, `Suppression du todo #${id}`);
    return this.http.delete<void>(`${this.API_URL}/${id}`).pipe(
      tap(() => this.logger.info(this.CTX, `Todo #${id} supprimé`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur deleteTodo #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  markTodoCompleted(id: number): Observable<Todo> {
    this.logger.info(this.CTX, `Marquage du todo #${id} comme terminé`);
    return this.http.patch<Todo>(`${this.API_URL}/${id}/complete`, {}).pipe(
      tap(() => this.logger.info(this.CTX, `Todo #${id} marqué DONE`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur markTodoCompleted #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  updateTodoStatus(id: number, status: TodoStatus): Observable<Todo> {
    this.logger.info(this.CTX, `Changement de statut du todo #${id} → ${status}`);
    return this.http.patch<Todo>(`${this.API_URL}/${id}/status`, { status }).pipe(
      tap(() => this.logger.info(this.CTX, `Statut du todo #${id} mis à jour : ${status}`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur updateTodoStatus #${id} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }

  updateOccurrenceStatus(todoId: number, occurrenceId: number, status: TodoStatus): Observable<Todo> {
    this.logger.info(this.CTX, `Changement de statut occurrence #${occurrenceId} (todo #${todoId}) → ${status}`);
    return this.http.patch<Todo>(`${this.API_URL}/${todoId}/occurrences/${occurrenceId}/status`, { status }).pipe(
      tap(() => this.logger.info(this.CTX, `Occurrence #${occurrenceId} mise à jour : ${status}`)),
      catchError(err => {
        this.logger.error(this.CTX, `Erreur updateOccurrenceStatus #${occurrenceId} : ${err.status}`);
        return throwError(() => err);
      })
    );
  }
}




