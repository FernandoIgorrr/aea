package com.mnb.aea.infra.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.mnb.aea.exceptions.UsuarioEmailNotFoundException;
import com.mnb.aea.repository.UsuarioRepository;
import com.mnb.aea.service.TokenService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final UsuarioRepository usuarioRepository;
    private final TokenService tokenService;

    public SecurityFilter(UsuarioRepository usuarioRepository, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            var token = this.recoverToken(request);
            if (token != null) {
                var email = tokenService.validateToken(token);

                if (email != null) {
                    UserDetails usuario = usuarioRepository.findByEmail(email).orElseThrow(UsuarioEmailNotFoundException::new);
                    if (usuario != null) {
                        var authentication = new UsernamePasswordAuthenticationToken(usuario, null,
                                usuario.getAuthorities());
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }
            
       } catch (TokenExpiredException e) {
            writeError(response, "token_expired");
            return;
        } catch (JWTVerificationException e) {
            writeError(response, "token_invalid");
            return;
        }
        filterChain.doFilter(request, response);
        /*
         * } catch (Exception e) {
         * // Se o token estiver expirado/inválido, interceptamos aqui e podemos
         * retornar um 401 amigável
         * response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
         * response.setContentType("application/json;charset=UTF-8");
         * response.getWriter().
         * write("{\"error\": \"Token expirado ou inválido\", \"message\": \"" +
         * e.getMessage() + "\"}");
         * }
         */
    }

    private String recoverToken(HttpServletRequest request) {
        var authHeader = request.getHeader("Authorization");
        if (authHeader == null)
            return null;
        return authHeader.replace("Bearer ", "");
    }

    private void writeError(HttpServletResponse response, String error) throws IOException {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/json;charset=UTF-8");
    response.getWriter().write("{\"error\":\"" + error + "\"}");
}
}