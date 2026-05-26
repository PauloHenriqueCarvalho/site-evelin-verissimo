/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model.dao;

import conexao.Conexao;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.ProdutoImagem;

/**
 *
 * @author paulo
 */
public class ProdutoImagemDAO {
    public boolean verificarImagem(int idProduto) {
        boolean retorno = false;
        String query = "SELECT * FROM produto_imagem WHERE id_produto = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, idProduto);
            try (ResultSet rs = stmt.executeQuery()) {
                while(rs.next()){
                    if(rs.getBoolean("imagemPadrao"))retorno = true;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
        return retorno;
    }
    
    public Blob imagemPadrao(int idProduto) {
        Blob retorno = null;
        String query = "SELECT * FROM produto_imagem WHERE id_produto = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, idProduto);
            try (ResultSet rs = stmt.executeQuery()) {
                while(rs.next()){
                    if(rs.getBoolean("imagemPadrao"))retorno = rs.getBlob("imagem");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
           
        }
        return retorno;
    }
    
    public boolean inserirImagem(ProdutoImagem p) {
        boolean imagemPadrao = false;
        if(verificarImagem(p.getProduto().getIdProduto())) imagemPadrao = false;
        else imagemPadrao = true;
        
        String query = "INSERT INTO produto_imagem (id_produto, imagemPadrao, imagem) values (?, ?, ?)";
        try (Connection con = Conexao.getConn();
                PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, p.getProduto().getIdProduto());
            ps.setBoolean(2, imagemPadrao);
            ps.setBytes(3, p.getImagemBytes());
            
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
        
    }
    
    public List<ProdutoImagem> listarImagem(int idProdutoImagem) {
        List<ProdutoImagem> imagens = new ArrayList<>();
        String query = "SELECT *  FROM produto_imagem WHERE id_produto = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, idProdutoImagem);
            try (ResultSet rs = stmt.executeQuery()) {
                while(rs.next()){
                    ProdutoImagem p = new ProdutoImagem();
                    p.setImagemPadrao(rs.getBoolean("imagemPadrao"));
                    Blob imagemBlob = rs.getBlob("imagem");
                    if (imagemBlob != null) {
                        byte[] imagemBytes = imagemBlob.getBytes(1, (int) imagemBlob.length());
                        p.setImagemBytes(imagemBytes);
                    }
                    imagens.add(p);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            
        }
        return imagens;
    }
    
    

    public boolean removerImagem(int idProdutoImagem) {
        String query = "DELETE FROM produto_imagem WHERE id_produto_imagem = ?";
        try (Connection con = Conexao.getConn();
                PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, idProdutoImagem);
            int rowsAffected = stmt.executeUpdate();

            return rowsAffected > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
