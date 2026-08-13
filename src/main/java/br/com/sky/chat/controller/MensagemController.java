package br.com.sky.chat.controller;

import br.com.sky.chat.dto.MensagemRequest;
import br.com.sky.chat.dto.MensagemResponse;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.service.MensagemService;
import br.com.sky.chat.service.UsuarioAutenticadoService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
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
	public List<MensagemResponse> historico(Authentication authentication, @PathVariable Long conversaId,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "30") int tamanho) {
		Usuario usuario = usuarioAutenticadoService.obter(authentication);
		return mensagemService.historico(usuario, conversaId, pagina, tamanho);
	}

	@PostMapping
    public ResponseEntity<MensagemResponse> enviar(
            Authentication authentication,
            @PathVariable Long conversaId,
            @RequestBody java.util.Map<String, Object> body // <--- Recebe um Map genérico do JSON
    ) {
        Usuario usuario = usuarioAutenticadoService.obter(authentication);
        
        // Extrai o conteúdo do Map de forma segura
        String conteudo = (String) body.get("conteudo");
        if (conteudo == null) {
            conteudo = (String) body.get("texto"); // fallback caso mande com outro nome
        }

        System.out.println("CONTEÚDO CAPTURADO PELO MAP: " + conteudo);

        // Cria o request manualmente para passar para o seu service
        MensagemRequest request = new MensagemRequest(conversaId, conteudo);
        
        MensagemResponse response = mensagemService.enviar(usuario, request);
        return ResponseEntity.ok(response);
    }
}