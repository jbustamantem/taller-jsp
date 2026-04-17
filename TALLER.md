# Taller tallerJSP — Guía Completa del Proyecto

## Introducción

**tallerJSP** es una aplicación web didáctica que simula el sistema bancario de una empresa que opera sobre AS400 e integra servicios mediante IBM Web Services (IWS). El objetivo es aprender el patrón MVC con Servlets y JSP en un entorno Java EE realista, desplegado en Apache Tomcat 10.1 dentro de Docker.

**URL de la aplicación:** `http://localhost:8080/tallerJSP`

**Credenciales de prueba:**
- `admin` / `admin123` — rol ADMIN
- `usuario1` / `pass123` — rol USER

---

## Módulo 1 — Arquitectura y Estructura del Proyecto

### 1.1 El Patrón MVC

La aplicación implementa el patrón **Modelo-Vista-Controlador**:

| Capa | Tecnología | Responsabilidad |
|---|---|---|
| Controlador | Servlet Java | Recibe peticiones HTTP, valida datos, llama al modelo |
| Vista | JSP + JSTL | Genera el HTML que ve el usuario |
| Modelo | DAO + POJO | Accede a la base de datos y representa los datos |

**Flujo de una petición típica:**
```
Navegador → AuthFilter → Servlet (Controlador) → DAO (Modelo) → H2
                                                              ↓
Navegador ← JSP (Vista) ← Servlet (forward) ← datos del DAO
```

### 1.2 Estructura de directorios

```
tallerjsp/
├── Dockerfile                    ← Imagen Docker multi-stage
├── docker-compose.yml            ← Orquestación del contenedor
├── pom.xml                       ← Dependencias Maven
├── src/main/
│   ├── java/com/tallerjsp/
│   │   ├── config/               ← DatabaseConfig (infraestructura H2)
│   │   ├── filter/               ← AuthFilter (seguridad)
│   │   ├── model/                ← POJOs: Usuario, Cliente, Cuenta, Transaccion
│   │   ├── dao/                  ← Acceso a datos con JDBC
│   │   ├── servlet/              ← Controladores MVC
│   │   ├── api/                  ← Mockups de servicios IWS
│   │   └── util/                 ← PasswordUtil (SHA-256)
│   ├── resources/
│   │   ├── schema.sql            ← DDL: crea las tablas
│   │   └── data.sql              ← DML: inserta datos de prueba
│   └── webapp/
│       ├── WEB-INF/
│       │   ├── web.xml           ← Timeout de sesión (30 min)
│       │   └── views/            ← Páginas JSP
│       └── css/styles.css        ← Estilos
```

### 1.3 Tecnologías utilizadas

| Tecnología | Versión | Rol |
|---|---|---|
| Java | 17 | Lenguaje principal |
| Jakarta Servlet API | 6.0 | Controladores MVC |
| Jakarta JSTL | 3.0 | Lógica en vistas JSP |
| Apache Tomcat | 10.1 | Servidor de aplicaciones |
| H2 Database | 2.2.x | Base de datos embebida en memoria |
| Maven | 3.9+ | Build y dependencias |
| Docker | 24+ | Contenerización |

---

## Módulo 2 — Base de Datos y Modelo de Datos

### 2.1 Esquema de tablas

La base de datos H2 se inicializa automáticamente al arrancar Tomcat. El archivo `schema.sql` crea 4 tablas:

```sql
-- Clientes bancarios
CREATE TABLE IF NOT EXISTS CLIENTES (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    apellido       VARCHAR(100) NOT NULL,
    documento      VARCHAR(20)  NOT NULL UNIQUE,
    email          VARCHAR(150) NOT NULL UNIQUE,
    fecha_creacion TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- Cuentas bancarias (corriente o ahorros)
CREATE TABLE IF NOT EXISTS CUENTAS (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    numero_cuenta VARCHAR(20)   NOT NULL UNIQUE,
    tipo          VARCHAR(10)   NOT NULL CHECK (tipo IN ('corriente','ahorros')),
    saldo         DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    cliente_id    INT           NOT NULL,
    fecha_apertura TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES CLIENTES(id)
);

-- Movimientos financieros (débitos y créditos)
CREATE TABLE IF NOT EXISTS TRANSACCIONES (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    cuenta_id         INT           NOT NULL,
    tipo              VARCHAR(10)   NOT NULL CHECK (tipo IN ('debito','credito')),
    monto             DECIMAL(15,2) NOT NULL CHECK (monto > 0),
    descripcion       VARCHAR(255),
    fecha_transaccion TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cuenta_id) REFERENCES CUENTAS(id)
);

-- Usuarios del sistema
CREATE TABLE IF NOT EXISTS USUARIOS (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    rol           VARCHAR(10) NOT NULL DEFAULT 'USER',
    cliente_id    INT,
    FOREIGN KEY (cliente_id) REFERENCES CLIENTES(id)
);
```

