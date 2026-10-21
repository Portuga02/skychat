package br.com.sky.chat.controller;

import br.com.sky.chat.dto.MensagemRequest;
import br.com.sky.chat.dto.MensagemResponse;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.service.MensagemService;
import br.com.sky.chat.service.UsuarioAutenticadoService;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate; // <-- NOVO IMPORT DO WEBSOCKET
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversas/{conversaId}/mensagens")
public class MensagemController {

    private final MensagemService mensagemService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final SimpMessagingTemplate messagingTemplate; // <-- DECLARAÇÃO DO MEGAFONE

    // Construtor explícito com a injeção do SimpMessagingTemplate
    public MensagemController(MensagemService mensagemService, 
                              UsuarioAutenticadoService usuarioAutenticadoService,
                              SimpMessagingTemplate messagingTemplate) {
        this.mensagemService = mensagemService;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping
    public List<MensagemResponse> historico(Authentication authentication, @PathVariable Long conversaId,
            @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "30") int tamanho) {
        Usuario usuario = usuarioAutenticadoService.obter(authentication);
        return mensagemService.historico(usuario, conversaId, pagina, tamanho);
    }

    @PostMapping
    public ResponseEntity<MensagemResponse> enviar(
            Authentication authentication,
            @PathVariable Long conversaId,
            @RequestBody java.util.Map<String, Object> body 
    ) {
        Usuario usuario = usuarioAutenticadoService.obter(authentication);
        
        // Extrai o conteúdo do Map de forma segura
        String conteudo = (String) body.get("conteudo");
        if (conteudo == null) {
            conteudo = (String) body.get("texto"); 
        }

        System.out.println("CONTEÚDO CAPTURADO PELO MAP: " + conteudo);

        // Cria o request manualmente e salva no banco
        MensagemRequest request = new MensagemRequest(conversaId, conteudo);
        MensagemResponse response = mensagemService.enviar(usuario, request);
        
        // 🚀 O EMPURRÃO PARA O WEBSOCKET: Envia a mensagem salva para a tela do outro usuário
        messagingTemplate.convertAndSend("/topic/conversas/" + conversaId, response);
        
        return ResponseEntity.ok(response);
    }
}