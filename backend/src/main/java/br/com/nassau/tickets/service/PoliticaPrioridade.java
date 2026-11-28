package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.TipoSenha;

import java.util.List;

/**
 * Regra de alternância: [SP] -> [SE|SG] -> [SP] -> [SE|SG] ...
 * <ul>
 *   <li>Depois de uma SP, procura-se SE; se não houver, SG; se não houver, outra SP.</li>
 *   <li>Depois de uma SE/SG (ou no início do dia), procura-se SP; se não houver, SE; depois SG.</li>
 * </ul>
 * Assim nenhuma fila fica parada quando outra está vazia.
 */
public final class PoliticaPrioridade {

    private static final List<TipoSenha> APOS_SP = List.of(TipoSenha.SE, TipoSenha.SG, TipoSenha.SP);
    private static final List<TipoSenha> APOS_OUTRAS = List.of(TipoSenha.SP, TipoSenha.SE, TipoSenha.SG);

    private PoliticaPrioridade() { }

    public static List<TipoSenha> ordemDeBusca(TipoSenha ultimoChamado) {
        return ultimoChamado == TipoSenha.SP ? APOS_SP : APOS_OUTRAS;
    }
}
