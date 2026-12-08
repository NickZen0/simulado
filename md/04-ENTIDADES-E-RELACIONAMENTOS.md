# Entidades e Relacionamentos (JPA)

## Esqueleto de entidade

```java
@Entity
@Table(name = "salas")
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false)
    private Boolean ativa;

    public Sala() { }               // OBRIGATÓRIO para o JPA

    // getters e setters (no IntelliJ: Alt+Insert → Getter and Setter)
}
```

Checklist da entidade:
- [ ] `@Entity` e `@Table(name = "...")` com o nome **igual** à migration
- [ ] `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` (combina com `BIGSERIAL`)
- [ ] Construtor vazio
- [ ] Getters/setters (sem `setId` — o id é gerado pelo banco)
- [ ] Tipos wrapper (`Integer`, `Long`, `Boolean`), não primitivos

## Enum de status

```java
public enum StatusReserva { AGENDADA, CANCELADA, CONCLUIDA }
```
Na entidade:
```java
@Enumerated(EnumType.STRING)
@Column(nullable = false, length = 20)
private StatusReserva status;
```
> **Sempre `EnumType.STRING`.** O padrão (`ORDINAL`) salva 0, 1, 2 — se alguém reordenar o enum, os dados viram outra coisa. E a coluna no banco é `VARCHAR`.

## Relacionamento 1:N (o mais comum na prova)

"Cada reserva está associada a **uma única** sala. Uma sala pode ter **várias** reservas."

→ Reserva é o lado **N** (muitos) → é ela quem tem a FK `sala_id` → `@ManyToOne`.

### Lado N (obrigatório) — dono do relacionamento
```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "sala_id", nullable = false)
private Sala sala;
```

### Lado 1 (opcional) — inverso
```java
@OneToMany(mappedBy = "sala")
private List<Reserva> reservas = new ArrayList<>();
```
- `mappedBy = "sala"` → nome do **atributo Java** em `Reserva`, não da coluna.
- Não coloque `@JoinColumn` aqui.
- **Nunca** devolva a entidade direto no controller com os dois lados mapeados → loop infinito no JSON (`StackOverflowError`). Por isso usamos DTO.

### Como frase-chave para lembrar
> "Quem tem a chave estrangeira na tabela é o `@ManyToOne`."

## Outros relacionamentos

### 1:1
```java
@OneToOne
@JoinColumn(name = "endereco_id", unique = true)
private Endereco endereco;
```

### N:N
```java
@ManyToMany
@JoinTable(name = "aluno_curso",
        joinColumns = @JoinColumn(name = "aluno_id"),
        inverseJoinColumns = @JoinColumn(name = "curso_id"))
private Set<Curso> cursos = new HashSet<>();
```

## LAZY x EAGER

| | Significado | Padrão em |
|---|---|---|
| `LAZY` | Só busca a sala quando você chamar `reserva.getSala().getNome()` | `@OneToMany`, `@ManyToMany` |
| `EAGER` | Sempre busca junto | `@ManyToOne`, `@OneToOne` |

Usando LAZY, o acesso precisa ocorrer **dentro de uma transação** (`@Transactional` no service) — senão: `LazyInitializationException: could not initialize proxy - no Session`.

Solução usada no projeto: converter para DTO **dentro do service** (que é `@Transactional`) e usar `@EntityGraph(attributePaths = "sala")` nas listagens para trazer tudo numa consulta só.

> Atalho seguro se travar: tire o `fetch = FetchType.LAZY` do `@ManyToOne` (volta a ser EAGER).

## Valores monetários e datas

```java
@Column(precision = 10, scale = 2)
private BigDecimal valor;

private LocalDate dataNascimento;
private LocalDateTime dataHoraInicio;
```
