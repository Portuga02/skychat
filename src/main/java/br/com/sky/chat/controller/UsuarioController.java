package br.com.sky.chat.controller;

import br.com.sky.chat.dto.UsuarioResponse;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.repository.UsuarioRepository;
import br.com.sky.chat.service.UsuarioAutenticadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    // Dados do usuário logado (usado, por exemplo, na tela de perfil)
    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        Usuario usuario = usuarioAutenticadoService.obter(authentication);
        return UsuarioResponse.from(usuario);
    }

    // Busca de contatos para iniciar uma nova conversa (tela "Nova conversa")
    @GetMapping("/buscar")
    public List<UsuarioResponse> buscar(@RequestParam String termo) {
        return usuarioRepository
                .findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(termo, termo)
                .stream()
                .map(UsuarioResponse::from)
                .toList();
    }
}
