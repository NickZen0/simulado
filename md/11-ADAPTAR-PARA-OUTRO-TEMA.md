# Adaptar este projeto para outro tema

A prova real provavelmente terá **outro domínio** com a **mesma estrutura**: um recurso "pai" com um flag de ativo e um limite, e um recurso "filho" com status, período/quantidade e regras.

## Mapa de equivalências

| Simulado | Biblioteca | Locadora de veículos | Clínica | Estoque/Pedidos | Eventos |
|---|---|---|---|---|---|
| Sala | Livro | Veiculo | Medico | Produto | Evento |
| `ativa` | `disponivel` | `disponivel` | `ativo` | `ativo` | `aberto` |
| `capacidade` | `quantidadeExemplares` | `lotacao` | — | `estoque` | `vagas` |
| Reserva | Emprestimo | Locacao | Consulta | Pedido / Movimentacao | Inscricao |
| `responsavel` / `emailResponsavel` | `leitor` / `emailLeitor` | `cliente` / `cpf` | `paciente` / `email` | `cliente` | `participante` |
| `quantidadeParticipantes` | — | — | — | `quantidade` | `quantidade` |
| `dataHoraInicio`/`Fim` | `dataEmprestimo`/`dataDevolucaoPrevista` | `dataRetirada`/`dataDevolucao` | `dataHora` (duração fixa) | `dataPedido` | — |
| AGENDADA/CANCELADA/CONCLUIDA | ATIVO/DEVOLVIDO/ATRASADO | RESERVADA/EM_ANDAMENTO/FINALIZADA/CANCELADA | AGENDADA/REALIZADA/CANCELADA | PENDENTE/PAGO/ENVIADO/CANCELADO | CONFIRMADA/CANCELADA |
| `/reservas/{id}/cancelamento` | `/emprestimos/{id}/devolucao` | `/locacoes/{id}/finalizacao` | `/consultas/{id}/cancelamento` | `/pedidos/{id}/cancelamento` | `/inscricoes/{id}/cancelamento` |

## Passo a passo para renomear (IntelliJ)

1. **Copie a pasta inteira** do projeto para uma nova pasta.
2. Abra no IntelliJ.
3. Renomeie com **Shift+F6** (Refactor → Rename), que muda todos os usos:
   - classe `Sala` → `Livro` (aceite renomear variáveis e arquivos relacionados)
   - classe `Reserva` → `Emprestimo`
   - `StatusReserva` → `StatusEmprestimo`
   - atributos (`capacidade` → `quantidadeExemplares` etc.)
   - pacote `br.senai.reservas` → `br.senai.biblioteca` (Shift+F6 no pacote)
4. **Ctrl+Shift+R** (Replace in Files) para o que o Rename não pega:
   - strings das rotas: `"/salas"` → `"/livros"`
   - mensagens de erro: `"Sala não encontrada"` → `"Livro não encontrado"`
   - nomes em `@Table(name = ...)` e `@Column(name = ...)`
5. Reescreva as **migrations** (V1, V2) com as novas tabelas/colunas.
6. `application.properties`: nome do banco.
7. `pom.xml`: `artifactId` e `name` (opcional).
8. Ajuste as **regras específicas** no service (ver abaixo).
9. Recrie o banco vazio e rode.

## Adaptando as regras

### Se não houver período (sem conflito de horário)
Apague `existeConflito`/`existeConflitoIgnorandoReserva` do repository e o bloco correspondente no service.

### Se for estoque (quantidade sai do pai)
```java
if (request.quantidade() > produto.getEstoque())
    throw new RegraNegocioException("Estoque insuficiente");
produto.setEstoque(produto.getEstoque() - request.quantidade());
```
E no cancelamento devolva: `produto.setEstoque(produto.getEstoque() + pedido.getQuantidade());`
(o `@Transactional` salva o produto automaticamente porque ele é gerenciado.)

### Se for "vagas" (soma de quantidades já usadas)
```java
@Query("SELECT COALESCE(SUM(i.quantidade), 0) FROM Inscricao i WHERE i.evento.id = :eventoId AND i.status = :status")
Integer somarQuantidade(@Param("eventoId") Long eventoId, @Param("status") StatusInscricao status);
```
```java
int ocupadas = repo.somarQuantidade(evento.getId(), StatusInscricao.CONFIRMADA);
if (ocupadas + request.quantidade() > evento.getVagas()) throw new RegraNegocioException("Vagas esgotadas");
```

### Se for "um por vez" (ex.: livro só pode ter 1 empréstimo ATIVO)
```java
boolean existsByLivroIdAndStatus(Long livroId, StatusEmprestimo status);
```
```java
if (repo.existsByLivroIdAndStatus(livro.getId(), StatusEmprestimo.ATIVO))
    throw new ConflitoException("Livro já emprestado");
```

### Se a consulta médica tem duração fixa (ex.: 30 min)
```java
LocalDateTime inicio = request.dataHora();
LocalDateTime fim = inicio.plusMinutes(30);
```
e use a mesma lógica de conflito.

### Duas transições de estado (ex.: concluir e cancelar)
```java
@PatchMapping("/{id}/conclusao")
public ResponseEntity<...> concluir(@PathVariable Long id) { ... }
```
No service:
```java
if (r.getStatus() != StatusReserva.AGENDADA)
    throw new ConflitoException("Só é possível concluir reservas agendadas");
r.setStatus(StatusReserva.CONCLUIDA);
```

### Se pedirem PUT/DELETE do pai
```java
@Transactional
public SalaResponse atualizar(Long id, SalaRequest req) {
    Sala sala = buscarEntidade(id);
    sala.setNome(req.nome());
    sala.setLocalizacao(req.localizacao());
    sala.setCapacidade(req.capacidade());
    sala.setAtiva(req.ativa());
    return SalaResponse.de(salaRepository.save(sala));
}

@Transactional
public void excluir(Long id) {
    Sala sala = buscarEntidade(id);
    if (reservaRepository.existsBySalaId(id))
        throw new ConflitoException("Sala possui reservas e não pode ser excluída");
    salaRepository.delete(sala);
}
```
Controller do DELETE → `ResponseEntity.noContent().build()` (204).

## Checklist de "esqueci de trocar"

- [ ] `@Table(name = ...)` bate com a migration?
- [ ] `@JoinColumn(name = "xxx_id")` bate com a coluna FK?
- [ ] `mappedBy = "..."` bate com o nome do atributo no filho?
- [ ] Nomes nos query methods (`findBySalaId` → `findByLivroId`)?
- [ ] JPQL: `r.sala.id` → `e.livro.id`?
- [ ] Rotas públicas no `SecurityConfig`?
- [ ] Usuário/senha do enunciado novo?
- [ ] Os nomes dos campos JSON batem **exatamente** com o enunciado? (o nome do componente do record = nome no JSON)
