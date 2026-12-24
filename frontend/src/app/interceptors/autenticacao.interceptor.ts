import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { API_URL } from '../config/api';
import { AutenticacaoService } from '../services/autenticacao.service';

export const autenticacaoInterceptor: HttpInterceptorFn = (requisicao, proximo) => {
  const autenticacao = inject(AutenticacaoService);
  const router = inject(Router);
  const sessao = autenticacao.sessao();

  if (!sessao || !requisicao.url.startsWith(API_URL)) {
    return proximo(requisicao);
  }

  const autenticada = requisicao.clone({
    setHeaders: { Authorization: `Bearer ${sessao.token}` },
  });

  return proximo(autenticada).pipe(
    catchError((erro: HttpErrorResponse) => {
      if (erro.status === 401) {
        autenticacao.sair();
        router.navigateByUrl('/login');
      }
      return throwError(() => erro);
    }),
  );
};