**Puntos clave a observar:**
- `CHECK (tipo IN ('corriente','ahorros'))` — la base de datos valida los valores permitidos
- `FOREIGN KEY` — garantiza integridad referencial entre tablas
- `AUTO_INCREMENT` — H2 genera los IDs automáticamente
- `DEFAULT CURRENT_TIMESTAMP` — la fecha se asigna sola al insertar

### 2.2 Datos de prueba

El archivo `data.sql` inserta datos realistas al arrancar:
- 3 clientes colombianos ficticios
- 5 cuentas (corriente y ahorros)
- 10 transacciones (débitos y créditos)
- 2 usuarios con contraseñas hasheadas

### 2.3 Entidades Java (POJOs)

Cada tabla tiene su clase Java correspondiente en `com.tallerjsp.model`:

```java
// Ejemplo: Cuenta.java
public class Cuenta {
    private int id;
    private String numeroCuenta;
    private String tipo;          // "corriente" | "ahorros"
    private double saldo;
    private int clienteId;
    private LocalDateTime fechaApertura;
    // getters, setters, constructor vacío, constructor completo
}
```

**Concepto clave — POJO (Plain Old Java Object):**
Un POJO es una clase Java simple sin dependencias de frameworks. Solo tiene campos privados, getters y setters. Representa una fila de la base de datos como un objeto Java.

### 2.4 DatabaseConfig — Inicialización de la BD

`DatabaseConfig` es un `@WebListener` que implementa `ServletContextListener`. Tomcat lo ejecuta automáticamente al arrancar, antes de que cualquier Servlet atienda peticiones.

```java
@WebListener
public class DatabaseConfig implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // 1. Crear conexión H2 en memoria
        JdbcDataSource h2DataSource = new JdbcDataSource();
        h2DataSource.setURL("jdbc:h2:mem:tallerjsp;DB_CLOSE_DELAY=-1");

        // 2. Ejecutar schema.sql (crea tablas)
        executeSqlScript(h2DataSource, "schema.sql");

        // 3. Ejecutar data.sql (inserta datos de prueba)
        executeSqlScript(h2DataSource, "data.sql");

        // 4. Guardar el DataSource en el contexto para que los DAOs lo usen
        sce.getServletContext().setAttribute("dataSource", h2DataSource);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Cerrar la BD al detener Tomcat
    }
}
```

**¿Por qué `DB_CLOSE_DELAY=-1`?**
Sin este parámetro, H2 cierra la base de datos en memoria cuando no hay conexiones abiertas. Con `-1`, la mantiene activa mientras Tomcat esté corriendo.

---

## Módulo 3 — La Capa DAO

### 3.1 ¿Qué es un DAO?

DAO (Data Access Object) es un patrón de diseño que encapsula todo el acceso a la base de datos en una clase dedicada. Los Servlets nunca escriben SQL directamente — siempre usan un DAO.

**Ventajas:**
- El SQL está en un solo lugar (fácil de mantener)
- Los Servlets no saben nada de la base de datos
- Se puede cambiar la BD sin tocar los Servlets

### 3.2 Interfaz BaseDAO

Todos los DAOs implementan la misma interfaz genérica:

```java
public interface BaseDAO<T> {
    Optional<T> findById(int id) throws SQLException;
    List<T> findAll() throws SQLException;
    int save(T entity) throws SQLException;       // retorna el ID generado
    boolean update(T entity) throws SQLException;
    boolean delete(int id) throws SQLException;
    int count() throws SQLException;
}
```

### 3.3 Ejemplo completo — UsuarioDAO

