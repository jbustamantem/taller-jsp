<%--
    cuentas/formulario.jsp — Formulario de registro de nueva cuenta bancaria.

    CONCEPTO PEDAGÓGICO: Formularios con <select> y validación de tipos
    ====================================================================

    Este formulario introduce el elemento <select> para campos con valores
    predefinidos (tipo de cuenta: corriente/ahorros).

    Ventajas de <select> sobre <input type="text"> para valores enumerados:
    - Restringe las opciones al conjunto válido (no se puede ingresar "otro")
    - Mejora la experiencia de usuario (no necesita recordar los valores)
    - Los valores del <option> coinciden exactamente con los valores de la BD

    Validación en capas:
    1. HTML5: required, type="number", min="0" → validación en el navegador
    2. Servlet: parseo de parámetros, manejo de NumberFormatException
    3. Base de datos: restricción CHECK (tipo IN ('corriente','ahorros'))

    Relación entre entidades:
    Una cuenta pertenece a un cliente (clienteId es FK → CLIENTES.id).
    En una aplicación completa, el campo clienteId sería un <select> poblado
    con los clientes existentes. Aquí usamos un input numérico por simplicidad.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nueva Cuenta — tallerJSP</title>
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
        <h1>Registrar Nueva Cuenta</h1>

        <form action="${pageContext.request.contextPath}/cuentas" method="post" class="form-card">

            <div class="form-group">
                <label for="numeroCuenta">Número de Cuenta <span class="required">*</span></label>
                <input type="text"
                       id="numeroCuenta"
                       name="numeroCuenta"
                       required
                       placeholder="Ej: 001-123456">
            </div>

            <div class="form-group">
                <label for="tipo">Tipo de Cuenta <span class="required">*</span></label>
                <%--
                    <select> con los valores permitidos por la restricción CHECK de la BD.
                    El value del <option> es lo que se envía como parámetro HTTP "tipo".
                    El texto entre las etiquetas es lo que ve el usuario.
                    Los valores "corriente" y "ahorros" deben coincidir exactamente
                    con los valores del CHECK constraint en schema.sql.
                --%>
                <select id="tipo" name="tipo" required>
                    <option value="">-- Seleccione el tipo --</option>
                    <option value="corriente">Corriente</option>
                    <option value="ahorros">Ahorros</option>
                </select>
            </div>

            <div class="form-group">
                <label for="saldo">Saldo Inicial (COP)</label>
                <%--
                    type="number" con step="0.01" permite decimales.
                    min="0" previene saldos negativos en el formulario.
                    El Servlet parsea este valor con Double.parseDouble().
                --%>
                <input type="number"
                       id="saldo"
                       name="saldo"
                       min="0"
                       step="0.01"
                       value="0"
                       placeholder="0.00">
            </div>

            <div class="form-group">
                <label for="clienteId">ID del Cliente Propietario <span class="required">*</span></label>
                <%--
                    En una aplicación completa, este campo sería un <select>
                    poblado dinámicamente con los clientes existentes.
                    Aquí usamos un input numérico para mantener el foco en MVC.
                    El Servlet parsea este valor con Integer.parseInt().
                --%>
                <input type="number"
                       id="clienteId"
                       name="clienteId"
                       required
                       min="1"
                       placeholder="Identificador del cliente">
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Registrar Cuenta</button>
                <a href="${pageContext.request.contextPath}/cuentas" class="btn">Cancelar</a>
            </div>

        </form>

        <p class="form-note"><span class="required">*</span> Campos obligatorios</p>
    </div>

</body>
</html>
