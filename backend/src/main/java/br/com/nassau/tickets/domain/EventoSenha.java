package br.com.nassau.tickets.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Histórico de cada transição de estado de uma senha (trilha de auditoria). */
@Entity
@Table(name = "evento_senha")
public class EventoSenha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "senha_id")
    private Senha senha;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior", length = 20)
    private StatusSenha statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo", nullable = false, length = 20)
    private StatusSenha statusNovo;

    @Column(name = "ocorrido_em", nullable = false)
    private LocalDateTime ocorridoEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guiche_id")
    private Guiche guiche;

    @Column(length = 200)
    private String observacao;

    protected EventoSenha() { }

    public EventoSenha(Senha senha, StatusSenha anterior, StatusSenha novo, LocalDateTime ocorridoEm,
                       Usuario usuario, Guiche guiche, String observacao) {
        this.senha = senha;
        this.statusAnterior = anterior;
        this.statusNovo = novo;
        this.ocorridoEm = ocorridoEm;
        this.usuario = usuario;
        this.guiche = guiche;
        this.observacao = observacao;
    }

    public Long getId() { return id; }
    public Senha getSenha() { return senha; }
    public StatusSenha getStatusAnterior() { return statusAnterior; }
    public StatusSenha getStatusNovo() { return statusNovo; }
    public LocalDateTime getOcorridoEm() { return ocorridoEm; }
    public Usuario getUsuario() { return usuario; }
    public Guiche getGuiche() { return guiche; }
    public String getObservacao() { return observacao; }
}
