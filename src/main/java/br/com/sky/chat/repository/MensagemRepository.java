package br.com.sky.chat.repository;

import br.com.sky.chat.model.Mensagem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {

    // Histórico paginado de uma conversa, mais recentes primeiro
    Page<Mensagem> findByConversaIdOrderByEnviadaEmDesc(Long conversaId, Pageable pageable);
}
