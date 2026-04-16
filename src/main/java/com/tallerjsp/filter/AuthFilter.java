package com.tallerjsp.filter;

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

/**
 * Filtro de autenticación que protege todas las rutas de la aplicación.
 *
 * <p>Este filtro intercepta cada petición HTTP entrante y verifica si el
 * usuario tiene una sesión activa antes de permitir el acceso a rutas
 * protegidas. Si no hay sesión activa, redirige al usuario a la página
 * de login.</p>
 *
 * <p>En el patrón MVC, este filtro actúa como una capa transversal (cross-cutting
 * concern) que se ejecuta antes de que cualquier Servlet (controlador) procese
 * la petición. Esto centraliza la lógica de seguridad en un único lugar,
 * evitando duplicar la verificación de sesión en cada Servlet.</p>
 *
 * <p><strong>Rutas públicas</strong> (no requieren sesión activa):</p>
 * <ul>
 *   <li>{@code /tallerJSP/login} — formulario de inicio de sesión</li>
 *   <li>{@code /tallerJSP/registro} — formulario de registro de usuario</li>
 *   <li>Cualquier ruta que contenga {@code /css/} — recursos estáticos CSS</li>
 *   <li>Cualquier ruta que contenga {@code /api/mock/} — mockups IWS públicos</li>
 * </ul>
 *
 * <p><strong>Rutas protegidas</strong> (requieren {@code usuarioId} en sesión):</p>
 * <ul>
 *   <li>{@code /dashboard}, {@code /clientes}, {@code /cuentas},
 *       {@code /transacciones}, {@code /logout}</li>
 * </ul>
 *
 * @author tallerJSP
 * @version 1.0
 * @see jakarta.servlet.Filter
 * @see jakarta.servlet.annotation.WebFilter
 */
@WebFilter(urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    /**
     * Inicializa el filtro. En esta implementación no se requiere
     * configuración adicional.
     *
     * @param filterConfig configuración del filtro proporcionada por el contenedor
     * @throws ServletException si ocurre un error durante la inicialización
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No se requiere inicialización adicional para este filtro
    }

    /**
     * Intercepta cada petición HTTP y verifica si el usuario está autenticado
     * antes de permitir el acceso a rutas protegidas.
     *
     * <p>El flujo de decisión es el siguiente:</p>
     * <ol>
     *   <li>Obtener la URI de la petición.</li>
     *   <li>Si la ruta es pública → dejar pasar la petición sin verificación.</li>
     *   <li>Si la ruta es protegida → verificar que exista una sesión HTTP activa
     *       con el atributo {@code usuarioId} establecido.</li>
     *   <li>Si hay sesión activa → dejar pasar la petición al Servlet destino.</li>
     *   <li>Si NO hay sesión activa → redirigir al usuario a {@code /login}.</li>
     * </ol>
     *
     * <p>Se usa {@code getSession(false)} para obtener la sesión existente sin
     * crear una nueva. Si retorna {@code null}, significa que no hay sesión
     * activa y el usuario debe autenticarse.</p>
     *
     * @param request  la petición entrante; se castea a {@link HttpServletRequest}
     * @param response la respuesta saliente; se castea a {@link HttpServletResponse}
     * @param chain    la cadena de filtros; se invoca para continuar el procesamiento
     * @throws IOException      si ocurre un error de E/S durante el filtrado
     * @throws ServletException si ocurre un error del Servlet durante el filtrado
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Castear a tipos HTTP para acceder a URI, sesión y redirección
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Obtener la URI completa de la petición (ej: /tallerJSP/dashboard)
        String requestURI = httpRequest.getRequestURI();

        // Verificar si la ruta solicitada es pública (no requiere autenticación)
        if (esRutaPublica(requestURI)) {
            // Ruta pública: dejar pasar sin verificar sesión
            chain.doFilter(request, response);
            return;
        }

        // Ruta protegida: verificar si existe una sesión HTTP activa
        // getSession(false) retorna null si no hay sesión; NO crea una nueva sesión
        HttpSession session = httpRequest.getSession(false);

        if (session != null && session.getAttribute("usuarioId") != null) {
            // Sesión activa con usuarioId válido: permitir el acceso
            chain.doFilter(request, response);
        } else {
            // Sin sesión activa o sin usuarioId: redirigir al login
            // Se usa el contextPath para construir la URL correcta independientemente
            // del contexto de despliegue (ej: /tallerJSP/login)
            String contextPath = httpRequest.getContextPath();
            httpResponse.sendRedirect(contextPath + "/login");
        }
    }

    /**
     * Determina si una URI corresponde a una ruta pública que no requiere
     * autenticación.
     *
     * <p>Las rutas públicas son:</p>
     * <ul>
     *   <li>La ruta exacta de login: {@code /tallerJSP/login}</li>
     *   <li>La ruta exacta de registro: {@code /tallerJSP/registro}</li>
     *   <li>Cualquier ruta que contenga {@code /css/} (recursos estáticos)</li>
     *   <li>Cualquier ruta que contenga {@code /api/mock/} (mockups IWS)</li>
     * </ul>
     *
     * @param requestURI la URI de la petición HTTP
     * @return {@code true} si la ruta es pública; {@code false} si es protegida
     */
    private boolean esRutaPublica(String requestURI) {
        // Rutas exactas de autenticación
        if (requestURI.endsWith("/login") || requestURI.endsWith("/registro")) {
            return true;
        }

        // Recursos estáticos CSS (ej: /tallerJSP/css/styles.css)
        if (requestURI.contains("/css/")) {
            return true;
        }

        // Mockups de servicios IWS (ej: /tallerJSP/api/mock/saldo)
        if (requestURI.contains("/api/mock/")) {
            return true;
        }

        return false;
    }

    /**
     * Libera los recursos del filtro al destruirse. En esta implementación
     * no hay recursos que liberar.
     */
    @Override
    public void destroy() {
        // No hay recursos que liberar en este filtro
    }
}
