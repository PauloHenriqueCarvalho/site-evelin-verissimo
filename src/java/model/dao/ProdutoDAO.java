package model.dao;

import conexao.Conexao;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import model.bean.Categoria;
import model.bean.Produto;

public class ProdutoDAO {

    public boolean verificarProduto(String nome) {
        String sql = "SELECT 1 FROM produto WHERE nome = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void alterarStatus(boolean status, int id) {
        String sql = "UPDATE PRODUTO SET status = ? WHERE id_produto = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status ? "disponivel" : "Indisponivel");
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int inserirProduto(Produto produto) {
        if (verificarProduto(produto.getNome())) {
            return -2;
        }

        String sql = "INSERT INTO produto (nome, valor, id_categoria, descricao, preco_custo, quantidade_estoque) VALUES (?,?,?,?,?,?)";
        try (Connection conexao = Conexao.getConn();
                PreparedStatement ps = conexao.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produto.getNome());
            ps.setDouble(2, produto.getValor());
            ps.setInt(3, produto.getCategoria().getIdCategoria());
            ps.setString(4, produto.getDescricao());
            ps.setDouble(5, produto.getPrecoCusto());
            ps.setDouble(6, produto.getQuantidadeEstoque());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public Produto readById(int id) {
        String sql = "SELECT * FROM produto WHERE id_produto = ?";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapProduto(rs, false, false) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Produto> listarTodos() {
        return listarPorSql("SELECT * FROM produto", true);
    }

    public List<Produto> listarTodosAdm() {
        return listarPorSql("SELECT * FROM produto", false);
    }

    public List<Produto> listarPorCategoria(int idCategoria, String filter, int currentPage, int productsPerPage) {
        String sql = "SELECT * FROM produto WHERE id_categoria = ?" + orderByValor(filter) + " LIMIT ? OFFSET ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idCategoria);
            stmt.setInt(2, productsPerPage);
            stmt.setInt(3, offset(currentPage, productsPerPage));
            return listarPorStatement(stmt, true);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Produto> listarTodos(String filter, int currentPage, int productsPerPage) {
        String sql = "SELECT * FROM produto" + orderByValor(filter) + " LIMIT ? OFFSET ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, productsPerPage);
            stmt.setInt(2, offset(currentPage, productsPerPage));
            return listarPorStatement(stmt, true);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public int countProdutosByCategoria(int idCategoria) {
        return count("SELECT COUNT(*) AS total FROM produto WHERE id_categoria = ?", idCategoria);
    }

    public int countProdutosTodos() {
        return count("SELECT COUNT(*) AS total FROM produto", null);
    }

    public List<Produto> listarPorPesquisa(String search) {
        return buscarPorNome("SELECT * FROM produto WHERE nome LIKE ?", search);
    }

    public void delete(int id) {
        String[] deletes = {
            "DELETE FROM produto_imagem WHERE id_produto = ?",
            "DELETE FROM sabor WHERE id_produto = ?",
            "DELETE FROM produto_carrinho WHERE id_produto = ?",
            "DELETE FROM produto_pedido WHERE id_produto = ?",
            "DELETE FROM wishlist_produto WHERE id_produto = ?",
            "DELETE FROM produto WHERE id_produto = ?"
        };

        try (Connection conexao = Conexao.getConn()) {
            conexao.setAutoCommit(false);
            try {
                for (String query : deletes) {
                    try (PreparedStatement stmt = conexao.prepareStatement(query)) {
                        stmt.setInt(1, id);
                        stmt.executeUpdate();
                    }
                }
                conexao.commit();
            } catch (SQLException e) {
                conexao.rollback();
                throw e;
            } finally {
                conexao.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Produto> listarPorCategoriaBusca(int idCategoria, String filter, int currentPage, int productsPerPage, String busca) {
        String sql = "SELECT * FROM produto WHERE id_categoria = ? AND nome LIKE ?" + orderByValor(filter) + " LIMIT ? OFFSET ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, idCategoria);
            stmt.setString(2, like(busca));
            stmt.setInt(3, productsPerPage);
            stmt.setInt(4, offset(currentPage, productsPerPage));
            return listarPorStatement(stmt, true);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Produto> busca(String busca) {
        return buscarPorNome("SELECT * FROM produto WHERE nome LIKE ?", busca);
    }

    public List<Produto> listarMaisVendidos() {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT pp.id_produto, SUM(pp.quantidade) as total_vendido "
                + "FROM produto_pedido pp "
                + "GROUP BY pp.id_produto "
                + "ORDER BY total_vendido DESC";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produto produto = readById(rs.getInt("id_produto"));
                if (produto != null) {
                    produto.setQuantidadeVendida(rs.getInt("total_vendido"));
                    if (produto.isStatus()) {
                        produtos.add(produto);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produtos;
    }

    public List<Produto> listarTodosNovos() {
        return listarPorSql("SELECT * FROM produto ORDER BY data_cadastro DESC", true);
    }

    private List<Produto> listarPorSql(String sql, boolean somenteDisponiveis) {
        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            return listarPorStatement(stmt, somenteDisponiveis);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private List<Produto> buscarPorNome(String sql, String busca) {
        try (Connection conexao = Conexao.getConn();
                PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, like(busca));
            return listarPorStatement(ps, true);
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private List<Produto> listarPorStatement(PreparedStatement statement, boolean somenteDisponiveis) throws SQLException {
        List<Produto> produtos = new ArrayList<>();
        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Produto produto = mapProduto(rs, true, somenteDisponiveis);
                if (!somenteDisponiveis || produto.isStatus()) {
                    produtos.add(produto);
                }
            }
        }
        return produtos;
    }

    private Produto mapProduto(ResultSet rs, boolean carregarCategoria, boolean validarCategoriaAtiva) throws SQLException {
        Produto produto = new Produto();
        produto.setIdProduto(rs.getInt("id_produto"));
        produto.setNome(rs.getString("nome"));
        produto.setDescricao(rs.getString("descricao"));
        produto.setValor(rs.getDouble("valor"));
        produto.setDataCadastro(rs.getTimestamp("data_cadastro"));
        produto.setPrecoCusto(rs.getDouble("preco_custo"));
        produto.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));

        ProdutoImagemDAO imagemDAO = new ProdutoImagemDAO();
        Blob imagemBlob = imagemDAO.imagemPadrao(rs.getInt("id_produto"));
        if (imagemBlob != null) {
            byte[] imagemBytes = imagemBlob.getBytes(1, (int) imagemBlob.length());
            produto.setImagemBytes(imagemBytes);
        }

        Categoria categoria = new Categoria();
        if (carregarCategoria) {
            CategoriaDAO categoriaDAO = new CategoriaDAO();
            categoria = categoriaDAO.readById(rs.getInt("id_categoria"));
        }
        produto.setCategoria(categoria);

        boolean produtoDisponivel = "disponivel".equals(rs.getString("status"));
        boolean categoriaAtiva = !validarCategoriaAtiva || categoria.isStatus();
        produto.setStatus(produtoDisponivel && categoriaAtiva);
        produto.setNovo(isNovo(rs.getTimestamp("data_cadastro")));
        return produto;
    }

    private int count(String sql, Integer parameter) {
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(sql)) {
            if (parameter != null) {
                stmt.setInt(1, parameter);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private String orderByValor(String filter) {
        if ("asc".equals(filter)) {
            return " ORDER BY valor ASC";
        }
        if ("desc".equals(filter)) {
            return " ORDER BY valor DESC";
        }
        return "";
    }

    private int offset(int currentPage, int productsPerPage) {
        return (currentPage - 1) * productsPerPage;
    }

    private String like(String value) {
        return "%" + (value == null ? "" : value) + "%";
    }

    private boolean isNovo(Timestamp dataCadastro) {
        if (dataCadastro == null) {
            return false;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dataCadastro);
        calendar.add(Calendar.DAY_OF_MONTH, 7);
        return new Timestamp(System.currentTimeMillis()).before(new Timestamp(calendar.getTimeInMillis()));
    }
}