```java
public class UsuarioDAO implements BaseDAO<Usuario> {

    private final ServletContext servletContext;

    public UsuarioDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    // Buscar usuario por username (usado en el login)
    public Optional<Usuario> findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, rol, cliente_id " +
                     "FROM USUARIOS WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);  // parámetro ? = username

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Convertir una fila del ResultSet en un objeto Usuario
    private Usuario mapRow(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(rs.getString("rol"));
        int clienteId = rs.getInt("cliente_id");
        u.setClienteId(rs.wasNull() ? null : clienteId);
        return u;
    }
}
```

**Puntos clave:**
- `PreparedStatement` con `?` — **nunca** concatenar strings en SQL (previene inyección SQL)
- `try-with-resources` — cierra automáticamente Connection, PreparedStatement y ResultSet
- `Optional<T>` — evita retornar `null` cuando no se encuentra el registro
- `mapRow()` — método privado que convierte una fila de BD en un objeto Java

### 3.4 Obtener conexiones

Los DAOs obtienen conexiones del `DataSource` guardado por `DatabaseConfig`:

```java
// En DatabaseConfig:
public static Connection getConnection(ServletContext ctx) throws SQLException {
    DataSource ds = (DataSource) ctx.getAttribute("dataSource");
    return ds.getConnection();
}

// En cualquier DAO:
try (Connection conn = DatabaseConfig.getConnection(servletContext)) {
    // usar la conexión
}
// la conexión se cierra automáticamente al salir del try
```

---

## Módulo 4 — Seguridad: AuthFilter y PasswordUtil

### 4.1 AuthFilter — Protección de rutas

`AuthFilter` intercepta **todas** las peticiones HTTP antes de que lleguen a cualquier Servlet. Es el guardián de la aplicación.

```java
@WebFilter(urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;

        String uri = httpReq.getRequestURI();

        // Rutas públicas: no requieren sesión
        if (esRutaPublica(uri)) {
            chain.doFilter(request, response);  // dejar pasar
            return;
        }

        // Rutas protegidas: verificar sesión activa
        HttpSession session = httpReq.getSession(false); // false = no crear sesión nueva

        if (session != null && session.getAttribute("usuarioId") != null) {
            chain.doFilter(request, response);  // sesión válida, dejar pasar
        } else {
            // Sin sesión → redirigir al login
            httpRes.sendRedirect(httpReq.getContextPath() + "/login");
        }
    }

    private boolean esRutaPublica(String uri) {
        return uri.endsWith("/login")
            || uri.endsWith("/registro")
            || uri.contains("/css/")
            || uri.contains("/api/mock/");
    }
}
```

**Rutas públicas** (sin sesión):
- `/login`, `/registro` — autenticación
- `/css/*` — estilos CSS
- `/api/mock/*` — mockups IWS (para pruebas con Postman)

**Rutas protegidas** (requieren sesión):
- `/dashboard`, `/clientes`, `/cuentas`, `/transacciones`, `/logout`

**¿Por qué `getSession(false)` y no `getSession()`?**
`getSession()` sin parámetro crea una sesión nueva si no existe. `getSession(false)` retorna `null` si no hay sesión — que es exactamente lo que queremos para detectar usuarios no autenticados.

### 4.2 PasswordUtil — Hashing de contraseñas

Las contraseñas **nunca** se guardan en texto plano. Se almacena el hash SHA-256:

```java
public static String hashPassword(String password) {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    byte[] hashBytes = digest.digest(
        password.getBytes(StandardCharsets.UTF_8)
    );

    // Convertir bytes a cadena hexadecimal de 64 caracteres
    StringBuilder hex = new StringBuilder(64);
    for (byte b : hashBytes) {
        String h = Integer.toHexString(0xff & b);
        if (h.length() == 1) hex.append('0');
        hex.append(h);
    }
    return hex.toString();
}
```

**Ejemplo:**
```
"admin123" → "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"
```

**Nota importante para producción:**
SHA-256 sin sal es vulnerable a ataques de diccionario. En un sistema real se usaría **BCrypt** o **Argon2**, que incluyen sal aleatoria y factor de costo configurable.

---

## Módulo 5 — Módulo de Autenticación

### 5.1 Flujo completo de Login

