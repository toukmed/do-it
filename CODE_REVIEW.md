# 🔍 Rapport de Code Review Complet — Projet Do-It

---

## 🔴 CRITIQUE — Code Dupliqué & Patterns à Corriger

---

### 1. `getCurrentUser()` copié-collé dans 4 services backend

**Fichiers :** `TodoService`, `MilestoneService`, `PomodoroSessionService`, `UserSettingsService`

Le **même code exact** est répété 4 fois :
```java
private User getCurrentUser() {
    UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext()
            .getAuthentication().getPrincipal();
    return userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new EntityNotFoundException("Utilisateur non trouvé"));
}
```
**➜ Solution :** Extraire dans un service partagé `CurrentUserService` ou une classe utilitaire.

---

### 2. `getTodoForCurrentUser()` dupliqué dans 2 services

**Fichiers :** `TodoService.java` (L55-59) et `MilestoneService.java` (L40-44)

Même logique dupliquée.
**➜ Solution :** Centraliser dans `TodoService` et l'injecter dans `MilestoneService`.

---

### 3. `mapMilestoneToResponse()` dupliqué

**Fichiers :** `TodoService.java` (L39-47) et `MilestoneService.java` (L46-54)

Mapping identique Milestone → MilestoneResponse.
**➜ Solution :** Extraire dans un `MilestoneMapper` (ou une méthode statique dans `MilestoneResponse`).

---

### 4. 🚨 URL API hardcodée et dupliquée dans 5 services frontend

| Service | URL hardcodée |
|---------|---------------|
| `AuthService` | `'http://localhost:8080/api/auth'` |
| `TodoService` | `'http://localhost:8080/api/todos'` |
| `PomodoroService` | `'http://localhost:8080/api/pomodoro/sessions'` |
| `SettingsService` | `'http://localhost:8080/api/settings'` |
| `MilestoneService` | `'http://localhost:8080/api'` |

**➜ Solution :** Créer un fichier `environment.ts` avec `apiUrl: 'http://localhost:8080/api'` et l'utiliser partout. Sans cela, le déploiement en production sera impossible.

---

### 5. 🚨 `{ withCredentials: true }` dupliqué dans CHAQUE appel HTTP ET dans l'interceptor

L'interceptor `auth.interceptor.ts` (L9-11) fait déjà :
```typescript
const authReq = req.clone({ withCredentials: true });
```
Mais **chaque méthode de chaque service** ajoute aussi `{ withCredentials: true }`. C'est **100% redondant** — ~20 occurrences inutiles.

**➜ Solution :** Supprimer `{ withCredentials: true }` de tous les services. L'interceptor s'en charge.

---

### 6. `getStatusBadgeClass()` + `getStatusLabel()` + `getProgressBarColor()` copiés dans 3 composants

| Méthode | `TodoListComponent` | `TodoDetailComponent` | `KanbanBoardComponent` |
|---------|-----|-----|-----|
| `getStatusBadgeClass()` | ✅ identique | ✅ identique | — |
| `getStatusLabel()` | ✅ identique | ✅ identique | — |
| `getProgressBarColor()` | ✅ identique | ✅ identique | ✅ identique |
| Status list array | ✅ | ✅ | ✅ |

**➜ Solution :** Créer un fichier `todo.utils.ts` avec ces fonctions utilitaires partagées. Ou mieux : des **Pipes Angular** (`StatusLabelPipe`, `StatusBadgePipe`, `ProgressColorPipe`).

---

### 7. Spinner de chargement SVG copié-collé 6 fois

Le même SVG spinner est copié dans : `login.html`, `register.html`, `todo-list.html`, `todo-detail.html`, `kanban-board.html`, `settings.html`.

**➜ Solution :** Créer un composant réutilisable `<app-spinner />`.

---

### 8. Phase color logic dupliquée dans ~7 méthodes

Dans `PomodoroComponent` ET `LayoutComponent`, des switch sur `phase()` sont répétés pour :
- `getPhaseColor()`, `getPhaseRingColor()`, `getPhaseRingTrackColor()`, `getPhaseBgClass()`, `getPhaseButtonClass()`, `getTimerPhaseColor()`, `getTimerDotColor()`

**➜ Solution :** Créer un map de configuration centralisé :
```typescript
const PHASE_COLORS = {
  WORK: { text: 'text-indigo-600 ...', ring: 'stroke-indigo-500', dot: 'bg-indigo-500', ... },
  SHORT_BREAK: { ... },
  LONG_BREAK: { ... }
};
```

