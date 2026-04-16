package com.tallerjsp.api;

import com.tallerjsp.dao.CuentaDAO;
import com.tallerjsp.model.Cuenta;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Mockup del servicio IWS de consulta de saldo de cuenta bancaria.
 *
 * <h2>¿Qué es IWS?</h2>
 * <p>IBM Web Services (IWS) es la capa de integración que expone programas RPG
 * del AS400 (iSeries / IBM i) como servicios web SOAP o REST. En un banco real
 * que opera sobre AS400, la consulta de saldo invocaría un programa RPG a través
 * de IWS, el cual retornaría un documento XML que el cliente Java tendría que
 * parsear con JAXB o StAX.</p>
 *
 * <h2>¿Qué simula este mockup?</h2>
 * <p>Este servlet simula el comportamiento del servicio IWS real consultando
 * directamente la base de datos H2 local en lugar de llamar al AS400. La
 * interfaz HTTP (URL, parámetros, códigos de respuesta y estructura JSON) es
 * idéntica a la que tendría el servicio real, lo que permite desarrollar y
 * probar el cliente sin necesidad de conectarse al AS400.</p>
 *
 * <h2>Diferencia con el servicio real</h2>
 * <ul>
 *   <li><strong>Mockup (este servlet)</strong>: consulta H2 local → retorna JSON.</li>
 *   <li><strong>IWS real</strong>: llama programa RPG en AS400 → recibe XML →
 *       parsea XML → retorna JSON al cliente.</li>
 * </ul>
 *
 * <h2>Endpoint</h2>
 * <pre>
 * GET /api/mock/saldo?numeroCuenta=001-123456
 * </pre>
 *
 * <h2>Respuestas</h2>
 * <ul>
 *   <li>HTTP 200 — cuenta encontrada: {@code {"numeroCuenta":"...","saldo":...,"moneda":"COP"}}</li>
 *   <li>HTTP 400 — parámetro ausente: {@code {"error":"Parámetro numeroCuenta requerido"}}</li>
 *   <li>HTTP 404 — cuenta no encontrada: {@code {"error":"Cuenta no encontrada","numeroCuenta":"..."}}</li>
 *   <li>HTTP 500 — error interno: {@code {"error":"Error interno del servidor"}}</li>
 * </ul>
 *
 * <p>Esta ruta es pública (no requiere sesión) según la configuración de
 * {@code AuthFilter}, lo que permite invocarla desde herramientas externas
 * como Postman o curl sin autenticación previa.</p>
 *
 * @author tallerJSP
 * @version 1.0
 * @see CuentaDAO#findByNumeroCuenta(String)
 * @see MockTransaccionServlet
 */
@WebServlet("/api/mock/saldo")
public class MockSaldoServlet extends HttpServlet {

    /** Logger de la clase para registrar errores internos. */
    private static final Logger LOGGER = Logger.getLogger(MockSaldoServlet.class.getName());

