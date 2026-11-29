package br.com.nassau.tickets.domain;

public enum TipoSenha {
    SP("Prioritária"),
    SG("Geral"),
    SE("Retirada de Exames");

    private final String descricao;

    TipoSenha(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
