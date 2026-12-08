# API de Reservas de Salas — Simulado

API REST em Java 21 + Spring Boot 3.5 + Spring Data JPA + Spring Security (HTTP Basic) + Flyway + PostgreSQL.

## Como rodar

1. Criar o banco vazio no PostgreSQL:
   ```sql
   CREATE DATABASE reservas_salas;
   ```
2. Conferir usuário/senha do banco em `src/main/resources/application.properties`.
3. Rodar a aplicação (IntelliJ: botão Run em `ReservasSalasApplication`, ou terminal):
   ```bash
   mvn spring-boot:run
   ```
4. O Flyway cria as tabelas sozinho (V1 → salas, V2 → reservas + FK).

Usuário da API: `avaliador` / `senai123`

## Rotas

| Método | Rota | Auth | Sucesso | Descrição |
|---|---|---|---|---|
| GET | `/status` | não | 200 | Verifica se a API está online |
| POST | `/salas` | sim | 201 | Cadastra sala |
| GET | `/salas` | sim | 200 | Lista salas |
| GET | `/salas/{id}` | sim | 200 | Busca sala |
| POST | `/reservas` | sim | 201 | Cadastra reserva |
| GET | `/reservas?salaId=&status=` | sim | 200 | Lista reservas (filtros opcionais) |
| GET | `/reservas/{id}` | sim | 200 | Busca reserva |
| PUT | `/reservas/{id}` | sim | 200 | Atualiza reserva |
| PATCH | `/reservas/{id}/cancelamento` | sim | 200 | Cancela reserva |

## Códigos de erro usados

| Situação | Código |
|---|---|
| Dados obrigatórios ausentes / formato inválido / JSON quebrado | 400 |
| Período inválido (início >= fim) | 400 |
| Sem credenciais ou credenciais erradas | 401 |
| Sala ou reserva não encontrada | 404 |
| Conflito de horário | 409 |
| Cancelar reserva já cancelada ou concluída | 409 |
| Sala inativa | 422 |
| Capacidade excedida | 422 |

## Estrutura

```
src/main/java/br/senai/reservas
├── ReservasSalasApplication.java
├── config/SecurityConfig.java
├── controller/ (StatusController, SalaController, ReservaController)
├── dto/        (Requests, Responses, ErroResponse)
├── entity/     (Sala, Reserva, StatusReserva)
├── exception/  (exceções + GlobalExceptionHandler)
├── repository/ (SalaRepository, ReservaRepository)
└── service/    (SalaService, ReservaService)
src/main/resources
├── application.properties
└── db/migration (V1__criar_tabela_salas.sql, V2__criar_tabela_reservas.sql)
```

## Material de apoio

Veja a pasta `material-apoio/` — comece pelo `00-INDICE.md`.
Para testar: `testes/requisicoes.http` (IntelliJ/VS Code), `testes/testar-api.sh` (curl) ou `testes/postman_collection.json`.
