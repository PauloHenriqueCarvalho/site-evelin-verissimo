package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.Usuario;
import security.PasswordUtil;

public class UsuarioDAO {

    public String insertCliente(Usuario usuario) {
        if (verificarCpf(usuario.getCpf())) {
            return "Ja existe um usuario com esse CPF!";
        }
        if (verificarEmail(usuario.getEmail())) {
            return "Ja existe um usuario com esse Email!";
        }
        if (verificarTelefone(usuario.getTelefone())) {
            return "Ja existe um usuario com esse Telefone!";
        }

        String sql = "INSERT INTO usuario (nome, senha, email, telefone, cpf) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = Conexao.getConn();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, usuario.getNome());
            statement.setString(2, PasswordUtil.hash(usuario.getSenha()));
            statement.setString(3, usuario.getEmail());
            statement.setString(4, usuario.getTelefone());
            statement.setString(5, usuario.getCpf());
            statement.executeUpdate();
            return "sucesso";
        } catch (SQLException e) {
            e.printStackTrace();
            return "erro";
        }
    }

    public boolean verificarCpf(String cpf) {
        return existsBy("cpf", cpf);
    }

    public boolean verificarEmail(String email) {
        return existsBy("email", email);
    }

    public boolean verificarTelefone(String telefone) {
        return existsBy("telefone", telefone);
    }

    public Usuario autenticar(Usuario user) {
        String sql = "SELECT * FROM usuario WHERE email = ?";
        try (Connection connection = Conexao.getConn();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getEmail());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next() || !PasswordUtil.verify(user.getSenha(), resultSet.getString("senha"))) {
                    return null;
                }

                Usuario autenticado = mapUsuario(resultSet);
                if (PasswordUtil.needsRehash(resultSet.getString("senha"))) {
                    atualizarSenha(resultSet.getInt("id_usuario"), PasswordUtil.hash(user.getSenha()));
                }
                return autenticado;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Usuario> getUsuarioById(int idUsuario) {
        List<Usuario> usuarios = new ArrayList<>();
        Usuario usuario = readById(idUsuario);
        if (usuario.getIdUsuario() != 0) {
            usuarios.add(usuario);
        }
        return usuarios;
    }

    public Usuario readById(int idUsuario) {
        String sql = "SELECT * FROM usuario WHERE id_usuario = ?";
        try (Connection connection = Conexao.getConn();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idUsuario);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUsuario(resultSet);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Usuario();
    }

    public int getId(String email) {
        String sql = "SELECT id_usuario FROM usuario WHERE email = ?";
        try (Connection connection = Conexao.getConn();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id_usuario");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Usuario getName(int id) {
        return readById(id);
    }

    private boolean existsBy(String column, String value) {
        String sql = "SELECT 1 FROM usuario WHERE " + column + " = ?";
        try (Connection connection = Conexao.getConn();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void atualizarSenha(int idUsuario, String senhaHash) throws SQLException {
        String sql = "UPDATE usuario SET senha = ? WHERE id_usuario = ?";
        try (Connection connection = Conexao.getConn();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, senhaHash);
            statement.setInt(2, idUsuario);
            statement.executeUpdate();
        }
    }

    private Usuario mapUsuario(ResultSet resultSet) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultSet.getInt("id_usuario"));
        usuario.setNome(resultSet.getString("nome"));
        usuario.setTelefone(resultSet.getString("telefone"));
        usuario.setEmail(resultSet.getString("email"));
        usuario.setCpf(resultSet.getString("cpf"));
        usuario.setAcesso(resultSet.getString("acesso"));
        usuario.setDataRegistro(resultSet.getTimestamp("data_registro"));
        return usuario;
    }
}
