import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { TestBed } from '@angular/core/testing';

import { ResumoContaComponent } from './resumo-conta.component';

registerLocaleData(localePt);

describe('ResumoContaComponent', () => {
  it('deve exibir a conta e o saldo', async () => {
    await TestBed.configureTestingModule({
      imports: [ResumoContaComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: LOCALE_ID, useValue: 'pt-BR' },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(ResumoContaComponent);
    fixture.detectChanges();
    TestBed.inject(HttpTestingController)
      .expectOne('http://localhost:8080/api/conta')
      .flush({ conta: '0012345678', saldo: 10000 });
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('0012345678');
    expect(fixture.nativeElement.textContent).toContain('10.000,00');
  });
});