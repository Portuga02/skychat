package br.com.sky.chat.dto;

import br.com.sky.chat.model.StatusLua;
import br.com.sky.chat.model.Usuario;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String fotoUrl,
        StatusLua status
) {
    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getFotoUrl(),
                usuario.getStatus()
        );
    }
}
