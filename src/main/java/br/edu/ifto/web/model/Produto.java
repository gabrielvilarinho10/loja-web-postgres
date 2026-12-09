package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class Produto implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Integer id;
    private final String nome;
    private final String descricao;
    private final BigDecimal preco;
    private final boolean ativo;

    public Produto(Integer id, String nome, String descricao, BigDecimal preco) {
        this(id, nome, descricao, preco, true);
    }

    public Produto(Integer id, String nome, String descricao, BigDecimal preco, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.ativo = ativo;
    }

    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
