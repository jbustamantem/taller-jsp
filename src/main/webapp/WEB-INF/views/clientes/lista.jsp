<%--
    clientes/lista.jsp — Vista de listado de clientes bancarios.

    CONCEPTO PEDAGÓGICO: <c:forEach> — Iteración sobre colecciones en JSTL
    ========================================================================

    <c:forEach> es la etiqueta JSTL para iterar sobre colecciones (List, Set,
    arrays, Map, etc.). Equivale a un bucle for-each en Java.

    Sintaxis básica:
        <c:forEach items="${coleccion}" var="elemento">
            <!-- cuerpo: accede a ${elemento.propiedad} -->
        </c:forEach>

    Atributos principales:
    - items: la colección a iterar (expresión EL que devuelve Iterable)
    - var:   nombre de la variable de iteración (accesible en el cuerpo)
    - begin: índice de inicio (opcional, para arrays/listas)
    - end:   índice de fin (opcional)
    - step:  paso de incremento (opcional, por defecto 1)
    - varStatus: variable con información del estado de la iteración
                 (index, count, first, last, current)

    Ejemplo con varStatus:
        <c:forEach items="${clientes}" var="c" varStatus="status">
            <tr class="${status.even ? 'fila-par' : 'fila-impar'}">
                <td>${status.count}</td>  ← número de iteración (1-based)
                <td>${c.nombre}</td>
            </tr>
        </c:forEach>

    Acceso a propiedades del objeto:
    EL usa la convención JavaBeans: ${cliente.nombre} llama a cliente.getNombre().
    No se accede directamente al campo privado, sino al getter público.

    Diferencia con scriptlets Java (<%...%>):
    - JSTL: <c:forEach items="${clientes}" var="c"> → declarativo, legible
    - Scriptlet: <% for(Cliente c : clientes) { %> → imperativo, mezcla Java con HTML
    Las buenas prácticas modernas prefieren JSTL sobre scriptlets.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Clientes — tallerJSP</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>

    <%-- ===== BARRA DE NAVEGACIÓN ===== --%>
    <nav class="nav">
        <div class="nav-brand">tallerJSP — Sistema Bancario</div>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/clientes" class="active">Clientes</a></li>
            <li><a href="${pageContext.request.contextPath}/cuentas">Cuentas</a></li>
            <li><a href="${pageContext.request.contextPath}/transacciones">Transacciones</a></li>
            <li><a href="${pageContext.request.contextPath}/logout" class="btn-logout">Cerrar Sesión</a></li>
        </ul>
    </nav>

    <div class="container">
        <h1>Clientes</h1>

        <%-- ===== MENSAJE DE ERROR ===== --%>
        <c:if test="${not empty requestScope.errorMessage}">
            <div class="alert alert-error">
                <c:out value="${requestScope.errorMessage}" />
            </div>
        </c:if>

        <%-- ===== MENSAJE DE ERROR DE CREACIÓN (parámetro URL) ===== --%>
        <c:if test="${not empty param.error}">
            <div class="alert alert-error">
                No se pudo registrar el cliente. Verifique que el documento y email no estén duplicados.
            </div>
        </c:if>

        <%-- ===== ENLACE AL FORMULARIO DE NUEVO CLIENTE ===== --%>
        <div class="actions-bar">
            <a href="${pageContext.request.contextPath}/WEB-INF/views/clientes/formulario.jsp"
               class="btn btn-primary">+ Nuevo Cliente</a>
        </div>

        <%-- ===== TABLA DE CLIENTES ===== --%>
        <%--
            Verificamos si la lista está vacía antes de renderizar la tabla.
            ${empty requestScope.clientes} es true si la lista es null o vacía.
        --%>
        <c:choose>
            <c:when test="${empty requestScope.clientes}">
                <p class="empty-message">No hay clientes registrados aún.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Apellido</th>
                            <th>Documento</th>
                            <th>Email</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%--
                            <c:forEach> itera sobre la lista de clientes.
                            - items="${requestScope.clientes}": la lista establecida por ClienteServlet
                            - var="cliente": nombre de la variable para cada elemento
                            - ${cliente.nombre}: EL llama a cliente.getNombre() (convención JavaBeans)
                            - <c:out value="...">: escapa caracteres HTML para prevenir XSS
                        --%>
                        <c:forEach items="${requestScope.clientes}" var="cliente">
                            <tr>
                                <td><c:out value="${cliente.id}" /></td>
                                <td><c:out value="${cliente.nombre}" /></td>
                                <td><c:out value="${cliente.apellido}" /></td>
                                <td><c:out value="${cliente.documento}" /></td>
                                <td><c:out value="${cliente.email}" /></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>

        <%-- ===== FORMULARIO INLINE DE NUEVO CLIENTE ===== --%>
        <%--
            Incluimos el formulario directamente en la lista para facilitar
            el acceso. También existe como vista separada en formulario.jsp.
        --%>
        <section class="form-section">
            <h2>Registrar nuevo cliente</h2>
            <form action="${pageContext.request.contextPath}/clientes" method="post" class="form-card">

                <div class="form-group">
                    <label for="nombre">Nombre</label>
                    <input type="text" id="nombre" name="nombre" required placeholder="Nombre del cliente">
                </div>

                <div class="form-group">
                    <label for="apellido">Apellido</label>
                    <input type="text" id="apellido" name="apellido" required placeholder="Apellido del cliente">
                </div>

                <div class="form-group">
                    <label for="documento">Documento</label>
                    <input type="text" id="documento" name="documento" required placeholder="Número de documento">
                </div>

                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" required placeholder="correo@ejemplo.com">
                </div>

                <button type="submit" class="btn btn-primary">Registrar Cliente</button>
            </form>
        </section>

    </div>

</body>
</html>
