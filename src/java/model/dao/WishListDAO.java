/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model.dao;

import security.UserSession;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.Produto;

/**
 *
 * @author Paulo Henrique
 */
public class WishListDAO {
    
    
    public boolean validarSeJaTemNaLista(int id){
        boolean r = false;
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement("select * from wishlist_produto where id_usuario = ? and id_produto = ?")) {
            ps.setInt(1, UserSession.getCurrentUserId());
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                if(!rs.next()){
                    return true;
                }
            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        return r;
    }
    
    public boolean removerProdutoDaLista(int id){
        boolean r = false;
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement("delete from wishlist_produto where id_produto = ? and id_usuario = ?")) {
            ps.setInt(1, id);
            ps.setInt(2, UserSession.getCurrentUserId());
            ps.executeUpdate();
            r = true;
        } catch(SQLException e){
            e.printStackTrace();
        }
        return r;
    }
    
    
    public boolean adicionarProdutoAoCarrinho(int w) {
        if(!validarSeJaTemNaLista(w)) return false;
        
        String sql = "INSERT INTO wishlist_produto (id_usuario, id_produto) VALUES (?, ?)";

        try (Connection conexao = Conexao.getConn();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, UserSession.getCurrentUserId());
            stmt.setInt(2, w);

            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;   
        }
    }
    
    public List<Produto> readWishList(){
        List<Produto> produto = new ArrayList<>();
        
        try (Connection c = Conexao.getConn();
                PreparedStatement ps = c.prepareStatement("select * from wishlist_produto where id_usuario = ?")) {
            ps.setInt(1, UserSession.getCurrentUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    int id = rs.getInt("id_produto");
                    ProdutoDAO d = new ProdutoDAO();
                    Produto p = d.readById(id);

                    produto.add(p);

                }
            }
        }catch(SQLException e) {
            e.printStackTrace();
        }
        return produto;
    }
}
