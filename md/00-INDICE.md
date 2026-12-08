# Material de Apoio — Prova Prática de API REST (Spring Boot)

Leia nesta ordem no dia da prova:

| Arquivo | Para que serve |
|---|---|
| `01-ROTEIRO-DA-PROVA.md` | Ordem de execução com tempo sugerido. **Abra primeiro.** |
| `02-CODIGOS-E-METODOS-HTTP.md` | Qual método e qual status usar em cada situação |
| `03-FLYWAY-E-MIGRATIONS.md` | Como nomear, escrever e corrigir migrations; tipos SQL ↔ Java |
| `04-ENTIDADES-E-RELACIONAMENTOS.md` | @Entity, @ManyToOne, @OneToMany, enum, IDs |
| `05-REPOSITORIES-E-CONSULTAS.md` | Query methods, @Query, filtros opcionais, consulta de conflito |
| `06-DTOS-E-VALIDACAO.md` | Records, Bean Validation, mapeamento entidade ↔ DTO |
| `07-SERVICE-E-REGRAS-DE-NEGOCIO.md` | Onde e como escrever regras (validações em ordem) |
| `08-CONTROLLERS.md` | Anotações, ResponseEntity, 201 com Location, @RequestParam |
| `09-TRATAMENTO-DE-ERROS.md` | Exceções customizadas + @RestControllerAdvice |
| `10-SPRING-SECURITY-BASIC.md` | HTTP Basic, BCrypt, usuário em memória, rota pública |
| `11-ADAPTAR-PARA-OUTRO-TEMA.md` | Como transformar este projeto em outro domínio (livros, veículos, consultas…) |
| `12-ERROS-COMUNS-E-SOLUCOES.md` | Mensagens de erro típicas e como resolver rápido |
| `13-CHECKLIST-FINAL.md` | Lista de verificação antes de entregar |
| `14-PROJETO-DO-ZERO.md` | pom.xml, application.properties e passo a passo para criar o projeto |

Pasta `../testes/`:
- `requisicoes.http` → roda direto no IntelliJ (Ultimate/Community com plugin HTTP Client) ou VS Code (extensão REST Client)
- `testar-api.sh` → script curl que testa tudo em sequência
- `postman_collection.json` → importar no Postman/Insomnia

O próprio código do projeto (`../src`) é o modelo: copie a pasta inteira e siga o `11-ADAPTAR-PARA-OUTRO-TEMA.md`.
