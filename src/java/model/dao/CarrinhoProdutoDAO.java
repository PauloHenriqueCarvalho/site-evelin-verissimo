package model.dao;

import conexao.Conexao;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.bean.Categoria;
import model.bean.Produto;
import model.bean.ProdutoCarrinho;
import security.UserSession;

public class CarrinhoProdutoDAO {

    public boolean atualizarQuantidade(int idProdutoCarrinho, Double quantidade) {
        String sql = "UPDATE produto_carrinho SET quantidade = ? WHERE id_produto_carrinho = ?";
        try (Connection conn = Conexao.getConn();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, quantidade);
            pstmt.setInt(2, idProdutoCarrinho);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean excluirProdutoCarrinhoSemSabor(int idProdutoCarrinho) {
        String sql = "DELETE FROM produto_carrinho WHERE id_produto_carrinho = ?";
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

    public boolean adicionarSabores(int idSabor, int produtoCarrinho) {
        String sql = "insert into produto_carrinho_sabores (id_produto_carrinho, id_sabor) values (?,?)";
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

    public int adicionarProdutoAoCarrinho(ProdutoCarrinho produtoCarrinho, ArrayList<Integer> sabores) {
        if (validaCarrinho(produtoCarrinho.getProduto().getIdProduto())) {
            return 0;
        }

        String sql = "INSERT INTO produto_carrinho (id_produto, id_usuario, quantidade, valorAdicional) VALUES (?, ?, ?,?)";
        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, produtoCarrinho.getProduto().getIdProduto());
            stmt.setInt(2, UserSession.getCurrentUserId());
            stmt.setDouble(3, produtoCarrinho.getQuantidade());
            stmt.setDouble(4, calcularValorAdicional(produtoCarrinho, sabores));

            int linhasAfetadas = stmt.executeUpdate();
            if (linhasAfetadas <= 0) {
                return 0;
            }

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public Double valorAdicionalSabor(int idMassa) {
        String sql = "SELECT valorAdicional from Sabor where id_Sabor = ?";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idMassa);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("valorAdicional") : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public boolean validaCarrinho(int idProduto) {
        String sql = "SELECT 1 FROM produto_carrinho where id_usuario = ? and id_produto = ?";
        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, UserSession.getCurrentUserId());
            stmt.setInt(2, idProduto);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Produto> listarProdutosDoCarrinho() {
        List<Produto> produtos = new ArrayList<>();
        String query = "SELECT "
                + "p.id_produto, p.nome, p.descricao, p.valor, p.id_categoria, "
                + "pc.id_produto_carrinho, pc.id_usuario, pc.quantidade, pc.valorAdicional "
                + "FROM produto p "
                + "JOIN produto_carrinho pc ON p.id_produto = pc.id_produto "
                + "WHERE pc.id_usuario = ?";

        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, UserSession.getCurrentUserId());

            try (ResultSet rs = stmt.executeQuery()) {
                ProdutoImagemDAO dao = new ProdutoImagemDAO();
                while (rs.next()) {
                    Produto p = new Produto();
                    Categoria c = new Categoria();
                    c.setIdCategoria(rs.getInt("id_categoria"));
                    p.setIdProduto(rs.getInt("id_produto"));
                    p.setNome(rs.getString("nome"));
                    p.setCategoria(c);
                    p.setValor(rs.getDouble("valor"));
                    p.setDescricao(rs.getString("descricao"));
                    p.setQuantidade(rs.getDouble("quantidade"));
                    p.setIdProduto_Carrinho(rs.getInt("id_produto_carrinho"));
                    p.setIdUsuario(rs.getInt("id_usuario"));
                    p.setValorAdicional(rs.getDouble("valorAdicional"));

                    Blob imagemBlob = dao.imagemPadrao(rs.getInt("id_produto"));
                    if (imagemBlob != null) {
                        byte[] imagemBytes = imagemBlob.getBytes(1, (int) imagemBlob.length());
                        p.setImagemBytes(imagemBytes);
                    }
                    produtos.add(p);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return produtos;
    }

    public boolean excluirProdutoCarrinho(int idProdutoCarrinho) {
        String sql = "DELETE FROM produto_carrinho WHERE id_produto_carrinho = ?";
        try (Connection conn = Conexao.getConn();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idProdutoCarrinho);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean limparCarrinhoUsuario() {
        String sql = "DELETE FROM produto_carrinho WHERE id_usuario = ?";
        try (Connection conn = Conexao.getConn();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, UserSession.getCurrentUserId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private double calcularValorAdicional(ProdutoCarrinho produtoCarrinho, ArrayList<Integer> sabores) {
        double precoAdicionalSabores = 0;
        for (Integer saborId : sabores) {
            precoAdicionalSabores += valorAdicionalSabor(saborId);
        }
        double valor = precoAdicionalSabores + produtoCarrinho.getProduto().getValor();
        return valor * produtoCarrinho.getQuantidade();
    }
}
