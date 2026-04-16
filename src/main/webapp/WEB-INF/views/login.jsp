<%--
    login.jsp — Vista del formulario de inicio de sesión.

    DIRECTIVAS JSP:
    ===============
    Las directivas se procesan en tiempo de compilación (cuando Tomcat convierte
    la JSP en un Servlet Java). No generan salida HTML directamente.

    <%@ page contentType="text/html;charset=UTF-8" %>
    Define el tipo MIME y la codificación de la respuesta HTTP. Equivale a
    llamar response.setContentType("text/html;charset=UTF-8") en un Servlet.

    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    Importa la biblioteca JSTL Core. Sin esta directiva, las etiquetas <c:if>,
    <c:choose>, etc. no serían reconocidas por el compilador JSP.

    EXPRESSION LANGUAGE (EL) — Conceptos clave:
    ============================================
    EL permite acceder a datos del contexto de forma declarativa:

    Ámbitos de búsqueda (en orden de prioridad):
    1. pageScope    — atributos del objeto PageContext (solo esta página)
    2. requestScope — atributos del HttpServletRequest (esta petición)
    3. sessionScope — atributos del HttpSession (toda la sesión del usuario)
    4. applicationScope — atributos del ServletContext (toda la aplicación)

    Objetos implícitos de EL:
    - param          → Map de parámetros de la URL/formulario (getParameter)
    - paramValues    → Map de parámetros con múltiples valores
    - header         → Map de cabeceras HTTP
    - sessionScope   → Map de atributos de sesión
    - pageContext    → Objeto PageContext con acceso a request, response, session

    Operadores EL:
    - eq  → igual (==)
    - ne  → distinto (!=)
    - lt  → menor que (<)
    - gt  → mayor que (>)
    - and → y lógico (&&)
    - or  → o lógico (||)
    - not → negación (!)
    - empty → verdadero si null, cadena vacía, colección vacía o array vacío
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar Sesión — tallerJSP</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
    <div class="container">
        <h1>Iniciar Sesión</h1>
        <p class="subtitle">Sistema Bancario tallerJSP</p>

        <%--
            MENSAJE DE ÉXITO — Registro exitoso
            ====================================
            <c:if test="..."> evalúa la expresión EL. Si es verdadera, renderiza
            el contenido del cuerpo.

            param.msg accede a request.getParameter("msg") mediante EL.
            El operador "eq" compara la cadena con 'registro_exitoso'.

            Este mensaje aparece cuando el usuario llega desde el registro exitoso:
            RegistroServlet redirige a /login?msg=registro_exitoso
            y esta JSP detecta el parámetro para mostrar la confirmación.

            Patrón de diseño: el Servlet comunica el resultado a la JSP mediante
            parámetros de URL (para redirects) o atributos de request (para forwards).
            Aquí usamos parámetros de URL porque el Servlet hace un redirect.
        --%>
        <c:if test="${param.msg eq 'registro_exitoso'}">
            <div class="alert alert-success">
                Registro exitoso. Puede iniciar sesión.
            </div>
        </c:if>

        <%--
            MENSAJE DE ERROR — Credenciales inválidas u otros errores
            ==========================================================
            "not empty param.error" es verdadero cuando el parámetro "error"
            existe en la URL y no está vacío.

            PRINCIPIO DE SEGURIDAD IMPORTANTE:
            El mensaje de error es SIEMPRE genérico: "Usuario o contraseña incorrectos".
            No se indica si el username no existe o si la contraseña es incorrecta.
            Esto previene ataques de enumeración de usuarios (user enumeration):
            un atacante no puede saber si un username existe en el sistema
            basándose en el mensaje de error.

            LoginServlet siempre redirige con el mismo código "credenciales_invalidas"
            tanto para username inexistente como para contraseña incorrecta.
        --%>
        <c:if test="${not empty param.error}">
            <div class="alert alert-error">
                <%--
                    Para errores de credenciales, mostramos siempre el mismo mensaje
                    genérico independientemente del código de error específico.
                    Para error_interno mostramos un mensaje diferente.
                --%>
                <c:choose>
                    <c:when test="${param.error eq 'error_interno'}">
                        Ocurrió un error interno. Por favor, intenta nuevamente más tarde.
                    </c:when>
                    <c:otherwise>
                        <%-- Mensaje genérico para credenciales_invalidas y cualquier otro error --%>
                        Usuario o contraseña incorrectos.
                    </c:otherwise>
                </c:choose>
            </div>
        </c:if>

        <%--
            Formulario de login con method="post".
            Las credenciales se envían en el cuerpo de la petición HTTP (no en la URL)
            para evitar que aparezcan en el historial del navegador o en los logs.
        --%>
        <form action="${pageContext.request.contextPath}/login" method="post" class="form-card">

            <div class="form-group">
                <label for="username">Nombre de usuario</label>
                <input type="text"
                       id="username"
                       name="username"
                       placeholder="Tu nombre de usuario"
                       required
                       autocomplete="username">
            </div>

            <div class="form-group">
                <label for="password">Contraseña</label>
                <%--
                    type="password" oculta los caracteres mientras el usuario escribe.
                    autocomplete="current-password" permite que el gestor de contraseñas
                    del navegador rellene automáticamente este campo.
                --%>
                <input type="password"
                       id="password"
                       name="password"
                       placeholder="Tu contraseña"
                       required
                       autocomplete="current-password">
            </div>

            <button type="submit" class="btn btn-primary">Iniciar Sesión</button>
        </form>

        <p class="form-footer">
            ¿No tienes cuenta?
            <a href="${pageContext.request.contextPath}/registro">Regístrate aquí</a>
        </p>
    </div>
</body>
</html>
