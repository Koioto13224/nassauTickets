package br.com.nassau.tickets.service;

import br.com.nassau.tickets.domain.Senha;
import br.com.nassau.tickets.domain.StatusSenha;
import br.com.nassau.tickets.domain.TipoSenha;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PoliticaPrioridadeTest {

    @Test
    void depoisDeSpProcuraSeDepoisSg() {
        assertThat(PoliticaPrioridade.ordemDeBusca(TipoSenha.SP))
                .containsExactly(TipoSenha.SE, TipoSenha.SG, TipoSenha.SP);
    }

    @Test
    void depoisDeSeOuSgOuNoInicioProcuraSp() {
        assertThat(PoliticaPrioridade.ordemDeBusca(null)).first().isEqualTo(TipoSenha.SP);
        assertThat(PoliticaPrioridade.ordemDeBusca(TipoSenha.SG)).first().isEqualTo(TipoSenha.SP);
        assertThat(PoliticaPrioridade.ordemDeBusca(TipoSenha.SE)).first().isEqualTo(TipoSenha.SP);
    }

    @Test
    void codigoSegueOPadrao() {
        assertThat(Senha.gerarCodigo(LocalDate.of(2026, 3, 7), TipoSenha.SE, 12)).isEqualTo("260307-SE012");
    }

    @Test
    void maquinaDeEstados() {
        assertThat(StatusSenha.AGUARDANDO.podeIrPara(StatusSenha.CHAMADA)).isTrue();
        assertThat(StatusSenha.CHAMADA.podeIrPara(StatusSenha.NAO_COMPARECEU)).isFalse();
        assertThat(StatusSenha.CHAMADA_NOVAMENTE.podeIrPara(StatusSenha.NAO_COMPARECEU)).isTrue();
        assertThat(StatusSenha.ATENDIDA.proximosPermitidos()).isEmpty();
    }
}
