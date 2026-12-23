# Agendamento de Transferências

Agenda transferências com taxa calculada pela data e exibe o extrato.

## Tecnologias
Java 11, Spring Boot 2.7.18, H2, Angular 21, Docker

## Como subir
```bash
docker compose up --build
```
- App: http://localhost:4200
- Swagger: http://localhost:8080/swagger-ui/index.html

## Estrutura
- `backend`: monólito modular (domain, application, infrastructure)
- `frontend`: pages, services, models, shared

## Decisões
- Boot 2.7: o 3 exige Java 17
- Taxa calculada só na API, com BigDecimal
- Faixas em enum: só mudam valores
- Data passada ou acima de 50 dias é bloqueada