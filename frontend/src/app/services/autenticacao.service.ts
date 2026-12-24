import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { API_URL } from '../config/api';
import { CadastroRequest, LoginRequest, Sessao } from '../models/usuario.model';

const CHAVE_SESSAO = 'sessao';

@Injectable({
  providedIn: 'root',
})
export class AutenticacaoService {
  private readonly http = inject(HttpClient);
  private readonly sessaoAtual = signal<Sessao | null>(this.lerSessao());

  readonly sessao = this.sessaoAtual.asReadonly();

  entrar(request: LoginRequest): Observable<Sessao> {
    return this.http
      .post<Sessao>(`${API_URL}/auth/login`, request)
      .pipe(tap((sessao) => this.salvar(sessao)));
  }

  cadastrar(request: CadastroRequest): Observable<Sessao> {
    return this.http
      .post<Sessao>(`${API_URL}/usuarios`, request)
      .pipe(tap((sessao) => this.salvar(sessao)));
  }

  sair(): void {
    sessionStorage.removeItem(CHAVE_SESSAO);
    this.sessaoAtual.set(null);
  }

  private salvar(sessao: Sessao): void {
    sessionStorage.setItem(CHAVE_SESSAO, JSON.stringify(sessao));
    this.sessaoAtual.set(sessao);
  }

  private lerSessao(): Sessao | null {
    try {
      return JSON.parse(sessionStorage.getItem(CHAVE_SESSAO) ?? 'null');
    } catch {
      return null;
    }
  }
}