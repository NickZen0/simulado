# DTOs e Validação

## Por que DTO?

- A API **não expõe** a entidade (evita loop infinito no JSON, vazamento de campos, acoplamento).
- Request ≠ Response: o request recebe `salaId`; o response devolve `sala: { id, nome, localizacao }`.
- Validação fica no DTO de entrada.

## Records (Java 16+) — o jeito mais rápido

```java
public record SalaRequest(
        @NotBlank(message = "O nome da sala é obrigatório")
        String nome,

        @NotNull(message = "A capacidade é obrigatória")
        @Positive(message = "A capacidade deve ser maior que zero")
        Integer capacidade,

        Boolean ativa
) { }
```
Acesso: `request.nome()` (sem `get`!).

### Response com método de conversão
```java
public record SalaResponse(Long id, String nome, String localizacao, Integer capacidade, Boolean ativa) {
    public static SalaResponse de(Sala sala) {
        return new SalaResponse(sala.getId(), sala.getNome(), sala.getLocalizacao(),
                sala.getCapacidade(), sala.getAtiva());
    }
}
```

### Objeto aninhado no response
```java
public record SalaResumoResponse(Long id, String nome, String localizacao) {
    public static SalaResumoResponse de(Sala s) {
        return new SalaResumoResponse(s.getId(), s.getNome(), s.getLocalizacao());
    }
}

public record ReservaResponse(Long id, String responsavel, /* ... */ SalaResumoResponse sala) {
    public static ReservaResponse de(Reserva r) {
        return new ReservaResponse(r.getId(), r.getResponsavel(), /* ... */ SalaResumoResponse.de(r.getSala()));
    }
}
```

### Lista de entidades → lista de DTOs
```java
return repo.findAll().stream().map(SalaResponse::de).toList();
```

## Ativar a validação

1. Dependência `spring-boot-starter-validation` (sem ela as anotações são **ignoradas em silêncio**!)
2. `@Valid` no controller: `public ResponseEntity<...> criar(@RequestBody @Valid SalaRequest request)`
3. Tratar `MethodArgumentNotValidException` → 400 (veja `09-TRATAMENTO-DE-ERROS.md`)

Import: `jakarta.validation.constraints.*` (Spring Boot 3 — **não** `javax`).

## Anotações de validação

| Anotação | Para | Observação |
|---|---|---|
| `@NotNull` | qualquer tipo | só não pode ser null |
| `@NotBlank` | String | não null, não "" e não "   " — **use para textos** |
| `@NotEmpty` | String, List | não null e não vazio |
| `@Email` | String | formato de e-mail (null passa → combine com `@NotBlank`) |
| `@Positive` | número | > 0 |
| `@PositiveOrZero` | número | >= 0 |
| `@Min(1)` / `@Max(100)` | número | limites |
| `@Size(min = 3, max = 100)` | String, List | tamanho |
| `@Pattern(regexp = "\\d{11}")` | String | regex (ex.: CPF só dígitos) |
| `@Past` / `@PastOrPresent` | datas | antes de agora |
| `@Future` / `@FutureOrPresent` | datas | depois de agora |
| `@DecimalMin("0.01")` | BigDecimal | valor mínimo |
| `@Digits(integer = 8, fraction = 2)` | BigDecimal | casas |

> **Number + "maior que zero"**: `@NotNull` + `@Positive`. `@Positive` sozinho aceita null!

## Validação entre dois campos (início < fim)

Opção 1 (usada no projeto): no **service**, lançando exceção → 400.

Opção 2: no próprio record com `@AssertTrue`:
```java
@AssertTrue(message = "O início deve ser anterior ao término")
public boolean isPeriodoValido() {
    if (dataHoraInicio == null || dataHoraFim == null) return true;
    return dataHoraInicio.isBefore(dataHoraFim);
}
```
(o nome precisa começar com `is`; o erro aparece como campo `periodoValido`)

## Datas no JSON

- Entrada `"2026-12-10T14:00:00"` → `LocalDateTime` funciona sem configuração (padrão ISO).
- Na saída, o Jackson **corta os segundos quando são zero** (`"2026-12-10T14:00"`). Para sair exatamente como o enunciado:
```java
@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
LocalDateTime dataHoraInicio
```
- Formato brasileiro (se pedirem): `@JsonFormat(pattern = "dd/MM/yyyy HH:mm")`

## Valor padrão para campo opcional

```java
Boolean ativa = request.ativa() == null ? Boolean.TRUE : request.ativa();
```

## Se preferir classe em vez de record

```java
public class SalaRequest {
    @NotBlank private String nome;
    public SalaRequest() { }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
```
O Jackson precisa de construtor vazio + getters/setters.
