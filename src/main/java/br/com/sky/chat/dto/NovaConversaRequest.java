package br.com.sky.chat.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record NovaConversaRequest(
        // IDs dos outros participantes (sem contar quem está criando, que entra automaticamente)
        @NotEmpty(message = "Selecione pelo menos um participante")
        List<Long> participantesIds,

        // Só é usado quando a conversa vira um grupo (participantesIds.size() > 1)
        String nomeGrupo
) {
}