---

## 🟠 REFACTORING — Patterns Améliorables

---

### 9. Les DTOs backend devraient être des Java Records

Le projet utilise **Java 21** mais tous les DTOs sont des POJOs verbeux avec getters/setters manuels et builders manuels. Exemple `LoginRequest` — 24 lignes qui deviennent :
```java
public record LoginRequest(
    @NotBlank String username,
    @NotBlank String password
) {}
```
**Fichiers concernés :** `LoginRequest`, `RegisterRequest`, `AuthResponse`, `MilestoneRequest`, `MilestoneResponse`, `TodoRequest`, `TodoResponse`, `PomodoroSessionRequest`, `PomodoroSessionResponse`, `UserSettingsRequest`, `UserSettingsResponse` — **11 fichiers**.

---

### 10. `@PrePersist` / `@PreUpdate` dupliqué dans 3 entités

`Todo`, `User`, `Milestone` ont tous le même :
```java
@PrePersist
protected void onCreate() {
    createdAt = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
}
@PreUpdate
protected void onUpdate() {
    updatedAt = LocalDateTime.now();
}
```
**➜ Solution :** Extraire dans un `@MappedSuperclass BaseEntity` :
```java
@MappedSuperclass
public abstract class BaseEntity {
    @Column(name = "created_at", updatable = false) LocalDateTime createdAt;
    @Column(name = "updated_at") LocalDateTime updatedAt;
    @PrePersist void onCreate() { ... }
    @PreUpdate void onUpdate() { ... }
}
```

---

### 11. `UserSettingsController` viole le SRP (Single Responsibility)

Ce contrôleur gère **2 domaines différents** :
- `/api/settings` → paramètres utilisateur
- `/api/pomodoro/sessions` → sessions pomodoro

**➜ Solution :** Créer un `PomodoroSessionController` séparé.

---

### 12. `Collectors.toList()` au lieu de `.toList()` (Java 21)

Utilisé dans `TodoService` (L63, L85), `MilestoneService` (L100), `PomodoroSessionService` (L88).
Depuis Java 16, `.toList()` est disponible directement sur les streams.

---

### 13. `User` et `AuthResponse` sont des interfaces identiques côté frontend

```typescript
// user.model.ts
export interface User { username, email, pomodoroDuration, shortBreakDuration, longBreakDuration }
export interface AuthResponse { username, email, pomodoroDuration, shortBreakDuration, longBreakDuration }
```
**➜ Solution :** Supprimer `AuthResponse` et utiliser uniquement `User`.

De même, `UserSettingsRequest` et `UserSettingsResponse` sont identiques — les fusionner en `UserSettings`.

---

### 14. `PomodoroTimerState` interface non utilisée

Définie dans `pomodoro.model.ts` (L19-28) mais **jamais importée ni utilisée** nulle part.
**➜ Solution :** Supprimer.

---

### 15. `TodoService.updateTodoStatus()` fait 2 requêtes HTTP inutilement

```typescript
updateTodoStatus(id, status) {
  return this.getTodoById(id).pipe(      // 1ère requête HTTP
    switchMap(todo => {
      return this.updateTodo(id, ...);   // 2ème requête HTTP
    })
  );
}
```
**➜ Solution :** Ajouter un endpoint backend `PATCH /api/todos/{id}/status` dédié.

---

### 16. `changeStatus()` reconstruit tout le `TodoRequest` juste pour changer le status

Répété dans `TodoListComponent` (L93-106) et `TodoDetailComponent` (L99-113).
**➜ Solution :** Endpoint PATCH dédié côté backend (comme le `/complete` existant, mais générique).

---

## 🟡 SÉCURITÉ

---

### 17. JWT secret hardcodé dans `application.yml`

```yaml
jwt:
  secret: YTJiM2M0ZDVlNmY3ZzhoOWkwajFrMmwzbTRuNW82cDdxOHI5czB0MXUydg==
```
**➜ Solution :** Utiliser une variable d'environnement : `${JWT_SECRET}`

---

### 18. Credentials DB hardcodées

```yaml
datasource:
  username: creatif-pro
  password: admin
```
**➜ Solution :** Utiliser des variables d'environnement.

---

### 19. Cookie `secure: false` en dur

`JwtCookieUtil.java` L23 : `.secure(false)` — devrait être configurable par profil (dev/prod).

---

