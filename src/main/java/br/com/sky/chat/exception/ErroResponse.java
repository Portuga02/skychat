package br.com.sky.chat.exception;

import java.time.LocalDateTime;

public record ErroResponse(
        LocalDateTime timestamp,
        int status,
        String mensagem
) {
    public static ErroResponse of(int status, String mensagem) {
        return new ErroResponse(LocalDateTime.now(), status, mensagem);
    }
}
