import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '../config/api';
import { ContaResumo } from '../models/usuario.model';

@Injectable({
  providedIn: 'root',
})
export class ContaService {
  private readonly http = inject(HttpClient);

  consultar(): Observable<ContaResumo> {
    return this.http.get<ContaResumo>(`${API_URL}/conta`);
  }
}