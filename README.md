# Agendamento de Transferências

Sistema para agendar transferências entre contas, com taxa calculada pela data, saldo e extrato por usuário.

## Telas

### Taxa calculada pela data

| 5 dias: R$ 12,00 | 20 dias: 8,2% | 51 dias: sem taxa |
|---|---|---|
| ![Taxa de R$ 12,00 para 5 dias](docs/taxa-5-dias.png) | ![Taxa de R$ 82,00 para 20 dias](docs/taxa-20-dias.png) | ![Aviso de que não há taxa para 51 dias](docs/sem-taxa-51-dias.png) |

### Erros tratados

| Login inválido | Saldo insuficiente | Conta inexistente |
|---|---|---|
| ![E-mail ou senha inválidos](docs/login-invalido.png) | ![Saldo insuficiente para o valor mais a taxa](docs/saldo-insuficiente.png) | ![A conta de destino não existe](docs/conta-inexistente.png) |

### As mesmas transferências nas duas contas

Ana, que envia:

![Extrato da Ana, com transferências enviada e a enviar](docs/extrato-ana.png)

Bruno, que recebe:

![Extrato do Bruno, com transferências recebida e a receber](docs/extrato-bruno.png)

## Tecnologias

| Camada | Ferramentas |
|---|---|
| Back-end | Java 11, Spring Boot 2.7.18, Spring Security, Spring Data JPA, H2 em memória |
| Front-end | Angular 21, TypeScript, RxJS |
| Testes | JUnit 5, Mockito, MockMvc, ArchUnit, Vitest |
| Infraestrutura | Docker, Docker Compose, nginx, Maven |

## Como subir

### Com Docker

```bash
docker compose up --build
```

### Sem Docker

Requer JDK 11 e Node.js 20.19+, 22.12+ ou 24.

```bash
# terminal 1
cd backend
./mvnw spring-boot:run

# terminal 2
cd frontend
npm ci
npm start
```

### Endereços

- Aplicação: http://localhost:4200
- Swagger: http://localhost:8080/swagger-ui/index.html

### Usuários de demonstração

A senha dos dois é `Demo@123`. Também é possível criar uma conta pela tela de cadastro. Toda conta começa com R$ 10.000,00.

| E-mail | Conta |
|---|---|
| ana@example.com | 0012345678 |
| bruno@example.com | 9876543210 |

## Regras de negócio

`taxa = valor fixo + (valor da transferência × percentual)`

| Dias até a transferência | Valor fixo | Percentual |
|---|---|---|
| 0 | R$ 3,00 | 2,5% |
| 1 a 10 | R$ 12,00 | 0,0% |
| 11 a 20 | R$ 0,00 | 8,2% |
| 21 a 30 | R$ 0,00 | 6,9% |
| 31 a 40 | R$ 0,00 | 4,7% |
| 41 a 50 | R$ 0,00 | 1,7% |
| Acima de 50 | Sem taxa: a transferência é bloqueada | |

- Quem envia é debitado em valor + taxa no momento do agendamento.
- Quem recebe é creditado na data da transferência.
- Não é possível agendar para data passada, para a própria conta, para conta inexistente ou sem saldo.

## Arquitetura

Monólito modular: cada assunto do negócio é um módulo, com as camadas da Clean Architecture dentro dele.

```
backend/src/main/java/com/guilherme/agendamento
├── transferencia         agendamento, taxa, saldo e extrato
│   ├── domain            regras puras, sem Spring nem JPA
│   ├── application       casos de uso e interfaces (ports)
│   └── infrastructure    API, banco e integração com o módulo usuario
├── usuario               cadastro, login e JWT
└── shared                configuração e tratamento de erros

frontend/src/app
├── pages                 login, cadastro, agendamento e extrato
├── shared                navegação, alerta e resumo da conta
├── services              comunicação com a API
└── guards, interceptors  acesso às telas e envio do token
```

As dependências apontam para dentro: `infrastructure → application → domain`. Testes com ArchUnit quebram o build se essa regra for violada.

### O caminho de um agendamento

