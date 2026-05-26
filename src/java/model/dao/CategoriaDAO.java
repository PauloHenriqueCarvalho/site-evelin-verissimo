/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model.dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.Categoria;

/**
 *
 * @author paulo
 */
public class CategoriaDAO {
    public boolean verificaCategoria(String nome) {
        boolean r = false;
        String sql = "SELECT * FROM categoria WHERE nome = ? ";
        try (Connection c = Conexao.getConn();
                PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, nome);
            try (ResultSet rs = stmt.executeQuery()) {
                if(rs.next()){
                    r = true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return r;
    }
    
    
    public boolean insert(String nome) {
        
        if(verificaCategoria(nome)) return false;
        String sql = "INSERT INTO categoria (nome) VALUES (?)";
        try (Connection c = Conexao.getConn();
                PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setString(1, nome);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public void updateStatus(int id, boolean status) {
        String sql = "UPDATE  categoria SET status = ? WHERE id_categoria = ?";
        try (Connection c = Conexao.getConn();
                PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setBoolean(1, status);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void delete(int id) {
        String sql = "DELETE FROM categoria WHERE id_categoria= ?";
        try (Connection c = Conexao.getConn();
                PreparedStatement stmt = c.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
     public List<Categoria> listarTodos() {
        List<Categoria> categorias = new ArrayList<>();
        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement("SELECT * FROM categoria");
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Categoria c = new Categoria();
                c.setIdCategoria(rs.getInt("id_categoria"));
                c.setNome(rs.getString("nome"));
                c.setStatus(rs.getBoolean("status"));
                if(rs.getBoolean("status"))categorias.add(c);
                
            }
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return categorias;
    }
     public List<Categoria> listarTodosAdm() {
        List<Categoria> categorias = new ArrayList<>();
        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement("SELECT * FROM categoria");
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Categoria c = new Categoria();
                c.setIdCategoria(rs.getInt("id_categoria"));
                c.setNome(rs.getString("nome"));
                c.setStatus(rs.getBoolean("status"));
                categorias.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return categorias;
    }

    public Categoria readById(int id) {
        Categoria c = new Categoria();
        String sql = "SELECT * FROM categoria WHERE id_categoria = ?";
        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    c.setIdCategoria(id);
                    c.setNome(rs.getString("nome"));
                    c.setStatus(rs.getBoolean("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return c;
    }

    public Categoria readByNome(String nome) {
        Categoria c = new Categoria();
        String sql = "SELECT * FROM categoria WHERE nome = ?";
        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, nome);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    c.setIdCategoria(rs.getInt("id_categoria"));
                    c.setStatus(rs.getBoolean("status"));
                    c.setNome(nome);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return c;
    }

    public Categoria readByNome(Categoria c) {
        String sql = "SELECT * FROM categoria WHERE nome = ?";
        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, c.getNome());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    c.setIdCategoria(rs.getInt("id_categoria"));
                    c.setStatus(rs.getBoolean("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return c;
    }
}
