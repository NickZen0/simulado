# Repositories e Consultas (Spring Data JPA)

```java
@Repository
public interface SalaRepository extends JpaRepository<Sala, Long> { }
```

Já vem pronto: `save`, `findById`, `findAll`, `existsById`, `deleteById`, `count`.

## Query methods (o Spring gera o SQL pelo nome)

| Método | SQL gerado (resumo) |
|---|---|
| `findByNome(String nome)` | `where nome = ?` |
| `findByNomeContainingIgnoreCase(String t)` | `where upper(nome) like upper('%t%')` |
| `findByAtivaTrue()` | `where ativa = true` |
| `findByCapacidadeGreaterThanEqual(Integer c)` | `where capacidade >= ?` |
| `findByStatus(StatusReserva s)` | `where status = ?` |
| `findBySalaId(Long id)` | `where sala_id = ?` (navega no relacionamento!) |
| `findBySalaIdAndStatus(Long id, StatusReserva s)` | `where sala_id = ? and status = ?` |
| `findByDataHoraInicioBetween(LocalDateTime a, LocalDateTime b)` | `where data_hora_inicio between ? and ?` |
| `existsByEmail(String email)` | `select count > 0 ... where email = ?` |
| `findAllByOrderByIdAsc()` | `order by id asc` |
| `findByStatusOrderByDataHoraInicioDesc(...)` | `where status = ? order by ... desc` |
| `countBySalaIdAndStatus(Long id, StatusReserva s)` | `select count(*) ...` |

Palavras-chave: `And`, `Or`, `Is`, `Not`, `In`, `NotIn`, `Between`, `LessThan`, `LessThanEqual`, `GreaterThan`, `GreaterThanEqual`, `Before`, `After`, `Like`, `Containing`, `StartingWith`, `EndingWith`, `IgnoreCase`, `True`, `False`, `IsNull`, `IsNotNull`, `OrderBy...Asc/Desc`.

> O nome do método usa os **atributos Java** (`dataHoraInicio`), não as colunas (`data_hora_inicio`).

## @Query com JPQL

JPQL usa **nome da classe e dos atributos Java**:

```java
@Query("SELECT r FROM Reserva r WHERE r.sala.id = :salaId AND r.status = :status")
List<Reserva> buscar(@Param("salaId") Long salaId, @Param("status") StatusReserva status);
```

## ⭐ Consulta de CONFLITO DE HORÁRIO

Dois períodos `[A_ini, A_fim)` e `[B_ini, B_fim)` se sobrepõem quando:

```
A_ini < B_fim   E   A_fim > B_ini
```

Usando `<` e `>` (estritos), períodos que só "encostam" (12–14 e 14–16) **não** conflitam — exatamente como o enunciado pede.

Teste mental com a reserva existente 14:00–16:00:

| Novo | `existente.ini < novo.fim` | `existente.fim > novo.ini` | Conflito |
|---|---|---|---|
| 13–15 | 14<15 ✔ | 16>13 ✔ | **sim** |
| 14:30–15:30 | ✔ | ✔ | **sim** |
| 15–17 | ✔ | ✔ | **sim** |
| 14–16 | ✔ | ✔ | **sim** |
| 12–14 | 14<14 ✘ | | não |
| 16–18 | ✔ | 16>16 ✘ | não |

```java
@Query("""
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
        FROM Reserva r
        WHERE r.sala.id = :salaId
          AND r.status = :status
          AND r.dataHoraInicio < :fim
          AND r.dataHoraFim > :inicio
        """)
boolean existeConflito(@Param("salaId") Long salaId,
                       @Param("status") StatusReserva status,
                       @Param("inicio") LocalDateTime inicio,
                       @Param("fim") LocalDateTime fim);
```

Para a **atualização**, acrescente `AND r.id <> :reservaId` (a própria reserva não conflita com ela mesma).

### Versão só com nome de método (se esquecer JPQL)
```java
boolean existsBySalaIdAndStatusAndDataHoraInicioLessThanAndDataHoraFimGreaterThan(
        Long salaId, StatusReserva status, LocalDateTime fim, LocalDateTime inicio);

boolean existsBySalaIdAndStatusAndDataHoraInicioLessThanAndDataHoraFimGreaterThanAndIdNot(
        Long salaId, StatusReserva status, LocalDateTime fim, LocalDateTime inicio, Long id);
```
⚠️ Atenção à **ordem dos parâmetros**: primeiro `fim` (vai com `DataHoraInicioLessThan`), depois `inicio`.

## Filtros opcionais (salaId e/ou status)

### Opção A — if/else no service (a usada no projeto, mais segura)
```java
if (salaId != null && status != null) return repo.findBySalaIdAndStatus(salaId, status);
if (salaId != null) return repo.findBySalaId(salaId);
if (status != null) return repo.findByStatus(status);
return repo.findAll();
```

### Opção B — uma @Query com parâmetros nulos
```java
@Query("""
        SELECT r FROM Reserva r
        WHERE (:salaId IS NULL OR r.sala.id = :salaId)
          AND (:status IS NULL OR r.status = :status)
        """)
List<Reserva> filtrar(@Param("salaId") Long salaId, @Param("status") StatusReserva status);
```
⚠️ No PostgreSQL às vezes dá `could not determine data type of parameter $1`. Se acontecer, use a opção A.

### Opção C — Query by Example / Specification
Mais avançado; não vale o tempo na prova.

## @EntityGraph (evita N+1 e LazyInitializationException)
```java
@EntityGraph(attributePaths = "sala")
List<Reserva> findByStatusOrderByIdAsc(StatusReserva status);
```
Faz um `JOIN` e já traz a sala junto.

## Optional — padrões

```java
Sala sala = repo.findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada"));

boolean existe = repo.existsById(id);
```
