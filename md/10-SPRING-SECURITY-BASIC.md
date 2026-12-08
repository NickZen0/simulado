# Spring Security — HTTP Basic

## Configuração completa (copiar e trocar usuário/senha/rotas públicas)

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/status").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails avaliador = User.withUsername("avaliador")
                .password(passwordEncoder.encode("senai123"))
                .roles("AVALIADOR")
                .build();
        return new InMemoryUserDetailsManager(avaliador);
    }
}
```

## Imports (para não perder tempo)

```java
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
```

## Por que cada linha

| Linha | Motivo |
|---|---|
| `csrf.disable()` | API REST sem cookie de sessão. Com CSRF ligado, **POST/PUT/PATCH/DELETE retornam 403** mesmo com senha certa! |
| `STATELESS` | Não cria sessão; cada requisição manda usuário/senha |
| `permitAll` em `/status` | Rota pública pedida no enunciado |
| `permitAll` em `/error` | Sem isso, quando dá erro, o Spring redireciona para `/error`, que exige login → você vê **401 no lugar do erro real** |
| `anyRequest().authenticated()` | Todo o resto exige login |
| `httpBasic` | Ativa o HTTP Basic; sem credencial → **401** com header `WWW-Authenticate` |
| `BCryptPasswordEncoder` | "A senha deverá ser tratada por um mecanismo apropriado de codificação" → **nunca** `{noop}` nem texto puro |

## Testar

```bash
curl -i http://localhost:8080/status                       # 200
curl -i http://localhost:8080/salas                        # 401
curl -i -u avaliador:errada http://localhost:8080/salas    # 401
curl -i -u avaliador:senai123 http://localhost:8080/salas  # 200
```

No Postman: aba **Authorization** → Type **Basic Auth** → usuário e senha.
No `.http`: `Authorization: Basic avaliador senai123` (o IntelliJ codifica sozinho).

O header real é `Authorization: Basic YXZhbGlhZG9yOnNlbmFpMTIz` (Base64 de `avaliador:senai123`).

## Mais de um usuário / perfis (se pedirem)

```java
UserDetails admin = User.withUsername("admin").password(encoder.encode("123")).roles("ADMIN").build();
UserDetails comum = User.withUsername("user").password(encoder.encode("123")).roles("USER").build();
return new InMemoryUserDetailsManager(admin, comum);
```
```java
.requestMatchers(HttpMethod.POST, "/salas").hasRole("ADMIN")
.requestMatchers(HttpMethod.GET, "/salas/**").hasAnyRole("ADMIN", "USER")
```
Usuário autenticado sem o perfil → **403**.

## Usuário via application.properties (alternativa mais simples, sem BCrypt explícito)

```properties
spring.security.user.name=avaliador
spring.security.user.password=senai123
```
⚠️ Funciona, mas a senha fica em texto puro na configuração — **não atende** o requisito de codificação. Prefira o `InMemoryUserDetailsManager` + `BCryptPasswordEncoder`.

## Sinais de problema

| Sintoma | Causa provável |
|---|---|
| Aparece "Using generated security password: ..." no console | Seu `SecurityConfig` não foi carregado (falta `@Configuration`, ou pacote fora do pacote principal) |
| 403 em POST/PUT | CSRF não desativado |
| 401 em tudo, até nos erros 400/404 | Faltou `permitAll` em `/error` |
| Login abre uma página HTML | Ativou `formLogin` — remova |
| `There is no PasswordEncoder mapped for the id "null"` | Senha salva sem codificar; use `encoder.encode(...)` |
