package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import model.bean.Endereco;
import model.bean.FormaPagamento;
import model.bean.Pedido;
import model.bean.Usuario;
import security.UserSession;

public class PedidoDAO {

    public List<Pedido> read() {
        return readByQuery("SELECT * FROM pedido", null, false);
    }

    public List<Pedido> readUsuario() {
        return readByQuery("SELECT * FROM pedido WHERE id_cliente = ?", UserSession.getCurrentUserId(), true);
    }

    public List<Pedido> readAtuais() {
        return readByQuery("SELECT * FROM pedido WHERE status != 'cancelado' AND status != 'entregue'", null, true);
    }

    public List<Pedido> readTodos() {
        return readByQuery("SELECT * FROM pedido", null, true);
    }

    public Pedido readById(int id) {
        String sql = "SELECT * FROM pedido WHERE id_pedido = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPedidoCompleto(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Pedido();
    }

    public void criarPedido(Pedido p) {
        String sql = "INSERT INTO pedido(id_forma_pagamento, id_cliente, frete, data_entrega, status, total, id_endereco) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdPagamento().getId_forma_pagamento());
            ps.setInt(2, UserSession.getCurrentUserId());
            ps.setDouble(3, p.getFrete());
            ps.setTimestamp(4, new Timestamp(p.getData_entrega().getTime()));
            ps.setString(5, p.getStatus());
            ps.setDouble(6, p.getTotal());
            ps.setInt(7, p.getId_endereco().getIdEndereco());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    ProdutoPedidoDAO dao = new ProdutoPedidoDAO();
                    dao.inserirProdutosPedido(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateCancelado(int id) {
        String sql = "UPDATE pedido set status = 'cancelado' WHERE id_pedido = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStatus(String status, int id) {
        String sql = "UPDATE pedido set status = ? WHERE id_pedido = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<Pedido> readByQuery(String sql, Integer parameter, boolean completo) {
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setInt(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pedidos.add(completo ? mapPedidoCompleto(rs) : mapPedidoBasico(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pedidos;
    }

    private Pedido mapPedidoBasico(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId_pedido(rs.getInt("id_pedido"));
        Usuario cliente = new Usuario();
        cliente.setIdUsuario(rs.getInt("id_cliente"));
        p.setId_cliente(cliente);
        FormaPagamento formaPagamento = new FormaPagamento();
        formaPagamento.setId_forma_pagamento(rs.getInt("id_forma_pagamento"));
        p.setIdPagamento(formaPagamento);
        p.setFrete(rs.getDouble("frete"));
        p.setData_entrega(rs.getTimestamp("data_entrega"));
        p.setData_pedido(rs.getTimestamp("data_pedido"));
        p.setStatus(rs.getString("status"));
        p.setTotal(rs.getDouble("total"));
        return p;
    }

    private Pedido mapPedidoCompleto(ResultSet rs) throws SQLException {
        Pedido p = mapPedidoBasico(rs);
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        PagamentoDAO pagamentoDAO = new PagamentoDAO();
        EnderecoDAO enderecoDAO = new EnderecoDAO();

        Usuario usuario = usuarioDAO.readById(rs.getInt("id_cliente"));
        FormaPagamento formaPagamento = pagamentoDAO.readById(rs.getInt("id_forma_pagamento"));
        Endereco endereco = enderecoDAO.enderecoPorId(rs.getInt("id_endereco"));

        p.setId_cliente(usuario);
        p.setIdPagamento(formaPagamento);
        p.setId_endereco(endereco);
        return p;
    }
}
