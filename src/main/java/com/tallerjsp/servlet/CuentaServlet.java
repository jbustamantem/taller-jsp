package com.tallerjsp.servlet;

import com.tallerjsp.dao.CuentaDAO;
import com.tallerjsp.model.Cuenta;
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
 * Servlet controlador para la gestión de cuentas bancarias.
 *
 * <p>En el patrón MVC, este Servlet actúa como <strong>Controlador</strong>:
 * recibe las peticiones HTTP, delega las operaciones de datos al
 * {@link CuentaDAO} (Modelo) y redirige o hace forward a las vistas JSP.</p>
 *
 * <p>Implementa el patrón <strong>PRG (Post/Redirect/Get)</strong> en el
 * método {@code doPost()} para evitar el reenvío del formulario al recargar
 * la página después de una operación de creación.</p>
 *
 * <h2>Flujos soportados</h2>
 * <ul>
 *   <li>{@code GET /cuentas} — Lista todas las cuentas y hace forward a
 *       {@code cuentas/lista.jsp}</li>
 *   <li>{@code POST /cuentas} — Crea una nueva cuenta y redirige a
 *       {@code /cuentas} (patrón PRG)</li>
 * </ul>
 *
 * <h2>Atributos de request establecidos (GET)</h2>
 * <ul>
 *   <li>{@code cuentas} — {@code List<Cuenta>} con todas las cuentas</li>
 * </ul>
 *
 * <h2>Parámetros de formulario esperados (POST)</h2>
 * <ul>
 *   <li>{@code numeroCuenta} — número de cuenta bancaria único</li>
 *   <li>{@code tipo} — tipo de cuenta: {@code "corriente"} o {@code "ahorros"}</li>
 *   <li>{@code saldo} — saldo inicial de la cuenta (número decimal)</li>
 *   <li>{@code clienteId} — identificador del cliente propietario</li>
 * </ul>
 *
 * @author tallerJSP
 * @version 1.0
 * @see CuentaDAO
 * @see Cuenta
 */
@WebServlet("/cuentas")
public class CuentaServlet extends HttpServlet {

    /** Logger de la clase para registrar errores internos. */
    private static final Logger LOGGER = Logger.getLogger(CuentaServlet.class.getName());

    /**
     * Maneja las peticiones {@code GET /cuentas}.
     *
     * <p>Obtiene la lista completa de cuentas desde la base de datos mediante
     * {@link CuentaDAO#findAll()} y la pone a disposición de la vista JSP
     * como atributo del {@code request}. Luego hace forward a
     * {@code /WEB-INF/views/cuentas/lista.jsp}.</p>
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
            // Consultar todas las cuentas mediante el DAO
            CuentaDAO cuentaDAO = new CuentaDAO(getServletContext());
            List<Cuenta> cuentas = cuentaDAO.findAll();

            // Establecer la lista como atributo del request para que la JSP la use
            // La JSP accede a este atributo mediante ${requestScope.cuentas}
            request.setAttribute("cuentas", cuentas);

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error de base de datos al listar cuentas", e);
            request.setAttribute("errorMessage", "No se pudo cargar la lista de cuentas.");
        }

        // Forward a la vista de lista de cuentas
        request.getRequestDispatcher("/WEB-INF/views/cuentas/lista.jsp").forward(request, response);
    }

    /**
     * Maneja las peticiones {@code POST /cuentas} enviadas por el formulario de
     * creación de cuenta.
     *
     * <p>Lee los parámetros del formulario, construye un objeto {@link Cuenta}
     * y lo persiste mediante {@link CuentaDAO#save(Cuenta)}. Aplica el patrón
     * PRG: después de guardar exitosamente, redirige a {@code GET /cuentas}
     * para evitar el reenvío del formulario al recargar la página.</p>
     *
     * <p>Si ocurre un {@link SQLException} (p. ej. número de cuenta duplicado
     * o cliente inexistente), se registra el error y se redirige con un
     * parámetro de error.</p>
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
        String numeroCuenta = request.getParameter("numeroCuenta");
        String tipo = request.getParameter("tipo");
        String saldoParam = request.getParameter("saldo");
        String clienteIdParam = request.getParameter("clienteId");

        String contextPath = request.getContextPath();

        try {
            // --- 2. Parsear y validar tipos numéricos ---
            double saldo = (saldoParam != null && !saldoParam.isBlank())
                    ? Double.parseDouble(saldoParam) : 0.0;
            int clienteId = Integer.parseInt(clienteIdParam);

            // --- 3. Construir la entidad Cuenta ---
            // El id y fechaApertura son gestionados por la base de datos
            Cuenta cuenta = new Cuenta();
            cuenta.setNumeroCuenta(numeroCuenta);
            cuenta.setTipo(tipo);
            cuenta.setSaldo(saldo);
            cuenta.setClienteId(clienteId);

            // --- 4. Persistir la cuenta mediante el DAO ---
            CuentaDAO cuentaDAO = new CuentaDAO(getServletContext());
            cuentaDAO.save(cuenta);

            // --- 5. Patrón PRG: redirigir a GET /cuentas ---
            response.sendRedirect(contextPath + "/cuentas");

        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Parámetros numéricos inválidos al crear cuenta", e);
            response.sendRedirect(contextPath + "/cuentas?error=datos_invalidos");
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error de base de datos al crear cuenta: " + numeroCuenta, e);
            response.sendRedirect(contextPath + "/cuentas?error=error_creacion");
        }
    }
}