    /**
     * Maneja las peticiones {@code GET /api/mock/saldo}.
     *
     * <p>Consulta el saldo de una cuenta bancaria a partir de su número de cuenta.
     * Este método simula la llamada a un servicio IWS real que invocaría un
     * programa RPG en el AS400 para obtener el saldo.</p>
     *
     * <h3>Flujo del método</h3>
     * <ol>
     *   <li>Establece el tipo de contenido de la respuesta como JSON UTF-8.</li>
     *   <li>Lee el parámetro {@code numeroCuenta} de la query string.</li>
     *   <li>Valida que el parámetro no sea nulo ni vacío; si lo es, retorna HTTP 400.</li>
     *   <li>Consulta la cuenta en la base de datos mediante {@link CuentaDAO#findByNumeroCuenta(String)}.
     *       <br><em>En el servicio IWS real, aquí iría la llamada al AS400.</em></li>
     *   <li>Si la cuenta existe, retorna HTTP 200 con el JSON de saldo.</li>
     *   <li>Si la cuenta no existe, retorna HTTP 404 con mensaje de error.</li>
     *   <li>Si ocurre un {@link SQLException}, retorna HTTP 500.</li>
     * </ol>
     *
     * <h3>Formato de respuesta JSON</h3>
     * <p>El AS400 real retornaría un documento XML como el siguiente, que habría
     * que parsear con JAXB o StAX antes de construir la respuesta JSON:</p>
     * <pre>{@code
     * <!-- Respuesta XML hipotética del programa RPG en AS400 -->
     * <ConsultaSaldoResponse>
     *   <numeroCuenta>001-123456</numeroCuenta>
     *   <saldo>15000.00</saldo>
     *   <moneda>COP</moneda>
     *   <codigoRetorno>00</codigoRetorno>
     * </ConsultaSaldoResponse>
     * }</pre>
     * <p>Este mockup omite el paso de parseo XML y construye el JSON directamente
     * desde el objeto {@link Cuenta} obtenido de la base de datos local.</p>
     *
     * @param request  la petición HTTP entrante con el parámetro {@code numeroCuenta}
     * @param response la respuesta HTTP saliente con el JSON de saldo o error
     * @throws ServletException si ocurre un error del Servlet
     * @throws IOException      si ocurre un error de E/S al escribir la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- 1. Establecer tipo de contenido JSON con codificación UTF-8 ---
        // Todos los endpoints de la API retornan JSON, independientemente del
        // código de estado HTTP (200, 400, 404 o 500).
        response.setContentType("application/json;charset=UTF-8");

        PrintWriter out = response.getWriter();

        // --- 2. Leer el parámetro numeroCuenta de la query string ---
        // Ejemplo de URL: GET /api/mock/saldo?numeroCuenta=001-123456
        String numeroCuenta = request.getParameter("numeroCuenta");

        // --- 3. Validar que el parámetro no sea nulo ni vacío ---
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // HTTP 400
            out.print("{\"error\":\"Parámetro numeroCuenta requerido\"}");
            return;
        }

        try {
            // --- 4. Consultar la cuenta en la base de datos ---
            // TODO: REEMPLAZAR POR LLAMADA IWS REAL
            // En producción, aquí se invocaría el servicio IWS del AS400:
            //
            //   IWSClient iwsClient = new IWSClient(AS400_HOST, AS400_PORT);
            //   String xmlResponse = iwsClient.call("QCONSALDO", numeroCuenta);
            //   Cuenta cuenta = XmlParser.parseSaldoResponse(xmlResponse);
            //
            // El programa RPG "QCONSALDO" en el AS400 retornaría un XML con el
            // saldo actual de la cuenta. El cliente Java parsearía ese XML con
            // JAXB o StAX y construiría el objeto Cuenta antes de continuar.
            CuentaDAO cuentaDAO = new CuentaDAO(getServletContext());
            Optional<Cuenta> cuentaOpt = cuentaDAO.findByNumeroCuenta(numeroCuenta);

            if (cuentaOpt.isPresent()) {
                // --- 5. Cuenta encontrada → HTTP 200 con JSON de saldo ---
                // El campo "moneda" siempre es "COP" (Peso Colombiano) en este sistema.
                // En el AS400 real, la moneda vendría en el XML de respuesta del programa RPG.
                Cuenta cuenta = cuentaOpt.get();
                response.setStatus(HttpServletResponse.SC_OK); // HTTP 200
                out.print("{\"numeroCuenta\":\"" + escapeJson(cuenta.getNumeroCuenta()) + "\""
                        + ",\"saldo\":" + cuenta.getSaldo()
                        + ",\"moneda\":\"COP\"}");
            } else {
                // --- 6. Cuenta no encontrada → HTTP 404 con mensaje de error ---
                response.setStatus(HttpServletResponse.SC_NOT_FOUND); // HTTP 404
                out.print("{\"error\":\"Cuenta no encontrada\""
                        + ",\"numeroCuenta\":\"" + escapeJson(numeroCuenta) + "\"}");
            }

        } catch (SQLException e) {
            // --- 7. Error de base de datos → HTTP 500 ---
            // Se registra el detalle técnico en el log del servidor pero NO se
            // expone al cliente para evitar revelar información interna del sistema.
            LOGGER.log(Level.SEVERE, "Error de base de datos al consultar saldo de cuenta: " + numeroCuenta, e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); // HTTP 500
            out.print("{\"error\":\"Error interno del servidor\"}");
        }
    }

    /**
     * Escapa caracteres especiales JSON en una cadena de texto.
     *
     * <p>Previene la inyección de caracteres de control JSON en los valores
     * de los campos de la respuesta. Escapa comillas dobles, barras invertidas
     * y caracteres de control ASCII (tabuladores, saltos de línea, etc.).</p>
     *
     * @param value cadena a escapar; si es {@code null} retorna cadena vacía
     * @return cadena con los caracteres especiales JSON escapados
     */
    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
}
