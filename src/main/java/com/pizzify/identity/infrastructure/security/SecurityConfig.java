package com.pizzify.identity.infrastructure.security;

import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.infrastructure.config.IdentitySecurityProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Camada de segurança transversal (feature 013). Define uma única {@link SecurityFilterChain} que:
 *
 * <ul>
 *   <li>é <b>stateless</b> (sem sessão) e sem CSRF/httpBasic/formLogin — API por token Bearer;</li>
 *   <li>mantém <b>públicos</b> apenas {@code POST /api/v1/auth/login} e {@code /auth/register};</li>
 *   <li>autoriza os endpoints dos contextos 001–012 <b>por papel e por rota</b>, conforme
 *       {@code specs/013-auth-access/contracts/authorization-matrix.md} — sem tocar o código deles;</li>
 *   <li>valida a credencial de sessão via resource server (JWT HMAC) e responde 401/403 em
     *       {@code application/problem+json} ({@link org.springframework.http.ProblemDetail}).</li>
 * </ul>
 *
 * As rotas são apenas strings: esta classe <b>não importa</b> classes de outros bounded contexts.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(IdentitySecurityProperties.class)
public class SecurityConfig {

    private static final String CUSTOMER = Role.CUSTOMER.name();
    private static final String ATTENDANT = Role.ATTENDANT.name();
    private static final String KITCHEN = Role.KITCHEN.name();
    private static final String DELIVERY = Role.DELIVERY.name();
    private static final String MANAGER = Role.MANAGER.name();
    private static final String ADMIN = Role.ADMIN.name();

    @Bean
    public SecurityFilterChain securityFilterChain(
        final HttpSecurity http,
        final JwtDecoder jwtDecoder,
        final RestAuthenticationEntryPoint authenticationEntryPoint,
        final RestAccessDeniedHandler accessDeniedHandler) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .httpBasic(httpBasic -> httpBasic.disable())
            .formLogin(formLogin -> formLogin.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Públicos (sem credencial)
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/register").permitAll()

                // Documentação da API (springdoc/OpenAPI) — Swagger UI e spec liberados
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**",
                    "/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml").permitAll()

                // Identidade / gestão de contas — somente ADMIN
                .requestMatchers("/api/v1/accounts/**").hasRole(ADMIN)

                // Clientes (001) + endereços (002) + CEP (003)
                .requestMatchers("/api/v1/customers/**").hasAnyRole(CUSTOMER, ATTENDANT, MANAGER, ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/v1/cep/**").hasAnyRole(CUSTOMER, ATTENDANT, MANAGER, ADMIN)

                // Catálogo (004): leitura a qualquer autenticado; escrita a MANAGER/ADMIN
                .requestMatchers(HttpMethod.GET, "/api/v1/products/**", "/api/v1/categories/**").authenticated()
                .requestMatchers("/api/v1/products/**", "/api/v1/categories/**").hasAnyRole(MANAGER, ADMIN)

                // Pedidos (005): transições antes das regras gerais
                .requestMatchers(HttpMethod.POST, "/api/v1/orders/*/advance", "/api/v1/orders/*/cancel")
                    .hasAnyRole(ATTENDANT, MANAGER, ADMIN)
                .requestMatchers("/api/v1/orders", "/api/v1/orders/**").hasAnyRole(CUSTOMER, ATTENDANT, MANAGER, ADMIN)

                // Cozinha (006): leitura ampla; escrita restrita à cozinha/gerência
                .requestMatchers(HttpMethod.GET, "/api/v1/kitchen/tickets/**").hasAnyRole(KITCHEN, ATTENDANT, MANAGER, ADMIN)
                .requestMatchers("/api/v1/kitchen/tickets/**").hasAnyRole(KITCHEN, MANAGER, ADMIN)

                // Cupons (007): aplicar antes da gestão
                .requestMatchers(HttpMethod.POST, "/api/v1/coupons/apply").hasAnyRole(CUSTOMER, ATTENDANT, MANAGER, ADMIN)
                .requestMatchers("/api/v1/coupons/**").hasAnyRole(MANAGER, ADMIN)

                // Relatórios (008)
                .requestMatchers("/api/v1/reports/**").hasAnyRole(MANAGER, ADMIN)

                // Entrega (009)
                .requestMatchers("/api/v1/couriers/**").hasAnyRole(MANAGER, ADMIN)
                .requestMatchers("/api/v1/deliveries/**").hasAnyRole(DELIVERY, MANAGER, ADMIN)

                // Pagamentos (010)
                .requestMatchers("/api/v1/payments/**").hasAnyRole(ATTENDANT, MANAGER, ADMIN)

                // Estoque (011): leitura (cozinha/gerência) e escrita (gerência); baixa por pedido (gerência)
                .requestMatchers(HttpMethod.GET, "/api/v1/stock-items/**", "/api/v1/recipes/**").hasAnyRole(KITCHEN, MANAGER, ADMIN)
                .requestMatchers("/api/v1/stock-items/**", "/api/v1/recipes/**").hasAnyRole(MANAGER, ADMIN)
                .requestMatchers("/api/v1/order-consumptions/**").hasAnyRole(MANAGER, ADMIN)

                // Notificações (012)
                .requestMatchers("/api/v1/notifications/**").hasAnyRole(ATTENDANT, MANAGER, ADMIN)

                // Tudo mais exige autenticação
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt
                .decoder(jwtDecoder)
                .jwtAuthenticationConverter(new IdentityJwtAuthConverter())))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(authenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler));

        return http.build();
    }
}
