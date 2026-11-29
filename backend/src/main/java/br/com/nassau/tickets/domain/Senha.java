package br.com.nassau.tickets.domain;

import br.com.nassau.tickets.web.exception.NegocioException;
import jakarta.persistence.*;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "senha")
public class Senha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número no formato YYMMDD-PPSQ. */
    @Column(nullable = false, unique = true, length = 16)
    private String codigo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private TipoSenha tipo;

    @Column(nullable = false)
    private Integer sequencia;

    @Column(name = "data_referencia", nullable = false)
    private LocalDate dataReferencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSenha status;

    @Column(name = "emitida_em", nullable = false)
    private LocalDateTime emitidaEm;

    @Column(name = "primeira_chamada_em")
    private LocalDateTime primeiraChamadaEm;

    @Column(name = "segunda_chamada_em")
    private LocalDateTime segundaChamadaEm;

    @Column(name = "ultima_chamada_em")
    private LocalDateTime ultimaChamadaEm;

    @Column(name = "inicio_atendimento_em")
    private LocalDateTime inicioAtendimentoEm;

    @Column(name = "fim_atendimento_em")
    private LocalDateTime fimAtendimentoEm;

    @Column(name = "encerrada_em")
    private LocalDateTime encerradaEm;

    @ManyToOne
    @JoinColumn(name = "guiche_id")
    private Guiche guiche;

    @ManyToOne
    @JoinColumn(name = "atendente_id")
    private Usuario atendente;

    /** Controle otimista: impede que duas operações alterem a mesma senha ao mesmo tempo. */
    @Version
    private Long version;

    protected Senha() { }

    public Senha(TipoSenha tipo, int sequencia, LocalDate dataReferencia, LocalDateTime emitidaEm) {
        this.tipo = tipo;
        this.sequencia = sequencia;
        this.dataReferencia = dataReferencia;
        this.emitidaEm = emitidaEm;
        this.status = StatusSenha.EMITIDA;
        this.codigo = gerarCodigo(dataReferencia, tipo, sequencia);
    }

    /** Gera o número no padrão YYMMDD-PPSQ (ex.: 261118-SP001). */
    public static String gerarCodigo(LocalDate data, TipoSenha tipo, int sequencia) {
        return String.format("%02d%02d%02d-%s%03d",
                data.getYear() % 100, data.getMonthValue(), data.getDayOfMonth(), tipo.name(), sequencia);
    }

    /** Aplica uma transição validando a máquina de estados. Retorna o estado anterior. */
    public StatusSenha alterarStatus(StatusSenha novo) {
        if (!status.podeIrPara(novo)) {
            throw new NegocioException(HttpStatus.CONFLICT,
                    "Transição inválida para a senha " + codigo + ": " + status + " -> " + novo);
        }
        StatusSenha anterior = status;
        status = novo;
        return anterior;
    }

    // ---- operações do ciclo de vida ----

    public StatusSenha chamar(Guiche guiche, Usuario atendente, LocalDateTime quando) {
        StatusSenha anterior = alterarStatus(StatusSenha.CHAMADA);
        this.guiche = guiche;
        this.atendente = atendente;
        this.primeiraChamadaEm = quando;
        this.ultimaChamadaEm = quando;
        return anterior;
    }

    public StatusSenha chamarNovamente(LocalDateTime quando) {
        StatusSenha anterior = alterarStatus(StatusSenha.CHAMADA_NOVAMENTE);
        this.segundaChamadaEm = quando;
        this.ultimaChamadaEm = quando;
        return anterior;
    }

    public StatusSenha iniciarAtendimento(Usuario atendente, LocalDateTime quando) {
        StatusSenha anterior = alterarStatus(StatusSenha.EM_ATENDIMENTO);
        this.atendente = atendente;
        this.inicioAtendimentoEm = quando;
        return anterior;
    }

    public StatusSenha finalizarAtendimento(LocalDateTime quando) {
        StatusSenha anterior = alterarStatus(StatusSenha.ATENDIDA);
        this.fimAtendimentoEm = quando;
        return anterior;
    }

    public StatusSenha marcarNaoCompareceu(LocalDateTime quando) {
        StatusSenha anterior = alterarStatus(StatusSenha.NAO_COMPARECEU);
        this.encerradaEm = quando;
        return anterior;
    }

    public StatusSenha descartar(LocalDateTime quando) {
        StatusSenha anterior = alterarStatus(StatusSenha.DESCARTADA);
        this.encerradaEm = quando;
        return anterior;
    }

    /** Número curto usado no painel e no áudio (ex.: SP001). */
    public String getNumeroCurto() {
        return tipo.name() + String.format("%03d", sequencia);
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public TipoSenha getTipo() { return tipo; }
    public Integer getSequencia() { return sequencia; }
    public LocalDate getDataReferencia() { return dataReferencia; }
    public StatusSenha getStatus() { return status; }
    public LocalDateTime getEmitidaEm() { return emitidaEm; }
    public LocalDateTime getPrimeiraChamadaEm() { return primeiraChamadaEm; }
    public LocalDateTime getSegundaChamadaEm() { return segundaChamadaEm; }
    public LocalDateTime getUltimaChamadaEm() { return ultimaChamadaEm; }
    public LocalDateTime getInicioAtendimentoEm() { return inicioAtendimentoEm; }
    public LocalDateTime getFimAtendimentoEm() { return fimAtendimentoEm; }
    public LocalDateTime getEncerradaEm() { return encerradaEm; }
    public Guiche getGuiche() { return guiche; }
    public Usuario getAtendente() { return atendente; }
}
