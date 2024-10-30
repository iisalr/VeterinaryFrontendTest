package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebFilter(filterName = "SessionFilter", urlPatterns = {"*.xhtml"})
public class SessionFilter implements Filter {
    private static final Logger logger = Logger.getLogger(SessionFilter.class.getName());
    private static final String[] PUBLIC_PAGES = {
        "/login.xhtml",
        "/register.xhtml",
        "/javax.faces.resource",
        "/resources/",
        "/demo/",
        "/images/"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        String requestUrl = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();

        // Mejorar la detección de recursos
        boolean isResourceRequest = requestUrl.contains("/resources/") || 
                                  requestUrl.contains("/demo/") ||
                                  requestUrl.contains("/images/") ||
                                  requestUrl.contains("javax.faces.resource");

        if (isResourceRequest) {
            chain.doFilter(request, response);
            return;
        }

        boolean isPublicPage = false;
        for (String publicPage : PUBLIC_PAGES) {
            if (requestUrl.startsWith(contextPath + publicPage)) {
                isPublicPage = true;
                break;
            }
        }

        if (isPublicPage) {
            chain.doFilter(request, response);
            return;
        }

        boolean isSessionValid = (session != null &&
                                session.getAttribute("userLogged") != null &&
                                session.getAttribute("authToken") != null);

        if (!isSessionValid) {
            try {
                logger.log(Level.INFO, "Sesión inválida o expirada. Redirigiendo a login...");
                String headerAccept = httpRequest.getHeader("Accept");
                String headerFaces = httpRequest.getHeader("Faces-Request");
                boolean isAjaxRequest = (headerAccept != null && headerAccept.contains("application/json")) ||
                                      (headerFaces != null && headerFaces.contains("partial/ajax"));

                if (isAjaxRequest) {
                    httpResponse.setContentType("text/xml");
                    httpResponse.setCharacterEncoding("UTF-8");
                    httpResponse.getWriter().println("<?xml version='1.0' encoding='UTF-8'?>"
                            + "<partial-response><redirect url='" + 
                            contextPath + "/login.xhtml?faces-redirect=true&amp;expired=true'/></partial-response>");
                } else {
                    httpResponse.sendRedirect(contextPath + "/login.xhtml?faces-redirect=true&expired=true");
                }
                return;
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error al redireccionar a login", e);
            }
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}