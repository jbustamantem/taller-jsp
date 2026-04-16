<%--
    dashboard.jsp — Vista del panel de control del sistema bancario.

    CONCEPTOS PEDAGÓGICOS: sessionScope vs requestScope en EL
    ==========================================================

    En JSP con Expression Language (EL), los datos pueden provenir de distintos
    ámbitos (scopes). Entender la diferencia es fundamental para el patrón MVC:

    1. requestScope
    ---------------
    Contiene los atributos establecidos con request.setAttribute() en el Servlet
    PARA ESTA PETICIÓN ESPECÍFICA. Los datos solo viven durante el ciclo de vida
    de una petición HTTP (desde que llega hasta que se envía la respuesta).

    Ejemplo: DashboardServlet hace:
        request.setAttribute("clienteCount", 5);
    Y la JSP accede con:
        ${requestScope.clienteCount}  ← explícito
        ${clienteCount}               ← implícito (EL busca en todos los ámbitos)

    Cuándo usar requestScope:
    - Datos calculados para mostrar en esta vista (conteos, listas, resultados)
    - Mensajes de error o éxito de la operación actual
    - Cualquier dato que no necesita persistir entre peticiones

    2. sessionScope
    ---------------
    Contiene los atributos establecidos con session.setAttribute() que persisten
    durante TODA LA SESIÓN del usuario (desde el login hasta el logout o timeout).

    Ejemplo: LoginServlet hace:
        session.setAttribute("username", "admin");
        session.setAttribute("usuarioId", 1);
    Y la JSP accede con:
        ${sessionScope.username}  ← explícito (recomendado para claridad)
        ${username}               ← implícito (funciona pero menos claro)

    Cuándo usar sessionScope:
    - Información del usuario autenticado (username, rol, id)
    - Preferencias del usuario que deben persistir entre páginas
    - Datos del carrito de compras, wizard multi-paso, etc.

    REGLA PRÁCTICA:
    - Usa requestScope para datos de la vista actual
    - Usa sessionScope para datos del usuario autenticado
    - Sé explícito con el ámbito para mejorar la legibilidad del código
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard — tallerJSP</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

    <%-- ===== BARRA DE NAVEGACIÓN ===== --%>
    <nav class="nav">
        <div class="nav-brand">tallerJSP — Sistema Bancario</div>
        <ul class="nav-links">
            <%-- Enlace activo al dashboard --%>
            <li><a href="${pageContext.request.contextPath}/dashboard" class="active">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/clientes">Clientes</a></li>
            <li><a href="${pageContext.request.contextPath}/cuentas">Cuentas</a></li>
            <li><a href="${pageContext.request.contextPath}/transacciones">Transacciones</a></li>
            <%--
                Enlace de logout: apunta a LogoutServlet que invalida la sesión
                y redirige a /login. Usar GET es aceptable para este taller;
                en producción se prefiere POST con token CSRF.
            --%>
            <li><a href="${pageContext.request.contextPath}/logout" class="btn-logout">Cerrar Sesión</a></li>
        </ul>
    </nav>

    <div class="container">

        <%-- ===== ENCABEZADO DE BIENVENIDA ===== --%>
        <%--
            sessionScope.username: accedemos EXPLÍCITAMENTE al ámbito de sesión.
            Este valor fue establecido por LoginServlet al autenticar al usuario:
                session.setAttribute("username", usuario.getUsername());
            Persiste durante toda la sesión, por eso lo leemos desde sessionScope
            y no desde requestScope (DashboardServlet no lo pone en el request).
        --%>
        <h1>Bienvenido, <c:out value="${sessionScope.username}" /></h1>
        <p class="subtitle">Panel de control del sistema bancario</p>

        <%-- ===== MENSAJE DE ERROR (si ocurrió un SQLException en el Servlet) ===== --%>
        <%--
            errorMessage viene del requestScope: DashboardServlet lo establece
            con request.setAttribute("errorMessage", "...") solo cuando hay error.
            Si no hay error, este atributo es null y <c:if> no renderiza nada.
        --%>
        <c:if test="${not empty requestScope.errorMessage}">
            <div class="alert alert-error">
                <c:out value="${requestScope.errorMessage}" />
            </div>
        </c:if>

        <%-- ===== TARJETAS DE CONTEO ===== --%>
        <%--
            Los conteos vienen del requestScope: DashboardServlet los establece
            con request.setAttribute("clienteCount", n) para ESTA petición.
            Son datos calculados en el momento, no persisten en la sesión.
        --%>
        <div class="dashboard-cards">

            <div class="card">
                <div class="card-icon">👥</div>
                <div class="card-count">${requestScope.clienteCount}</div>
                <div class="card-label">Clientes</div>
                <a href="${pageContext.request.contextPath}/clientes" class="card-link">Ver todos →</a>
            </div>

            <div class="card">
                <div class="card-icon">🏦</div>
                <div class="card-count">${requestScope.cuentaCount}</div>
                <div class="card-label">Cuentas</div>
                <a href="${pageContext.request.contextPath}/cuentas" class="card-link">Ver todas →</a>
            </div>

            <div class="card">
                <div class="card-icon">💳</div>
                <div class="card-count">${requestScope.transaccionCount}</div>
                <div class="card-label">Transacciones</div>
                <a href="${pageContext.request.contextPath}/transacciones" class="card-link">Ver todas →</a>
            </div>

        </div>

        <%-- ===== NAVEGACIÓN RÁPIDA ===== --%>
        <section class="quick-nav">
            <h2>Acceso rápido</h2>
            <div class="quick-nav-links">
                <a href="${pageContext.request.contextPath}/clientes" class="btn btn-primary">
                    Gestionar Clientes
                </a>
                <a href="${pageContext.request.contextPath}/cuentas" class="btn btn-primary">
                    Gestionar Cuentas
                </a>
                <a href="${pageContext.request.contextPath}/transacciones" class="btn btn-primary">
                    Ver Transacciones
                </a>
            </div>
        </section>

    </div>

</body>
</html>
