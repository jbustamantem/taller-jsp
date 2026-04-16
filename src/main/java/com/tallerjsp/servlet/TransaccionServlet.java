package com.tallerjsp.servlet;

import com.tallerjsp.dao.TransaccionDAO;
import com.tallerjsp.model.Transaccion;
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
 * Servlet controlador para la gestión de transacciones financieras.
 *
 * <p>En el patrón MVC, este Servlet actúa como <strong>Controlador</strong>:
 * recibe las peticiones HTTP, delega las operaciones de datos al
 * {@link TransaccionDAO} (Modelo) y redirige o hace forward a las vistas JSP.</p>
 *
 * <p>Implementa el patrón <strong>PRG (Post/Redirect/Get)</strong> en el
 * método {@code doPost()} para evitar el reenvío del formulario al recargar
 * la página después de registrar una transacción.</p>
 *
 * <h2>Flujos soportados</h2>
 * <ul>
 *   <li>{@code GET /transacciones} — Lista todas las transacciones y hace forward a
 *       {@code transacciones/lista.jsp}</li>
 *   <li>{@code POST /transacciones} — Registra una nueva transacción y redirige a
 *       {@code /transacciones} (patrón PRG)</li>
 * </ul>
 *
 * <h2>Atributos de request establecidos (GET)</h2>
 * <ul>
 *   <li>{@code transacciones} — {@code List<Transaccion>} con todas las transacciones</li>
 * </ul>
 *
 * <h2>Parámetros de formulario esperados (POST)</h2>
 * <ul>
 *   <li>{@code cuentaId} — identificador de la cuenta afectada</li>
 *   <li>{@code tipo} — tipo de movimiento: {@code "debito"} o {@code "credito"}</li>
 *   <li>{@code monto} — monto positivo de la transacción</li>
 *   <li>{@code descripcion} — descripción opcional del concepto</li>
 * </ul>
 *
 * @author tallerJSP
 * @version 1.0
 * @see TransaccionDAO
 * @see Transaccion
 */
@WebServlet("/transacciones")
public class TransaccionServlet extends HttpServlet {

    /** Logger de la clase para registrar errores internos. */
    private static final Logger LOGGER = Logger.getLogger(TransaccionServlet.class.getName());

    /**
     * Maneja las peticiones {@code GET /transacciones}.
     *
     * <p>Obtiene la lista completa de transacciones desde la base de datos mediante
     * {@link TransaccionDAO#findAll()} y la pone a disposición de la vista JSP
     * como atributo del {@code request}. Luego hace forward a
     * {@code /WEB-INF/views/transacciones/lista.jsp}.</p>
     *
     * <p>Las transacciones se retornan ordenadas por fecha descendente
     * (más recientes primero), según la implementación del DAO.</p>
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
            // Consultar todas las transacciones mediante el DAO
            TransaccionDAO transaccionDAO = new TransaccionDAO(getServletContext());
            List<Transaccion> transacciones = transaccionDAO.findAll();

            // Establecer la lista como atributo del request para que la JSP la use
            // La JSP accede a este atributo mediante ${requestScope.transacciones}
            request.setAttribute("transacciones", transacciones);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error de base de datos al listar transacciones", e);
            request.setAttribute("errorMessage", "No se pudo cargar la lista de transacciones.");
        }

        // Forward a la vista de lista de transacciones
        request.getRequestDispatcher("/WEB-INF/views/transacciones/lista.jsp").forward(request, response);
    }

    /**
     * Maneja las peticiones {@code POST /transacciones} enviadas por el formulario
     * de registro de transacción.
     *
     * <p>Lee los parámetros del formulario, construye un objeto {@link Transaccion}
     * y lo persiste mediante {@link TransaccionDAO#save(Transaccion)}. Aplica el
     * patrón PRG: después de guardar exitosamente, redirige a
     * {@code GET /transacciones}.</p>
     *
     * <p>Si ocurre un {@link SQLException} (p. ej. cuenta inexistente o monto
     * inválido), se registra el error y se redirige con un parámetro de error.</p>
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
        String cuentaIdParam = request.getParameter("cuentaId");
        String tipo = request.getParameter("tipo");
        String montoParam = request.getParameter("monto");
        String descripcion = request.getParameter("descripcion");

        String contextPath = request.getContextPath();

        try {
            // --- 2. Parsear y validar tipos numéricos ---
            int cuentaId = Integer.parseInt(cuentaIdParam);
            double monto = Double.parseDouble(montoParam);

            // --- 3. Construir la entidad Transaccion ---
            // El id y fechaTransaccion son gestionados por la base de datos
            Transaccion transaccion = new Transaccion();
            transaccion.setCuentaId(cuentaId);
            transaccion.setTipo(tipo);
            transaccion.setMonto(monto);
            transaccion.setDescripcion(descripcion);

            // --- 4. Persistir la transacción mediante el DAO ---
            TransaccionDAO transaccionDAO = new TransaccionDAO(getServletContext());
            transaccionDAO.save(transaccion);

            // --- 5. Patrón PRG: redirigir a GET /transacciones ---
            response.sendRedirect(contextPath + "/transacciones");

        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Parámetros numéricos inválidos al registrar transacción", e);
            response.sendRedirect(contextPath + "/transacciones?error=datos_invalidos");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error de base de datos al registrar transacción para cuenta: " + cuentaIdParam, e);
            response.sendRedirect(contextPath + "/transacciones?error=error_creacion");
        }
    }
}
