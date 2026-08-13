package br.com.sky.chat.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MensagemRequest(
        @NotNull(message = "conversaId é obrigatório")
        @JsonProperty("conversaId") // <--- ADICIONE ISTO
        Long conversaId,

        @NotBlank(message = "A mensagem não pode ser vazia")
        @JsonProperty("conteudo") // <--- ADICIONE ISTO
        String conteudo
) {
}