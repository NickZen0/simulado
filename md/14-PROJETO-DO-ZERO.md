# Criar o Projeto do Zero (sem internet)

## Opção 1 (recomendada): copiar este projeto

Sem internet, o Spring Initializr (start.spring.io) não funciona. Copie a pasta deste projeto e siga o `11-ADAPTAR-PARA-OUTRO-TEMA.md`. As dependências já estarão no cache do Maven (`~/.m2`) se você rodou o projeto antes no mesmo computador.

> **Importante:** rode este projeto pelo menos uma vez **no computador da prova** (ou com o mesmo `~/.m2`) antes do dia, para o Maven baixar tudo. Sem internet e sem cache, o projeto não compila.

## Opção 2: IntelliJ New Project → Spring Boot

Se o IntelliJ tiver acesso ao Initializr: Java, Maven, JDK 21 (ou 17), e as dependências:
- Spring Web
- Spring Data JPA
- Spring Security
- Validation
- Flyway Migration
- PostgreSQL Driver

Depois adicione manualmente `flyway-database-postgresql` no pom.

## pom.xml completo

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.7</version>
        <relativePath/>
    </parent>

    <groupId>br.senai</groupId>
    <artifactId>reservas-salas</artifactId>
    <version>0.0.1-SNAPSHOT</version>

    <properties>
        <java.version>21</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

> Se o computador da aula usa outra versão do Spring Boot (ex.: 3.3.x, 3.4.x) **use a mesma versão dos seus projetos de aula** — ela já está no cache. Basta trocar o `<version>` do parent. Java 17 também funciona: `<java.version>17</java.version>`.

## application.properties

```properties
spring.application.name=reservas-salas

spring.datasource.url=jdbc:postgresql://localhost:5432/reservas_salas
spring.datasource.username=postgres
spring.datasource.password=postgres

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
```

`open-in-view=false` obriga a resolver tudo no service (boa prática; tira o warning do console). Se tiver problemas de LAZY e pouco tempo, pode remover essa linha.

## Ordem de criação dos arquivos

```
1. pom.xml
2. application.properties
3. db/migration/V1__criar_tabela_salas.sql
4. db/migration/V2__criar_tabela_reservas.sql
   >>> rodar a aplicação <<<
5. entity/StatusReserva.java
6. entity/Sala.java
7. entity/Reserva.java
8. repository/SalaRepository.java
9. repository/ReservaRepository.java
   >>> rodar a aplicação <<<
10. config/SecurityConfig.java
11. dto/StatusResponse.java
12. controller/StatusController.java
   >>> testar /status e 401 <<<
13. exception/* (4 exceções + GlobalExceptionHandler)
14. dto/ErroResponse.java
15. dto/SalaRequest.java, SalaResponse.java
16. service/SalaService.java
17. controller/SalaController.java
   >>> testar salas <<<
18. dto/SalaResumoResponse.java, ReservaRequest.java, ReservaResponse.java, CancelamentoResponse.java
19. service/ReservaService.java
20. controller/ReservaController.java
   >>> testar tudo <<<
```

## Atalhos do IntelliJ que economizam tempo

| Atalho | Ação |
|---|---|
| `Alt+Insert` | Gerar construtor, getters, setters |
| `Alt+Enter` | Importar classe / corrigir erro |
| `Ctrl+Alt+O` | Organizar imports |
| `Ctrl+Alt+L` | Formatar código |
| `Shift+F6` | Renomear em todo o projeto |
| `Ctrl+Shift+R` | Substituir em todos os arquivos |
| `Ctrl+D` | Duplicar linha |
| `Ctrl+/` | Comentar linha |
| `psvm` + Tab | `public static void main` |
| `sout` + Tab | `System.out.println` |
| `Ctrl+Shift+O` | Recarregar Maven |
