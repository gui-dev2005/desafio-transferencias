import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { ErroApi, Transferencia, TransferenciaRequest } from '../models/transferencia.model';

@Injectable({
  providedIn: 'root',
})
export class TransferenciaService {
  private readonly http = inject(HttpClient);
  private readonly url = 'http://localhost:8080/api/transferencias';

  agendar(request: TransferenciaRequest): Observable<Transferencia> {
    return this.http.post<Transferencia>(this.url, request);
  }

  listar(): Observable<Transferencia[]> {
    return this.http.get<Transferencia[]>(this.url);
  }

  extrairMensagem(erro: HttpErrorResponse): string {
    if (erro.status === 0) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    const corpo = erro.error as ErroApi | null;
    const campos = Object.values(corpo?.campos ?? {});

    if (campos.length > 0) {
      return campos.join('. ');
    }
    return corpo?.mensagem ?? 'Ocorreu um erro inesperado. Tente novamente.';
  }
}