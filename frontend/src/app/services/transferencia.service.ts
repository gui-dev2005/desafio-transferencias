import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../config/api';
import {
  Simulacao,
  SimulacaoRequest,
  Transferencia,
  TransferenciaRequest,
} from '../models/transferencia.model';

@Injectable({
  providedIn: 'root',
})
export class TransferenciaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/transferencias`;

  agendar(request: TransferenciaRequest, chave: string): Observable<Transferencia> {
  return this.http.post<Transferencia>(this.url, request, {
    headers: { 'Idempotency-Key': chave },
  });
}

  simular(request: SimulacaoRequest): Observable<Simulacao> {
    return this.http.post<Simulacao>(`${this.url}/simulacao`, request);
  }

  listar(): Observable<Transferencia[]> {
    return this.http.get<Transferencia[]>(this.url);
  }

}