import { formatCurrency, formatDate } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, LOCALE_ID, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

import { TransferenciaRequest } from '../../models/transferencia.model';
import { TransferenciaService } from '../../services/transferencia.service';
import { AlertaComponent } from '../../shared/alerta/alerta.component';

interface Alerta {
  tipo: 'erro' | 'sucesso';
  mensagem: string;
}

@Component({
  selector: 'app-agendamento',
  imports: [ReactiveFormsModule, AlertaComponent],
  templateUrl: './agendamento.component.html',
  styleUrl: './agendamento.component.css',
})
export class AgendamentoComponent {
  private readonly service = inject(TransferenciaService);
  private readonly locale = inject(LOCALE_ID);

  protected readonly hoje = formatDate(new Date(), 'yyyy-MM-dd', this.locale);
  protected readonly enviando = signal(false);
  protected readonly alerta = signal<Alerta | null>(null);

  protected readonly form = new FormGroup({
    contaOrigem: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/^\d{10}$/)],
    }),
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

  protected agendar(): void {
    this.alerta.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);

    this.service
      .agendar(this.form.getRawValue() as TransferenciaRequest)
      .pipe(finalize(() => this.enviando.set(false)))
      .subscribe({
        next: (transferencia) => {
          const taxa = formatCurrency(transferencia.taxa, this.locale, 'R$', 'BRL');
          this.alerta.set({
            tipo: 'sucesso',
            mensagem: `Transferência agendada com sucesso. Taxa: ${taxa}`,
          });
          this.form.reset();
        },
        error: (erro: HttpErrorResponse) =>
          this.alerta.set({ tipo: 'erro', mensagem: this.service.extrairMensagem(erro) }),
      });
  }

  protected campoInvalido(campo: keyof typeof this.form.controls): boolean {
    const controle = this.form.controls[campo];
    return controle.invalid && controle.touched;
  }
}