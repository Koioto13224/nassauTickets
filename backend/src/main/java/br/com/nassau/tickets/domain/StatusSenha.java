package br.com.nassau.tickets.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Máquina de estados da senha:
 * EMITIDA -> AGUARDANDO -> CHAMADA -> CHAMADA_NOVAMENTE -> EM_ATENDIMENTO -> ATENDIDA
 * Saídas alternativas: NAO_COMPARECEU (após duas chamadas) e DESCARTADA (fim do expediente).
 */
public enum StatusSenha {
    EMITIDA,
    AGUARDANDO,
    CHAMADA,
    CHAMADA_NOVAMENTE,
    EM_ATENDIMENTO,
    ATENDIDA,
    NAO_COMPARECEU,
    DESCARTADA;

    /** Estados em que a senha está ocupando um guichê. */
    public static final Set<StatusSenha> ATIVOS_NO_GUICHE = EnumSet.of(CHAMADA, CHAMADA_NOVAMENTE, EM_ATENDIMENTO);

    public Set<StatusSenha> proximosPermitidos() {
        return switch (this) {
            case EMITIDA -> EnumSet.of(AGUARDANDO, DESCARTADA);
            case AGUARDANDO -> EnumSet.of(CHAMADA, DESCARTADA);
            case CHAMADA -> EnumSet.of(CHAMADA_NOVAMENTE, EM_ATENDIMENTO);
            case CHAMADA_NOVAMENTE -> EnumSet.of(EM_ATENDIMENTO, NAO_COMPARECEU);
            case EM_ATENDIMENTO -> EnumSet.of(ATENDIDA);
            case ATENDIDA, NAO_COMPARECEU, DESCARTADA -> EnumSet.noneOf(StatusSenha.class);
        };
    }

    public boolean podeIrPara(StatusSenha destino) {
        return proximosPermitidos().contains(destino);
    }
}
