
package com.mnb.aea.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mnb.aea.domain.dto.AdministradorCadastroDTO;
import com.mnb.aea.domain.dto.AdministradorDTO;
import com.mnb.aea.domain.model.Administrador;
import com.mnb.aea.domain.usuario.Usuario;
import com.mnb.aea.domain.usuario.UsuarioRole;
import com.mnb.aea.repository.AdministradorRepository;
import com.mnb.aea.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class AdministradorService {

    private final AdministradorRepository administradorRepository;
    private final UsuarioRepository usuarioRepository;
    
    private final PasswordEncoder passwordEncoder;

    public AdministradorService(AdministradorRepository administradorRepository, UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.administradorRepository = administradorRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Transactional
    public AdministradorDTO cadastrar(AdministradorCadastroDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }


        // 1º: cria e salva o Usuario (login/autenticação)
        Usuario usuario = new Usuario(
                null,
                dto.nome(),
                dto.email(),
                passwordEncoder.encode(dto.senha()),
                true,
                UsuarioRole.ADMINISTRADOR
        );
        usuario = usuarioRepository.save(usuario);

        // 2º: só agora monta o Administrador, com o Usuario já persistido (com id)
        Administrador administrador = new Administrador(
                null,
                usuario,
                dto.telefone(),
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        Administrador salvo = administradorRepository.save(administrador);
        return AdministradorDTO.fromEntity(salvo);
    }
}