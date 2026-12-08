package com.pizzify.identity.domain.gateway;

/**
 * Porta de saída de criptografia de senha. O domínio conhece apenas esta interface; a implementação
 * (BCrypt, na infraestrutura) é detalhe substituível. Nunca trafega senha em claro além do argumento
 * {@code raw} de passagem.
 */
public interface PasswordHasher {

    /**
     * Calcula o hash irreversível de uma senha em claro.
     */
    String hash(String raw);

    /**
     * Confere uma senha em claro contra um hash previamente calculado.
     */
    boolean matches(String raw, String hash);
}
