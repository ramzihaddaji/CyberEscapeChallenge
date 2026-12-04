import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { SESSION_TOKEN_HEADER } from './api.service';
import { ApiFailure } from './models';
import { SessionService } from './session.service';

/** Convertit toute erreur HTTP en ApiFailure et gère l'expiration de session (401). */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const session = inject(SessionService);
  const router = inject(Router);

  return next(req).pipe(
    catchError((err: unknown) => {
      const failure = toFailure(err);
      if (failure.status === 401 && req.headers.has(SESSION_TOKEN_HEADER)) {
        session.clear();
        session.notice.set('Session invalide ou expirée. Démarrez une nouvelle partie.');
        void router.navigateByUrl('/');
      }
      return throwError(() => failure);
    }),
  );
};

function toFailure(err: unknown): ApiFailure {
  if (!(err instanceof HttpErrorResponse)) {
    return { status: -1, message: 'Une erreur inattendue est survenue.' };
  }
  if (err.status === 0) {
    return { status: 0, message: 'Serveur injoignable. Vérifiez que le backend est démarré.' };
  }
  const body = err.error as { message?: string; violations?: ApiFailure['violations'] } | null;
  const retry = Number(err.headers.get('Retry-After'));
  return {
    status: err.status,
    message: body?.message || 'Une erreur est survenue.',
    violations: body?.violations,
    retryAfter: Number.isFinite(retry) && retry > 0 ? retry : undefined,
  };
}
