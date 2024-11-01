/*package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebFilter(filterName = "SessionFilter", urlPatterns = {"/*"})
public class SessionFilter implements Filter {
    
    private static final Logger logger = Logger.getLogger(SessionFilter.class.getName());
    
    private static final List<String> PAGINAS_PUBLICAS = Arrays.asList(
        "/login.xhtml",
        "/passwordRestoreConfirm.xhtml",
        "/passwordRestoreMailInput.xhtml",
        "/register.xhtml"
    );
    
    private static final List<String> RECURSOS_PUBLICOS = Arrays.asList(
        "/resources/",
        "/javax.faces.resource/",
        "/demo/",
        "/images/",
        "/css/",
        "/js/"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String contextPath = httpRequest.getContextPath();
        String requestURI = httpRequest.getRequestURI();
        String uriSinContexto = requestURI.substring(contextPath.length());
        
        // Logging para depuración
        logger.log(Level.INFO, "URI solicitada: {0}", uriSinContexto);
        
        // Permitir recursos públicos
        if (isRecursoPublico(uriSinContexto)) {
            logger.log(Level.INFO, "Accediendo a recurso público: {0}", uriSinContexto);
            chain.doFilter(request, response);
            return;
        }
        
        // Permitir páginas públicas
        if (isPaginaPublica(uriSinContexto)) {
            logger.log(Level.INFO, "Accediendo a página pública: {0}", uriSinContexto);
            chain.doFilter(request, response);
            return;
        }

        // Verificar sesión para páginas protegidas
        HttpSession session = httpRequest.getSession(false);
        if (isValidSession(session)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Manejar sesión inválida
        handleInvalidSession(httpRequest, httpResponse, contextPath);
    }
    
    private boolean isRecursoPublico(String uri) {
        return RECURSOS_PUBLICOS.stream()
                .anyMatch(uri::startsWith);
    }
    
    private boolean isPaginaPublica(String uri) {
        return PAGINAS_PUBLICAS.stream()
                .anyMatch(uri::equals);
    }
    
    private boolean isValidSession(HttpSession session) {
        if (session == null) {
            logger.log(Level.INFO, "Sesión nula");
            return false;
        }
        
        boolean hasUser = session.getAttribute("userLogged") != null;
        boolean hasToken = session.getAttribute("authToken") != null;
        
        logger.log(Level.INFO, "Estado de sesión - Usuario: {0}, Token: {1}", 
                  new Object[]{hasUser, hasToken});
        
        return hasUser && hasToken;
    }
    
    private void handleInvalidSession(HttpServletRequest request, HttpServletResponse response, String contextPath) 
            throws IOException {
        logger.log(Level.INFO, "Manejando sesión inválida");
        
        String redirectURL = contextPath + "/login.xhtml?faces-redirect=true&expired=true";
        
        if (isAjaxRequest(request)) {
            sendAjaxRedirect(response, redirectURL);
        } else {
            response.sendRedirect(redirectURL);
        }
    }
    
    private boolean isAjaxRequest(HttpServletRequest request) {
        String headerAccept = request.getHeader("Accept");
        String headerFaces = request.getHeader("Faces-Request");
        
        return (headerAccept != null && headerAccept.contains("application/json")) ||
               (headerFaces != null && headerFaces.contains("partial/ajax"));
    }
    
    private void sendAjaxRedirect(HttpServletResponse response, String redirectURL) 
            throws IOException {
        response.setContentType("text/xml");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().println(
            "<?xml version='1.0' encoding='UTF-8'?>" +
            "<partial-response><redirect url='" + redirectURL + "'/></partial-response>"
        );
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Inicialización si es necesaria
    }

    @Override
    public void destroy() {
        // Limpieza si es necesaria
    }
}*/

package filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebFilter(filterName = "SessionFilter", urlPatterns = {"*.xhtml"})
public class SessionFilter implements Filter {
    
    private static final Logger logger = Logger.getLogger(SessionFilter.class.getName());
    
    private static final List<String> PAGINAS_PUBLICAS = Arrays.asList(
        "/login.xhtml",
        "/passwordRestoreConfirm.xhtml",
        "/passwordRestoreMailInput.xhtml",
        "/register.xhtml",
        "/resources/",
        "/javax.faces.resource/",
        "/demo/",
        "/images/"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        try {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            
            String contextPath = httpRequest.getContextPath();
            String requestURI = httpRequest.getRequestURI();
            String uriSinContexto = requestURI.substring(contextPath.length());
            
            logger.log(Level.INFO, "Procesando URI: {0}", uriSinContexto);
            
            // Permitir recursos y páginas públicas
            if (isPaginaPublica(uriSinContexto)) {
                logger.log(Level.INFO, "Acceso permitido a página pública: {0}", uriSinContexto);
                chain.doFilter(request, response);
                return;
            }

            // Verificar sesión
            HttpSession session = httpRequest.getSession(false);
            if (session != null && session.getAttribute("userLogged") != null) {
                logger.log(Level.INFO, "Sesión válida, permitiendo acceso a: {0}", uriSinContexto);
                chain.doFilter(request, response);
                return;
            }

            // Si no hay sesión y no es página pública, redirigir al login
            logger.log(Level.INFO, "Sesión inválida, redirigiendo a login");
            String loginURL = contextPath + "/login.xhtml";
            
            if (isAjaxRequest(httpRequest)) {
                httpResponse.setContentType("text/xml");
                httpResponse.setCharacterEncoding("UTF-8");
                httpResponse.getWriter().println(
                    "<?xml version='1.0' encoding='UTF-8'?>" +
                    "<partial-response><redirect url='" + loginURL + "'/></partial-response>"
                );
            } else {
                httpResponse.sendRedirect(loginURL);
            }
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error en el filtro de sesión", e);
            throw new ServletException(e);
        }
    }
    
    private boolean isPaginaPublica(String uri) {
        return PAGINAS_PUBLICAS.stream()
                .anyMatch(uri::startsWith);
    }
    
    private boolean isAjaxRequest(HttpServletRequest request) {
        String headerAccept = request.getHeader("Accept");
        String headerFaces = request.getHeader("Faces-Request");
        return (headerAccept != null && headerAccept.contains("application/json")) ||
               (headerFaces != null && headerFaces.contains("partial/ajax"));
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void destroy() {
    }
}