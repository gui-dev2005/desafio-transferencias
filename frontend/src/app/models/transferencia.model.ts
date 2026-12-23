export interface TransferenciaRequest {
  contaOrigem: string;
  contaDestino: string;
  valor: number;
  dataTransferencia: string;
}

export interface Transferencia extends TransferenciaRequest {
  id: number;
  taxa: number;
  dataAgendamento: string;
}

export interface ErroApi {
  mensagem: string;
  campos: Record<string, string>;
}