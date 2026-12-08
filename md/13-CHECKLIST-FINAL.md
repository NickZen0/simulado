# Checklist Final (antes de entregar)

## Banco e Flyway (10 pts)
- [ ] `ddl-auto=validate` (ou `none`) — nunca `update`/`create`
- [ ] Dependências `flyway-core` + `flyway-database-postgresql`
- [ ] `V1__...` (estrutura inicial) e `V2__...` (evolução: tabela filha + FK)
- [ ] Constraints: `NOT NULL`, `FOREIGN KEY`, `CHECK` onde fizer sentido
- [ ] **Testado com banco recém-criado e vazio**

## Modelagem (15 pts)
- [ ] `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`
- [ ] Tipos adequados (`LocalDateTime` para data/hora, `Integer`, `Boolean`, `BigDecimal` para dinheiro)
- [ ] Enum com `@Enumerated(EnumType.STRING)`
- [ ] `@ManyToOne` + `@JoinColumn` no filho
- [ ] (Opcional) `@OneToMany(mappedBy=...)` no pai

## Persistência (8 pts)
- [ ] Repositories `extends JpaRepository`
- [ ] Consulta de conflito com sala + status + período
- [ ] Filtros: sem filtro, só salaId, só status, os dois

## Regras de negócio (20 pts)
- [ ] Sala existe (404)
- [ ] Sala ativa (422)
- [ ] Capacidade (422)
- [ ] Período: início < fim (400)
- [ ] Status inicial automático AGENDADA
- [ ] Conflito (409)
- [ ] Atualização ignora a própria reserva no conflito
- [ ] Atualização preserva id e status
- [ ] Cancelamento: já cancelada → 409; concluída → 409
- [ ] Reserva cancelada **não** bloqueia novo agendamento no mesmo horário

## API REST (15 pts)
- [ ] POST → 201 (+ Location)
- [ ] GET → 200; lista vazia → `[]`
- [ ] PUT → 200
- [ ] PATCH cancelamento → 200
- [ ] Recurso inexistente → 404
- [ ] JSON de resposta **idêntico** ao enunciado (nomes dos campos, sala aninhada)

## DTOs e validação (8 pts)
- [ ] Request e Response separados das entidades
- [ ] Request recebe `salaId` (não o objeto sala)
- [ ] `@Valid` no controller
- [ ] `@NotBlank`, `@Email`, `@Positive`, `@NotNull` nos campos do enunciado
- [ ] Nenhuma entidade retornada direto

## Segurança (10 pts)
- [ ] Usuário `avaliador` / `senai123`
- [ ] `BCryptPasswordEncoder`
- [ ] `/status` público
- [ ] Demais rotas → 401 sem credencial
- [ ] Credencial errada → 401
- [ ] POST/PUT/PATCH funcionando com credencial (CSRF desativado)

## Qualidade (4 pts)
- [ ] Compila sem erros
- [ ] Sobe sem exceção no console
- [ ] Sem código morto, sem `System.out.println` esquecido
- [ ] Nomes coerentes em português (ou todos em inglês — não misture)

## Testes manuais (roteiro do enunciado)
- [ ] `GET /status` sem auth → 200 `{"status":"online"}`
- [ ] `GET /salas` sem auth → 401
- [ ] Criar sala → 201
- [ ] Criar sala sem nome → 400
- [ ] Buscar sala 999 → 404
- [ ] Criar reserva válida → 201 com `status: AGENDADA`
- [ ] Reserva conflitante → 409
- [ ] Reserva 12–14 e 16–18 (encostando) → 201
- [ ] Reserva com mais participantes que a capacidade → 422
- [ ] Reserva em sala inativa → 422
- [ ] Reserva com fim antes do início → 400
- [ ] Reserva com e-mail inválido → 400
- [ ] Filtros `?salaId=1`, `?status=AGENDADA`, os dois
- [ ] Atualizar mantendo o mesmo horário → 200 (não conflita consigo)
- [ ] Cancelar → 200 `CANCELADA`
- [ ] Cancelar de novo → 409
- [ ] Após cancelar, nova reserva no mesmo horário → 201

## Se não deu tempo
Escreva no README o que foi concluído e o que ficou faltando (o enunciado pede isso explicitamente).