```mermaid
sequenceDiagram
    participant A as Angular
    participant C as Controller
    participant U as AgendarTransferencia
    participant B as Banco
    A->>C: POST com token e Idempotency-Key
    C->>U: conta de origem lida do token
    U->>B: bloqueia a conta de origem
    U->>B: a chave já foi usada?
    alt chave repetida
        U-->>A: devolve o agendamento original
    else chave nova
        U->>U: calcula a taxa e confere o saldo
        U->>B: grava a transferência
        U-->>A: 201 Created
    end
```

## Pontos de destaque

### Autenticação com JWT

- O token vale **15 minutos**. Como não há sessão no servidor, ele não pode ser cancelado; a validade curta limita o uso de um token roubado.
- A conta de origem é lida do token, nunca da requisição. Um usuário não consegue movimentar nem consultar a conta de outro.
- As senhas são guardadas com BCrypt.

### Idempotência

Cada agendamento leva uma chave no cabeçalho `Idempotency-Key`. Se a resposta se perder e o envio for repetido, a API devolve o agendamento original, sem debitar de novo. A mesma chave com dados diferentes é recusada com 422.

### Concorrência

A conta de origem é bloqueada no banco (`PESSIMISTIC_WRITE`) durante a transação. Dois agendamentos simultâneos são tratados em fila, e o segundo já lê o saldo atualizado.

### Prévia da taxa

A taxa e o total aparecem antes da confirmação. O cálculo é feito só na API, e o agendamento calcula de novo, sem confiar no valor da tela.

## Decisões e trade-offs

| Decisão | Por quê | O que custa |
|---|---|---|
| Monólito modular em camadas | Isola as regras do framework e do banco | Mais classes do que um projeto deste tamanho exige |
| Enum para as faixas, e não Strategy | Só os números mudam, não o comportamento | Mudar uma taxa exige nova versão |
| `BigDecimal` para dinheiro | `double` tem erro de arredondamento | Código mais verboso |
| Saldo calculado, e não gravado | Nunca diverge do extrato | Lê todas as transferências da conta |
| Bloqueio pessimista | Simples e seguro para dinheiro | Agendamentos da mesma conta entram em fila |
| Token de 15 minutos, sem refresh token | Menos tempo de exposição | Login mais frequente |
| Spring Boot 2.7 | O Boot 3 exige Java 17, e o requisito é Java 11 | Linha antiga |
| Angular | Framework em que tenho mais prática | Não usa Vue, a primeira opção do desafio |

**Premissa:** com o login, o extrato mostra todos os agendamentos que envolvem a conta do usuário, e não os de outras pessoas.

## API

![Endpoints listados no Swagger](docs/api-endpoints.png)

| Método e rota | Função | Exige token |
|---|---|---|
| `POST /api/usuarios` | Criar conta | Não |
| `POST /api/auth/login` | Entrar | Não |
| `GET /api/conta` | Conta e saldo | Sim |
| `POST /api/transferencias/simulacao` | Ver taxa e total, sem gravar | Sim |
| `POST /api/transferencias` | Agendar (exige `Idempotency-Key`) | Sim |
| `GET /api/transferencias` | Extrato | Sim |

| Status | Quando |
|---|---|
| 400 | Campo ou cabeçalho ausente ou em formato inválido |
| 401 | Sem token, token vencido ou credenciais erradas |
| 422 | Dados válidos que violam uma regra de negócio |

## Testes

60 testes automatizados:

```bash
cd backend && ./mvnw test              # 43 testes
cd frontend && npm ci && npm test      # 17 testes
```

| O que é testado | Como |
|---|---|
| Limites de cada faixa de taxa | JUnit 5 parametrizado |
| Regras de agendamento, saldo e reenvio | JUnit 5 e Mockito |
| Status HTTP da API | MockMvc |
| Login, cadastro e acesso negado | Integração com Spring e H2 |
| Agendamentos simultâneos e chave repetida | Integração com duas threads |
| Dependências entre camadas | ArchUnit |
| Telas, sessão, prévia da taxa e reenvio | Vitest |

Os testes do back-end também rodam em Java 11 na criação da imagem Docker.

## Próximos passos

- PostgreSQL com migrações Flyway
- Refresh token com possibilidade de cancelamento
- Integração contínua com GitHub Actions
- Paginação no extrato e soma do saldo no banco