import { Routes } from '@angular/router';

import { AgendamentoComponent } from './pages/agendamento/agendamento.component';
import { ExtratoComponent } from './pages/extrato/extrato.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'agendamento' },
  { path: 'agendamento', component: AgendamentoComponent, title: 'Agendar transferência' },
  { path: 'extrato', component: ExtratoComponent, title: 'Extrato de agendamentos' },
  { path: '**', redirectTo: 'agendamento' },
];