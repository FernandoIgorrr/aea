package com.mnb.aea.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.exceptions.SolicitarRedefinicaoTipoErroException;
import com.mnb.aea.utils.Redefinicao;

@Service
public class TokenService {

    private static String SENHA_LINK = "/redefinir-senha?token=";
    private static String EMAIL_LINK = "/redefinir-email?token=";

    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${api.security.token.secret}")
    private String secret;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public String gerarTokenDeRedefinicao() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    public String gerarLinkDeRedefinicao(String token, Redefinicao redefinicao) {

        if(redefinicao == Redefinicao.SENHA){
             return frontendUrl + SENHA_LINK + token; 
        }
        else if(redefinicao == Redefinicao.EMAIL){
            return frontendUrl + EMAIL_LINK + token;
        }
            throw new SolicitarRedefinicaoTipoErroException();
        }

    public String generateToken(Usuario usuario) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer("auth-api")
                    .withSubject(usuario.getUsername())
                    .withExpiresAt(genExpirationDate(1, ChronoUnit.HOURS))
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new RuntimeException("Error while generating token", exception);
        }
    }

    public String validateToken(String token) {

        Algorithm algorithm = Algorithm.HMAC256(secret);
        return JWT.require(algorithm)
                .withIssuer("auth-api")
                .build()
                .verify(token)
                .getSubject();

    }

    private Instant genExpirationDate(long time, ChronoUnit unit) {
        return Instant.now().plus(time, unit);
    }
}