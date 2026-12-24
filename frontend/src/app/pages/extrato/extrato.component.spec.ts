import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { Transferencia } from '../../models/transferencia.model';
import { ExtratoComponent } from './extrato.component';

registerLocaleData(localePt);

describe('ExtratoComponent', () => {
  let fixture: ComponentFixture<ExtratoComponent>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ExtratoComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: LOCALE_ID, useValue: 'pt-BR' },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ExtratoComponent);
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  async function responder(transferencias: Transferencia[]): Promise<string> {
    http.expectOne('http://localhost:8080/api/conta').flush({ conta: '0012345678', saldo: 10000 });
    http.expectOne('http://localhost:8080/api/transferencias').flush(transferencias);
    await fixture.whenStable();
    return fixture.nativeElement.textContent;
  }

  it('deve listar os agendamentos formatados', async () => {
    const texto = await responder([
      {
        id: 1,
        contaOrigem: '0012345678',
        contaDestino: '9876543210',
        valor: 1000,
        taxa: 12,
        dataTransferencia: '2026-12-28',
        dataAgendamento: '2026-12-23',
        status: 'A_ENVIAR',
      },
    ]);

    expect(texto).toContain('0012345678');
    expect(texto).toContain('1.000,00');
    expect(texto).toContain('28/12/2026');
    expect(texto).toContain('A enviar');
  });

  it('deve avisar quando não houver agendamentos', async () => {
    expect(await responder([])).toContain('Nenhum agendamento cadastrado');
  });
});