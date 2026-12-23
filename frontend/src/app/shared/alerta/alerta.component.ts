import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-alerta',
  imports: [],
  templateUrl: './alerta.component.html',
  styleUrl: './alerta.component.css',
})
export class AlertaComponent {
  readonly mensagem = input.required<string>();
  readonly tipo = input<'erro' | 'sucesso'>('erro');
  readonly fechar = output<void>();
}