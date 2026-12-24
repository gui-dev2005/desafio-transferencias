import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  const url = 'http://localhost:8080/api/auth/login';
  let fixture: ComponentFixture<LoginComponent>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: '**', children: [] }]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    http = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  afterEach(() => {
    http.verify();
    sessionStorage.clear();
  });

  function preencher(campo: string, valor: string): void {
    const input: HTMLInputElement = fixture.nativeElement.querySelector(`#${campo}`);
    input.value = valor;
    input.dispatchEvent(new Event('input'));
  }

  function enviar(): void {
    preencher('email', 'ana@example.com');
    preencher('senha', 'senha-de-teste');
    fixture.nativeElement.querySelector('button[type="submit"]').click();
  }

  it('deve guardar a sessão e ir para o agendamento', async () => {
    enviar();
    http.expectOne(url).flush({ token: 'token', nome: 'Ana', conta: '0012345678' });
    await fixture.whenStable();

    expect(sessionStorage.getItem('sessao')).toContain('0012345678');
    expect(TestBed.inject(Router).url).toBe('/agendamento');
  });

  it('deve exibir o erro quando a senha estiver errada', async () => {
    enviar();
    http
      .expectOne(url)
      .flush(
        { mensagem: 'E-mail ou senha inválidos', campos: {} },
        { status: 401, statusText: 'Unauthorized' },
      );
    await fixture.whenStable();

    expect(fixture.nativeElement.textContent).toContain('E-mail ou senha inválidos');
    expect(sessionStorage.getItem('sessao')).toBeNull();
  });
});