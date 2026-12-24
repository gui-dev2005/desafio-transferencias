# Agendamento de Transferências

Contas com saldo, transferências com taxa pela data e extrato por usuário.

**Stack:** Java 11, Spring Boot 2.7.18, H2, JWT, Angular 21, Docker

## Como subir
`docker compose up --build`

App: http://localhost:4200

API: http://localhost:8080/swagger-ui/index.html

Sem Docker: `./mvnw spring-boot:run` em `backend` e `npm ci && npm start` em `frontend`

## Usuários (senha `Demo@123`)
- ana@example.com: 0012345678
- bruno@example.com: 9876543210

## Decisões
- Monólito modular, Clean Architecture
- Boot 2.7: o 3 exige Java 17
- Taxas em enum, com BigDecimal
- Conta bloqueada ao agendar: evita gasto duplo
- Extrato mostra só a conta logada
- Angular: framework em que tenho mais prática

## Testes
54 automatizados, todos passando:
- Back-end (38): JUnit 5, Mockito, MockMvc e ArchUnit. `./mvnw test`
- Front-end (16): Vitest. `npm test`

Cobrem limites das taxas, saldo, login, status HTTP e dois agendamentos simultâneos. O fluxo também foi validado manualmente nas telas.
