package br.com.sky.chat.dto;

import br.com.sky.chat.model.Mensagem;

import java.time.LocalDateTime;

public record MensagemResponse(
        Long id,
        Long conversaId,
        Long remetenteId,
        String remetenteNome,
        String remetenteFotoUrl,
        String conteudo,
        LocalDateTime enviadaEm
) {
    public static MensagemResponse from(Mensagem mensagem) {
        return new MensagemResponse(
                mensagem.getId(),
                mensagem.getConversa().getId(),
                mensagem.getRemetente().getId(),
                mensagem.getRemetente().getNome(),
                mensagem.getRemetente().getFotoUrl(),
                mensagem.getConteudo(),
                mensagem.getEnviadaEm()
        );
    }
}