```
Usuario escribe credenciales
        ↓
GET /login → LoginServlet.doGet() → forward → login.jsp (muestra formulario)
        ↓
Usuario envía formulario
        ↓
POST /login → LoginServlet.doPost()
        ↓
    UsuarioDAO.findByUsername(username)
        ↓ no existe
    redirect /login?error=credenciales_invalidas
        ↓ existe
    PasswordUtil.hashPassword(password) == usuario.getPasswordHash()?
        ↓ no coincide
    redirect /login?error=credenciales_invalidas
        ↓ coincide
    session.setAttribute("usuarioId", id)
    session.setAttribute("username", username)
    redirect /dashboard
```

### 5.2 LoginServlet — Código clave

```java
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        // Mostrar el formulario
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String ctx = req.getContextPath();

        try {
            UsuarioDAO dao = new UsuarioDAO(getServletContext());
            Optional<Usuario> opt = dao.findByUsername(username);

            // Username no existe → error genérico (no revelar cuál falló)
            if (opt.isEmpty()) {
                res.sendRedirect(ctx + "/login?error=credenciales_invalidas");
                return;
            }

            // Comparar hashes
            if (!PasswordUtil.hashPassword(password).equals(opt.get().getPasswordHash())) {
                res.sendRedirect(ctx + "/login?error=credenciales_invalidas");
                return;
            }

            // Credenciales válidas → crear sesión
            HttpSession session = req.getSession(true);
            session.setAttribute("usuarioId", opt.get().getId());
            session.setAttribute("username", opt.get().getUsername());
            res.sendRedirect(ctx + "/dashboard");

        } catch (SQLException e) {
            res.sendRedirect(ctx + "/login?error=error_interno");
        }
    }
}
```

**Patrón PRG (Post/Redirect/Get):**
Después de un POST exitoso, siempre se hace `sendRedirect()` en lugar de `forward()`. Esto evita que el navegador reenvíe el formulario si el usuario recarga la página.

**Seguridad — mensaje de error genérico:**
El mismo mensaje `credenciales_invalidas` se usa tanto para username inexistente como para contraseña incorrecta. Esto previene ataques de enumeración de usuarios: un atacante no puede saber si el username existe.

### 5.3 login.jsp — Vista con JSTL y EL

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!-- Mostrar mensaje de éxito si viene del registro -->
<c:if test="${param.msg eq 'registro_exitoso'}">
    <div class="alert alert-success">
        Registro exitoso. Puede iniciar sesión.
    </div>
</c:if>

<!-- Mostrar error de credenciales -->
<c:if test="${not empty param.error}">
    <div class="alert alert-error">
        Usuario o contraseña incorrectos.
    </div>
</c:if>

<form action="${pageContext.request.contextPath}/login" method="post">
    <input type="text"     name="username" required>
    <input type="password" name="password" required>
    <button type="submit">Iniciar Sesión</button>
</form>
```

**Conceptos JSP/JSTL:**
- `<%@ taglib %>` — importa la biblioteca JSTL Core
- `${param.msg}` — accede a `request.getParameter("msg")` via Expression Language
- `${not empty param.error}` — verdadero si el parámetro existe y no está vacío
- `${pageContext.request.contextPath}` — retorna `/tallerJSP` (el contexto de despliegue)
- `<c:if test="...">` — condicional JSTL, equivale a `if` en Java

### 5.4 Flujo de Registro

```java
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirm  = req.getParameter("confirmPassword");
        String ctx = req.getContextPath();

        try {
            // Validación 1: campos vacíos
            if (username.isBlank() || password.isBlank() || confirm.isBlank()) {
                res.sendRedirect(ctx + "/registro?error=error_campos_vacios");
                return;
            }

            // Validación 2: contraseñas coinciden
            if (!password.equals(confirm)) {
                res.sendRedirect(ctx + "/registro?error=error_passwords_no_coinciden");
                return;
            }

            // Validación 3: username disponible
            UsuarioDAO dao = new UsuarioDAO(getServletContext());
            if (dao.existsByUsername(username)) {
                res.sendRedirect(ctx + "/registro?error=error_username_ocupado");
                return;
            }

            // Crear usuario con contraseña hasheada
            Usuario u = new Usuario();
            u.setUsername(username);
            u.setPasswordHash(PasswordUtil.hashPassword(password));
            u.setRol("USER");
            dao.save(u);

            res.sendRedirect(ctx + "/login?msg=registro_exitoso");

        } catch (SQLException e) {
            res.sendRedirect(ctx + "/registro?error=error_interno");
        }
    }
}
```

---

## Módulo 6 — Dashboard y Módulos de Entidades

### 6.1 DashboardServlet

El dashboard muestra conteos de las tres entidades principales. Es un buen ejemplo del flujo MVC completo:

```java
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        try {
            // Modelo: consultar datos
            int clientes     = new ClienteDAO(getServletContext()).count();
            int cuentas      = new CuentaDAO(getServletContext()).count();
            int transacciones = new TransaccionDAO(getServletContext()).count();

            // Pasar datos a la Vista via atributos del request
            req.setAttribute("clienteCount",     clientes);
            req.setAttribute("cuentaCount",      cuentas);
            req.setAttribute("transaccionCount", transacciones);

        } catch (SQLException e) {
            req.setAttribute("errorMessage", "No se pudieron cargar los datos.");
        }

        // Vista: forward a la JSP
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, res);
    }
}
```

### 6.2 dashboard.jsp — sessionScope vs requestScope

```jsp
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!-- sessionScope: datos del usuario autenticado (persisten toda la sesión) -->
<h1>Bienvenido, <c:out value="${sessionScope.username}" /></h1>

