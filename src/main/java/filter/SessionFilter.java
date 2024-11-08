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
        "/catalog.xhtml",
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