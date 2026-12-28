import { CurrencyPipe, formatCurrency, formatDate } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, LOCALE_ID, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, debounceTime, finalize, map, merge, Observable, of, switchMap, tap } from 'rxjs';

import { Simulacao, TransferenciaRequest } from '../../models/transferencia.model';
import { mensagemDeErro } from '../../services/erro-api';
import { TransferenciaService } from '../../services/transferencia.service';
import { AlertaComponent } from '../../shared/alerta/alerta.component';
import { ResumoContaComponent } from '../../shared/resumo-conta/resumo-conta.component';

interface Alerta {
  tipo: 'erro' | 'sucesso';
  mensagem: string;
}

interface Previa {
  simulacao?: Simulacao;
  erro?: string;
}

@Component({
  selector: 'app-agendamento',
  imports: [CurrencyPipe, ReactiveFormsModule, AlertaComponent, ResumoContaComponent],
  templateUrl: './agendamento.component.html',
  styleUrl: './agendamento.component.css',
})
export class AgendamentoComponent {
  private readonly service = inject(TransferenciaService);
  private readonly locale = inject(LOCALE_ID);
  private readonly resumoConta = viewChild.required(ResumoContaComponent);
  private chave = crypto.randomUUID();

  protected readonly hoje = formatDate(new Date(), 'yyyy-MM-dd', this.locale);
  protected readonly enviando = signal(false);
  protected readonly alerta = signal<Alerta | null>(null);
  protected readonly previa = signal<Previa | null>(null);

  protected readonly form = new FormGroup({
    contaDestino: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/^\d{10}$/)],
    }),
    valor: new FormControl<number | null>(null, [Validators.required, Validators.min(0.01)]),
    dataTransferencia: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required],
    }),
  });

  constructor() {
    const { valor, dataTransferencia } = this.form.controls;

    this.form.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe(() => (this.chave = crypto.randomUUID()));

    merge(valor.valueChanges, dataTransferencia.valueChanges)
      .pipe(
        tap(() => this.previa.set(null)),
        debounceTime(300),
        switchMap(() => this.simular()),
        takeUntilDestroyed(),
      )
      .subscribe((previa) => this.previa.set(previa));
  }

  protected agendar(): void {
    this.alerta.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);

    this.service
      .agendar(this.form.getRawValue() as TransferenciaRequest, this.chave)
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (transferencia) => {
          const taxa = formatCurrency(transferencia.taxa, this.locale, 'R$', 'BRL');
          this.alerta.set({
            tipo: 'sucesso',
            mensagem: `Transferência agendada com sucesso. Taxa: ${taxa}`,
          });
          this.form.reset();
          this.resumoConta().atualizar();

        },
        error: (erro: HttpErrorResponse) =>
          this.alerta.set({ tipo: 'erro', mensagem: mensagemDeErro(erro) }),
      });
  }

  protected campoInvalido(campo: keyof typeof this.form.controls): boolean {
    const controle = this.form.controls[campo];
    return controle.invalid && controle.touched;
  }

  private simular(): Observable<Previa | null> {
    const { valor, dataTransferencia } = this.form.controls;

    if (valor.value === null || valor.invalid || dataTransferencia.invalid) {
      return of(null);
    }

    return this.service
      .simular({ valor: valor.value, dataTransferencia: dataTransferencia.value })
      .pipe(
        map((simulacao) => ({ simulacao })),
        catchError((erro: HttpErrorResponse) => of({ erro: mensagemDeErro(erro) })),
      );
  }
}