<!-- requestScope: datos calculados para esta petición específica -->
<div class="card">
    <div class="card-count">${requestScope.clienteCount}</div>
    <div class="card-label">Clientes</div>
</div>

<div class="card">
    <div class="card-count">${requestScope.cuentaCount}</div>
    <div class="card-label">Cuentas</div>
</div>

<div class="card">
    <div class="card-count">${requestScope.transaccionCount}</div>
    <div class="card-label">Transacciones</div>
</div>
```

**Diferencia entre requestScope y sessionScope:**

| Ámbito | Cuándo usar | Ejemplo |
|---|---|---|
| `requestScope` | Datos calculados para esta vista | conteos del dashboard, lista de clientes |
| `sessionScope` | Datos del usuario autenticado | username, usuarioId, rol |
| `param` | Parámetros de la URL | `?error=credenciales_invalidas` |

### 6.3 Módulos de Clientes, Cuentas y Transacciones

Los tres módulos siguen el mismo patrón. Ejemplo con `ClienteServlet`:

```java
@WebServlet("/clientes")
public class ClienteServlet extends HttpServlet {

    // GET /clientes → listar todos los clientes
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            List<Cliente> clientes = new ClienteDAO(getServletContext()).findAll();
            req.setAttribute("clientes", clientes);
        } catch (SQLException e) {
            req.setAttribute("errorMessage", "No se pudo cargar la lista.");
        }
        req.getRequestDispatcher("/WEB-INF/views/clientes/lista.jsp").forward(req, res);
    }

    // POST /clientes → crear nuevo cliente
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Cliente c = new Cliente();
        c.setNombre(req.getParameter("nombre"));
        c.setApellido(req.getParameter("apellido"));
        c.setDocumento(req.getParameter("documento"));
        c.setEmail(req.getParameter("email"));

        try {
            new ClienteDAO(getServletContext()).save(c);
            res.sendRedirect(req.getContextPath() + "/clientes"); // PRG
        } catch (SQLException e) {
            res.sendRedirect(req.getContextPath() + "/clientes?error=error_creacion");
        }
    }
}
```

### 6.4 clientes/lista.jsp — Iteración con JSTL

```jsp
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!-- c:forEach itera sobre la lista de clientes -->
<c:choose>
    <c:when test="${empty requestScope.clientes}">
        <p>No hay clientes registrados.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
                <tr><th>ID</th><th>Nombre</th><th>Documento</th><th>Email</th></tr>
            </thead>
            <tbody>
                <c:forEach items="${requestScope.clientes}" var="cliente">
                    <tr>
                        <td><c:out value="${cliente.id}" /></td>
                        <td><c:out value="${cliente.nombre}" /> <c:out value="${cliente.apellido}" /></td>
                        <td><c:out value="${cliente.documento}" /></td>
                        <td><c:out value="${cliente.email}" /></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
