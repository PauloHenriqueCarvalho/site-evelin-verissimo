package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.bean.Pedido;
import model.bean.Produto;
import model.bean.ProdutoCarrinhoSabores;
import model.bean.ProdutoPedido;
import security.UserSession;

public class ProdutoPedidoDAO {

    public List<ProdutoPedido> read() {
        List<ProdutoPedido> produtoPedidos = new ArrayList<>();
        String sql = "SELECT * FROM produto_pedido";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                produtoPedidos.add(mapProdutoPedido(rs, true));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produtoPedidos;
    }

    public List<ProdutoPedido> readPedido(int pedidoId) {
        List<ProdutoPedido> produtoPedidos = new ArrayList<>();
        String sql = "SELECT * FROM produto_pedido WHERE id_pedido = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produtoPedidos.add(mapProdutoPedido(rs, false));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produtoPedidos;
    }

    public boolean adicionarSabores(int produtoCarrinho, int idSabor) {
        String sql = "insert into produto_pedido_sabores (id_produto_pedido, id_sabor) values (?,?)";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, produtoCarrinho);
            ps.setInt(2, idSabor);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            excluirProdutoCarrinhoSemSabor(produtoCarrinho);
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluirProdutoCarrinhoSemSabor(int idProdutoCarrinho) {
        String sql = "DELETE FROM produto_pedido WHERE id_produto_pedido = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idProdutoCarrinho);
            stmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public void inserirProdutosPedido(int idPedido) {
        String sqlConsultaCarrinho = "SELECT pc.id_produto_carrinho, pc.id_produto, pc.valorAdicional, pc.quantidade "
                + "FROM produto_carrinho pc "
                + "WHERE pc.id_usuario = ?";

        try (Connection conn = Conexao.getConn();
                PreparedStatement ps = conn.prepareStatement(sqlConsultaCarrinho)) {
            ps.setInt(1, UserSession.getCurrentUserId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idProdutoPedido = inserirProdutoPedido(conn, idPedido, rs);

                    ProdutoCarrinhoSaboresDAO daoC = new ProdutoCarrinhoSaboresDAO();
                    List<ProdutoCarrinhoSabores> sabores = daoC.readByProdutoCarrinhoId(rs.getInt("id_produto_carrinho"));
                    for (ProdutoCarrinhoSabores sabor : sabores) {
                        adicionarSaboresT(conn, idProdutoPedido, sabor.getIdSabor().getIdSabor());
                    }
                }
            }

            CarrinhoProdutoDAO cDAO = new CarrinhoProdutoDAO();
            cDAO.limparCarrinhoUsuario();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private ProdutoPedido mapProdutoPedido(ResultSet rs, boolean carregarPedido) throws SQLException {
        ProdutoPedido pp = new ProdutoPedido();
        Pedido pedido = new Pedido();
        ProdutoDAO produtod = new ProdutoDAO();
        Produto produto = produtod.readById(rs.getInt("id_produto"));

        if (carregarPedido) {
            PedidoDAO pedidoD = new PedidoDAO();
            pedido = pedidoD.readById(rs.getInt("id_pedido"));
        } else {
            pedido.setId_pedido(rs.getInt("id_pedido"));
        }

        pp.setId_pedido(pedido);
        pp.setId_produto(produto);
        pp.setId_produto_pedido(rs.getInt("id_produto_pedido"));
        pp.setValorAdicional(rs.getDouble("valorAdicional"));
        pp.setQuantidade(rs.getDouble("quantidade"));
        return pp;
    }

    private int inserirProdutoPedido(Connection conn, int idPedido, ResultSet rs) throws SQLException {
        String sqlProdutoPedido = "INSERT INTO produto_pedido (id_produto, id_pedido, valorAdicional, quantidade) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlProdutoPedido, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, rs.getInt("id_produto"));
            ps.setInt(2, idPedido);
            ps.setDouble(3, rs.getDouble("valorAdicional"));
            ps.setDouble(4, rs.getDouble("quantidade"));
            ps.executeUpdate();

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                return generatedKeys.next() ? generatedKeys.getInt(1) : 0;
            }
        }
    }

    private void adicionarSaboresT(Connection conn, int idProdutoPedido, int idSabor) throws SQLException {
        String sql = "INSERT INTO produto_pedido_sabores (id_produto_pedido, id_sabor) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProdutoPedido);
            ps.setInt(2, idSabor);
            ps.executeUpdate();
        }
    }
}
