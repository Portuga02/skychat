package br.com.sky.chat.websocket;

import br.com.sky.chat.dto.MensagemRequest;
import br.com.sky.chat.dto.MensagemResponse;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.service.MensagemService;
import br.com.sky.chat.service.UsuarioAutenticadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MensagemService mensagemService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final SimpMessagingTemplate messagingTemplate;

    // O cliente Angular manda para "/app/chat.enviar" (ver prefixo em WebSocketConfig).
    // O "principal" já vem autenticado pelo JwtHandshakeChannelInterceptor no CONNECT.
    @MessageMapping("/chat.enviar")
    public void enviar(MensagemRequest request, Principal principal) {
        Usuario remetente = usuarioAutenticadoService.obter((Authentication) principal);

        MensagemResponse mensagemSalva = mensagemService.enviar(remetente, request);

        // Todo mundo inscrito em /topic/conversas/{id} recebe a mensagem em tempo real
        String destino = "/topic/conversas/" + request.conversaId();
        messagingTemplate.convertAndSend(destino, mensagemSalva);
    }
}
