package br.edu.ifto.web.dao;

import br.edu.ifto.web.model.ItemCarrinho;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.PedidoItem;
import br.edu.ifto.web.model.Usuario;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Acesso aos pedidos e itens de pedido no PostgreSQL (tabelas {@code pedido} e {@code pedido_item}).
 */
public class PedidoDAO {
    private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Sao_Paulo");

    private static final String SQL_INSERIR_PEDIDO =
            "INSERT INTO pedido (usuario_id, data_hora, total) VALUES (?, ?, ?) RETURNING id";
    private static final String SQL_INSERIR_ITEM =
            "INSERT INTO pedido_item (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?) RETURNING id";
    private static final String SQL_LISTAR_PEDIDOS_USUARIO =
            "SELECT id, usuario_id, data_hora, total FROM pedido WHERE usuario_id = ? ORDER BY data_hora DESC, id DESC";
    private static final String SQL_LISTAR_ITENS_PEDIDO =
            "SELECT pi.id, pi.pedido_id, pi.produto_id, p.nome AS produto_nome, pi.quantidade, pi.preco_unitario "
            + "FROM pedido_item pi "
            + "INNER JOIN produto p ON p.id = pi.produto_id "
            + "WHERE pi.pedido_id = ? "
            + "ORDER BY pi.id";

    /**
     * Grava o pedido e todos os seus itens em uma única transação JDBC.
     * Em caso de falha, executa {@code rollback()} e lança {@link DAOException}.
     */
    public Pedido salvar(Usuario usuario, Collection<ItemCarrinho> itens) {
        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException("Usuário inválido para fechamento do pedido.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("O carrinho está vazio.");
        }

        BigDecimal total = itens.stream()
                .map(ItemCarrinho::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDateTime dataHora = LocalDateTime.now(FUSO_HORARIO);

        try (Connection conexao = ConnectionFactory.getConnection()) {
            conexao.setAutoCommit(false);
            try {
                int pedidoId;
                try (PreparedStatement psPedido = conexao.prepareStatement(SQL_INSERIR_PEDIDO)) {
                    psPedido.setInt(1, usuario.getId());
                    psPedido.setTimestamp(2, Timestamp.valueOf(dataHora));
                    psPedido.setBigDecimal(3, total);
                    try (ResultSet rs = psPedido.executeQuery()) {
                        rs.next();
                        pedidoId = rs.getInt("id");
                    }
                }

                List<PedidoItem> itensSalvos = new ArrayList<>();
                try (PreparedStatement psItem = conexao.prepareStatement(SQL_INSERIR_ITEM)) {
                    for (ItemCarrinho item : itens) {
                        psItem.setInt(1, pedidoId);
                        psItem.setInt(2, item.getProduto().getId());
                        psItem.setInt(3, item.getQuantidade());
                        psItem.setBigDecimal(4, item.getProduto().getPreco());
                        try (ResultSet rs = psItem.executeQuery()) {
                            rs.next();
                            int itemId = rs.getInt("id");
                            itensSalvos.add(new PedidoItem(
                                    itemId,
                                    pedidoId,
                                    item.getProduto().getId(),
                                    item.getProduto().getNome(),
                                    item.getQuantidade(),
                                    item.getProduto().getPreco()));
                        }
                    }
                }

                conexao.commit();
                return new Pedido(pedidoId, usuario.getId(), dataHora, total, itensSalvos);
            } catch (SQLException | RuntimeException e) {
                try {
                    conexao.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao salvar o pedido no banco de dados.", e);
        }
    }

    public List<Pedido> listarPorUsuario(Integer usuarioId) {
        if (usuarioId == null) {
            return List.of();
        }

        List<Pedido> pedidos = new ArrayList<>();
        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement psPedido = conexao.prepareStatement(SQL_LISTAR_PEDIDOS_USUARIO)) {
            psPedido.setInt(1, usuarioId);
            try (ResultSet rsPedido = psPedido.executeQuery()) {
                while (rsPedido.next()) {
                    int pedidoId = rsPedido.getInt("id");
                    Timestamp ts = rsPedido.getTimestamp("data_hora");
                    LocalDateTime dataHora = ts != null ? ts.toLocalDateTime() : null;
                    BigDecimal total = rsPedido.getBigDecimal("total");
                    List<PedidoItem> itens = buscarItens(conexao, pedidoId);
                    pedidos.add(new Pedido(pedidoId, usuarioId, dataHora, total, itens));
                }
            }
            return pedidos;
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar os pedidos do usuário.", e);
        }
    }

    private List<PedidoItem> buscarItens(Connection conexao, int pedidoId) throws SQLException {
        List<PedidoItem> itens = new ArrayList<>();
        try (PreparedStatement ps = conexao.prepareStatement(SQL_LISTAR_ITENS_PEDIDO)) {
            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    itens.add(new PedidoItem(
                            rs.getInt("id"),
                            rs.getInt("pedido_id"),
                            rs.getInt("produto_id"),
                            rs.getString("produto_nome"),
                            rs.getInt("quantidade"),
                            rs.getBigDecimal("preco_unitario")));
                }
            }
        }
        return itens;
    }
}
