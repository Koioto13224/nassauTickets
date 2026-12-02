package br.com.nassau.tickets.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Registro único que guarda o tipo da última senha chamada. É travado com
 * SELECT ... FOR UPDATE a cada "chamar próxima", serializando chamadas simultâneas
 * de guichês diferentes e garantindo a a alternância [SP] -> [SE|SG] -> [SP] ...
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

    /**
     * Último tipo chamado no dia informado. Retorna null se a última chamada foi em outro dia,
     * fazendo a alternância recomeçar pela SP a cada expediente.
     */
    public TipoSenha ultimoTipoChamadoEm(LocalDate dia) {
        if (atualizadoEm == null || !atualizadoEm.toLocalDate().equals(dia)) {
            return null;
        }
        return ultimoTipoChamado;
    }

    public void registrarChamada(TipoSenha tipo, LocalDateTime quando) {
        this.ultimoTipoChamado = tipo;
        this.atualizadoEm = quando;
    }
}
