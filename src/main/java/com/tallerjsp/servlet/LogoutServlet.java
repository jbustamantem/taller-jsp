package com.tallerjsp.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet controlador para el cierre de sesión (logout).
 *
 * <p>En el patrón MVC, este Servlet actúa como <strong>Controlador</strong>
 * para la acción de logout: invalida la sesión HTTP activa y redirige al
 * usuario a la página de login.</p>
 *
 * <p>Flujo de logout:</p>
 * <ol>
 *   <li>El usuario accede a {@code GET /logout} (desde un enlace en el dashboard).</li>
 *   <li>El Servlet obtiene la sesión actual sin crear una nueva
 *       ({@code getSession(false)}).</li>
 *   <li>Si existe sesión activa: la invalida con {@link HttpSession#invalidate()},
 *       eliminando todos los atributos almacenados ({@code usuarioId}, {@code username}).</li>
 *   <li>Redirige al usuario a {@code /login}.</li>
 * </ol>
 *
 * <h2>Seguridad</h2>
 * <p>Se usa {@code getSession(false)} en lugar de {@code getSession(true)} para
 * evitar crear una sesión nueva innecesariamente cuando no existe ninguna activa.
 * Esto es importante para prevenir la creación de sesiones vacías que consuman
 * recursos del servidor.</p>
 *
 * @author tallerJSP
 * @version 1.0
 * @see LoginServlet
 * @see jakarta.servlet.annotation.WebServlet
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    /**
     * Maneja las peticiones {@code GET /logout}.
     *
     * <p>Invalida la sesión HTTP activa (si existe) y redirige al usuario
     * a la página de login. Si no hay sesión activa, simplemente redirige
     * a login sin intentar invalidar nada.</p>
     *
     * @param request  la petición HTTP entrante
     * @param response la respuesta HTTP saliente
     * @throws ServletException si ocurre un error del Servlet
     * @throws IOException      si ocurre un error de E/S al redirigir
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // getSession(false) retorna la sesión existente o null si no hay ninguna.
        // NO crea una nueva sesión (a diferencia de getSession() o getSession(true)).
        // Esto es importante: si el usuario ya cerró sesión o la sesión expiró,
        // no queremos crear una sesión vacía solo para invalidarla.
        HttpSession session = request.getSession(false);

        if (session != null) {
            // Invalidar la sesión: elimina todos los atributos almacenados
            // (usuarioId, username, etc.) y libera los recursos del servidor.
            // Después de invalidar, cualquier referencia a esta sesión lanzará
            // IllegalStateException si se intenta usar.
            session.invalidate();
        }
        // Si session == null, no hay sesión activa que invalidar.
        // En ambos casos, redirigimos al login.

        // Redirigir al login usando el contextPath para compatibilidad
        // con cualquier contexto de despliegue (ej: /tallerJSP/login)
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
