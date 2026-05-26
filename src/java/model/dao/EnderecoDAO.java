package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.bean.Endereco;
import model.bean.Usuario;
import security.UserSession;

public class EnderecoDAO {

    public void insert(Endereco e) {
        String sql = "insert into endereco (cep, rua, cidade, estado,complemento,numero,id_usuario, endereco_padrao) values (?,?,?,?,?,?,?,?)";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getCep());
            ps.setString(2, e.getLogradouro());
            ps.setString(3, e.getLocalidade());
            ps.setString(4, e.getUf());
            if (e.getComplemento() != null) {
                ps.setString(5, e.getComplemento());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            ps.setInt(6, e.getNumero());
            ps.setInt(7, UserSession.getCurrentUserId());
            ps.setBoolean(8, !verificarEnderecoPadrao());
            ps.executeUpdate();
        } catch (SQLException es) {
            es.printStackTrace();
        }
    }

    public List<Endereco> readEnderecos() {
        List<Endereco> enderecos = new ArrayList<>();
        String sql = "SELECT * FROM endereco where id_usuario = ?";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                Usuario usuario = usuarioAtual();
                while (rs.next()) {
                    Endereco e = mapEndereco(rs, usuario);
                    enderecos.add(e);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return enderecos;
    }

    public boolean verificarEnderecoPadrao() {
        String sql = "SELECT 1 FROM endereco where id_usuario = ? and endereco_padrao = true";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int idEnderecoPadrao() {
        String sql = "SELECT id_endereco FROM endereco where id_usuario = ? and endereco_padrao = true";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id_endereco") : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public void mudarEnderecoPadrao(int novoEnderecoPadrao) {
        String removerPadrao = "UPDATE endereco set endereco_padrao = ? where id_endereco = ?";
        String definirPadrao = "UPDATE endereco set endereco_padrao = ? where id_endereco = ?";
        try (Connection c = Conexao.getConn();
                PreparedStatement remover = c.prepareStatement(removerPadrao);
                PreparedStatement definir = c.prepareStatement(definirPadrao)) {
            remover.setBoolean(1, false);
            remover.setInt(2, idEnderecoPadrao());
            remover.executeUpdate();

            definir.setBoolean(1, true);
            definir.setInt(2, novoEnderecoPadrao);
            definir.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delet(int id) {
        String sql = "DELETE FROM ENDERECO WHERE ID_ENDERECO = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException es) {
            es.printStackTrace();
        }
    }

    public Endereco enderecoPadrao() {
        Endereco e = new Endereco();
        String sql = "SELECT * FROM endereco where id_usuario = ? and endereco_padrao = true";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    e = mapEndereco(rs, usuarioAtual());
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return e;
    }

    public Endereco enderecoPorId(int id) {
        Endereco e = new Endereco();
        String sql = "SELECT * FROM endereco where id_endereco = ?";
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    e = mapEndereco(rs, usuarioAtual());
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return e;
    }

    private Endereco mapEndereco(ResultSet rs, Usuario usuario) throws SQLException {
        Endereco e = new Endereco();
        e.setIdEndereco(rs.getInt("id_endereco"));
        e.setCep(rs.getString("cep"));
        e.setLogradouro(rs.getString("rua"));
        e.setLocalidade(rs.getString("cidade"));
        e.setUf(rs.getString("estado"));
        e.setComplemento(rs.getString("complemento"));
        e.setNumero(rs.getInt("numero"));
        e.setEnderecoPadrao(rs.getBoolean("endereco_padrao"));
        e.setIdUsuario(usuario);
        return e;
    }

    private Usuario usuarioAtual() {
        UsuarioDAO dao = new UsuarioDAO();
        return dao.getName(UserSession.getCurrentUserId());
    }
}
