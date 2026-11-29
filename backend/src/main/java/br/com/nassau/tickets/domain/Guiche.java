package br.com.nassau.tickets.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "guiche")
public class Guiche {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer numero;

    @Column(length = 80)
    private String descricao;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Guiche() { }

    public Guiche(Integer numero, String descricao) {
        this.numero = numero;
        this.descricao = descricao;
    }

    public Long getId() { return id; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
