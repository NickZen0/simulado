# Controllers

## Esqueleto completo

```java
@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> cadastrar(@RequestBody @Valid ReservaRequest request) {
        ReservaResponse resposta = reservaService.cadastrar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(resposta.id()).toUri();
        return ResponseEntity.created(location).body(resposta);           // 201
    }

    @GetMapping
    public ResponseEntity<List<ReservaResponse>> listar(
            @RequestParam(required = false) Long salaId,
            @RequestParam(required = false) StatusReserva status) {
        return ResponseEntity.ok(reservaService.listar(salaId, status));   // 200
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.buscarPorId(id));          // 200
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservaResponse> atualizar(@PathVariable Long id,
                                                     @RequestBody @Valid ReservaRequest request) {
        return ResponseEntity.ok(reservaService.atualizar(id, request));   // 200
    }

    @PatchMapping("/{id}/cancelamento")
    public ResponseEntity<CancelamentoResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.cancelar(id));             // 200
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        reservaService.excluir(id);
        return ResponseEntity.noContent().build();                         // 204
    }
}
```

## Anotações

| Anotação | Uso |
|---|---|
| `@RestController` | Controller que devolve JSON (= `@Controller` + `@ResponseBody`) |
| `@RequestMapping("/x")` | Prefixo de todas as rotas da classe |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping` | Método HTTP |
| `@PathVariable` | `{id}` da URL |
| `@RequestParam(required = false)` | `?chave=valor` opcional |
| `@RequestParam(defaultValue = "AGENDADA")` | com valor padrão |
| `@RequestBody` | corpo JSON → objeto |
| `@Valid` | dispara as validações do DTO |

## Enum em @RequestParam

`?status=AGENDADA` é convertido automaticamente para `StatusReserva.AGENDADA`.
`?status=xyz` → `MethodArgumentTypeMismatchException` → trate como **400**.
Atenção: é **case-sensitive** (`agendada` falha).

## Alternativa sem ResponseEntity

```java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public ReservaResponse cadastrar(@RequestBody @Valid ReservaRequest r) {
    return reservaService.cadastrar(r);
}
```
Funciona, mas não coloca o header `Location`.

## Controller de status (rota pública)

```java
@RestController
@RequestMapping("/status")
public class StatusController {
    @GetMapping
    public ResponseEntity<StatusResponse> verificar() {
        return ResponseEntity.ok(new StatusResponse("online"));
    }
}
```
Atalho aceitável: `return Map.of("status", "online");`
