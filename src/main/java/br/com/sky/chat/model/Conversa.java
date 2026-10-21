package br.com.sky.chat.model;
import java.util.List;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
@Entity
@Table(name = "tb_conversas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conversa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Usado só em grupos. Em conversas privadas fica nulo (o nome exibido
    // no front é o do outro participante).
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoConversa tipo = TipoConversa.PRIVADA;

    @ManyToMany
    @JoinTable(
        name = "tb_conversa_participantes",
        joinColumns = @JoinColumn(name = "conversa_id"),
        inverseJoinColumns = @JoinColumn(name = "usuario_id")
    )
    private Set<Usuario> participantes = new HashSet<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadaEm = LocalDateTime.now();
    @OneToMany(mappedBy = "conversa")
    private List<br.com.sky.chat.model.Mensagem> mensagens;
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public TipoConversa getTipo() {
		return tipo;
	}

	public void setTipo(TipoConversa tipo) {
		this.tipo = tipo;
	}

	public Set<Usuario> getParticipantes() {
		return participantes;
	}

	public void setParticipantes(Set<Usuario> participantes) {
		this.participantes = participantes;
	}

	public LocalDateTime getCriadaEm() {
		return criadaEm;
	}

	public void setCriadaEm(LocalDateTime criadaEm) {
		this.criadaEm = criadaEm;
	}
	public List<br.com.sky.chat.model.Mensagem> getMensagens() {
		return mensagens;
	}

	public void setMensagens(List<br.com.sky.chat.model.Mensagem> mensagens) {
		this.mensagens = mensagens;
	}
}
