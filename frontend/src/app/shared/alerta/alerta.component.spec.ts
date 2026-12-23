import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AlertaComponent } from './alerta.component';

describe('AlertaComponent', () => {
  let fixture: ComponentFixture<AlertaComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AlertaComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(AlertaComponent);
    fixture.componentRef.setInput('mensagem', 'Não há taxa aplicável');
    await fixture.whenStable();
  });

  it('deve exibir a mensagem', () => {
    expect(fixture.nativeElement.textContent).toContain('Não há taxa aplicável');
  });

  it('deve avisar quando for fechado', () => {
    let fechou = false;
    fixture.componentInstance.fechar.subscribe(() => (fechou = true));

    fixture.nativeElement.querySelector('button').click();

    expect(fechou).toBe(true);
  });
});