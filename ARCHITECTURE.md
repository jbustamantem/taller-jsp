# ARCHITECTURE.md — tallerJSP

## Patrón MVC aplicado

tallerJSP implementa el patrón **Modelo-Vista-Controlador (MVC)** clásico de Java EE, donde cada capa tiene una responsabilidad única y bien delimitada:

```
┌─────────────────────────────────────────────────────────────────┐
│                        Navegador / Cliente HTTP                  │
└───────────────────────────┬─────────────────────────────────────┘
                            │ HTTP Request
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Apache Tomcat 10.1 (Docker)                   │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                   AuthFilter (Seguridad)                  │   │
│  │  - Intercepta TODAS las peticiones (urlPattern = /*)     │   │
│  │  - Verifica sesión activa para rutas protegidas          │   │
│  │  - Redirige a /login si no hay sesión                    │   │
│  └──────────────────────┬───────────────────────────────────┘   │
│                         │ (petición autorizada)                  │
│  ┌──────────────────────▼───────────────────────────────────┐   │
│  │              CONTROLADOR — Servlet                        │   │
│  │  - Recibe y valida parámetros HTTP                       │   │
│  │  - Orquesta la lógica de negocio                         │   │
│  │  - Llama a la capa DAO para leer/escribir datos          │   │
│  │  - Establece atributos en request o session              │   │
│  │  - Hace forward a JSP (vista) o redirect HTTP            │   │
│  └──────────┬──────────────────────────┬────────────────────┘   │
│             │                          │                         │
│  ┌──────────▼──────────┐   ┌──────────▼────────────────────┐   │
│  │   VISTA — JSP       │   │   MODELO — DAO + Entidades     │   │
│  │  - Renderiza HTML   │   │  - Acceso a H2 via JDBC        │   │
│  │  - JSTL / EL        │   │  - Entidades POJO              │   │
│  │  - Sin lógica de    │   │  - Transacciones JDBC          │   │
│  │    negocio          │   │  - PreparedStatements          │   │
│  └─────────────────────┘   └───────────────────────────────┘   │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Flujo de una petición HTTP

El siguiente diagrama muestra el recorrido completo de una petición autenticada, desde el navegador hasta la base de datos y de vuelta:

```
Navegador
   │
   │  GET /dashboard
   ▼
AuthFilter
   │  ¿Existe session.getAttribute("usuarioId")?
   │  SÍ → continúa la cadena de filtros
   │  NO → redirect /login
   ▼
DashboardServlet.doGet()
   │
   ├──► ClienteDAO.count()    ──► H2 (SELECT COUNT(*) FROM CLIENTES)
   │                               H2 ──► ResultSet ──► int clienteCount
   │
   ├──► CuentaDAO.count()     ──► H2 (SELECT COUNT(*) FROM CUENTAS)
   │                               H2 ──► ResultSet ──► int cuentaCount
   │
   └──► TransaccionDAO.count() ──► H2 (SELECT COUNT(*) FROM TRANSACCIONES)
                                    H2 ──► ResultSet ──► int transaccionCount
   │
   │  request.setAttribute("clienteCount", ...)
   │  request.setAttribute("cuentaCount", ...)
   │  request.setAttribute("transaccionCount", ...)
   │
   ▼
RequestDispatcher.forward("/WEB-INF/views/dashboard.jsp")
   │
   ▼
dashboard.jsp
   │  Renderiza HTML con JSTL/EL:
   │  ${requestScope.clienteCount}
   │  ${requestScope.cuentaCount}
   │  ${requestScope.transaccionCount}
   │  ${sessionScope.usuarioId}
   │
   ▼
