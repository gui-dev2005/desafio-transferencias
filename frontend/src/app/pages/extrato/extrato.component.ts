import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { StatusTransferencia, Transferencia } from '../../models/transferencia.model';
import { mensagemDeErro } from '../../services/erro-api';
import { TransferenciaService } from '../../services/transferencia.service';
import { AlertaComponent } from '../../shared/alerta/alerta.component';
import { ResumoContaComponent } from '../../shared/resumo-conta/resumo-conta.component';

@Component({
  selector: 'app-extrato',
  imports: [CurrencyPipe, DatePipe, RouterLink, AlertaComponent, ResumoContaComponent],
  templateUrl: './extrato.component.html',
  styleUrl: './extrato.component.css',
})
export class ExtratoComponent implements OnInit {
  private readonly service = inject(TransferenciaService);

  protected readonly transferencias = signal<Transferencia[]>([]);
  protected readonly carregando = signal(true);
  protected readonly erro = signal<string | null>(null);

  protected readonly descricaoStatus: Record<StatusTransferencia, string> = {
    A_ENVIAR: 'A enviar',
    ENVIADA: 'Enviada',
    A_RECEBER: 'A receber',
    RECEBIDA: 'Recebida',
  };

  ngOnInit(): void {
    this.service
      .listar()
      .pipe(finalize(() => this.carregando.set(false)))
      .subscribe({
        next: (transferencias) => this.transferencias.set(transferencias),
        error: (erro: HttpErrorResponse) => this.erro.set(mensagemDeErro(erro)),
      });
  }

  protected ehEntrada(transferencia: Transferencia): boolean {
    return transferencia.status === 'A_RECEBER' || transferencia.status === 'RECEBIDA';
  }

  protected ehConcluida(transferencia: Transferencia): boolean {
  return transferencia.status === 'ENVIADA' || transferencia.status === 'RECEBIDA';
}
}