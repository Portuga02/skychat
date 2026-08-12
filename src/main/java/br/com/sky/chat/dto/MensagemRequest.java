package br.com.sky.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MensagemRequest(
        @NotNull(message = "conversaId é obrigatório")
        Long conversaId,

        @NotBlank(message = "A mensagem não pode ser vazia")
        String conteudo
) {
}
