<%--
    cuentas/lista.jsp — Vista de listado de cuentas bancarias.

    CONCEPTO PEDAGÓGICO: <c:forEach> con objetos anidados y formateo
    =================================================================

    Esta vista itera sobre una lista de objetos Cuenta usando <c:forEach>.
    Cada objeto Cuenta tiene propiedades simples (id, numeroCuenta, tipo, saldo)
    y una propiedad de relación (clienteId → referencia al cliente propietario).

    Acceso a propiedades con EL:
    - ${cuenta.id}           → cuenta.getId()
    - ${cuenta.numeroCuenta} → cuenta.getNumeroCuenta()
    - ${cuenta.tipo}         → cuenta.getTipo()
    - ${cuenta.saldo}        → cuenta.getSaldo()
    - ${cuenta.clienteId}    → cuenta.getClienteId()

    Nota sobre el saldo:
    El saldo es un double. EL lo muestra con su representación por defecto.
    Para formateo monetario (p. ej. "$ 15.000,00") se usaría la librería
    JSTL fmt: <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
    y luego: <fmt:formatNumber value="${cuenta.saldo}" type="currency" />
    En este taller usamos la representación simple para mantener el foco en MVC.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cuentas — tallerJSP</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

    <%-- ===== BARRA DE NAVEGACIÓN ===== --%>
    <nav class="nav">
        <div class="nav-brand">tallerJSP — Sistema Bancario</div>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/clientes">Clientes</a></li>
            <li><a href="${pageContext.request.contextPath}/cuentas" class="active">Cuentas</a></li>
            <li><a href="${pageContext.request.contextPath}/transacciones">Transacciones</a></li>
            <li><a href="${pageContext.request.contextPath}/logout" class="btn-logout">Cerrar Sesión</a></li>
        </ul>
    </nav>

    <div class="container">
        <h1>Cuentas Bancarias</h1>

        <%-- ===== MENSAJES DE ERROR ===== --%>
        <c:if test="${not empty requestScope.errorMessage}">
            <div class="alert alert-error">
                <c:out value="${requestScope.errorMessage}" />
            </div>
        </c:if>

        <c:if test="${not empty param.error}">
            <div class="alert alert-error">
                No se pudo registrar la cuenta. Verifique que el número de cuenta no esté duplicado
                y que el cliente exista.
            </div>
        </c:if>

        <%-- ===== ENLACE AL FORMULARIO DE NUEVA CUENTA ===== --%>
        <div class="actions-bar">
            <a href="${pageContext.request.contextPath}/WEB-INF/views/cuentas/formulario.jsp"
               class="btn btn-primary">+ Nueva Cuenta</a>
        </div>

        <%-- ===== TABLA DE CUENTAS ===== --%>
        <c:choose>
            <c:when test="${empty requestScope.cuentas}">
                <p class="empty-message">No hay cuentas registradas aún.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Número de Cuenta</th>
                            <th>Tipo</th>
                            <th>Saldo (COP)</th>
                            <th>ID Cliente</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%--
                            Iteramos sobre ${requestScope.cuentas} establecida por CuentaServlet.
                            Cada "cuenta" es un objeto com.tallerjsp.model.Cuenta.
                            EL accede a sus propiedades mediante los getters JavaBeans.
                        --%>
                        <c:forEach items="${requestScope.cuentas}" var="cuenta">
                            <tr>
                                <td><c:out value="${cuenta.id}" /></td>
                                <td><c:out value="${cuenta.numeroCuenta}" /></td>
                                <%--
                                    Mostramos el tipo con primera letra en mayúscula.
                                    En JSTL no hay función capitalize directa; usamos
                                    fn:toUpperCase del taglib functions, o simplemente
                                    mostramos el valor tal como viene de la BD.
                                --%>
                                <td><c:out value="${cuenta.tipo}" /></td>
                                <td><c:out value="${cuenta.saldo}" /></td>
                                <td><c:out value="${cuenta.clienteId}" /></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>

        <%-- ===== FORMULARIO INLINE DE NUEVA CUENTA ===== --%>
        <section class="form-section">
            <h2>Registrar nueva cuenta</h2>
            <form action="${pageContext.request.contextPath}/cuentas" method="post" class="form-card">

                <div class="form-group">
                    <label for="numeroCuenta">Número de Cuenta</label>
                    <input type="text" id="numeroCuenta" name="numeroCuenta" required
                           placeholder="Ej: 001-123456">
                </div>

                <div class="form-group">
                    <label for="tipo">Tipo de Cuenta</label>
                    <%--
                        <select> genera un menú desplegable.
                        El valor del option seleccionado se envía como parámetro "tipo".
                        Los valores "corriente" y "ahorros" coinciden con la restricción
                        CHECK de la base de datos.
                    --%>
                    <select id="tipo" name="tipo" required>
                        <option value="">-- Seleccione --</option>
                        <option value="corriente">Corriente</option>
                        <option value="ahorros">Ahorros</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="saldo">Saldo Inicial (COP)</label>
                    <input type="number" id="saldo" name="saldo" min="0" step="0.01"
                           value="0" placeholder="0.00">
                </div>

                <div class="form-group">
                    <label for="clienteId">ID del Cliente</label>
                    <input type="number" id="clienteId" name="clienteId" required min="1"
                           placeholder="Identificador del cliente propietario">
                </div>

                <button type="submit" class="btn btn-primary">Registrar Cuenta</button>
            </form>
        </section>

    </div>

</body>
</html>