```

**Conceptos JSTL:**
- `<c:forEach items="${lista}" var="item">` — itera sobre cualquier colección Java
- `<c:choose>/<c:when>/<c:otherwise>` — equivale a `if/else if/else`
- `<c:out value="${...}">` — imprime el valor escapando caracteres HTML (previene XSS)
- `${cliente.nombre}` — EL llama a `cliente.getNombre()` (convención JavaBeans)

---

## Módulo 7 — Mockups de Servicios IWS

### 7.1 ¿Qué es IWS?

IBM Web Services (IWS) es la capa de integración que expone programas RPG del AS400 como servicios web. En un banco real:

```
Aplicación Java → HTTP → IWS → Programa RPG en AS400 → Datos del banco
```

El AS400 retorna XML que la aplicación Java debe parsear con JAXB o StAX.

### 7.2 Mockup de consulta de saldo

En lugar de llamar al AS400 real, el mockup consulta la base de datos H2 local:

```java
@WebServlet("/api/mock/saldo")
public class MockSaldoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setContentType("application/json;charset=UTF-8");
        PrintWriter out = res.getWriter();

        String numeroCuenta = req.getParameter("numeroCuenta");

        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            res.setStatus(400);
            out.print("{\"error\":\"Parámetro numeroCuenta requerido\"}");
            return;
        }

        try {
            // TODO: REEMPLAZAR POR LLAMADA IWS REAL
            // IWSClient client = new IWSClient(AS400_HOST, PORT);
            // String xml = client.call("QCONSALDO", numeroCuenta);
            // Cuenta cuenta = XmlParser.parseSaldoResponse(xml);

            CuentaDAO dao = new CuentaDAO(getServletContext());
            Optional<Cuenta> opt = dao.findByNumeroCuenta(numeroCuenta);

            if (opt.isPresent()) {
                Cuenta c = opt.get();
                res.setStatus(200);
                out.print("{\"numeroCuenta\":\"" + c.getNumeroCuenta() + "\""
                        + ",\"saldo\":" + c.getSaldo()
                        + ",\"moneda\":\"COP\"}");
            } else {
                res.setStatus(404);
                out.print("{\"error\":\"Cuenta no encontrada\"}");
            }

        } catch (SQLException e) {
            res.setStatus(500);
            out.print("{\"error\":\"Error interno del servidor\"}");
        }
    }
}
```

### 7.3 Probar los mockups con curl

```bash
# Consultar saldo de una cuenta existente
curl "http://localhost:8080/tallerJSP/api/mock/saldo?numeroCuenta=001-100001"
# Respuesta: {"numeroCuenta":"001-100001","saldo":5000000.0,"moneda":"COP"}

# Cuenta inexistente
curl "http://localhost:8080/tallerJSP/api/mock/saldo?numeroCuenta=999-999999"
# Respuesta: {"error":"Cuenta no encontrada","numeroCuenta":"999-999999"}

# Registrar una transacción (crédito)
curl -X POST "http://localhost:8080/tallerJSP/api/mock/transaccion" \
     -d "numeroCuenta=001-100001&tipo=credito&monto=500000&descripcion=Deposito"
# Respuesta: {"id":11,"numeroCuenta":"001-100001","tipo":"credito","monto":500000.0,"nuevoSaldo":5500000.0}
```

### 7.4 Cómo se conectaría al AS400 real

Para reemplazar el mockup por una llamada IWS real, se sustituiría el bloque marcado con `TODO`:

```java
// MOCKUP (actual):
Optional<Cuenta> opt = dao.findByNumeroCuenta(numeroCuenta);

// PRODUCCIÓN (IWS real):
String iwsUrl = "http://as400-host:port/iws/ConsultaSaldo";
HttpURLConnection conn = (HttpURLConnection) new URL(iwsUrl).openConnection();
conn.setRequestMethod("GET");
conn.setRequestProperty("numeroCuenta", numeroCuenta);
// Parsear respuesta XML del AS400 con JAXB...
```

---

## Módulo 8 — Docker y Despliegue

### 8.1 Dockerfile multi-stage

El Dockerfile usa dos etapas para mantener la imagen final liviana:

```dockerfile
# Etapa 1: Compilar con Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline    # cachear dependencias
COPY src ./src
RUN mvn -B clean package -DskipTests  # generar tallerJSP.war

