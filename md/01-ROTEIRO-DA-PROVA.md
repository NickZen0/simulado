# Roteiro da Prova (2h30)

A ideia: **fazer funcionar primeiro, refinar depois**. Uma API que sobe e responde vale muito mais que uma perfeita que não compila.

## Fase 0 — Leitura (10 min) → até 0:10

Leia o enunciado inteiro e anote, numa folha:

1. **Entidade "pai"** (ex.: Sala) e **entidade "filha"** (ex.: Reserva). Quem tem `N` de quem?
2. **Campos** de cada uma com o tipo Java (String, Integer, Boolean, LocalDateTime, BigDecimal, enum).
3. **Enum de status** e seus valores. Qual é o status inicial?
4. **Rotas** (copie a tabela) e o **método HTTP** de cada (veja `02-CODIGOS-E-METODOS-HTTP.md`).
5. **Regras de negócio** — numere cada uma. Vão virar `if` no service.
6. **Usuário e senha** do HTTP Basic.
7. **Campos da resposta** — o JSON de resposta é diferente do request? (ex.: `sala` aninhada com só `id`, `nome`, `localizacao`).

## Fase 1 — Projeto e banco (15 min) → até 0:25

- [ ] Criar projeto (ou copiar este e renomear — veja `11-ADAPTAR-PARA-OUTRO-TEMA.md`)
- [ ] Dependências: Web, Data JPA, Security, Validation, Flyway (core + database-postgresql), PostgreSQL Driver
- [ ] `CREATE DATABASE nome_do_banco;` no pgAdmin/psql
- [ ] `application.properties` com `ddl-auto=validate` (NUNCA `update`/`create`)
- [ ] `V1__...sql` (tabela pai) e `V2__...sql` (tabela filha + FK)
- [ ] **Rodar a aplicação já aqui.** Se o Flyway criou as tabelas, ótimo. Se der erro, resolva agora.

> Dica: se você rodar antes de ter entidades, o `validate` não reclama de nada. Rodar cedo valida conexão e migrations.

## Fase 2 — Entidades e repositories (15 min) → até 0:40

- [ ] Enum de status
- [ ] Entidade pai (`@Entity`, `@Table`, `@Id`, `@GeneratedValue(IDENTITY)`, `@Column`)
- [ ] Entidade filha (`@ManyToOne` + `@JoinColumn(name="pai_id")`, `@Enumerated(EnumType.STRING)`)
- [ ] Repositories (`extends JpaRepository<Entidade, Long>`)
- [ ] **Rodar de novo.** O `validate` agora confere entidade × tabela. Erro aqui = nome de coluna/tipo divergente.

## Fase 3 — Segurança + status (10 min) → até 0:50

- [ ] `SecurityConfig` (copiar de `10-SPRING-SECURITY-BASIC.md`)
- [ ] `StatusController` → `GET /status` retornando `{"status":"online"}`
- [ ] Testar: `/status` sem senha = 200; `/salas` sem senha = 401

## Fase 4 — CRUD do pai (20 min) → até 1:10

- [ ] DTOs: `PaiRequest` (com validações) e `PaiResponse`
- [ ] Exceções + `GlobalExceptionHandler` (copiar de `09-TRATAMENTO-DE-ERROS.md`)
- [ ] `PaiService`: cadastrar, listar, buscarPorId, buscarEntidade
- [ ] `PaiController`: POST (201), GET lista (200), GET por id (200)
- [ ] Testar com o `.http`

## Fase 5 — Filho: cadastro com regras (30 min) → até 1:40

- [ ] DTOs: `FilhoRequest` (recebe `paiId`), `FilhoResponse` (com `PaiResumoResponse` aninhado)
- [ ] Query de conflito no repository
- [ ] Service `cadastrar`, na ordem:
  1. período válido (400)
  2. pai existe (404)
  3. pai ativo (422)
  4. capacidade/limite (422)
  5. conflito (409)
  6. status inicial automático
  7. salvar e converter para DTO
- [ ] Controller POST → 201

## Fase 6 — Filho: listar, buscar, atualizar, cancelar (25 min) → até 2:05

- [ ] Listar com filtros opcionais (`@RequestParam(required = false)`)
- [ ] Buscar por id (404 se não existe)
- [ ] Atualizar (PUT): mesmas regras do cadastro + ignorar a própria reserva no conflito + manter status
- [ ] Cancelar (PATCH `/{id}/cancelamento`): verificar status atual → 409 se já cancelada/concluída

## Fase 7 — Testes e revisão (25 min) → até 2:30

- [ ] Apagar e recriar o banco (`DROP DATABASE` / `CREATE DATABASE`) e subir de novo → prova que funciona do zero
- [ ] Rodar todos os testes do `.http` / script
- [ ] Revisar `13-CHECKLIST-FINAL.md`
- [ ] Se faltou algo, **anote no README** o que ficou pendente (o enunciado pede isso)

## Se estiver atrasado — prioridade de pontos

1. Compilar e subir (sem isso, quase zero)
2. Migrations + entidades + relacionamento (25 pts somados com modelagem)
3. Regras de negócio no service (20 pts — maior peso!)
4. Métodos/códigos HTTP corretos (15 pts)
5. Segurança (10 pts) — é copiar e colar, não deixe para o fim
6. DTOs e validação (8 pts)
