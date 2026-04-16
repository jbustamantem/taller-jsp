package com.tallerjsp.servlet;

import com.tallerjsp.dao.ClienteDAO;
import com.tallerjsp.dao.CuentaDAO;
import com.tallerjsp.dao.TransaccionDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet controlador para el panel de control (dashboard) del sistema bancario.
 *
 * <p>En el patrón MVC, este Servlet actúa como <strong>Controlador</strong>:
 * consulta los conteos de entidades en la capa de datos (Modelo) y los pone
 * a disposición de la vista JSP mediante atributos del {@code HttpServletRequest}.</p>
 *
 * <p>Flujo de la petición {@code GET /dashboard}:</p>
 * <ol>
 *   <li>El {@code AuthFilter} verifica que exista una sesión activa.</li>
 *   <li>{@code DashboardServlet.doGet()} consulta los conteos de clientes,
 *       cuentas y transacciones mediante sus respectivos DAOs.</li>
 *   <li>Los conteos se almacenan como atributos del {@code request}.</li>
 *   <li>Se hace forward a {@code /WEB-INF/views/dashboard.jsp} para renderizar
 *       el HTML con los datos.</li>
 * </ol>
 *
 * <h2>Atributos de request establecidos</h2>
 * <ul>
 *   <li>{@code clienteCount} — número total de clientes registrados</li>
 *   <li>{@code cuentaCount} — número total de cuentas registradas</li>
 *   <li>{@code transaccionCount} — número total de transacciones registradas</li>
 * </ul>
 *
 * <h2>Atributos de sesión utilizados</h2>
 * <ul>
 *   <li>{@code username} — nombre del usuario autenticado (establecido por
 *       {@link LoginServlet} al iniciar sesión)</li>
 * </ul>
 *
 * @author tallerJSP
 * @version 1.0
 * @see ClienteDAO
 * @see CuentaDAO
 * @see TransaccionDAO
 * @see LoginServlet
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    /** Logger de la clase para registrar errores internos. */
    private static final Logger LOGGER = Logger.getLogger(DashboardServlet.class.getName());

    /**
     * Maneja las peticiones {@code GET /dashboard}.
     *
     * <p>Consulta los conteos de las tres entidades principales del sistema
     * (clientes, cuentas y transacciones) y hace forward a la vista del
     * dashboard con esos datos disponibles en el {@code requestScope}.</p>
     *
     * <p>Si ocurre un {@link SQLException} durante la consulta, se registra
     * el error en el log del servidor y se establece un mensaje de error en
     * el {@code request} antes de hacer forward a la vista, para que el
     * usuario reciba retroalimentación sin ver detalles técnicos.</p>
     *
     * @param request  la petición HTTP entrante; se le añaden los atributos
     *                 {@code clienteCount}, {@code cuentaCount} y
     *                 {@code transaccionCount}
     * @param response la respuesta HTTP saliente
     * @throws ServletException si ocurre un error al hacer el forward a la JSP
     * @throws IOException      si ocurre un error de E/S durante el forward
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- 1. Obtener el username de la sesión activa ---
        // La sesión fue creada por LoginServlet al autenticar al usuario.
        // sessionScope.username está disponible en la JSP mediante EL,
        // pero también lo leemos aquí si necesitamos usarlo en el Servlet.
        HttpSession session = request.getSession(false);
        String username = (session != null) ? (String) session.getAttribute("username") : null;

        try {
            // --- 2. Consultar conteos mediante los DAOs ---
            // Cada DAO recibe el ServletContext para obtener el DataSource
            // inicializado por DatabaseConfig al arrancar la aplicación.
            ClienteDAO clienteDAO = new ClienteDAO(getServletContext());
            CuentaDAO cuentaDAO = new CuentaDAO(getServletContext());
            TransaccionDAO transaccionDAO = new TransaccionDAO(getServletContext());

            int clienteCount = clienteDAO.count();
            int cuentaCount = cuentaDAO.count();
            int transaccionCount = transaccionDAO.count();

            // --- 3. Establecer atributos en el request ---
            // request.setAttribute() pone los datos en el requestScope,
            // accesibles desde la JSP mediante ${requestScope.clienteCount}
            // o simplemente ${clienteCount} (EL busca en todos los ámbitos).
            request.setAttribute("clienteCount", clienteCount);
            request.setAttribute("cuentaCount", cuentaCount);
            request.setAttribute("transaccionCount", transaccionCount);

        } catch (SQLException e) {
            // Registrar el error técnico en el log del servidor
            LOGGER.log(Level.SEVERE, "Error de base de datos al cargar el dashboard para usuario: " + username, e);
            // Comunicar el error a la vista sin exponer detalles técnicos
            request.setAttribute("errorMessage", "No se pudieron cargar los datos del panel. Por favor, intente nuevamente.");
        }

        // --- 4. Forward a la vista JSP ---
        // RequestDispatcher.forward() transfiere el control a la JSP,
        // que renderizará el HTML usando los atributos del request.
        // A diferencia de sendRedirect(), forward() mantiene los atributos
        // del request y no genera una nueva petición HTTP.
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
