package br.com.sky.chat.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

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
}
