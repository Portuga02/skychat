package br.com.sky.chat.controller;

import br.com.sky.chat.dto.MensagemResponse;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.service.MensagemService;
import br.com.sky.chat.service.UsuarioAutenticadoService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversas/{conversaId}/mensagens")
public class MensagemController {

    private final MensagemService mensagemService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    // Construtor explícito
    public MensagemController(MensagemService mensagemService, UsuarioAutenticadoService usuarioAutenticadoService) {
        this.mensagemService = mensagemService;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @GetMapping
    public List<MensagemResponse> historico(
            Authentication authentication,
            @PathVariable Long conversaId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "30") int tamanho
    ) {
        Usuario usuario = usuarioAutenticadoService.obter(authentication);
        return mensagemService.historico(usuario, conversaId, pagina, tamanho);
    }
}