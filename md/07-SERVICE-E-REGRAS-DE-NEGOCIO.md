# Service e Regras de Negócio (20 pontos — maior peso!)

## Onde fica cada coisa

| Camada | Responsabilidade | NÃO deve |
|---|---|---|
| **Controller** | Receber HTTP, `@Valid`, chamar service, montar `ResponseEntity` | Ter `if` de regra de negócio, acessar repository |
| **Service** | Regras de negócio, buscar/salvar, converter entidade ↔ DTO, `@Transactional` | Conhecer `HttpServletRequest`, `ResponseEntity` |
| **Repository** | Acesso ao banco | Ter regra |
| **DTO** | Formato de entrada/saída + validação de formato | Lógica |
| **Entity** | Espelho da tabela | Ser devolvida pelo controller |

## Esqueleto do service

```java
@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final SalaService salaService;

    public ReservaService(ReservaRepository reservaRepository, SalaService salaService) {
        this.reservaRepository = reservaRepository;
        this.salaService = salaService;
    }

    @Transactional
    public ReservaResponse cadastrar(ReservaRequest request) { ... }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listar(...) { ... }
}
```

> Injeção por **construtor** (com `final`) é a forma recomendada. `@Autowired` no atributo também funciona.

## Ordem das validações no cadastro

Verifique do **mais barato/genérico** para o **mais caro/específico**:

```java
@Transactional
public ReservaResponse cadastrar(ReservaRequest request) {
    validarPeriodo(request.dataHoraInicio(), request.dataHoraFim());   // 400
    Sala sala = buscarSalaDisponivel(request.salaId());                 // 404 / 422
    validarCapacidade(sala, request.quantidadeParticipantes());        // 422
    if (reservaRepository.existeConflito(sala.getId(), StatusReserva.AGENDADA,
            request.dataHoraInicio(), request.dataHoraFim())) {
        throw new ConflitoException("Horário já reservado");          // 409
    }
    Reserva reserva = new Reserva();
    preencherDados(reserva, request, sala);
    reserva.setStatus(StatusReserva.AGENDADA);                         // status inicial automático
    return ReservaResponse.de(reservaRepository.save(reserva));
}
```

## Atualização (PUT)

Diferenças em relação ao cadastro:
1. Primeiro busca a reserva → 404 se não existir.
2. **Não** mexe no `id` nem no `status` (o request nem tem status).
3. Conflito **ignorando a própria reserva** (`AND r.id <> :reservaId`).
4. Reutilize os mesmos métodos privados (`validarPeriodo`, `buscarSalaDisponivel`, `validarCapacidade`, `preencherDados`).

Detalhe fino: só há conflito entre reservas **ambas AGENDADAS**. Se a reserva sendo editada já está CANCELADA, ela não conflita com ninguém — por isso no projeto o teste de conflito só roda quando `reserva.getStatus() == AGENDADA`.

## Mudança de estado (cancelamento)

```java
@Transactional
public CancelamentoResponse cancelar(Long id) {
    Reserva reserva = buscarEntidade(id);                               // 404
    if (reserva.getStatus() == StatusReserva.CANCELADA)
        throw new ConflitoException("A reserva já está cancelada");     // 409
    if (reserva.getStatus() == StatusReserva.CONCLUIDA)
        throw new ConflitoException("Reserva concluída não pode ser cancelada"); // 409
    reserva.setStatus(StatusReserva.CANCELADA);
    return CancelamentoResponse.de(reservaRepository.save(reserva));
}
```

> Compare enums com `==` (é seguro e não dá NullPointerException).

## Métodos auxiliares (privados)

```java
private Reserva buscarEntidade(Long id) {
    return reservaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva não encontrada"));
}

private Sala buscarSalaDisponivel(Long salaId) {
    Sala sala = salaService.buscarEntidade(salaId);
    if (!Boolean.TRUE.equals(sala.getAtiva())) {
        throw new RegraNegocioException("Sala inativa");
    }
    return sala;
}

private void validarCapacidade(Sala sala, Integer qtd) {
    if (qtd > sala.getCapacidade()) throw new RegraNegocioException("Capacidade excedida");
}

private void validarPeriodo(LocalDateTime inicio, LocalDateTime fim) {
    if (!inicio.isBefore(fim)) throw new RequisicaoInvalidaException("Início deve ser antes do fim");
}
```

`!inicio.isBefore(fim)` cobre os dois casos inválidos: início **depois** do fim e início **igual** ao fim.

## Regras típicas que podem cair em outras provas

| Regra | Como fazer |
|---|---|
| Não pode duplicar e-mail/CPF | `if (repo.existsByEmail(email)) throw new ConflitoException(...)` (409) |
| Não pode reservar no passado | `if (inicio.isBefore(LocalDateTime.now())) throw ...` (422) |
| Estoque insuficiente | `if (qtd > produto.getEstoque()) throw ...` (422); depois `produto.setEstoque(estoque - qtd)` |
| Limite de itens por cliente | `if (repo.countByClienteIdAndStatus(id, ATIVO) >= 3) throw ...` (422) |
| Duração máxima | `Duration.between(inicio, fim).toHours() > 8` |
| Data de devolução | `emprestimo.setDataPrevista(LocalDate.now().plusDays(7))` |
| Só pode concluir se AGENDADA | `if (status != AGENDADA) throw new ConflitoException(...)` |
| Calcular total | `preco.multiply(BigDecimal.valueOf(qtd))` |

## @Transactional

- Em métodos que **escrevem**: `@Transactional`
- Em métodos que só **leem**: `@Transactional(readOnly = true)`
- Import: `org.springframework.transaction.annotation.Transactional`
- Se uma exceção (RuntimeException) for lançada, tudo é desfeito (rollback).
