/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import security.UserSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.bean.Usuario;
import model.dao.UsuarioDAO;

/**
 *
 * @author Senai
 */
public class LoginController extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nextPage = "/WEB-INF/jsp/login2.jsp";

        if (UserSession.getCurrentUserId() != 0) {
            UsuarioDAO u = new UsuarioDAO();
            List<Usuario> usuarios = u.getUsuarioById(UserSession.getCurrentUserId());
            request.setAttribute("usuario", usuarios);
        }

        RequestDispatcher dispatcher = getServletContext().getRequestDispatcher(nextPage);
        dispatcher.forward(request, response);

    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String url = request.getServletPath();

        if (url.equals("/logar")) {
            Usuario user = new Usuario();
            UsuarioDAO valida = new UsuarioDAO();
            String nextPage = "/WEB-INF/jsp/login2.jsp";
            user.setEmail(request.getParameter("email"));
            user.setSenha(request.getParameter("senha"));
            try {
                Usuario usuarioAutenticado = valida.autenticar(user);

                if (usuarioAutenticado != null) {
                    UserSession.login(request, usuarioAutenticado);
                    int acesso = UserSession.getAccessLevel(request);
                    if (acesso == 1) {
                        response.sendRedirect(request.getContextPath() + "/inicioAdministrador");
                        return;
                    } else if (acesso == 3) {
                        response.sendRedirect(request.getContextPath() + "/inicio");
                        return;
                    }

                } else {
                    request.setAttribute("errorMensagem", "UsuÃ¡rio ou senha invÃ¡lidos");
                    RequestDispatcher d = getServletContext().getRequestDispatcher(nextPage);
                    d.forward(request, response);
                }
            } catch (Exception e) {
                request.setAttribute("errorMensagem", "Erro ao autenticar usuÃ¡rio");
                RequestDispatcher d = getServletContext().getRequestDispatcher(nextPage);
                d.forward(request, response);
            }

        } else {
            processRequest(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
