package com.mnb.aea.infra.seed;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mnb.aea.domain.dto.AdministradorDTO;
import com.mnb.aea.domain.model.Administrador;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.domain.usuario.UsuarioRole;
import com.mnb.aea.repository.AdministradorRepository;
import com.mnb.aea.repository.UsuarioRepository;

@Configuration
public class AdminSeeder {

    private final AdministradorRepository administradorRepository;
    private final UsuarioRepository usuarioRepository;

    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(AdministradorRepository administradorRepository, UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.administradorRepository = administradorRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    CommandLineRunner seedAdmin(
            PasswordEncoder passwordEncoder,
            @Value("${admin.seed.email}") String adminEmail,
            @Value("${admin.seed.senha}") String adminSenha,
            @Value("${admin.seed.nome}") String adminNome,
            @Value("${admin.seed.telefone}") String adminTelefone
    ) {
        return args -> {
            if (usuarioRepository.existsByEmail(adminEmail)) {
                return; // já existe — ignora e segue a inicialização normal
            }

            // 1º: cria e salva o Usuario (login/autenticação)
            Usuario usuario = new Usuario(
                    null,
                    adminNome,
                    adminEmail,
                    passwordEncoder.encode(adminSenha),
                    true,
                    UsuarioRole.ADMINISTRADOR
            );
            usuario = usuarioRepository.save(usuario);

            // 2º: só agora monta o Administrador, com o Usuario já persistido (com id)
            Administrador administrador = new Administrador(
                    null,
                    usuario,
                    adminTelefone,
                    OffsetDateTime.now(ZoneOffset.UTC)
            );

            Administrador salvo = administradorRepository.save(administrador);
            AdministradorDTO.fromEntity(salvo);
        };
    }
}
