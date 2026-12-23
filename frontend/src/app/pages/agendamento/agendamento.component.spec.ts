import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AgendamentoComponent } from './agendamento.component';

describe('AgendamentoComponent', () => {
  const url = 'http://localhost:8080/api/transferencias';
  let fixture: ComponentFixture<AgendamentoComponent>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AgendamentoComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(AgendamentoComponent);
    http = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  function preencher(campo: string, valor: string): void {
    const input: HTMLInputElement = fixture.nativeElement.querySelector(`#${campo}`);
    input.value = valor;
    input.dispatchEvent(new Event('input'));
  }

  function preencherFormulario(): void {
    preencher('contaOrigem', '0012345678');
    preencher('contaDestino', '9876543210');
    preencher('valor', '1000');
    preencher('dataTransferencia', '2026-12-28');
  }

  async function enviar(): Promise<void> {
    fixture.nativeElement.querySelector('button[type="submit"]').click();
    await fixture.whenStable();
  }

  it('não deve chamar a API com o formulário inválido', async () => {
    await enviar();

    http.expectNone(url);
    expect(fixture.nativeElement.textContent).toContain('Informe os 10 dígitos da conta de origem');
  });

  it('deve agendar e exibir a taxa calculada', async () => {
    preencherFormulario();
    await enviar();

    const requisicao = http.expectOne(url);
    expect(requisicao.request.method).toBe('POST');
    expect(requisicao.request.body.contaOrigem).toBe('0012345678');
    requisicao.flush({ id: 1, taxa: 12 });
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('app-alerta').textContent).toContain('sucesso');
  });

  it('deve exibir o alerta quando não houver taxa aplicável', async () => {
    preencherFormulario();
    await enviar();

    http
      .expectOne(url)
      .flush(
        { mensagem: 'Não há taxa aplicável', campos: {} },
        { status: 422, statusText: 'Unprocessable Entity' },
      );
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('app-alerta').textContent).toContain(
      'Não há taxa aplicável',
    );
  });
});