Navegador recibe HTML renderizado (HTTP 200)
```

---

## Rol de cada capa

### Servlet — Controlador

Los Servlets son el corazón del patrón MVC en Java EE. Cada Servlet:

- Mapea una o más rutas HTTP mediante la anotación `@WebServlet`
- Implementa `doGet()` para mostrar formularios o listar datos
- Implementa `doPost()` para procesar formularios y persistir datos
- **No genera HTML directamente** — delega la presentación a las JSP
- Valida todos los parámetros de entrada antes de pasarlos al DAO
- Maneja errores redirigiendo con parámetros `?error=<codigo>`

Servlets del proyecto:

| Servlet | Ruta | Responsabilidad |
|---|---|---|
| `RegistroServlet` | `/registro` | Registro de nuevos usuarios |
| `LoginServlet` | `/login` | Autenticación de usuarios |
| `LogoutServlet` | `/logout` | Cierre de sesión |
| `DashboardServlet` | `/dashboard` | Panel principal con conteos |
| `ClienteServlet` | `/clientes` | CRUD de clientes bancarios |
| `CuentaServlet` | `/cuentas` | CRUD de cuentas bancarias |
| `TransaccionServlet` | `/transacciones` | Registro y consulta de movimientos |
| `MockSaldoServlet` | `/api/mock/saldo` | Mockup IWS — consulta de saldo |
| `MockTransaccionServlet` | `/api/mock/transaccion` | Mockup IWS — registro de transacción |

### JSP — Vista

Las páginas JSP son responsables exclusivamente de la presentación:

- Reciben datos del Servlet a través de atributos del `request` o la `session`
- Usan **JSTL** (Jakarta Standard Tag Library) para lógica de presentación (`<c:if>`, `<c:forEach>`)
- Usan **Expression Language (EL)** para acceder a atributos: `${requestScope.clientes}`
- **No contienen lógica de negocio** ni acceso directo a la base de datos
- Residen en `WEB-INF/views/` para que no sean accesibles directamente desde el navegador

### DAO — Modelo / Acceso a Datos

Las clases DAO (Data Access Object) encapsulan todo el acceso a la base de datos:

- Cada entidad tiene su propio DAO: `UsuarioDAO`, `ClienteDAO`, `CuentaDAO`, `TransaccionDAO`
- Usan `PreparedStatement` parametrizado para prevenir inyección SQL
- Obtienen conexiones del pool centralizado en `DatabaseConfig.getConnection()`
- Retornan entidades POJO o colecciones de entidades, nunca `ResultSet` directamente
- Lanzan `SQLException` que el Servlet captura y maneja

### Filter — Seguridad

`AuthFilter` intercepta todas las peticiones HTTP antes de que lleguen a los Servlets:

- Rutas **públicas** (no requieren sesión): `/login`, `/registro`, `/css/*`, `/api/mock/*`
- Rutas **protegidas** (requieren `session.getAttribute("usuarioId") != null`): todo lo demás
- Si la sesión no existe o expiró, redirige automáticamente a `/login`

### Config — Infraestructura

`DatabaseConfig` es un `@WebListener` que gestiona el ciclo de vida de la base de datos:

- Se ejecuta al arrancar Tomcat (`contextInitialized`)
- Inicializa el pool de conexiones H2 embebida
- Ejecuta `schema.sql` (crea tablas) y `data.sql` (inserta datos de prueba)
- Si la inicialización falla, lanza `RuntimeException` para impedir el arranque
- Se ejecuta al detener Tomcat (`contextDestroyed`) para cerrar el pool

---

## Mockups IWS y conexión con AS400 real

### ¿Qué son los mockups IWS?

En el entorno bancario real, el AS400 expone servicios web mediante **IBM Web Services (IWS)**. Estos servicios permiten a las aplicaciones externas consultar saldos, registrar transacciones y acceder a datos del sistema de registro bancario.

En este taller, los mockups simulan esos servicios usando la base de datos H2 local, permitiendo a los estudiantes entender la interfaz sin necesidad de conectarse a un AS400 real.

### Endpoints mockup disponibles

| Endpoint | Método | Descripción |
|---|---|---|
| `/api/mock/saldo?numeroCuenta=XXX` | GET | Consulta el saldo de una cuenta |
| `/api/mock/transaccion` | POST | Registra un débito o crédito |

### Cómo se conectaría al AS400 real

Para reemplazar un mockup por una llamada real a IWS, se seguirían estos pasos:

1. **Reemplazar la consulta H2** por una llamada HTTP al endpoint IWS del AS400:
   ```java
   // MOCKUP (actual):
   Optional<Cuenta> cuenta = cuentaDAO.findByNumeroCuenta(numeroCuenta);

   // PRODUCCIÓN (IWS real):
   // URL del servicio IWS en el AS400
   String iwsUrl = "http://as400-host:port/iws/saldo?cuenta=" + numeroCuenta;
   HttpURLConnection conn = (HttpURLConnection) new URL(iwsUrl).openConnection();
   // ... parsear respuesta XML/JSON del AS400
   ```

2. **Configurar credenciales IWS** en variables de entorno o `context.xml` de Tomcat (nunca en el código fuente).

3. **Manejar el formato de respuesta AS400**: IWS típicamente retorna XML; se necesitaría un parser (JAXB o DOM) para convertirlo al formato JSON que expone el mockup.

4. **Gestionar timeouts y reintentos**: las llamadas a AS400 pueden tener latencia; se recomienda configurar `connectTimeout` y `readTimeout` en la conexión HTTP.

Los comentarios en el código de `MockSaldoServlet` y `MockTransaccionServlet` marcan exactamente los puntos donde se realizaría esta sustitución.
