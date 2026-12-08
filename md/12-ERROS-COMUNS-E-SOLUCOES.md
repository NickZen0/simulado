# Erros Comuns e Soluções Rápidas

## Ao iniciar a aplicação

| Mensagem (trecho) | Causa | Solução |
|---|---|---|
| `Connection to localhost:5432 refused` | PostgreSQL parado | Iniciar serviço do PostgreSQL |
| `FATAL: password authentication failed for user "postgres"` | Senha do banco errada | Corrigir `spring.datasource.password` |
| `FATAL: database "x" does not exist` | Banco não criado | `CREATE DATABASE x;` |
| `Unsupported Database: PostgreSQL 16` | Falta `flyway-database-postgresql` | Adicionar dependência e recarregar Maven |
| `Validate failed: Migration checksum mismatch` | Editou migration que já rodou | Recriar o banco (ou `flyway_schema_history` delete da versão) |
| `Found non-empty schema(s) "public" but no schema history table` | Banco já tinha tabelas criadas à mão/Hibernate | Recriar banco vazio (ou `spring.flyway.baseline-on-migrate=true`, mas melhor recriar) |
| `Schema-validation: missing table [salas]` | Migration não rodou (nome errado, pasta errada) | Conferir `db/migration/V1__x.sql` (dois `_`) |
| `Schema-validation: missing column [email_responsavel] in table [reservas]` | Nome da coluna diferente entre SQL e entidade | Igualar `@Column(name=...)` e migration |
| `Schema-validation: wrong column type encountered in column [capacidade]; found [int8 (Types#BIGINT)], but expecting [integer]` | Tipo SQL ≠ tipo Java | `INTEGER` ↔ `Integer`, `BIGINT` ↔ `Long` |
| `Not a managed type: class ...` | Entidade fora do pacote da classe `main` ou sem `@Entity` | Mover para subpacote de `br.senai.xxx` |
| `No property 'xyz' found for type 'Reserva'` | Query method com nome de atributo errado | Conferir nome exato do atributo Java |
| `Parameter 0 of constructor in XService required a bean of type 'YRepository'` | Repository fora do pacote ou não é interface `extends JpaRepository` | Conferir pacote e assinatura |
| `Could not resolve placeholder` | Erro de digitação no properties | Conferir |
| `Port 8080 was already in use` | Outra instância rodando | Parar a anterior ou `server.port=8081` |
| `mappedBy reference an unknown target entity property` | `mappedBy` com nome errado | Usar o nome do atributo no lado `@ManyToOne` |

## Ao chamar a API

| Sintoma | Causa | Solução |
|---|---|---|
| 401 em `/status` | Não liberou a rota | `.requestMatchers(HttpMethod.GET, "/status").permitAll()` |
| 403 em POST/PUT com senha certa | CSRF ativo | `.csrf(AbstractHttpConfigurer::disable)` |
| 401 em vez de 400/404 | `/error` protegido | `.requestMatchers("/error").permitAll()` |
| 415 Unsupported Media Type | Faltou `Content-Type: application/json` | Adicionar header no teste |
| 400 com JSON aparentemente certo | Nome do campo diferente do DTO; data em outro formato | Comparar campo a campo |
| Campos `null` na entidade salva | Record/DTO com nome diferente do JSON | Igualar nomes |
| Validação não funciona (salva vazio) | Falta `@Valid` ou dependência `spring-boot-starter-validation` | Adicionar |
| 500 com `LazyInitializationException` | Acessou relação LAZY fora de transação | Converter DTO dentro do service `@Transactional`, ou `@EntityGraph`, ou tirar o LAZY |
| 500 com `StackOverflowError` / JSON infinito | Devolveu entidade com relação bidirecional | Devolver DTO |
| 500 `could not determine data type of parameter` | `:param IS NULL` no PostgreSQL | Usar if/else com query methods separados |
| 500 em `?status=abc` | `MethodArgumentTypeMismatchException` não tratada | Tratar no handler → 400 |
| 500 com `NullPointerException` em regra | Comparou Boolean/Integer nulo | `Boolean.TRUE.equals(x)`; garantir `@NotNull` no DTO |
| Data volta `"2026-12-10T14:00"` sem segundos | Comportamento padrão do Jackson | `@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")` |
| Enum salvo como 0, 1, 2 | Faltou `@Enumerated(EnumType.STRING)` | Adicionar |

## Maven / IntelliJ

| Sintoma | Solução |
|---|---|
| Imports vermelhos depois de mexer no pom | Ícone "Load Maven Changes" (Ctrl+Shift+O) |
| `javax.persistence` não existe | Spring Boot 3 usa `jakarta.persistence` |
| `release version 21 not supported` | JDK do projeto diferente: File → Project Structure → SDK; ou mudar `<java.version>` para 17 |
| Records não compilam | Java < 16 — usar classes com getters/setters |

## Comandos úteis no psql

```sql
\l                       -- lista bancos
\c reservas_salas        -- conecta
\dt                      -- lista tabelas
\d reservas              -- estrutura da tabela
SELECT * FROM flyway_schema_history;
DROP SCHEMA public CASCADE; CREATE SCHEMA public;   -- zera tudo (cuidado)
```
