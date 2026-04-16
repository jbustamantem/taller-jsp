<%--
    transacciones/lista.jsp — Vista de listado de transacciones financieras.

    CONCEPTO PEDAGÓGICO: Formateo de fechas y números con JSTL fmt
    ==============================================================

    Las transacciones tienen campos de tipo especial:
    - fechaTransaccion: LocalDateTime → requiere formateo para mostrar
    - monto: double → puede requerir formateo monetario
    - tipo: "debito"/"credito" → podemos aplicar estilos CSS condicionales

    Formateo de fechas con JSTL fmt (no implementado aquí por simplicidad):
        <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
        <fmt:formatDate value="${transaccion.fechaTransaccion}" pattern="dd/MM/yyyy HH:mm" />
    Nota: fmt:formatDate trabaja con java.util.Date, no con LocalDateTime.
    Para LocalDateTime se necesita convertir o usar ${transaccion.fechaTransaccion}
    que llama a LocalDateTime.toString() → "2024-01-15T10:30:00"

    Estilos condicionales con <c:choose>:
        <c:choose>
            <c:when test="${transaccion.tipo eq 'credito'}">
                <td class="monto-credito">+${transaccion.monto}</td>
            </c:when>
            <c:otherwise>
                <td class="monto-debito">-${transaccion.monto}</td>
            </c:otherwise>
        </c:choose>

    Inmutabilidad de transacciones:
    Las transacciones son registros contables inmutables. Por eso esta vista
    solo tiene operación de LECTURA (no hay botones de editar/eliminar).
    Solo se puede CREAR nuevas transacciones, no modificar las existentes.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Transacciones — tallerJSP</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

    <%-- ===== BARRA DE NAVEGACIÓN ===== --%>
    <nav class="nav">
        <div class="nav-brand">tallerJSP — Sistema Bancario</div>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/clientes">Clientes</a></li>
            <li><a href="${pageContext.request.contextPath}/cuentas">Cuentas</a></li>
            <li><a href="${pageContext.request.contextPath}/transacciones" class="active">Transacciones</a></li>
            <li><a href="${pageContext.request.contextPath}/logout" class="btn-logout">Cerrar Sesión</a></li>
        </ul>
    </nav>

    <div class="container">
        <h1>Transacciones</h1>

        <%-- ===== MENSAJES DE ERROR ===== --%>
        <c:if test="${not empty requestScope.errorMessage}">
            <div class="alert alert-error">
                <c:out value="${requestScope.errorMessage}" />
            </div>
        </c:if>

        <c:if test="${not empty param.error}">
            <div class="alert alert-error">
                No se pudo registrar la transacción. Verifique que la cuenta exista y el monto sea válido.
            </div>
        </c:if>

        <%-- ===== TABLA DE TRANSACCIONES ===== --%>
        <c:choose>
            <c:when test="${empty requestScope.transacciones}">
                <p class="empty-message">No hay transacciones registradas aún.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>ID Cuenta</th>
                            <th>Tipo</th>
                            <th>Monto (COP)</th>
                            <th>Descripción</th>
                            <th>Fecha</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%--
                            Iteramos sobre ${requestScope.transacciones} establecida por TransaccionServlet.
                            Las transacciones vienen ordenadas por fecha DESC (más recientes primero).
                            Cada "transaccion" es un objeto com.tallerjsp.model.Transaccion.
                        --%>
                        <c:forEach items="${requestScope.transacciones}" var="transaccion">
                            <tr>
                                <td><c:out value="${transaccion.id}" /></td>
                                <td><c:out value="${transaccion.cuentaId}" /></td>
                                <%--
                                    Aplicamos clase CSS según el tipo de transacción
                                    para diferenciar visualmente débitos y créditos.
                                --%>
                                <td>
                                    <c:choose>
                                        <c:when test="${transaccion.tipo eq 'credito'}">
                                            <span class="tipo-credito"><c:out value="${transaccion.tipo}" /></span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="tipo-debito"><c:out value="${transaccion.tipo}" /></span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><c:out value="${transaccion.monto}" /></td>
                                <td><c:out value="${transaccion.descripcion}" /></td>
                                <%--
                                    fechaTransaccion es LocalDateTime.
                                    toString() produce formato ISO: "2024-01-15T10:30:00"
                                    Para formato personalizado se necesitaría JSTL fmt
                                    o un método helper en el modelo.
                                --%>
                                <td><c:out value="${transaccion.fechaTransaccion}" /></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>

        <%-- ===== FORMULARIO DE NUEVA TRANSACCIÓN ===== --%>
        <section class="form-section">
            <h2>Registrar nueva transacción</h2>
            <form action="${pageContext.request.contextPath}/transacciones" method="post" class="form-card">

                <div class="form-group">
                    <label for="cuentaId">ID de la Cuenta</label>
                    <input type="number" id="cuentaId" name="cuentaId" required min="1"
                           placeholder="Identificador de la cuenta">
                </div>

                <div class="form-group">
                    <label for="tipo">Tipo de Transacción</label>
                    <select id="tipo" name="tipo" required>
                        <option value="">-- Seleccione --</option>
                        <option value="credito">Crédito (depósito/abono)</option>
                        <option value="debito">Débito (retiro/cargo)</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="monto">Monto (COP)</label>
                    <input type="number" id="monto" name="monto" required min="0.01" step="0.01"
                           placeholder="Monto positivo de la transacción">
                </div>

                <div class="form-group">
                    <label for="descripcion">Descripción (opcional)</label>
                    <input type="text" id="descripcion" name="descripcion"
                           placeholder="Concepto o motivo de la transacción">
                </div>

                <button type="submit" class="btn btn-primary">Registrar Transacción</button>
            </form>
        </section>

    </div>

</body>
</html>
