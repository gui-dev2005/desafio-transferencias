import { HttpErrorResponse } from '@angular/common/http';

interface ErroApi {
  mensagem: string;
  campos: Record<string, string>;
}

export function mensagemDeErro(erro: HttpErrorResponse): string {
  if (erro.status === 0) {
    return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
  }

  const corpo = erro.error as ErroApi | null;
  const campos = Object.values(corpo?.campos ?? {});

  if (campos.length > 0) {
    return campos.join('. ');
  }
  return corpo?.mensagem ?? 'Ocorreu um erro inesperado. Tente novamente.';
}