# Métodos e Códigos HTTP

## Métodos — qual usar

| Operação | Método | Rota típica | Corpo? | Idempotente? |
|---|---|---|---|---|
| Criar | **POST** | `/recursos` | sim | não |
| Listar | **GET** | `/recursos` | não | sim |
| Buscar um | **GET** | `/recursos/{id}` | não | sim |
| Substituir/atualizar tudo | **PUT** | `/recursos/{id}` | sim (todos os campos) | sim |
| Alterar parte (ex.: só o status) | **PATCH** | `/recursos/{id}` ou `/recursos/{id}/acao` | opcional | depende |
| Remover | **DELETE** | `/recursos/{id}` | não | sim |

### Por que o cancelamento é PATCH e não DELETE?

- **DELETE** apaga o recurso. Cancelar uma reserva **não apaga** — ela continua existindo com status `CANCELADA` (ainda aparece no `GET /reservas?status=CANCELADA`).
- **PUT** exige mandar o recurso inteiro. Aqui não há corpo.
- **PATCH** = modificação parcial de um recurso existente → **é o mais adequado**.
- `POST /reservas/{id}/cancelamento` também é defensável ("criar um cancelamento"), mas PATCH comunica melhor "alterar estado". Escolha um e justifique se perguntarem.

### Por que a atualização é PUT?

O enunciado manda **todos os campos** no corpo (responsavel, email, quantidade, datas, finalidade, salaId). Isso é substituição completa → **PUT**.

## Códigos de sucesso

| Código | Quando | No Spring |
|---|---|---|
| **200 OK** | GET, PUT, PATCH que retornam corpo | `ResponseEntity.ok(corpo)` |
| **201 Created** | POST que criou recurso | `ResponseEntity.created(uri).body(corpo)` |
| **204 No Content** | Sucesso sem corpo (ex.: DELETE) | `ResponseEntity.noContent().build()` |

> **Lista vazia NÃO é 404.** `GET /salas` sem salas → `200` com `[]`.

## Códigos de erro

| Código | Nome | Quando usar |
|---|---|---|
| **400** | Bad Request | Campo obrigatório ausente, formato inválido, JSON quebrado, tipo errado no parâmetro (`/salas/abc`, `?status=XYZ`), período inválido |
| **401** | Unauthorized | Sem credenciais ou credenciais erradas (o Spring Security faz sozinho) |
| **403** | Forbidden | Autenticado, mas sem permissão (não usado aqui — não há perfis) |
| **404** | Not Found | Recurso pelo id não existe (sala, reserva) |
| **405** | Method Not Allowed | Método não mapeado na rota (ex.: DELETE /salas/1) |
| **409** | Conflict | Conflita com o **estado atual** do recurso: horário já ocupado, cancelar algo já cancelado/concluído, duplicidade (e-mail/CPF repetido) |
| **422** | Unprocessable Entity | Dados sintaticamente corretos mas que **violam regra de negócio**: sala inativa, capacidade excedida, estoque insuficiente |
| **500** | Internal Server Error | **Nunca** deve acontecer em situação prevista pelo enunciado |

### 400 x 422 x 409 — como decidir

- O JSON/campo está **errado em si**? (faltando, formato, número negativo) → **400**
- O dado está certo, mas a **regra de negócio** não permite? (sala inativa, passou da capacidade) → **422**
- Existe **outro recurso / estado atual** que impede? (horário já ocupado, já cancelada) → **409**

> Muitos professores aceitam 400 para tudo que é regra de negócio. 422 e 409 mostram mais precisão. O importante é **nunca 500** e **ser coerente**.

## Parâmetros

| Tipo | Exemplo | Anotação |
|---|---|---|
| Rota (path) | `/salas/{id}` | `@PathVariable Long id` |
| Consulta (query) | `/reservas?salaId=1&status=AGENDADA` | `@RequestParam(required = false) Long salaId` |
| Corpo | JSON | `@RequestBody @Valid XRequest request` |

Regra prática: **identifica o recurso → path**. **Filtra/ordena uma lista → query**.

## Header Location no 201

```java
URI location = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(resposta.id())
        .toUri();
return ResponseEntity.created(location).body(resposta);
```
Resultado: `Location: http://localhost:8080/salas/1`
