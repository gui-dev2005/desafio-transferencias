import { Routes } from '@angular/router';

import { autenticadoGuard, visitanteGuard } from './guards/autenticacao.guard';
import { AgendamentoComponent } from './pages/agendamento/agendamento.component';
import { CadastroComponent } from './pages/cadastro/cadastro.component';
import { ExtratoComponent } from './pages/extrato/extrato.component';
import { LoginComponent } from './pages/login/login.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'agendamento' },
  { path: 'login', component: LoginComponent, canActivate: [visitanteGuard], title: 'Entrar' },
  { path: 'cadastro', component: CadastroComponent, canActivate: [visitanteGuard], title: 'Criar conta' },
  { path: 'agendamento', component: AgendamentoComponent, canActivate: [autenticadoGuard], title: 'Agendar transferência' },
  { path: 'extrato', component: ExtratoComponent, canActivate: [autenticadoGuard], title: 'Extrato de agendamentos' },
  { path: '**', redirectTo: 'agendamento' },
];