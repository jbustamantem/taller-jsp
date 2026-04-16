package com.tallerjsp.api;

import com.tallerjsp.dao.CuentaDAO;
import com.tallerjsp.dao.TransaccionDAO;
import com.tallerjsp.model.Cuenta;
import com.tallerjsp.model.Transaccion;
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
 * Mockup del servicio IWS de registro de transacciones bancarias (débito/crédito).
 *
 * <h2>¿Qué es IWS y cómo simula este mockup el servicio real?</h2>
 * <p>IBM Web Services (IWS) expone programas RPG del AS400 (iSeries / IBM i)
 * como servicios web. En un banco real, registrar una transacción implicaría
 * invocar un programa RPG a través de IWS que actualizaría los archivos de
 * datos del AS400 (equivalentes a tablas relacionales) de forma transaccional,
 * garantizando la consistencia entre el registro del movimiento y la
 * actualización del saldo.</p>
 *
 * <p>Este servlet simula ese comportamiento usando la base de datos H2 local:
 * registra la transacción en la tabla {@code TRANSACCIONES} y actualiza el
 * saldo en la tabla {@code CUENTAS}, replicando la semántica del servicio IWS
 * real sin necesidad de conectarse al AS400.</p>
 *
 * <h2>Patrón de respuesta JSON vs XML del AS400</h2>
 * <p>El servicio IWS real retornaría un documento XML como el siguiente:</p>
 * <pre>{@code
 * <!-- Respuesta XML hipotética del programa RPG QTRANSACT en AS400 -->
 * <RegistroTransaccionResponse>
 *   <idTransaccion>42</idTransaccion>
 *   <numeroCuenta>001-123456</numeroCuenta>
 *   <tipo>credito</tipo>
 *   <monto>500.00</monto>
 *   <nuevoSaldo>15500.00</nuevoSaldo>
 *   <codigoRetorno>00</codigoRetorno>
 *   <mensaje>Transaccion registrada exitosamente</mensaje>
 * </RegistroTransaccionResponse>
 * }</pre>
 * <p>Este mockup omite el parseo XML y construye el JSON directamente desde
 * los datos calculados localmente, manteniendo la misma estructura de respuesta
 * que tendría el cliente al consumir el servicio real.</p>
 *
 * <h2>Endpoint</h2>
 * <pre>
 * POST /api/mock/transaccion
 * Content-Type: application/x-www-form-urlencoded
 *
 * numeroCuenta=001-123456&amp;tipo=credito&amp;monto=500.00&amp;descripcion=Deposito
 * </pre>
 *
 * <h2>Respuestas</h2>
 * <ul>
 *   <li>HTTP 200 — transacción registrada:
 *       {@code {"id":42,"numeroCuenta":"...","tipo":"...","monto":...,"nuevoSaldo":...}}</li>
 *   <li>HTTP 400 — parámetros inválidos: {@code {"error":"..."}}</li>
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
 * @see CuentaDAO#updateSaldo(int, double)
 * @see TransaccionDAO#save(Transaccion)
 * @see MockSaldoServlet
 */
@WebServlet("/api/mock/transaccion")
public class MockTransaccionServlet extends HttpServlet {

    /** Logger de la clase para registrar errores internos. */
    private static final Logger LOGGER = Logger.getLogger(MockTransaccionServlet.class.getName());

