package br.com.sky.chat.repository;

import br.com.sky.chat.model.Conversa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ConversaRepository extends JpaRepository<Conversa, Long> {

    // Todas as conversas em que o usuário participa, mais recentes primeiro
    @Query("SELECT c FROM Conversa c JOIN c.participantes p WHERE p.id = :usuarioId ORDER BY c.criadaEm DESC")
    List<Conversa> findByParticipanteId(Long usuarioId);

    // Procura uma conversa privada já existente entre dois usuários,
    // para não duplicar a mesma conversa 1-para-1.
    @Query("""
           SELECT c FROM Conversa c
           JOIN c.participantes p1
           JOIN c.participantes p2
           WHERE c.tipo = br.com.sky.chat.model.TipoConversa.PRIVADA
             AND p1.id = :usuarioAId
             AND p2.id = :usuarioBId
           """)
    List<Conversa> findConversaPrivadaEntre(Long usuarioAId, Long usuarioBId);
}
