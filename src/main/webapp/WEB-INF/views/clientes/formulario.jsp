<%--
    clientes/formulario.jsp — Formulario de registro de nuevo cliente.

    CONCEPTO PEDAGÓGICO: Formularios HTML y el patrón PRG
    ======================================================

    Este formulario envía datos al Servlet mediante HTTP POST.

    Atributos del formulario:
    - action: URL del Servlet que procesará el formulario
              Usamos ${pageContext.request.contextPath} para construir la URL
              correctamente independientemente del contexto de despliegue.
              Ejemplo: si la app está en /tallerJSP, la URL será /tallerJSP/clientes
    - method="post": los datos van en el cuerpo de la petición HTTP (no en la URL)
                     Usar POST para operaciones que modifican datos (crear, actualizar)
                     Usar GET para consultas (buscar, filtrar, paginar)

    Patrón PRG (Post/Redirect/Get):
    ================================
    Cuando el usuario envía el formulario (POST), el Servlet:
    1. Procesa los datos (guarda en BD)
    2. Hace un REDIRECT a GET /clientes (no un forward)
    3. El navegador hace GET /clientes y muestra la lista actualizada

    Sin PRG: si el usuario recarga la página después del POST, el navegador
    pregunta "¿Reenviar datos del formulario?" y podría crear un duplicado.
    Con PRG: al recargar, el navegador repite el GET (inofensivo), no el POST.

    Seguridad — Prevención de XSS:
    ================================
    Los valores de los campos de entrada deben escaparse al mostrarlos.
    En este formulario no hay valores pre-rellenados, pero si los hubiera
    (p. ej. para edición), se usaría <c:out value="${cliente.nombre}" />
    en lugar de ${cliente.nombre} directamente en el atributo value.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nuevo Cliente — tallerJSP</title>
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
        <h1>Registrar Nuevo Cliente</h1>

        <%--
            action="${pageContext.request.contextPath}/clientes":
            Construye la URL absoluta del contexto. Si la app está desplegada
            en /tallerJSP, la acción será /tallerJSP/clientes.
            Esto es más robusto que usar rutas relativas como "../clientes".
        --%>
        <form action="${pageContext.request.contextPath}/clientes" method="post" class="form-card">

            <%--
                Cada campo del formulario corresponde a un parámetro que el Servlet
                leerá con request.getParameter("nombre"), request.getParameter("apellido"), etc.
                El atributo "name" del input es el nombre del parámetro HTTP.
            --%>
            <div class="form-group">
                <label for="nombre">Nombre <span class="required">*</span></label>
                <input type="text"
                       id="nombre"
                       name="nombre"
                       required
                       placeholder="Nombre del cliente"
                       autocomplete="given-name">
            </div>

            <div class="form-group">
                <label for="apellido">Apellido <span class="required">*</span></label>
                <input type="text"
                       id="apellido"
                       name="apellido"
                       required
                       placeholder="Apellido del cliente"
                       autocomplete="family-name">
            </div>

            <div class="form-group">
                <label for="documento">Documento de Identidad <span class="required">*</span></label>
                <%--
                    El documento debe ser único en la BD (restricción UNIQUE).
                    Si se intenta registrar un documento duplicado, el DAO lanzará
                    SQLException y el Servlet redirigirá con ?error=error_creacion.
                --%>
                <input type="text"
                       id="documento"
                       name="documento"
                       required
                       placeholder="Cédula, NIT o pasaporte">
            </div>

            <div class="form-group">
                <label for="email">Correo Electrónico <span class="required">*</span></label>
                <%--
                    type="email" activa la validación del navegador para el formato
                    de email. El email también debe ser único en la BD.
                --%>
                <input type="email"
                       id="email"
                       name="email"
                       required
                       placeholder="correo@ejemplo.com"
                       autocomplete="email">
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Registrar Cliente</button>
                <a href="${pageContext.request.contextPath}/clientes" class="btn">Cancelar</a>
            </div>

        </form>

        <p class="form-note"><span class="required">*</span> Campos obligatorios</p>
    </div>

</body>
</html>
