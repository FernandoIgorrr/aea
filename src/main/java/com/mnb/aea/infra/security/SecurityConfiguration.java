package com.mnb.aea.infra.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Value("${ALLOWED_ORIGINS}")
    private List<String> allowedOrigins;

    private final SecurityFilter securityFilter;

    public SecurityConfiguration(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, "/dados/cidades").permitAll()
                        .requestMatchers(HttpMethod.GET, "/dados/areas").permitAll()
                        .requestMatchers(HttpMethod.GET, "/anuncios-de-vagas").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()

                        // CANDIDATOS END POINTS
                        .requestMatchers(HttpMethod.POST, "/candidatos/cadastrar").permitAll()
                        .requestMatchers(HttpMethod.GET, "/candidatos/lista").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/candidatos/me").hasRole("USER")
                        .requestMatchers(HttpMethod.PUT, "/candidatos/me").hasRole("USER")
                        .requestMatchers(HttpMethod.PUT, "/candidatos/atualizar-por-usuario-id").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/candidatos/me/senha").hasRole("USER")

                        // USUARIOS END POINTS
                        .requestMatchers(HttpMethod.POST, "/usuario/solicitar-redefinicao").permitAll()
                        .requestMatchers(HttpMethod.POST, "/usuario/redefinir-senha").permitAll()
                        .requestMatchers(HttpMethod.POST, "/usuario/redefinir-email").permitAll()
                        .requestMatchers(HttpMethod.GET, "/usuario/redefinir/validar").permitAll()

                        // CANDIDATURAS END POINTS
                        .requestMatchers(HttpMethod.POST, "/candidatura/cadastrar").hasRole("USER")
                        .requestMatchers(HttpMethod.DELETE, "/candidaturas/minhas/*").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/candidatura/minhas").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/candidatura/listar-por-anuncio/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/candidatura/minhas").hasRole("USER")

                        
                        // CURRICULOS END POINTS
                        .requestMatchers(HttpMethod.GET, "/candidaturas/*/curriculo").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/candidaturas/listar-por-anuncio/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/administradores/cadastrar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/empregadores").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/empregadores/atualizar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/empregadores/cadastrar").hasRole("ADMIN")
                        
                        // ANUNCIOS DE VAGAS END POINTS
                        .requestMatchers(HttpMethod.GET, "/anuncios-de-vagas/inativas").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/anuncios-de-vagas/apagadas").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/anuncios-de-vagas/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/anuncios-de-vagas/cadastrar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/anuncios-de-vagas/atualizar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/anuncios-de-vagas/*/desativar").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/anuncios-de-vagas/*/encerrada").hasRole("ADMIN")
                        // .requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
                
                        .anyRequest().authenticated())
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
