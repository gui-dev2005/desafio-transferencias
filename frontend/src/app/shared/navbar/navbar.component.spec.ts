import { provideHttpClient } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { NavbarComponent } from './navbar.component';

describe('NavbarComponent', () => {
  async function criar(): Promise<ComponentFixture<NavbarComponent>> {
    await TestBed.configureTestingModule({
      imports: [NavbarComponent],
      providers: [provideRouter([{ path: '**', children: [] }]), provideHttpClient()],
    }).compileComponents();

    const fixture = TestBed.createComponent(NavbarComponent);
    await fixture.whenStable();
    return fixture;
  }

  afterEach(() => sessionStorage.clear());

  it('não deve exibir o menu para quem não entrou', async () => {
    const fixture = await criar();

    expect(fixture.nativeElement.querySelector('nav')).toBeNull();
  });

  it('deve exibir o menu e encerrar a sessão ao sair', async () => {
    sessionStorage.setItem(
      'sessao',
      JSON.stringify({ token: 'token', nome: 'Ana', conta: '0012345678' }),
    );
    const fixture = await criar();
    expect(fixture.nativeElement.textContent).toContain('Olá, Ana');

    fixture.nativeElement.querySelector('button').click();
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('nav')).toBeNull();
    expect(sessionStorage.getItem('sessao')).toBeNull();
  });
});