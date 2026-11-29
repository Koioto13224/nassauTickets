package br.com.nassau.tickets.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Registro único que guarda o tipo da última senha chamada. É travado com
 * SELECT ... FOR UPDATE a cada "chamar próxima", serializando chamadas simultâneas
 * de guichês diferentes e garantindo a alternância [SP] -> [SE|SG] -> [SP] ...
 */
@Entity
@Table(name = "controle_fila")
public class ControleFila {

    public static final short ID_UNICO = 1;

    @Id
    private Short id;

    @Enumerated(EnumType.STRING)
    @Column(name = "ultimo_tipo_chamado", length = 2)
    private TipoSenha ultimoTipoChamado;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    protected ControleFila() { }

    public Short getId() { return id; }
    public TipoSenha getUltimoTipoChamado() { return ultimoTipoChamado; }

    public void registrarChamada(TipoSenha tipo, LocalDateTime quando) {
        this.ultimoTipoChamado = tipo;
        this.atualizadoEm = quando;
    }
}
