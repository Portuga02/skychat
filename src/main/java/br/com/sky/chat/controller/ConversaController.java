package br.com.sky.chat.controller;

import br.com.sky.chat.dto.ConversaResponse;
import br.com.sky.chat.dto.NovaConversaRequest;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.service.ConversaService;
import br.com.sky.chat.service.UsuarioAutenticadoService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversas")
public class ConversaController {

	private final ConversaService conversaService;
	private final UsuarioAutenticadoService usuarioAutenticadoService;

	public ConversaController(ConversaService conversaService, UsuarioAutenticadoService usuarioAutenticadoService) {
		this.conversaService = conversaService;
		this.usuarioAutenticadoService = usuarioAutenticadoService;
	}

	@GetMapping
	public List<ConversaResponse> listar(Authentication authentication) {
		Usuario usuario = usuarioAutenticadoService.obter(authentication);
		return conversaService.listarMinhasConversas(usuario);
	}

	@PostMapping
	public ConversaResponse criar(Authentication authentication, @Valid @RequestBody NovaConversaRequest request) {
		Usuario usuario = usuarioAutenticadoService.obter(authentication);
		return conversaService.criar(usuario, request);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ConversaResponse> buscarPorId(@PathVariable Long id, Authentication authentication) {
		Usuario usuario = usuarioAutenticadoService.obter(authentication);
		br.com.sky.chat.model.Conversa conversa = conversaService.buscarSeParticipante(id, usuario);
		return ResponseEntity.ok(ConversaResponse.from(conversa));
	}
}