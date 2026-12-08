# Tratamento de Erros

Objetivo: **nenhuma situação prevista pode dar 500.**

## 1. Exceções customizadas (uma por tipo de resposta)

```java
public class RecursoNaoEncontradoException extends RuntimeException {   // 404
    public RecursoNaoEncontradoException(String mensagem) { super(mensagem); }
}
public class RegraNegocioException extends RuntimeException { ... }      // 422
public class ConflitoException extends RuntimeException { ... }           // 409
public class RequisicaoInvalidaException extends RuntimeException { ... } // 400
```
Precisa ser `RuntimeException` (não checada) para não ter que declarar `throws` e para o `@Transactional` fazer rollback.

## 2. Handler global

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage(), req, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<String> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();
        return montar(HttpStatus.BAD_REQUEST, "Dados inválidos", req, detalhes);
    }

    // ... um @ExceptionHandler para cada exceção

    private ResponseEntity<ErroResponse> montar(HttpStatus status, String msg, HttpServletRequest req, List<String> detalhes) {
        return ResponseEntity.status(status).body(new ErroResponse(
                LocalDateTime.now(), status.value(), status.getReasonPhrase(), msg, req.getRequestURI(), detalhes));
    }
}
```

## 3. Exceções do próprio Spring que você DEVE tratar

| Exceção | Quando acontece | Status |
|---|---|---|
| `MethodArgumentNotValidException` | `@Valid` falhou (campo obrigatório, e-mail inválido, número ≤ 0) | 400 |
| `HttpMessageNotReadableException` | JSON malformado, corpo vazio, data em formato errado, enum inválido **no corpo** | 400 |
| `MethodArgumentTypeMismatchException` | `/salas/abc`, `?status=XYZ`, `?salaId=abc` | 400 |
| `NoResourceFoundException` | Rota que não existe (Spring 6.1+) | 404 |
| `HttpRequestMethodNotSupportedException` | Método não mapeado | 405 |
| `DataIntegrityViolationException` | Violou constraint do banco (UNIQUE, FK, CHECK) | 409 |
| `Exception` (genérico) | Qualquer outra coisa | 500 |

## 4. Formato mínimo aceitável

O enunciado diz que não precisa de formato avançado. Se o tempo apertar:

```java
@ExceptionHandler(RecursoNaoEncontradoException.class)
public ResponseEntity<Map<String, String>> naoEncontrado(RecursoNaoEncontradoException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
}
```

## 5. Exemplo de resposta

```json
{
  "timestamp": "2026-12-07T20:30:00.123",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos",
  "caminho": "/reservas",
  "detalhes": [
    "emailResponsavel: O e-mail do responsável deve ter um formato válido",
    "quantidadeParticipantes: A quantidade de participantes deve ser maior que zero"
  ]
}
```

## 6. Alternativa: ResponseStatusException (sem classes extras)

```java
throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sala não encontrada");
```
Rápido, mas mistura HTTP com o service. Use só se o tempo acabar.
