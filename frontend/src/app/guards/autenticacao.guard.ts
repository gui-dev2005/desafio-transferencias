import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AutenticacaoService } from '../services/autenticacao.service';

export const autenticadoGuard: CanActivateFn = () =>
  inject(AutenticacaoService).sessao() !== null || inject(Router).createUrlTree(['/login']);

export const visitanteGuard: CanActivateFn = () =>
  inject(AutenticacaoService).sessao() === null || inject(Router).createUrlTree(['/agendamento']);