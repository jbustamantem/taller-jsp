package com.tallerjsp.servlet;

import com.tallerjsp.dao.ClienteDAO;
import com.tallerjsp.model.Cliente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet controlador para la gestión de clientes bancarios.
 *
 * <p>En el patrón MVC, este Servlet actúa como <strong>Controlador</strong>:
 * recibe las peticiones HTTP, delega las operaciones de datos al
 * {@link ClienteDAO} (Modelo) y redirige o hace forward a las vistas JSP.</p>
 *
 * <p>Implementa el patrón <strong>PRG (Post/Redirect/Get)</strong> en el
 * método {@code doPost()} para evitar el reenvío del formulario al recargar
 * la página después de una operación de creación.</p>
 *
 * <h2>Flujos soportados</h2>
 * <ul>
 *   <li>{@code GET /clientes} — Lista todos los clientes y hace forward a
 *       {@code clientes/lista.jsp}</li>
 *   <li>{@code POST /clientes} — Crea un nuevo cliente y redirige a
 *       {@code /clientes} (patrón PRG)</li>
 * </ul>
 *
 * <h2>Atributos de request establecidos (GET)</h2>
 * <ul>
 *   <li>{@code clientes} — {@code List<Cliente>} con todos los clientes</li>
 * </ul>
 *
 * <h2>Parámetros de formulario esperados (POST)</h2>
 * <ul>
 *   <li>{@code nombre} — nombre del cliente</li>
 *   <li>{@code apellido} — apellido del cliente</li>
 *   <li>{@code documento} — número de documento de identidad</li>
 *   <li>{@code email} — correo electrónico del cliente</li>
 * </ul>
 *
 * @author tallerJSP
 * @version 1.0
 * @see ClienteDAO
 * @see Cliente
 */
@WebServlet("/clientes")
public class ClienteServlet extends HttpServlet {

    /** Logger de la clase para registrar errores internos. */
    private static final Logger LOGGER = Logger.getLogger(ClienteServlet.class.getName());

    /**
     * Maneja las peticiones {@code GET /clientes}.
     *
     * <p>Obtiene la lista completa de clientes desde la base de datos mediante
     * {@link ClienteDAO#findAll()} y la pone a disposición de la vista JSP
     * como atributo del {@code request}. Luego hace forward a
     * {@code /WEB-INF/views/clientes/lista.jsp}.</p>
     *
     * <p>Si ocurre un {@link SQLException}, se registra el error y se hace
     * forward a la vista con un mensaje de error en el {@code request}.</p>
     *
     * @param request  la petición HTTP entrante
     * @param response la respuesta HTTP saliente
     * @throws ServletException si ocurre un error al hacer el forward
     * @throws IOException      si ocurre un error de E/S
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Consultar todos los clientes mediante el DAO
            ClienteDAO clienteDAO = new ClienteDAO(getServletContext());
            List<Cliente> clientes = clienteDAO.findAll();

            // Establecer la lista como atributo del request para que la JSP la use
            // La JSP accede a este atributo mediante ${requestScope.clientes}
            request.setAttribute("clientes", clientes);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error de base de datos al listar clientes", e);
            request.setAttribute("errorMessage", "No se pudo cargar la lista de clientes.");
        }

        // Forward a la vista de lista de clientes
        request.getRequestDispatcher("/WEB-INF/views/clientes/lista.jsp").forward(request, response);
    }

    /**
     * Maneja las peticiones {@code POST /clientes} enviadas por el formulario de
     * creación de cliente.
     *
     * <p>Lee los parámetros del formulario, construye un objeto {@link Cliente}
     * y lo persiste mediante {@link ClienteDAO#save(Cliente)}. Aplica el patrón
     * PRG: después de guardar exitosamente, redirige a {@code GET /clientes}
     * para evitar el reenvío del formulario al recargar la página.</p>
     *
     * <p>Si ocurre un {@link SQLException} (p. ej. documento o email duplicado),
     * se registra el error y se redirige a la lista con un parámetro de error.</p>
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
        String nombre = request.getParameter("nombre");
        String apellido = request.getParameter("apellido");
        String documento = request.getParameter("documento");
        String email = request.getParameter("email");

        String contextPath = request.getContextPath();

        try {
            // --- 2. Construir la entidad Cliente ---
            // El id y fechaCreacion son gestionados por la base de datos
            Cliente cliente = new Cliente();
            cliente.setNombre(nombre);
            cliente.setApellido(apellido);
            cliente.setDocumento(documento);
            cliente.setEmail(email);

            // --- 3. Persistir el cliente mediante el DAO ---
            ClienteDAO clienteDAO = new ClienteDAO(getServletContext());
            clienteDAO.save(cliente);

            // --- 4. Patrón PRG: redirigir a GET /clientes ---
            // Esto evita que al recargar la página se reenvíe el formulario POST
            response.sendRedirect(contextPath + "/clientes");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error de base de datos al crear cliente: " + documento, e);
            response.sendRedirect(contextPath + "/clientes?error=error_creacion");
        }
    }
}
