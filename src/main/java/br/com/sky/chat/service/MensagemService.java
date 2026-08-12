package br.com.sky.chat.service;

import br.com.sky.chat.dto.MensagemRequest;
import br.com.sky.chat.dto.MensagemResponse;
import br.com.sky.chat.model.Conversa;
import br.com.sky.chat.model.Mensagem;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.repository.MensagemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MensagemService {

    private final MensagemRepository mensagemRepository;
    private final ConversaService conversaService;

    // Chamado pelo controller do WebSocket. Confirma que quem está mandando
    // realmente participa da conversa antes de salvar e devolver a mensagem.
    public MensagemResponse enviar(Usuario remetente, MensagemRequest request) {
        Conversa conversa = conversaService.buscarSeParticipante(request.conversaId(), remetente);

        Mensagem mensagem = new Mensagem();
        mensagem.setConversa(conversa);
        mensagem.setRemetente(remetente);
        mensagem.setConteudo(request.conteudo());

        mensagem = mensagemRepository.save(mensagem);
        return MensagemResponse.from(mensagem);
    }

    public List<MensagemResponse> historico(Usuario usuarioLogado, Long conversaId, int pagina, int tamanho) {
        conversaService.buscarSeParticipante(conversaId, usuarioLogado); // valida acesso

        Page<Mensagem> page = mensagemRepository.findByConversaIdOrderByEnviadaEmDesc(
                conversaId, PageRequest.of(pagina, tamanho));

        return page.getContent().stream()
                .map(MensagemResponse::from)
                .collect(Collectors.toList());
    }
}
