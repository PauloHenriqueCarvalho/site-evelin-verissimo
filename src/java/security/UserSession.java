package security;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import model.bean.Usuario;

public final class UserSession {

    private static final String USER_ID_ATTRIBUTE = "usuarioId";
    private static final String ACCESS_LEVEL_ATTRIBUTE = "usuarioAcesso";
    private static final ThreadLocal<HttpServletRequest> CURRENT_REQUEST = new ThreadLocal<>();

    private UserSession() {
    }

    public static void bind(HttpServletRequest request) {
        CURRENT_REQUEST.set(request);
    }

    public static void clear() {
        CURRENT_REQUEST.remove();
    }

    public static void login(HttpServletRequest request, Usuario usuario) {
        HttpSession session = request.getSession(true);
        session.setAttribute(USER_ID_ATTRIBUTE, usuario.getIdUsuario());
        session.setAttribute(ACCESS_LEVEL_ATTRIBUTE, toAccessLevel(usuario.getAcesso()));
    }

    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(USER_ID_ATTRIBUTE);
            session.removeAttribute(ACCESS_LEVEL_ATTRIBUTE);
            session.invalidate();
        }
    }

    public static int getCurrentUserId() {
        HttpServletRequest request = CURRENT_REQUEST.get();
        if (request == null) {
            return 0;
        }
        return getUserId(request);
    }

    public static int getCurrentAccessLevel() {
        HttpServletRequest request = CURRENT_REQUEST.get();
        if (request == null) {
            return 0;
        }
        return getAccessLevel(request);
    }

    public static int getUserId(HttpServletRequest request) {
        return getIntSessionAttribute(request, USER_ID_ATTRIBUTE);
    }

    public static int getAccessLevel(HttpServletRequest request) {
        return getIntSessionAttribute(request, ACCESS_LEVEL_ATTRIBUTE);
    }

    public static boolean isAuthenticated(HttpServletRequest request) {
        return getUserId(request) != 0;
    }

    public static int toAccessLevel(String acesso) {
        if ("administrador".equals(acesso)) {
            return 1;
        }
        if ("funcionario".equals(acesso)) {
            return 2;
        }
        if ("cliente".equals(acesso)) {
            return 3;
        }
        return 0;
    }

    private static int getIntSessionAttribute(HttpServletRequest request, String attributeName) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return 0;
        }

        Object value = session.getAttribute(attributeName);
        return value instanceof Integer ? (Integer) value : 0;
    }
}
