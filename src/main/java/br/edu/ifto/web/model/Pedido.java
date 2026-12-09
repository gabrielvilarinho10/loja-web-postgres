package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class Pedido implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final Integer id;
    private final Integer usuarioId;
    private final LocalDateTime dataHora;
    private final BigDecimal total;
    private final List<PedidoItem> itens;

    public Pedido(Integer id, Integer usuarioId, LocalDateTime dataHora, BigDecimal total, List<PedidoItem> itens) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.dataHora = dataHora;
        this.total = total;
        this.itens = itens != null ? Collections.unmodifiableList(itens) : Collections.emptyList();
    }

    public Integer getId() {
        return id;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getDataHoraFormatada() {
        return dataHora != null ? dataHora.format(FORMATO_DATA_HORA) : "";
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<PedidoItem> getItens() {
        return itens;
    }
}
