package com.pizzify.identity.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "pizzify")
public class IdentitySecurityProperties {

    private final Security security = new Security();
    private final Identity identity = new Identity();

    public Security getSecurity() {
        return security;
    }

    public Identity getIdentity() {
        return identity;
    }

    public static class Security {
        private final Jwt jwt = new Jwt();

        public Jwt getJwt() {
            return jwt;
        }

        public static class Jwt {
            private String secret;
            private Duration ttl = Duration.ofHours(1);

            public String getSecret() {
                return secret;
            }

            public void setSecret(final String secret) {
                this.secret = secret;
            }

            public Duration getTtl() {
                return ttl;
            }

            public void setTtl(final Duration ttl) {
                this.ttl = ttl;
            }
        }
    }

    public static class Identity {
        private final Bootstrap bootstrap = new Bootstrap();

        public Bootstrap getBootstrap() {
            return bootstrap;
        }

        public static class Bootstrap {
            private final Admin admin = new Admin();

            public Admin getAdmin() {
                return admin;
            }

            public static class Admin {
                private String login;
                private String password;

                public String getLogin() {
                    return login;
                }

                public void setLogin(final String login) {
                    this.login = login;
                }

                public String getPassword() {
                    return password;
                }

                public void setPassword(final String password) {
                    this.password = password;
                }
            }
        }
    }
}
