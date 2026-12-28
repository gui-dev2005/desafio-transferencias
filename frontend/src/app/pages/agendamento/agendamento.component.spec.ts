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
    fixture.detectChanges();
    responderConta(10000);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  function responderConta(saldo: number): void {
    http.expectOne('http://localhost:8080/api/conta').flush({ conta: '0012345678', saldo });
  }

  function preencher(campo: string, valor: string): void {
    const input: HTMLInputElement = fixture.nativeElement.querySelector(`#${campo}`);
    input.value = valor;
    input.dispatchEvent(new Event('input'));
  }

  function preencherFormulario(): void {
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
    expect(fixture.nativeElement.textContent).toContain('Informe os 10 dígitos da conta de destino');
  });

  it('deve exibir a taxa e o total antes de agendar', async () => {
    preencherFormulario();
    await new Promise((continuar) => setTimeout(continuar, 350));

    http.expectOne(`${url}/simulacao`).flush({ taxa: 12, total: 1012 });
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('.previa').textContent).toContain('1,012.00');
  });

  it('deve agendar, exibir a taxa e atualizar o saldo', async () => {
    preencherFormulario();
    await enviar();

    const requisicao = http.expectOne(url);
    expect(requisicao.request.method).toBe('POST');
    expect(requisicao.request.body.contaDestino).toBe('9876543210');
    requisicao.flush({ id: 1, taxa: 12 });
    responderConta(8988);
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('app-alerta').textContent).toContain('sucesso');
    expect(fixture.nativeElement.querySelector('app-resumo-conta').textContent).toContain('8,988');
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

  it('deve repetir a chave ao reenviar os mesmos dados e trocá-la quando mudarem', async () => {
    preencherFormulario();

    const enviarComFalha = async (): Promise<string | null> => {
      await enviar();
      const requisicao = http.expectOne(url);
      requisicao.error(new ProgressEvent('error'));
      await fixture.whenStable();
      return requisicao.request.headers.get('Idempotency-Key');
    };

    const primeira = await enviarComFalha();
    const reenvio = await enviarComFalha();
    preencher('valor', '2000');
    const alterada = await enviarComFalha();

    expect(primeira).toBeTruthy();
    expect(reenvio).toBe(primeira);
    expect(alterada).not.toBe(primeira);
  });
});