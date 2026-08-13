package br.com.sky.chat.controller;

import br.com.sky.chat.dto.UsuarioResponse;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.repository.UsuarioRepository;
import br.com.sky.chat.service.UsuarioAutenticadoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private final UsuarioRepository usuarioRepository;
	private final UsuarioAutenticadoService usuarioAutenticadoService;

	public UsuarioController(UsuarioRepository usuarioRepository, UsuarioAutenticadoService usuarioAutenticadoService) {
		this.usuarioRepository = usuarioRepository;
		this.usuarioAutenticadoService = usuarioAutenticadoService;
	}

	@GetMapping("/me")
	public UsuarioResponse me(Authentication authentication) {
		Usuario usuario = usuarioAutenticadoService.obter(authentication);
		return UsuarioResponse.from(usuario);
	}

	@GetMapping("/buscar")
	public List<UsuarioResponse> buscar(@RequestParam String termo) {
		return usuarioRepository.findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCase(termo, termo).stream()
				.map(UsuarioResponse::from).toList();
	}

	@GetMapping
	public ResponseEntity<List<UsuarioResponse>> listar(Authentication authentication) {

		Usuario usuarioLogado = usuarioAutenticadoService.obter(authentication);
		List<UsuarioResponse> usuarios = usuarioRepository.findByIdNot(usuarioLogado.getId()).stream()
				.map(UsuarioResponse::from).toList();

		return ResponseEntity.ok(usuarios);
	}
}