### 20. Exception silencieuse dans `JwtAuthenticationFilter`

```java
} catch (Exception e) {
    // on ignore simplement le token
}
```
Au minimum, logger le message en `debug` pour pouvoir diagnostiquer les problèmes.

---

## 🔵 AMÉLIORATIONS / BONNES PRATIQUES

---

### 21. Pas d'`@Transactional` dans `AuthService`

Les méthodes `register()` et `login()` font des opérations DB mais sans `@Transactional`.

---

### 22. `markTodoCompleted()` sauvegarde même si le status est déjà DONE

```java
public TodoResponse markTodoCompleted(Long id) {
    Todo todo = getTodoForCurrentUser(id);
    if (todo.getStatus() != TodoStatus.DONE) {
        todo.setStatus(TodoStatus.DONE);
    }
    return mapToResponse(todoRepository.save(todo)); // ← Sauvegarde même si pas de changement
}
```
Même problème dans `markTodoInProgress()`.

---

### 23. `AuthService.logout()` a une logique identique dans next et error

```typescript
logout(): void {
  this.http.post(...).subscribe({
    next: () => {
      this.currentUser.set(null);       // ← identique
      this.router.navigate(['/login']); // ← identique
    },
    error: () => {
      this.currentUser.set(null);       // ← identique
      this.router.navigate(['/login']); // ← identique
    }
  });
}
```
**➜ Solution :** Utiliser `finalize()` ou `tap()` avec `catchError`.

---

### 24. `@Repository` redondant sur les interfaces Spring Data JPA

Spring Boot détecte automatiquement les interfaces `JpaRepository`. L'annotation `@Repository` sur les 4 repositories est superflue.

---

### 25. Pas de pagination sur les endpoints liste

`GET /api/todos` et `GET /api/pomodoro/sessions` retournent TOUTES les données. Problème de performance quand les données grossissent.

---

### 26. Pas de cleanup des subscriptions dans les composants

`TodoListComponent`, `KanbanBoardComponent`, `PomodoroComponent`, `SettingsComponent` souscrivent à des observables sans jamais se désabonner. Risque de **memory leaks**.

**➜ Solution :** Utiliser `DestroyRef` + `takeUntilDestroyed()` (Angular 19) :
```typescript
private destroyRef = inject(DestroyRef);
// ...
this.service.getData().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(...);
```

---

### 27. `CommonModule` importé inutilement dans certains composants standalone

Avec le nouveau control flow d'Angular 19 (`@if`, `@for`, `@switch`), `CommonModule` n'est plus nécessaire **sauf** si on utilise `NgClass`, `NgStyle`, le pipe `date`, etc. Certains composants l'importent sans raison.

Ceux qui utilisent `[ngClass]` ou `| date` en ont besoin. Mais `login.component.ts` et `register.component.ts` pourraient s'en passer si le template n'utilise pas de directives de `CommonModule`.

---

### 28. `JwtCookieUtil` — duplication du builder dans `createCookie`/`clearCookie`

Les deux méthodes partagent la même base de builder (`httpOnly`, `secure`, `path`, `sameSite`).
**➜ Solution :** Extraire une méthode privée `baseCookie(String value)`.

---

### 29. `PomodoroSessionService.createSession()` — anti-pattern de mise à jour

```java
TodoResponse updatedTodo = todoService.markTodoInProgress(todo.getId());
todo.setStatus(updatedTodo.getStatus()); // Met à jour l'entité depuis un DTO !
```
Cet aller-retour Entity→DTO→Entity est un anti-pattern. La mise à jour devrait se faire directement sur l'entité.

---

## 📊 Résumé

| Catégorie | Nombre |
|-----------|--------|
| 🔴 Code dupliqué critique | 8 |
| 🟠 Refactoring recommandé | 8 |
| 🟡 Problèmes de sécurité | 4 |
| 🔵 Améliorations | 9 |
| **Total** | **29 problèmes identifiés** |

### Top 5 des actions prioritaires :
1. **Créer `environment.ts`** et centraliser l'URL API
2. **Supprimer les `{ withCredentials: true }`** redondants des services (l'interceptor le fait déjà)
3. **Extraire `getCurrentUser()`** dans un service partagé `CurrentUserService`
4. **Créer des utilitaires partagés** (`todo.utils.ts`, Pipes) pour éliminer les fonctions copiées-collées
5. **Convertir les DTOs en Java Records** (Java 21 est déjà utilisé)

