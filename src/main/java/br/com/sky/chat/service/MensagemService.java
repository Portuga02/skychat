package br.com.sky.chat.service;

import br.com.sky.chat.dto.MensagemRequest;
import br.com.sky.chat.dto.MensagemResponse;
import br.com.sky.chat.model.Conversa;
import br.com.sky.chat.model.Mensagem;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.repository.MensagemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate; // 1. IMPORTANTE
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MensagemService {

    private final MensagemRepository mensagemRepository;
    private final ConversaService conversaService;
    private final SimpMessagingTemplate messagingTemplate; // 2. INJETADO AQUI

    // Construtor atualizado
    public MensagemService(MensagemRepository mensagemRepository, 
                           ConversaService conversaService,
                           SimpMessagingTemplate messagingTemplate) {
        this.mensagemRepository = mensagemRepository;
        this.conversaService = conversaService;
        this.messagingTemplate = messagingTemplate;
    }

    public MensagemResponse enviar(Usuario remetente, MensagemRequest request) {
        Conversa conversa = conversaService.buscarSeParticipante(request.conversaId(), remetente);

        Mensagem mensagem = new Mensagem();
        mensagem.setConversa(conversa);
        mensagem.setRemetente(remetente);
        mensagem.setConteudo(request.conteudo());

        mensagem = mensagemRepository.save(mensagem);
        
        MensagemResponse response = MensagemResponse.from(mensagem);

        // CORREÇÃO 1: Espaço em branco removido da URL do WebSocket!
        messagingTemplate.convertAndSend("/topic/conversas/" + conversa.getId(), response);

        return response;
    }

    public List<MensagemResponse> historico(Usuario usuarioLogado, Long conversaId, int pagina, int tamanho) {
        conversaService.buscarSeParticipante(conversaId, usuarioLogado); 

        Page<Mensagem> page = mensagemRepository.findByConversaIdOrderByEnviadaEmDesc(
                conversaId, PageRequest.of(pagina, tamanho));

        // Transforma a página em uma lista mutável
        List<MensagemResponse> mensagens = page.getContent().stream()
                .map(MensagemResponse::from)
                .collect(Collectors.toList());

        // CORREÇÃO 2: Inverte a lista para que a mensagem mais antiga fique no topo 
        // e a mais nova fique na base do chat (Ordem cronológica)
        java.util.Collections.reverse(mensagens);

        return mensagens;
    }
}