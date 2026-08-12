package br.com.sky.chat.service;

import br.com.sky.chat.dto.ConversaResponse;
import br.com.sky.chat.dto.NovaConversaRequest;
import br.com.sky.chat.model.Conversa;
import br.com.sky.chat.model.TipoConversa;
import br.com.sky.chat.model.Usuario;
import br.com.sky.chat.repository.ConversaRepository;
import br.com.sky.chat.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ConversaService {

    private final ConversaRepository conversaRepository;
    private final UsuarioRepository usuarioRepository;

    // Construtor explícito
    public ConversaService(ConversaRepository conversaRepository, UsuarioRepository usuarioRepository) {
        this.conversaRepository = conversaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<ConversaResponse> listarMinhasConversas(Usuario usuarioLogado) {
        return conversaRepository.findByParticipanteId(usuarioLogado.getId())
                .stream()
                .map(ConversaResponse::from)
                .collect(Collectors.toList());
    }

    public ConversaResponse criar(Usuario usuarioLogado, NovaConversaRequest request) {
        boolean ehGrupo = request.participantesIds().size() > 1;

        if (!ehGrupo) {
            Long outroId = request.participantesIds().get(0);
            List<Conversa> existentes = conversaRepository.findConversaPrivadaEntre(usuarioLogado.getId(), outroId);
            if (!existentes.isEmpty()) {
                return ConversaResponse.from(existentes.get(0));
            }
        }

        Set<Usuario> participantes = new HashSet<>(usuarioRepository.findAllById(request.participantesIds()));
        participantes.add(usuarioLogado);

        if (participantes.size() < 2) {
            throw new IllegalArgumentException("Uma conversa precisa de pelo menos 2 participantes válidos");
        }

        Conversa conversa = new Conversa();
        conversa.setTipo(ehGrupo ? TipoConversa.GRUPO : TipoConversa.PRIVADA);
        conversa.setNome(ehGrupo ? request.nomeGrupo() : null);
        conversa.setParticipantes(participantes);

        conversa = conversaRepository.save(conversa);
        return ConversaResponse.from(conversa);
    }

    public Conversa buscarSeParticipante(Long conversaId, Usuario usuarioLogado) {
        Conversa conversa = conversaRepository.findById(conversaId)
                .orElseThrow(() -> new IllegalArgumentException("Conversa não encontrada"));

        boolean participa = conversa.getParticipantes().stream()
                .anyMatch(u -> u.getId().equals(usuarioLogado.getId()));

        if (!participa) {
            throw new SecurityException("Você não faz parte desta conversa");
        }

        return conversa;
    }
}