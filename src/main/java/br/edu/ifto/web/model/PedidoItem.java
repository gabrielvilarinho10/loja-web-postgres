package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class PedidoItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Integer id;
    private final Integer pedidoId;
    private final Integer produtoId;
    private final String produtoNome;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    public PedidoItem(Integer id, Integer pedidoId, Integer produtoId, String produtoNome,
                      int quantidade, BigDecimal precoUnitario) {
        this.id = id;
        this.pedidoId = pedidoId;
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public Integer getId() {
        return id;
    }

    public Integer getPedidoId() {
        return pedidoId;
    }

    public Integer getProdutoId() {
        return produtoId;
    }

    public String getProdutoNome() {
        return produtoNome;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
