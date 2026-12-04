package com.pizzify.customer.infrastructure.integration.viacep;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuração da integração com o ViaCEP (prefixo {@code pizzify.viacep}). O {@code base-url} é
 * obrigatório e vem do {@code application.yml} (com override por {@code VIACEP_BASE_URL}); apenas os
 * timeouts têm defaults de segurança caso omitidos.
 *
 * @param baseUrl        base do serviço, definida no {@code application.yml} (ex.: {@code https://viacep.com.br/ws})
 * @param connectTimeout tempo-limite de conexão
 * @param readTimeout    tempo-limite de leitura (teto de segurança; SC-004)
 */
@ConfigurationProperties(prefix = "pizzify.viacep")
public record ViaCepProperties(
    String baseUrl,
    Duration connectTimeout,
    Duration readTimeout
) {

    public ViaCepProperties {
        if (connectTimeout == null) {
            connectTimeout = Duration.ofSeconds(2);
        }
        if (readTimeout == null) {
            readTimeout = Duration.ofSeconds(5);
        }
    }
}
