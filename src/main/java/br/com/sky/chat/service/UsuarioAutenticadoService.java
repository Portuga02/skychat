package br.com.sky.chat.service;

import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioAutenticadoService {

    private final UsuarioRepository usuarioRepository;

    public Usuario obter(Authentication authentication) {
        String email = authentication.getName(); // "username" = email (ver CustomUserDetailsService)
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado no banco"));
    }
}
