package br.com.sky.chat.dto;

import br.com.sky.chat.model.Conversa;
import br.com.sky.chat.model.Mensagem;
import br.com.sky.chat.model.TipoConversa;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public record ConversaResponse(
        Long id,
        String nome,
        TipoConversa tipo,
        List<UsuarioResponse> participantes,
        LocalDateTime criadaEm,
        String ultimaMensagem,
        LocalDateTime atualizadaEm,
        int mensagensNaoLidas
) {
    public static ConversaResponse from(Conversa conversa) {
        String ultimaMsgTexto = "Nova conversa iniciada";
        LocalDateTime dataAtualizacao = conversa.getCriadaEm();

        // Verifica se a lista de mensagens existe e não está vazia
        if (conversa.getMensagens() != null && !conversa.getMensagens().isEmpty()) {
            Mensagem ultima = conversa.getMensagens().stream()
                    .max(Comparator.comparing(Mensagem::getEnviadaEm))
                    .orElse(null);

            if (ultima != null) {
                ultimaMsgTexto = ultima.getConteudo();
                dataAtualizacao = ultima.getEnviadaEm();
            }
        }

        return new ConversaResponse(
                conversa.getId(),
                conversa.getNome(),
                conversa.getTipo(),
                conversa.getParticipantes().stream()
                        .map(UsuarioResponse::from)
                        .collect(Collectors.toList()),
                conversa.getCriadaEm(),
                ultimaMsgTexto,
                dataAtualizacao,
                0 // Retornando 0 por padrão até criarmos a lógica de mensagens não lidas
        );
    }
}