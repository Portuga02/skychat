package br.com.sky.chat.dto;

import br.com.sky.chat.model.Conversa;
import br.com.sky.chat.model.TipoConversa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record ConversaResponse(
        Long id,
        String nome,
        TipoConversa tipo,
        List<UsuarioResponse> participantes,
        LocalDateTime criadaEm
) {
    public static ConversaResponse from(Conversa conversa) {
        return new ConversaResponse(
                conversa.getId(),
                conversa.getNome(),
                conversa.getTipo(),
                conversa.getParticipantes().stream()
                        .map(UsuarioResponse::from)
                        .collect(Collectors.toList()),
                conversa.getCriadaEm()
        );
    }
}
