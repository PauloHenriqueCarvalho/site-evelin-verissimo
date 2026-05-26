package security;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;

public class SecurityFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        if (response instanceof HttpServletResponse) {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            httpResponse.setHeader("X-Content-Type-Options", "nosniff");
            httpResponse.setHeader("X-Frame-Options", "SAMEORIGIN");
            httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
            httpResponse.setHeader("Content-Security-Policy",
                    "default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; script-src 'self' 'unsafe-inline'");
        }

        if (request instanceof HttpServletRequest) {
            HttpServletRequest httpRequest = new SanitizedRequest((HttpServletRequest) request);
            UserSession.bind(httpRequest);
            try {
                chain.doFilter(httpRequest, response);
            } finally {
                UserSession.clear();
            }
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }

    private static class SanitizedRequest extends HttpServletRequestWrapper {

        private static final String[] RAW_PARAMETER_NAMES = {"senha", "confirmarSenha"};
        private final Map<String, String[]> sanitizedParameters;

        SanitizedRequest(HttpServletRequest request) {
            super(request);
            this.sanitizedParameters = sanitize(request.getParameterMap());
        }

        @Override
        public String getParameter(String name) {
            String[] values = getParameterValues(name);
            return values == null || values.length == 0 ? null : values[0];
        }

        @Override
        public String[] getParameterValues(String name) {
            return sanitizedParameters.get(name);
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            return sanitizedParameters;
        }

        private Map<String, String[]> sanitize(Map<String, String[]> parameterMap) {
            Map<String, String[]> result = new HashMap<>();
            for (Map.Entry<String, String[]> entry : parameterMap.entrySet()) {
                String name = entry.getKey();
                String[] values = entry.getValue();
                String[] sanitizedValues = new String[values.length];

                for (int i = 0; i < values.length; i++) {
                    sanitizedValues[i] = shouldKeepRaw(name) ? values[i] : escapeHtml(values[i]);
                }

                result.put(name, sanitizedValues);
            }
            return result;
        }

        private boolean shouldKeepRaw(String name) {
            for (String rawName : RAW_PARAMETER_NAMES) {
                if (rawName.equalsIgnoreCase(name)) {
                    return true;
                }
            }
            return false;
        }

        private String escapeHtml(String value) {
            if (value == null) {
                return null;
            }
            return value
                    .replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
        }
    }
}
