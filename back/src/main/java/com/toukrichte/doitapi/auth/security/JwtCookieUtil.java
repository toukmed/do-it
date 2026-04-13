package com.toukrichte.doitapi.auth.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JwtCookieUtil {

    private final String cookieName;
    private final long expiration;
    private final boolean cookieSecure;

    public JwtCookieUtil(
            @Value("${jwt.cookie-name}") String cookieName,
            @Value("${jwt.expiration}") long expiration,
            @Value("${jwt.cookie-secure:false}") boolean cookieSecure) {
        this.cookieName = cookieName;
        this.expiration = expiration;
        this.cookieSecure = cookieSecure;
    }

    private ResponseCookie.ResponseCookieBuilder baseCookieBuilder(String value) {
        return ResponseCookie.from(cookieName, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .sameSite("Strict");
    }

    public ResponseCookie createCookie(String token) {
        log.debug("Création du cookie d'authentification (secure={})", cookieSecure);
        return baseCookieBuilder(token)
                .maxAge(expiration / 1000)
                .build();
    }

    public ResponseCookie clearCookie() {
        log.debug("Suppression du cookie d'authentification");
        return baseCookieBuilder("")
                .maxAge(0)
                .build();
    }

    public String getCookieName() {
        return cookieName;
    }
}
