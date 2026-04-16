package com.tallerjsp.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.h2.jdbcx.JdbcDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Infraestructura de base de datos para tallerJSP.
 *
 * <p>Esta clase NO forma parte del patrón MVC: no es un Servlet, no procesa
 * peticiones HTTP y no genera respuestas. Su responsabilidad es exclusivamente
 * de infraestructura: inicializar la base de datos H2 embebida en memoria y
 * ponerla a disposición del resto de la aplicación a través del
 * {@link ServletContext}.</p>
 *
 * <h2>Ciclo de vida de {@code ServletContextListener}</h2>
 * <p>Jakarta Servlet define el ciclo de vida de una aplicación web mediante
 * dos eventos del contexto:</p>
 * <ol>
 *   <li><strong>contextInitialized</strong>: se dispara cuando Tomcat termina
 *       de cargar la aplicación, antes de que cualquier Servlet atienda
 *       peticiones. Aquí se crea el pool de conexiones y se ejecutan los
 *       scripts SQL de inicialización.</li>
 *   <li><strong>contextDestroyed</strong>: se dispara cuando Tomcat va a
 *       desplegar la aplicación (shutdown o redeploy). Aquí se libera el
 *       pool de conexiones para evitar fugas de recursos.</li>
 * </ol>
 *
 * <h2>Acceso al DataSource desde los DAOs</h2>
 * <p>Los DAOs obtienen conexiones llamando a
 * {@link #getConnection(ServletContext)}. El {@code DataSource} se almacena
 * como atributo del {@code ServletContext} bajo la clave {@code "dataSource"},
 * lo que lo hace accesible desde cualquier componente de la aplicación.</p>
 *
 * <h2>Base de datos H2 en memoria</h2>
 * <p>Se usa {@code DB_CLOSE_DELAY=-1} para que H2 mantenga la base de datos
 * activa mientras la JVM esté corriendo, independientemente de si hay
 * conexiones abiertas en un momento dado. Sin este parámetro, H2 cerraría
 * la BD al cerrar la última conexión, perdiendo todos los datos.</p>
 *
 * @see jakarta.servlet.ServletContextListener
 * @see org.h2.jdbcx.JdbcDataSource
 */
@WebListener
public class DatabaseConfig implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConfig.class.getName());

    /**
     * URL de conexión H2 en memoria.
     * <ul>
     *   <li>{@code mem:tallerjsp} — base de datos en memoria con nombre "tallerjsp"</li>
     *   <li>{@code DB_CLOSE_DELAY=-1} — mantiene la BD activa aunque no haya conexiones abiertas</li>
     *   <li>{@code DB_CLOSE_ON_EXIT=FALSE} — no cierra la BD al terminar la JVM (el cierre lo gestiona contextDestroyed)</li>
     * </ul>
     */
    private static final String JDBC_URL =
            "jdbc:h2:mem:tallerjsp;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE";

    private static final String JDBC_USER     = "sa";
    private static final String JDBC_PASSWORD = "";

    /**
     * Referencia estática al DataSource para uso interno.
     * Los DAOs deben usar {@link #getConnection(ServletContext)} en lugar de
     * acceder a este campo directamente.
     */
    private static DataSource dataSource;

    // -------------------------------------------------------------------------
    // Ciclo de vida del ServletContextListener
    // -------------------------------------------------------------------------

    /**
     * Inicializa la base de datos H2 al arrancar la aplicación.
     *
     * <p>Este método es invocado por Tomcat una sola vez, antes de que cualquier
     * Servlet procese peticiones. Realiza los siguientes pasos en orden:</p>
     * <ol>
     *   <li>Crea un {@link JdbcDataSource} apuntando a la BD H2 en memoria.</li>
     *   <li>Ejecuta {@code schema.sql} para crear las tablas.</li>
     *   <li>Ejecuta {@code data.sql} para insertar los datos de prueba.</li>
     *   <li>Guarda el {@code DataSource} en el {@link ServletContext} como
     *       atributo {@code "dataSource"} para que los DAOs puedan accederlo.</li>
     * </ol>
     *
     * <p>Si cualquier paso falla, se registra el error con nivel {@code SEVERE}
     * y se lanza una {@link RuntimeException} para impedir que Tomcat complete
     * el despliegue. Arrancar con una BD no inicializada causaría errores
     * impredecibles en tiempo de ejecución.</p>
     *
     * @param sce evento del contexto que provee acceso al {@link ServletContext}
     * @throws RuntimeException si la inicialización de la BD falla
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        LOGGER.info("Inicializando base de datos H2 en memoria...");

        try {
            // Paso 1: Crear el DataSource H2
            // JdbcDataSource es la implementación nativa de H2 para javax.sql.DataSource.
            // A diferencia de un pool externo (HikariCP, c3p0), H2 gestiona internamente
            // las conexiones en modo embebido.
            JdbcDataSource h2DataSource = new JdbcDataSource();
            h2DataSource.setURL(JDBC_URL);
            h2DataSource.setUser(JDBC_USER);
            h2DataSource.setPassword(JDBC_PASSWORD);

            // Verificar que la conexión funciona antes de continuar
            try (Connection testConn = h2DataSource.getConnection()) {
                LOGGER.info("Conexión H2 establecida correctamente: " + testConn.getMetaData().getURL());
            }

            // Paso 2: Ejecutar schema.sql (DDL — crea las tablas)
            executeSqlScript(h2DataSource, "schema.sql");
            LOGGER.info("schema.sql ejecutado correctamente.");

            // Paso 3: Ejecutar data.sql (DML — inserta datos de prueba)
            executeSqlScript(h2DataSource, "data.sql");
            LOGGER.info("data.sql ejecutado correctamente.");

            // Paso 4: Guardar el DataSource en el ServletContext
            // El atributo "dataSource" estará disponible para todos los componentes
            // de la aplicación (Servlets, Filtros, DAOs) a través de:
            //   DataSource ds = (DataSource) servletContext.getAttribute("dataSource");
            dataSource = h2DataSource;
            sce.getServletContext().setAttribute("dataSource", dataSource);

            LOGGER.info("Base de datos H2 inicializada correctamente. Tablas y datos de prueba listos.");

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error SQL durante la inicialización de la base de datos: " + e.getMessage(), e);
            throw new RuntimeException("No se pudo inicializar la base de datos H2. Tomcat no puede arrancar.", e);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error leyendo script SQL desde el classpath: " + e.getMessage(), e);
            throw new RuntimeException("No se pudo leer el script SQL de inicialización. Tomcat no puede arrancar.", e);
        }
    }

    /**
     * Libera los recursos de la base de datos al detener la aplicación.
     *
     * <p>Este método es invocado por Tomcat cuando la aplicación se va a
     * desplegar (shutdown o redeploy). Ejecuta {@code SHUTDOWN} en H2 para
     * cerrar limpiamente la base de datos en memoria y liberar todos los
     * recursos asociados.</p>
     *
     * <p>Aunque H2 en modo {@code mem:} libera la memoria automáticamente al
     * terminar la JVM, es buena práctica cerrar explícitamente para evitar
     * advertencias en los logs y garantizar un cierre limpio en redeployments.</p>
     *
     * @param sce evento del contexto (no utilizado en este método)
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("Cerrando base de datos H2...");

        if (dataSource != null) {
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement()) {
                // SHUTDOWN cierra la BD H2 y libera todos los recursos en memoria.
                // Esto es especialmente importante en redeployments dentro del mismo
                // proceso de Tomcat, donde la JVM no termina entre despliegues.
                stmt.execute("SHUTDOWN");
                LOGGER.info("Base de datos H2 cerrada correctamente mediante SHUTDOWN.");
            } catch (SQLException e) {
                // En el cierre, logueamos pero no relanzamos la excepción para no
                // interferir con el proceso de shutdown de Tomcat.
                LOGGER.log(Level.WARNING, "Advertencia al cerrar la base de datos H2: " + e.getMessage(), e);
            } finally {
                dataSource = null;
            }
        }

        LOGGER.info("DatabaseConfig: ciclo de vida finalizado.");
    }

    // -------------------------------------------------------------------------
    // Métodos de acceso a conexiones (para uso de los DAOs)
    // -------------------------------------------------------------------------

    /**
     * Obtiene una conexión JDBC desde el pool H2.
     *
     * <p><strong>Los DAOs deben usar este método para obtener conexiones.</strong>
     * El patrón recomendado es usar try-with-resources para garantizar que la
     * conexión se cierre automáticamente:</p>
     *
     * <pre>{@code
     * try (Connection conn = DatabaseConfig.getConnection(servletContext)) {
     *     // usar la conexión
     * }
     * }</pre>
     *
     * <p>El {@code ServletContext} se obtiene en los Servlets mediante
     * {@code getServletContext()} y se pasa al DAO en cada llamada, o bien
     * el DAO puede recibirlo en su constructor.</p>
     *
     * @param servletContext el contexto de la aplicación web, que contiene
     *                       el atributo {@code "dataSource"}
     * @return una conexión JDBC activa del pool H2
     * @throws SQLException si no hay DataSource disponible o si la conexión falla
     */
    public static Connection getConnection(ServletContext servletContext) throws SQLException {
        DataSource ds = (DataSource) servletContext.getAttribute("dataSource");
        if (ds == null) {
            throw new SQLException(
                "DataSource no disponible en el ServletContext. " +
                "Verifique que DatabaseConfig se inicializó correctamente."
            );
        }
        return ds.getConnection();
    }

    // -------------------------------------------------------------------------
    // Métodos privados de utilidad
    // -------------------------------------------------------------------------

    /**
     * Lee y ejecuta un script SQL desde el classpath.
     *
     * <p>El script se divide por el delimitador {@code ;} y cada sentencia
     * se ejecuta individualmente. Las líneas vacías y los comentarios SQL
     * ({@code --}) se ignoran para evitar errores de sintaxis.</p>
     *
     * <p>Los scripts deben estar ubicados en {@code src/main/resources/} para
     * que Maven los incluya en el classpath del WAR bajo {@code WEB-INF/classes/}.</p>
     *
     * @param ds         el DataSource sobre el que ejecutar el script
     * @param scriptName nombre del archivo SQL en el classpath (ej: {@code "schema.sql"})
     * @throws SQLException si alguna sentencia SQL falla
     * @throws IOException  si el archivo no se encuentra en el classpath
     */
    private void executeSqlScript(DataSource ds, String scriptName)
            throws SQLException, IOException {

        // Leer el script desde el classpath usando el ClassLoader de esta clase.
        // getResourceAsStream busca en WEB-INF/classes/ (recursos de src/main/resources/).
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(scriptName)) {
            if (is == null) {
                throw new IOException(
                    "Script SQL no encontrado en el classpath: " + scriptName +
                    ". Verifique que el archivo existe en src/main/resources/"
                );
            }

            // Leer el contenido completo del script como String UTF-8
            String sqlContent = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            // Ejecutar cada sentencia SQL individualmente.
            // H2 no soporta ejecutar múltiples sentencias en una sola llamada a execute(),
            // por lo que dividimos por ';' y ejecutamos cada una por separado.
            try (Connection conn = ds.getConnection();
                 Statement stmt = conn.createStatement()) {

                String[] statements = sqlContent.split(";");
                for (String sql : statements) {
                    // Limpiar la sentencia: eliminar espacios, saltos de línea y comentarios
                    String trimmed = sql.trim();

                    // Ignorar sentencias vacías o que solo contienen comentarios
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                        continue;
                    }

                    // Filtrar líneas de comentario dentro de sentencias multi-línea
                    // y reconstruir solo las líneas que no son comentarios puros
                    StringBuilder cleanSql = new StringBuilder();
                    for (String line : trimmed.split("\n")) {
                        String trimmedLine = line.trim();
                        if (!trimmedLine.isEmpty() && !trimmedLine.startsWith("--")) {
                            cleanSql.append(line).append("\n");
                        }
                    }

                    String finalSql = cleanSql.toString().trim();
                    if (!finalSql.isEmpty()) {
                        stmt.execute(finalSql);
                    }
                }
            }
        }
    }
}
