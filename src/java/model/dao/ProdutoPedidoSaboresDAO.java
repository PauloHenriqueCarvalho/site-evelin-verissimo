package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.ProdutoPedido;
import model.bean.ProdutoPedidoSabores;
import model.bean.Sabor;

public class ProdutoPedidoSaboresDAO {

    public List<ProdutoPedidoSabores> read() {
        List<ProdutoPedidoSabores> lista = new ArrayList<>();
        String sql = "select * from produto_pedido_sabores";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ProdutoPedidoSabores p = new ProdutoPedidoSabores();
                ProdutoPedido pc = new ProdutoPedido();
                Sabor s = dadosSabor(rs.getInt("id_sabor"));
                pc.setId_produto_pedido(rs.getInt("id_produto_pedido"));

                p.setId_produto_pedido_sabores(rs.getInt("id_produto_pedido_sabores"));
                p.setId_produto_pedido(pc);
                p.setSabor(s);
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public Sabor dadosSabor(int id) {
        Sabor sabor = new Sabor();
        String sql = "SELECT * FROM sabor WHERE id_sabor = ? AND idPai IS NOT NULL";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    sabor.setIdSabor(rs.getInt("id_sabor"));
                    sabor.setIdProduto(rs.getObject("id_produto") != null ? rs.getInt("id_produto") : null);
                    sabor.setNome(rs.getString("nome"));
                    sabor.setIdPai(rs.getObject("idPai") != null ? rs.getInt("idPai") : null);
                    sabor.setDescricao(rs.getString("descricao"));
                    sabor.setValorAdicional(rs.getDouble("valorAdicional"));
                    sabor.setStatus(rs.getString("status"));

                    if (sabor.getIdPai() != null) {
                        sabor.setNomePai(nomeSaborPai(c, sabor.getIdPai()));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sabor;
    }

    private String nomeSaborPai(Connection connection, int idPai) throws SQLException {
        String sql = "SELECT nome FROM sabor WHERE id_sabor = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, idPai);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("nome") : null;
            }
        }
    }
}
