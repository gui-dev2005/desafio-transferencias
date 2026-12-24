import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { CadastroComponent } from './cadastro.component';

describe('CadastroComponent', () => {
  const url = 'http://localhost:8080/api/usuarios';
  let fixture: ComponentFixture<CadastroComponent>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CadastroComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: '**', children: [] }]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CadastroComponent);
    http = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  afterEach(() => {
    http.verify();
    sessionStorage.clear();
  });

  async function enviar(senha: string): Promise<void> {
    const valores = { nome: 'Carla', email: 'carla@example.com', senha };
    for (const [campo, valor] of Object.entries(valores)) {
      const input: HTMLInputElement = fixture.nativeElement.querySelector(`#${campo}`);
      input.value = valor;
      input.dispatchEvent(new Event('input'));
    }
    fixture.nativeElement.querySelector('button[type="submit"]').click();
    await fixture.whenStable();
  }

  it('deve criar a conta e entrar automaticamente', async () => {
    await enviar('senha-de-teste');
    http.expectOne(url).flush({ token: 'token', nome: 'Carla', conta: '1234567890' });
    await fixture.whenStable();

    expect(sessionStorage.getItem('sessao')).toContain('1234567890');
    expect(TestBed.inject(Router).url).toBe('/agendamento');
  });

  it('não deve enviar senha curta', async () => {
    await enviar('123');

    http.expectNone(url);
    expect(fixture.nativeElement.textContent).toContain('pelo menos 8 caracteres');
  });
});