export type StatusTransferencia = 'A_ENVIAR' | 'ENVIADA' | 'A_RECEBER' | 'RECEBIDA';

export interface TransferenciaRequest {
  contaDestino: string;
  valor: number;
  dataTransferencia: string;
}

export interface Transferencia extends TransferenciaRequest {
  id: number;
  contaOrigem: string;
  taxa: number;
  dataAgendamento: string;
  status?: StatusTransferencia;
}

export interface SimulacaoRequest {
  valor: number;
  dataTransferencia: string;
}

export interface Simulacao {
  taxa: number;
  total: number;
}
