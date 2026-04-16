package com.tallerjsp.servlet;

import com.tallerjsp.dao.UsuarioDAO;
import com.tallerjsp.model.Usuario;
import com.tallerjsp.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet controlador para el módulo de registro de nuevos usuarios.
 *
 * <p>En el patrón MVC, este Servlet actúa como <strong>Controlador</strong>:
 * recibe la petición HTTP, valida los datos del formulario, delega la
 * persistencia al {@link UsuarioDAO} (Modelo) y redirige al usuario a la
 * vista correspondiente (JSP).</p>
 *
 * <p>Flujo de registro:</p>
 * <ol>
 *   <li>El usuario accede a {@code GET /registro} → se muestra el formulario.</li>
 *   <li>El usuario envía el formulario → {@code POST /registro}.</li>
 *   <li>El Servlet valida los campos y, si todo es correcto, crea el usuario
 *       con la contraseña hasheada y redirige a {@code /login?msg=registro_exitoso}.</li>
 *   <li>Si hay errores, redirige a {@code /registro?error=<codigo>} para que
 *       la JSP muestre el mensaje localizado correspondiente.</li>
 * </ol>
 *
 * <h2>Códigos de error</h2>
 * <ul>
 *   <li>{@code error_campos_vacios} — algún campo está vacío o solo contiene espacios</li>
 *   <li>{@code error_passwords_no_coinciden} — {@code password} y {@code confirmPassword} difieren</li>
 *   <li>{@code error_username_ocupado} — el username ya está registrado en la BD</li>
 *   <li>{@code error_interno} — error inesperado de base de datos</li>
 * </ul>
 *
 * @author tallerJSP
 * @version 1.0
 * @see UsuarioDAO
 * @see PasswordUtil
 * @see jakarta.servlet.annotation.WebServlet
 */
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    /** Logger de la clase para registrar errores internos. */
    private static final Logger LOGGER = Logger.getLogger(RegistroServlet.class.getName());

    /**
     * Maneja las peticiones {@code GET /registro}.
     *
     * <p>Hace forward a la vista {@code /WEB-INF/views/registro.jsp} para
     * mostrar el formulario de registro al usuario.</p>
     *
     * @param request  la petición HTTP entrante
     * @param response la respuesta HTTP saliente
     * @throws ServletException si ocurre un error al hacer el forward
     * @throws IOException      si ocurre un error de E/S
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Forward a la vista JSP del formulario de registro
        // RequestDispatcher delega el renderizado a la JSP (Vista en MVC)
        request.getRequestDispatcher("/WEB-INF/views/registro.jsp").forward(request, response);
    }

    /**
     * Maneja las peticiones {@code POST /registro} enviadas por el formulario de registro.
     *
     * <p>El flujo de validación es secuencial y falla rápido (fail-fast):</p>
     * <ol>
     *   <li>Leer parámetros del formulario: {@code username}, {@code password},
     *       {@code confirmPassword}.</li>
     *   <li>Validar que ningún campo esté vacío ni compuesto solo de espacios.</li>
     *   <li>Validar que {@code password} y {@code confirmPassword} sean iguales.</li>
     *   <li>Verificar que el username no esté ya registrado en la base de datos.</li>
     *   <li>Crear el objeto {@link Usuario} con el hash SHA-256 de la contraseña.</li>
     *   <li>Persistir el usuario mediante {@link UsuarioDAO#save(Usuario)}.</li>
     *   <li>Redirigir a {@code /login?msg=registro_exitoso}.</li>
     * </ol>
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
        // request.getParameter() retorna null si el parámetro no existe,
        // o la cadena vacía "" si el campo fue enviado vacío.
        String username        = request.getParameter("username");
        String password        = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Obtener el contextPath para construir URLs de redirección correctas
        // independientemente del contexto de despliegue (ej: /tallerJSP)
        String contextPath = request.getContextPath();

        try {
            // --- 2. Validar campos no vacíos ni solo espacios ---
            // String.isBlank() (Java 11+) retorna true si la cadena está vacía
            // o contiene solo caracteres de espacio en blanco (espacios, tabs, etc.)
            if (username == null || username.isBlank()
                    || password == null || password.isBlank()
                    || confirmPassword == null || confirmPassword.isBlank()) {
                response.sendRedirect(contextPath + "/registro?error=error_campos_vacios");
                return;
            }

            // --- 3. Validar que las contraseñas coincidan ---
            if (!password.equals(confirmPassword)) {
                response.sendRedirect(contextPath + "/registro?error=error_passwords_no_coinciden");
                return;
            }

            // --- 4. Verificar disponibilidad del username ---
            // UsuarioDAO encapsula el acceso a la BD (capa Modelo en MVC)
            UsuarioDAO usuarioDAO = new UsuarioDAO(getServletContext());
            if (usuarioDAO.existsByUsername(username)) {
                response.sendRedirect(contextPath + "/registro?error=error_username_ocupado");
                return;
            }

            // --- 5. Crear el objeto Usuario con contraseña hasheada ---
            // NUNCA se almacena la contraseña en texto plano.
            // PasswordUtil.hashPassword() aplica SHA-256 y retorna 64 chars hex.
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setUsername(username);
            nuevoUsuario.setPasswordHash(PasswordUtil.hashPassword(password));
            nuevoUsuario.setRol("USER");
            nuevoUsuario.setClienteId(null); // Sin cliente asociado al registrarse

            // --- 6. Persistir el usuario en la base de datos ---
            usuarioDAO.save(nuevoUsuario);

            // --- 7. Redirigir al login con mensaje de éxito ---
            // Se usa redirect (PRG pattern: Post/Redirect/Get) para evitar
            // que el navegador reenvíe el formulario al recargar la página.
            response.sendRedirect(contextPath + "/login?msg=registro_exitoso");

        } catch (SQLException e) {
            // --- 8. Capturar errores de base de datos ---
            // Se registra el error técnico en el log del servidor (no se expone al usuario)
            // y se redirige con un código de error genérico para no revelar detalles internos.
            LOGGER.log(Level.SEVERE, "Error de base de datos durante el registro del usuario: " + username, e);
            response.sendRedirect(contextPath + "/registro?error=error_interno");
        }
    }
}
