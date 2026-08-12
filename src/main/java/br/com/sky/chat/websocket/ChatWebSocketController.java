package br.com.sky.chat.websocket;

import br.com.sky.chat.dto.MensagemRequest;
import br.com.sky.chat.dto.MensagemResponse;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.service.MensagemService;
import br.com.sky.chat.service.UsuarioAutenticadoService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatWebSocketController {

    private final MensagemService mensagemService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final SimpMessagingTemplate messagingTemplate;

    // Construtor explícito
    public ChatWebSocketController(MensagemService mensagemService, 
                                   UsuarioAutenticadoService usuarioAutenticadoService, 
                                   SimpMessagingTemplate messagingTemplate) {
        this.mensagemService = mensagemService;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.enviar")
    public void enviar(MensagemRequest request, Principal principal) {
        Usuario remetente = usuarioAutenticadoService.obter((Authentication) principal);

        MensagemResponse mensagemSalva = mensagemService.enviar(remetente, request);

        String destino = "/topic/conversas/" + request.conversaId();
        messagingTemplate.convertAndSend(destino, mensagemSalva);
    }
}