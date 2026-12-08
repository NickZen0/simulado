# Flyway e Migrations

## Dependências (Spring Boot 3.x + PostgreSQL)

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-postgresql</artifactId>
</dependency>
```

> Sem o `flyway-database-postgresql` → erro **"Unsupported Database: PostgreSQL 16"**.

## application.properties

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
```

- `validate` = Hibernate **só confere** se entidades batem com as tabelas. Não cria nada. (O enunciado proíbe `create`, `update`, `create-drop`.)
- `none` também é aceito, mas `validate` pega erros de mapeamento cedo.

## Pasta e nome

```
src/main/resources/db/migration/
    V1__criar_tabela_salas.sql
    V2__criar_tabela_reservas.sql
    V3__adicionar_coluna_x.sql   (se precisar evoluir)
```

Formato: `V` + número + **dois underscores** `__` + descrição + `.sql`

| Nome | Válido? |
|---|---|
| `V1__criar_salas.sql` | ✅ |
| `V1_criar_salas.sql` | ❌ (um underscore só — ignorado!) |
| `v1__criar_salas.sql` | ❌ (v minúsculo) |
| `V1.1__ajuste.sql` | ✅ |

## Regra de ouro

**Nunca edite uma migration que já rodou.** O Flyway guarda o checksum em `flyway_schema_history`. Se mudar o arquivo → erro `Validate failed: Migration checksum mismatch`.

Como corrigir na prova (banco de teste, pode apagar):
```sql
DROP DATABASE reservas_salas;
CREATE DATABASE reservas_salas;
```
(no pgAdmin: desconecte antes; ou `DROP SCHEMA public CASCADE; CREATE SCHEMA public;`)

Em produção o certo seria criar uma `V3__corrige_x.sql`.

## Tipos SQL ↔ Java

| PostgreSQL | Java | Observação |
|---|---|---|
| `BIGSERIAL PRIMARY KEY` | `Long id` + `@GeneratedValue(strategy = IDENTITY)` | auto incremento |
| `BIGINT` | `Long` | chaves estrangeiras |
| `INTEGER` | `Integer` | |
| `VARCHAR(n)` | `String` | |
| `TEXT` | `String` | |
| `BOOLEAN` | `Boolean` | |
| `NUMERIC(10,2)` | `BigDecimal` | dinheiro: **nunca** double |
| `DATE` | `LocalDate` | |
| `TIME` | `LocalTime` | |
| `TIMESTAMP` | `LocalDateTime` | |
| `VARCHAR(20)` | `enum` + `@Enumerated(EnumType.STRING)` | |

## Modelos de SQL

### Tabela simples (V1)
```sql
CREATE TABLE salas (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    localizacao VARCHAR(150) NOT NULL,
    capacidade INTEGER NOT NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_salas_capacidade CHECK (capacidade > 0)
);
```

### Tabela filha com FK (V2)
```sql
CREATE TABLE reservas (
    id BIGSERIAL PRIMARY KEY,
    responsavel VARCHAR(100) NOT NULL,
    email_responsavel VARCHAR(150) NOT NULL,
    quantidade_participantes INTEGER NOT NULL,
    data_hora_inicio TIMESTAMP NOT NULL,
    data_hora_fim TIMESTAMP NOT NULL,
    finalidade VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    sala_id BIGINT NOT NULL,
    CONSTRAINT fk_reservas_sala FOREIGN KEY (sala_id) REFERENCES salas (id),
    CONSTRAINT ck_reservas_status CHECK (status IN ('AGENDADA', 'CANCELADA', 'CONCLUIDA'))
);
CREATE INDEX idx_reservas_sala_id ON reservas (sala_id);
```

### Evoluções comuns (V3, V4…)
```sql
ALTER TABLE salas ADD COLUMN descricao VARCHAR(255);
ALTER TABLE salas ADD COLUMN andar INTEGER NOT NULL DEFAULT 0;
ALTER TABLE salas ALTER COLUMN nome TYPE VARCHAR(150);
ALTER TABLE salas RENAME COLUMN localizacao TO local;
ALTER TABLE reservas ADD CONSTRAINT uk_reservas_email UNIQUE (email_responsavel);
ALTER TABLE reservas ADD COLUMN sala_id BIGINT REFERENCES salas(id);
INSERT INTO salas (nome, localizacao, capacidade, ativa) VALUES ('Sala 1', 'Bloco A', 10, true);
```

### Muitos-para-muitos (se cair N:N)
```sql
CREATE TABLE aluno_curso (
    aluno_id BIGINT NOT NULL REFERENCES alunos(id),
    curso_id BIGINT NOT NULL REFERENCES cursos(id),
    PRIMARY KEY (aluno_id, curso_id)
);
```

## Nome de coluna: Java camelCase → SQL snake_case

O Spring Boot converte automaticamente: `emailResponsavel` → `email_responsavel`. Mesmo assim, coloque `@Column(name = "email_responsavel")` para deixar explícito e evitar surpresa.

## Conferir no banco

```sql
SELECT * FROM flyway_schema_history;
\d reservas          -- no psql
```
