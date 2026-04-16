<%--
    registro.jsp — Vista del formulario de registro de nuevos usuarios.

    DIRECTIVAS JSP:
    ===============
    Las directivas (<%@ ... %>) son instrucciones al compilador JSP que se
    procesan en tiempo de compilación, antes de que la página se convierta
    en un Servlet Java. No generan salida HTML directamente.

    1. <%@ page ... %>  — Configura propiedades de la página JSP:
       - contentType: define el tipo MIME y la codificación de la respuesta HTTP.
         "text/html;charset=UTF-8" indica que el contenido es HTML y que los
         caracteres se codifican en UTF-8 (soporta tildes, ñ, etc.).
       - pageEncoding: codificación del archivo fuente .jsp en disco.

    2. <%@ taglib ... %> — Importa una biblioteca de etiquetas (Tag Library).
       - prefix="c": el prefijo que usaremos para invocar las etiquetas JSTL Core.
       - uri="jakarta.tags.core": identificador de la biblioteca JSTL Core en
         Jakarta EE 9+. En versiones anteriores era "http://java.sun.com/jsp/jstl/core".
       JSTL (Jakarta Standard Tag Library) proporciona etiquetas para lógica de
       presentación (condicionales, bucles, etc.) sin usar scriptlets Java (<% %>).

    EXPRESSION LANGUAGE (EL):
    =========================
    La sintaxis ${...} es Expression Language. Permite acceder a datos del
    contexto (parámetros, atributos de request/session/application) de forma
    declarativa, sin código Java. Por ejemplo:
    - ${param.error}          → request.getParameter("error")
    - ${sessionScope.username} → session.getAttribute("username")
    - ${pageContext.request.contextPath} → el contexto de despliegue (/tallerJSP)
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Registro — tallerJSP</title>
    <%--
        ${pageContext.request.contextPath} es Expression Language que retorna
        el contexto de despliegue de la aplicación (ej: "/tallerJSP").
        Usarlo en las URLs garantiza que los enlaces funcionen correctamente
        independientemente de dónde esté desplegada la aplicación.
    --%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css">
</head>
<body>
    <div class="container">
        <h1>Registro de Usuario</h1>
        <p class="subtitle">Sistema Bancario tallerJSP</p>

        <%--
            JSTL <c:if> — Condicional simple.
            Evalúa la expresión EL en el atributo "test". Si es verdadera,
            renderiza el contenido del cuerpo de la etiqueta.

            "not empty param.error" es verdadero cuando el parámetro "error"
            existe en la URL (ej: /registro?error=error_campos_vacios) y no
            está vacío. Equivale a: request.getParameter("error") != null && !...isEmpty()

            Esto implementa el patrón PRG (Post/Redirect/Get): el Servlet redirige
            con un parámetro de error en la URL, y la JSP lo lee para mostrar
            el mensaje apropiado sin necesidad de atributos en el request.
        --%>
        <c:if test="${not empty param.error}">
            <div class="alert alert-error">
                <%--
                    <c:choose> es el equivalente JSTL de if/else if/else.
                    Evalúa cada <c:when> en orden y ejecuta el primero cuyo
                    "test" sea verdadero. <c:otherwise> se ejecuta si ningún
                    <c:when> fue verdadero.

                    param.error accede al parámetro "error" de la URL mediante EL.
                    El operador "eq" compara cadenas (equivale a .equals() en Java).
                --%>
                <c:choose>
                    <c:when test="${param.error eq 'error_campos_vacios'}">
                        Todos los campos son obligatorios. Por favor, completa el formulario.
                    </c:when>
                    <c:when test="${param.error eq 'error_passwords_no_coinciden'}">
                        Las contraseñas no coinciden. Por favor, verifica que ambas sean iguales.
                    </c:when>
                    <c:when test="${param.error eq 'error_username_ocupado'}">
                        El nombre de usuario no está disponible. Por favor, elige otro.
                    </c:when>
                    <c:when test="${param.error eq 'error_interno'}">
                        Ocurrió un error interno. Por favor, intenta nuevamente más tarde.
                    </c:when>
                    <c:otherwise>
                        Ocurrió un error inesperado. Por favor, intenta nuevamente.
                    </c:otherwise>
                </c:choose>
            </div>
        </c:if>

        <%--
            Formulario HTML con method="post" para enviar las credenciales.
            action apunta al Servlet RegistroServlet mediante la URL /registro.
            Se usa ${pageContext.request.contextPath} para construir la URL
            correcta independientemente del contexto de despliegue.

            method="post" es importante por seguridad: los datos del formulario
            (incluyendo la contraseña) se envían en el cuerpo de la petición HTTP,
            no en la URL (como haría method="get"). Esto evita que la contraseña
            aparezca en el historial del navegador o en los logs del servidor.
        --%>
        <form action="${pageContext.request.contextPath}/registro" method="post" class="form-card">

            <div class="form-group">
                <label for="username">Nombre de usuario</label>
                <%--
                    Se pre-rellena el campo username con el valor enviado anteriormente
                    (si existe en los parámetros de la URL) para mejorar la UX.
                    param.username accede a request.getParameter("username") mediante EL.
                    Nota: esto solo funciona si el Servlet redirige con el username en la URL,
                    lo cual no hacemos por seguridad. El campo quedará vacío en caso de error.
                --%>
                <input type="text"
                       id="username"
                       name="username"
                       placeholder="Ej: juan.perez"
                       required
                       autocomplete="username">
            </div>

            <div class="form-group">
                <label for="password">Contraseña</label>
                <%--
                    type="password" hace que el navegador oculte los caracteres
                    mientras el usuario escribe. Es una medida básica de seguridad
                    visual (shoulder surfing protection).
                --%>
                <input type="password"
                       id="password"
                       name="password"
                       placeholder="Mínimo 6 caracteres"
                       required
                       autocomplete="new-password">
            </div>

            <div class="form-group">
                <label for="confirmPassword">Confirmar contraseña</label>
                <input type="password"
                       id="confirmPassword"
                       name="confirmPassword"
                       placeholder="Repite la contraseña"
                       required
                       autocomplete="new-password">
            </div>

            <button type="submit" class="btn btn-primary">Registrarse</button>
        </form>

        <p class="form-footer">
            ¿Ya tienes cuenta?
            <%--
                Enlace a la página de login usando contextPath para portabilidad.
                <c:url> también podría usarse aquí para construir URLs con
                codificación automática, pero para URLs simples el EL es suficiente.
            --%>
            <a href="${pageContext.request.contextPath}/login">Inicia sesión aquí</a>
        </p>
    </div>
</body>
</html>