    /**
     * Maneja las peticiones {@code POST /api/mock/transaccion}.
     *
     * <p>Registra una transacción bancaria (débito o crédito) sobre una cuenta
     * existente, actualiza el saldo de la cuenta y retorna el resultado en JSON.
     * Este método simula la llamada a un servicio IWS real que invocaría un
     * programa RPG en el AS400 para registrar el movimiento de forma atómica.</p>
     *
     * <h3>Flujo del método</h3>
     * <ol>
     *   <li>Establece el tipo de contenido de la respuesta como JSON UTF-8.</li>
     *   <li>Lee los parámetros: {@code numeroCuenta}, {@code tipo}, {@code monto},
     *       {@code descripcion}.</li>
     *   <li>Valida que los campos requeridos ({@code numeroCuenta}, {@code tipo},
     *       {@code monto}) no sean nulos ni vacíos; si lo son, retorna HTTP 400.</li>
     *   <li>Consulta la cuenta en la base de datos; si no existe, retorna HTTP 404.
     *       <br><em>En el servicio IWS real, aquí iría la llamada al AS400.</em></li>
     *   <li>Parsea {@code monto} como {@code double}; si falla, retorna HTTP 400.</li>
     *   <li>Calcula el nuevo saldo según el tipo de transacción:
     *       <ul>
     *         <li>{@code credito}: {@code nuevoSaldo = saldoActual + monto}</li>
     *         <li>{@code debito}: {@code nuevoSaldo = saldoActual - monto}</li>
     *       </ul>
     *   </li>
     *   <li>Crea el objeto {@link Transaccion} y lo persiste con
     *       {@link TransaccionDAO#save(Transaccion)}, obteniendo el ID generado.</li>
     *   <li>Actualiza el saldo de la cuenta con
     *       {@link CuentaDAO#updateSaldo(int, double)}.</li>
     *   <li>Retorna HTTP 200 con el JSON de confirmación.</li>
     *   <li>Si ocurre un {@link SQLException}, retorna HTTP 500.</li>
     * </ol>
     *
     * <h3>Nota sobre atomicidad</h3>
     * <p>En el AS400 real, el programa RPG ejecutaría el registro de la transacción
     * y la actualización del saldo dentro de un journal de compromiso (commitment
     * control), garantizando atomicidad. En este mockup, las dos operaciones de
     * base de datos (INSERT en TRANSACCIONES y UPDATE en CUENTAS) se ejecutan en
     * conexiones separadas, lo que no es atómico. Para un entorno de producción
     * se debería usar una transacción JDBC explícita con {@code conn.setAutoCommit(false)}.</p>
     *
     * @param request  la petición HTTP con los parámetros del formulario
     * @param response la respuesta HTTP saliente con el JSON de confirmación o error
     * @throws ServletException si ocurre un error del Servlet
     * @throws IOException      si ocurre un error de E/S al escribir la respuesta
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- 1. Establecer tipo de contenido JSON con codificación UTF-8 ---
        // Todos los endpoints de la API retornan JSON, independientemente del
        // código de estado HTTP (200, 400, 404 o 500).
        response.setContentType("application/json;charset=UTF-8");

        PrintWriter out = response.getWriter();

        // --- 2. Leer parámetros del cuerpo de la petición POST ---
        // Los parámetros se envían como application/x-www-form-urlencoded.
        // Ejemplo: numeroCuenta=001-123456&tipo=credito&monto=500.00&descripcion=Deposito
        String numeroCuenta = request.getParameter("numeroCuenta");
        String tipo         = request.getParameter("tipo");
        String montoParam   = request.getParameter("monto");
        String descripcion  = request.getParameter("descripcion");

        // --- 3. Validar campos requeridos ---
        // numeroCuenta, tipo y monto son obligatorios; descripcion es opcional.
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // HTTP 400
            out.print("{\"error\":\"Parámetro numeroCuenta requerido\"}");
            return;
        }
        if (tipo == null || tipo.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // HTTP 400
            out.print("{\"error\":\"Parámetro tipo requerido (debito o credito)\"}");
            return;
        }
        if (!tipo.equals("debito") && !tipo.equals("credito")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // HTTP 400
            out.print("{\"error\":\"Parámetro tipo inválido. Valores permitidos: debito, credito\"}");
            return;
        }
        if (montoParam == null || montoParam.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // HTTP 400
            out.print("{\"error\":\"Parámetro monto requerido\"}");
            return;
        }

        try {
            // --- 4. Consultar la cuenta en la base de datos ---
            // TODO: REEMPLAZAR POR LLAMADA IWS REAL
            // En producción, aquí se invocaría el servicio IWS del AS400:
            //
            //   IWSClient iwsClient = new IWSClient(AS400_HOST, AS400_PORT);
            //   String xmlRequest = XmlBuilder.buildTransaccionRequest(
            //       numeroCuenta, tipo, monto, descripcion);
            //   String xmlResponse = iwsClient.call("QTRANSACT", xmlRequest);
            //   TransaccionResult result = XmlParser.parseTransaccionResponse(xmlResponse);
            //
            // El programa RPG "QTRANSACT" en el AS400 recibiría los parámetros,
            // registraría el movimiento en los archivos de datos del AS400 y
            // retornaría un XML con el ID generado y el nuevo saldo. El cliente
            // Java parsearía ese XML con JAXB o StAX antes de construir el JSON.
            CuentaDAO cuentaDAO = new CuentaDAO(getServletContext());
            Optional<Cuenta> cuentaOpt = cuentaDAO.findByNumeroCuenta(numeroCuenta);

            if (cuentaOpt.isEmpty()) {
                // Cuenta no encontrada → HTTP 404
                response.setStatus(HttpServletResponse.SC_NOT_FOUND); // HTTP 404
                out.print("{\"error\":\"Cuenta no encontrada\""
                        + ",\"numeroCuenta\":\"" + escapeJson(numeroCuenta) + "\"}");
                return;
            }

            Cuenta cuenta = cuentaOpt.get();

            // --- 5. Parsear monto como double ---
            // Si el valor no es un número válido, se retorna HTTP 400.
            double monto;
            try {
                monto = Double.parseDouble(montoParam.trim());
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // HTTP 400
                out.print("{\"error\":\"Parámetro monto inválido. Debe ser un número decimal positivo\"}");
                return;
            }

            if (monto <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST); // HTTP 400
                out.print("{\"error\":\"El monto debe ser mayor que cero\"}");
                return;
            }

            // --- 6. Calcular el nuevo saldo según el tipo de transacción ---
            // credito: el dinero entra a la cuenta  → saldo aumenta
            // debito:  el dinero sale de la cuenta  → saldo disminuye
            double saldoActual = cuenta.getSaldo();
            double nuevoSaldo;
            if ("credito".equals(tipo)) {
                nuevoSaldo = saldoActual + monto;
            } else {
                // tipo == "debito"
                nuevoSaldo = saldoActual - monto;
            }

            // --- 7. Crear la entidad Transaccion y persistirla ---
            // El id y fechaTransaccion son gestionados automáticamente por la BD.
            Transaccion transaccion = new Transaccion();
            transaccion.setCuentaId(cuenta.getId());
            transaccion.setTipo(tipo);
            transaccion.setMonto(monto);
            transaccion.setDescripcion(descripcion);

            TransaccionDAO transaccionDAO = new TransaccionDAO(getServletContext());
            int idGenerado = transaccionDAO.save(transaccion);

            // --- 8. Actualizar el saldo de la cuenta ---
            // Se usa updateSaldo() en lugar de update() para mayor eficiencia:
            // solo actualiza el campo saldo sin reescribir todos los campos.
            cuentaDAO.updateSaldo(cuenta.getId(), nuevoSaldo);

            // --- 9. HTTP 200 con JSON de confirmación ---
            // La respuesta incluye el ID generado por la BD y el nuevo saldo calculado,
            // equivalente a lo que retornaría el programa RPG del AS400 en su XML.
            response.setStatus(HttpServletResponse.SC_OK); // HTTP 200
            out.print("{\"id\":" + idGenerado
                    + ",\"numeroCuenta\":\"" + escapeJson(cuenta.getNumeroCuenta()) + "\""
                    + ",\"tipo\":\"" + escapeJson(tipo) + "\""
                    + ",\"monto\":" + monto
                    + ",\"nuevoSaldo\":" + nuevoSaldo + "}");

        } catch (SQLException e) {
            // --- 10. Error de base de datos → HTTP 500 ---
            // Se registra el detalle técnico en el log del servidor pero NO se
            // expone al cliente para evitar revelar información interna del sistema.
            LOGGER.log(Level.SEVERE,
                    "Error de base de datos al registrar transacción para cuenta: " + numeroCuenta, e);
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
