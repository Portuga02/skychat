package br.com.sky.chat.dto;

import br.com.sky.chat.model.StatusLua;

public record AuthResponse(
        String token,
        Long id,
        String nome,
        String email,
        String fotoUrl,
        StatusLua status
) {
}