# Etapa 2: Solo el runtime (Tomcat + WAR)
FROM tomcat:10.1-jdk17
RUN rm -rf $CATALINA_HOME/webapps/*   # limpiar apps de ejemplo
COPY --from=build /app/target/tallerJSP.war $CATALINA_HOME/webapps/tallerJSP.war
EXPOSE 8080
```

**¿Por qué multi-stage?**
La imagen final solo contiene Tomcat y el WAR — no Maven, no el código fuente, no las dependencias de compilación. Resultado: imagen más pequeña y segura.

### 8.2 docker-compose.yml

```yaml
version: "3.8"
services:
  tallerjsp:
    build:
      context: .          # construir desde tallerjsp/
    image: tallerjsp:latest
    container_name: tallerjsp-app
    ports:
      - "8080:8080"       # host:contenedor
    restart: unless-stopped
```

### 8.3 Comandos útiles

```bash
# Desde la carpeta tallerjsp/

# Construir y levantar
docker-compose up --build

# Levantar en segundo plano
docker-compose up --build -d

# Ver logs en tiempo real
docker logs -f tallerjsp-app

# Detener
docker-compose down

# Ver estado del contenedor
docker ps

# Acceder al contenedor (para depuración)
docker exec -it tallerjsp-app bash
```

### 8.4 ¿Por qué el 404 en http://localhost:8080/?

Tomcat sirve aplicaciones bajo un **context path**. El WAR se llama `tallerJSP.war`, por lo tanto el context path es `/tallerJSP`.

- `http://localhost:8080/` → 404 (no hay aplicación en la raíz)
- `http://localhost:8080/tallerJSP` → redirige a `/tallerJSP/login` ✓
- `http://localhost:8080/tallerJSP/login` → formulario de login ✓

---

## Módulo 9 — Ejercicios Prácticos

### Ejercicio 1 — Explorar el flujo de login (Nivel: Básico)

1. Abre `http://localhost:8080/tallerJSP`
2. Intenta acceder directamente a `http://localhost:8080/tallerJSP/dashboard` sin iniciar sesión — ¿qué pasa?
3. Inicia sesión con `admin` / `admin123`
4. Abre las herramientas del navegador (F12) → pestaña Application → Cookies. Busca la cookie `JSESSIONID`
5. Cierra sesión y verifica que la cookie desaparece

**Preguntas:**
- ¿Qué clase interceptó la petición a `/dashboard` y te redirigió al login?
- ¿Dónde se crea la cookie `JSESSIONID`?

---

### Ejercicio 2 — Agregar un nuevo cliente (Nivel: Básico)

1. Inicia sesión y ve a `http://localhost:8080/tallerJSP/clientes`
2. Usa el formulario para registrar un nuevo cliente con tus datos ficticios
3. Verifica que aparece en la tabla
4. Intenta registrar el mismo documento dos veces — ¿qué error aparece?

**Preguntas:**
- ¿Qué Servlet procesó el formulario?
- ¿Qué restricción de la base de datos impidió el duplicado?

---

### Ejercicio 3 — Probar los mockups IWS (Nivel: Intermedio)

Usa curl o Postman para:

```bash
# 1. Consultar saldo de la cuenta de Carlos
curl "http://localhost:8080/tallerJSP/api/mock/saldo?numeroCuenta=001-100001"

# 2. Hacer un depósito de $1.000.000
curl -X POST "http://localhost:8080/tallerJSP/api/mock/transaccion" \
     -d "numeroCuenta=001-100001&tipo=credito&monto=1000000&descripcion=Deposito taller"

# 3. Consultar el saldo nuevamente — ¿cambió?
curl "http://localhost:8080/tallerJSP/api/mock/saldo?numeroCuenta=001-100001"

# 4. Verificar en la UI: ir a /transacciones y buscar el nuevo movimiento
```

**Preguntas:**
- ¿Por qué estos endpoints no requieren iniciar sesión?
- ¿Dónde en el código se define eso?

---

### Ejercicio 4 — Trazar una petición completa (Nivel: Intermedio)

Abre el código y sigue el flujo de `GET /dashboard`:

1. `AuthFilter.doFilter()` — ¿cómo verifica la sesión?
2. `DashboardServlet.doGet()` — ¿qué DAOs llama?
3. `ClienteDAO.count()` — ¿qué SQL ejecuta?
4. `dashboard.jsp` — ¿cómo accede a `clienteCount`?

Identifica en cada paso si es Controlador, Modelo o Vista.

---

### Ejercicio 5 — Agregar campo "teléfono" a Cliente (Nivel: Avanzado)

Modifica la aplicación para agregar un campo `telefono` a los clientes:

1. **schema.sql** — agregar columna `telefono VARCHAR(20)` a la tabla `CLIENTES`
2. **Cliente.java** — agregar campo `telefono` con getter y setter
3. **ClienteDAO.java** — actualizar `save()` y `mapRow()` para incluir el campo
4. **clientes/lista.jsp** — agregar columna "Teléfono" a la tabla
5. **clientes/lista.jsp** — agregar campo en el formulario de registro
6. **ClienteServlet.java** — leer el parámetro `telefono` en `doPost()`

Reconstruir la imagen Docker:
```bash
docker-compose down
docker-compose up --build -d
```

---

### Ejercicio 6 — Registrar un nuevo usuario y hacer login (Nivel: Básico)

1. Ve a `http://localhost:8080/tallerJSP/registro`
2. Crea un usuario nuevo
3. Inicia sesión con ese usuario
4. Abre `PasswordUtil.java` y verifica cómo se almacena la contraseña
5. Busca en `data.sql` el hash de `admin123` — ¿cuántos caracteres tiene?

---

## Módulo 10 — Referencia Rápida

### Mapa de URLs

| URL | Método | Servlet | Descripción |
|---|---|---|---|
| `/login` | GET | LoginServlet | Mostrar formulario de login |
| `/login` | POST | LoginServlet | Procesar credenciales |
| `/registro` | GET | RegistroServlet | Mostrar formulario de registro |
| `/registro` | POST | RegistroServlet | Crear nuevo usuario |
| `/logout` | GET | LogoutServlet | Cerrar sesión |
| `/dashboard` | GET | DashboardServlet | Panel principal |
| `/clientes` | GET | ClienteServlet | Listar clientes |
| `/clientes` | POST | ClienteServlet | Crear cliente |
| `/cuentas` | GET | CuentaServlet | Listar cuentas |
| `/cuentas` | POST | CuentaServlet | Crear cuenta |
| `/transacciones` | GET | TransaccionServlet | Listar transacciones |
| `/transacciones` | POST | TransaccionServlet | Registrar transacción |
| `/api/mock/saldo` | GET | MockSaldoServlet | Consultar saldo (IWS) |
| `/api/mock/transaccion` | POST | MockTransaccionServlet | Registrar transacción (IWS) |

### Datos de prueba disponibles

| Número de cuenta | Tipo | Saldo | Cliente |
|---|---|---|---|
| `001-100001` | corriente | $5.000.000 | Carlos Ramírez |
| `001-100002` | ahorros | $12.500.000 | Carlos Ramírez |
| `002-200001` | corriente | $3.200.000 | María López |
| `002-200002` | ahorros | $8.750.000 | María López |
| `003-300001` | ahorros | $21.000.000 | Jorge Martínez |

### Comandos Docker de referencia

```bash
docker-compose up --build -d    # construir y levantar
docker-compose down             # detener
docker logs tallerjsp-app       # ver logs
docker logs -f tallerjsp-app    # logs en tiempo real
docker exec -it tallerjsp-app bash  # entrar al contenedor
```

### Estructura de paquetes Java

```
com.tallerjsp.config    → DatabaseConfig (infraestructura)
com.tallerjsp.filter    → AuthFilter (seguridad)
com.tallerjsp.model     → Usuario, Cliente, Cuenta, Transaccion (POJOs)
com.tallerjsp.dao       → BaseDAO, UsuarioDAO, ClienteDAO, CuentaDAO, TransaccionDAO
com.tallerjsp.servlet   → LoginServlet, RegistroServlet, LogoutServlet,
                          DashboardServlet, ClienteServlet, CuentaServlet,
                          TransaccionServlet
com.tallerjsp.api       → MockSaldoServlet, MockTransaccionServlet
com.tallerjsp.util      → PasswordUtil
```

---

*tallerJSP — Taller Didáctico de JSP | Patrón MVC con Servlets, JSP, H2 y Docker*
