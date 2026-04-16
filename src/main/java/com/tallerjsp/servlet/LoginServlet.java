package com.tallerjsp.servlet;

import com.tallerjsp.dao.UsuarioDAO;
import com.tallerjsp.model.Usuario;
import com.tallerjsp.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet controlador para el módulo de autenticación (login).
 *
 * <p>En el patrón MVC, este Servlet actúa como <strong>Controlador</strong>:
 * recibe las credenciales del usuario, delega la verificación al
 * {@link UsuarioDAO} (Modelo) y gestiona la sesión HTTP antes de redirigir
 * a la vista correspondiente.</p>
 *
 * <p>Flujo de autenticación:</p>
 * <ol>
 *   <li>El usuario accede a {@code GET /login} → se muestra el formulario.</li>
 *   <li>El usuario envía credenciales → {@code POST /login}.</li>
 *   <li>El Servlet busca el usuario por username en la BD.</li>
 *   <li>Compara el hash SHA-256 de la contraseña ingresada con el hash almacenado.</li>
 *   <li>Si coinciden: crea sesión HTTP y redirige a {@code /dashboard}.</li>
 *   <li>Si no coinciden: redirige a {@code /login?error=credenciales_invalidas}.</li>
 * </ol>
 *
 * <h2>Seguridad</h2>
 * <p>El mensaje de error es siempre genérico ({@code credenciales_invalidas}) sin
 * indicar si el username no existe o si la contraseña es incorrecta. Esto previene
 * ataques de enumeración de usuarios (user enumeration attacks).</p>
 *
 * @author tallerJSP
 * @version 1.0
 * @see UsuarioDAO
 * @see PasswordUtil
 * @see LogoutServlet
 * @see jakarta.servlet.annotation.WebServlet
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    /** Logger de la clase para registrar errores internos. */
    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());

    /**
     * Maneja las peticiones {@code GET /login}.
     *
     * <p>Hace forward a la vista {@code /WEB-INF/views/login.jsp} para
     * mostrar el formulario de inicio de sesión.</p>
     *
     * @param request  la petición HTTP entrante
     * @param response la respuesta HTTP saliente
     * @throws ServletException si ocurre un error al hacer el forward
     * @throws IOException      si ocurre un error de E/S
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Forward a la vista JSP del formulario de login
        // RequestDispatcher delega el renderizado a la JSP (Vista en MVC)
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    /**
     * Maneja las peticiones {@code POST /login} enviadas por el formulario de login.
     *
     * <p>El proceso de autenticación sigue estos pasos:</p>
     * <ol>
     *   <li>Leer parámetros {@code username} y {@code password} del formulario.</li>
     *   <li>Buscar el usuario en la BD mediante {@link UsuarioDAO#findByUsername(String)}.
     *       Si no existe → redirect con error genérico.</li>
     *   <li>Comparar {@code hash(password_ingresado)} con {@code usuario.getPasswordHash()}.
     *       Si no coinciden → redirect con error genérico.</li>
     *   <li>Si las credenciales son válidas: crear sesión HTTP con
     *       {@code request.getSession(true)} y almacenar {@code usuarioId} y
     *       {@code username} como atributos de sesión.</li>
     *   <li>Redirigir al dashboard.</li>
     * </ol>
     *
     * <p><strong>Nota de seguridad:</strong> El mismo código de error
     * {@code credenciales_invalidas} se usa tanto para username inexistente como
     * para contraseña incorrecta, evitando revelar cuál de los dos falló.</p>
     *
     * @param request  la petición HTTP con los parámetros del formulario
     * @param response la respuesta HTTP para redirigir al usuario
     * @throws ServletException si ocurre un error del Servlet
     * @throws IOException      si ocurre un error de E/S al redirigir
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- 1. Leer parámetros del formulario ---
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Obtener el contextPath para construir URLs de redirección correctas
        String contextPath = request.getContextPath();

        try {
            // --- 2. Buscar el usuario por username en la base de datos ---
            // UsuarioDAO encapsula el acceso a la BD (capa Modelo en MVC)
            UsuarioDAO usuarioDAO = new UsuarioDAO(getServletContext());
            Optional<Usuario> usuarioOpt = usuarioDAO.findByUsername(username);

            // Si el username no existe → error genérico (no revelar que el username no existe)
            if (usuarioOpt.isEmpty()) {
                response.sendRedirect(contextPath + "/login?error=credenciales_invalidas");
                return;
            }

            Usuario usuario = usuarioOpt.get();

            // --- 3. Verificar la contraseña comparando hashes SHA-256 ---
            // Se hashea la contraseña ingresada y se compara con el hash almacenado.
            // NUNCA se compara la contraseña en texto plano con el hash almacenado.
            String hashIngresado = PasswordUtil.hashPassword(password);
            if (!hashIngresado.equals(usuario.getPasswordHash())) {
                // Contraseña incorrecta → mismo error genérico que username inexistente
                response.sendRedirect(contextPath + "/login?error=credenciales_invalidas");
                return;
            }

            // --- 4. Credenciales válidas: crear sesión HTTP ---
            // getSession(true) crea una nueva sesión si no existe, o retorna la existente.
            // Se almacenan los atributos de sesión que usarán los Servlets protegidos
            // y las JSPs para mostrar información del usuario autenticado.
            HttpSession session = request.getSession(true);
            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("username", usuario.getUsername());

            // --- 5. Redirigir al dashboard ---
            // PRG pattern: Post/Redirect/Get evita reenvío del formulario al recargar.
            response.sendRedirect(contextPath + "/dashboard");

        } catch (SQLException e) {
            // Registrar el error técnico en el log del servidor (no exponer al usuario)
            LOGGER.log(Level.SEVERE, "Error de base de datos durante el login del usuario: " + username, e);
            response.sendRedirect(contextPath + "/login?error=error_interno");
        }
    }
}
