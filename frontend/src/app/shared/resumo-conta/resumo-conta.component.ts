import { CurrencyPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';

import { ContaResumo } from '../../models/usuario.model';
import { ContaService } from '../../services/conta.service';

@Component({
  selector: 'app-resumo-conta',
  imports: [CurrencyPipe],
  templateUrl: './resumo-conta.component.html',
  styleUrl: './resumo-conta.component.css',
})
export class ResumoContaComponent implements OnInit {
  private readonly service = inject(ContaService);

  protected readonly resumo = signal<ContaResumo | null>(null);

  ngOnInit(): void {
    this.atualizar();
  }

  atualizar(): void {
    this.service.consultar().subscribe({
      next: (resumo) => this.resumo.set(resumo),
      error: () => this.resumo.set(null),
    });
  }
}