export interface LoginRequest {
  email: string;
  senha: string;
}

export interface CadastroRequest extends LoginRequest {
  nome: string;
}

export interface Sessao {
  token: string;
  nome: string;
  conta: string;
}

export interface ContaResumo {
  conta: string;
  saldo: number;
}