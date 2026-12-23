import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { Transferencia } from '../../models/transferencia.model';
import { TransferenciaService } from '../../services/transferencia.service';
import { AlertaComponent } from '../../shared/alerta/alerta.component';

@Component({
  selector: 'app-extrato',
  imports: [CurrencyPipe, DatePipe, RouterLink, AlertaComponent],
  templateUrl: './extrato.component.html',
  styleUrl: './extrato.component.css',
})
export class ExtratoComponent implements OnInit {
  private readonly service = inject(TransferenciaService);

  protected readonly transferencias = signal<Transferencia[]>([]);
  protected readonly carregando = signal(true);
  protected readonly erro = signal<string | null>(null);

  ngOnInit(): void {
    this.service
      .listar()
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (transferencias) => this.transferencias.set(transferencias),
        error: (erro: HttpErrorResponse) => this.erro.set(this.service.extrairMensagem(erro)),
      });
  }
}