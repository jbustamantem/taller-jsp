# tallerJSP — Taller Didáctico de JSP

## Descripción

**tallerJSP** es una aplicación web didáctica que replica el contexto tecnológico de un banco que opera sobre AS400 e integra servicios mediante IBM Web Services (IWS). El objetivo pedagógico es enseñar el patrón MVC clásico con **Servlets** y **JSP** en un entorno Java EE realista, desplegado en **Apache Tomcat 10.1** dentro de un contenedor **Docker**.

La aplicación gestiona tres entidades bancarias principales — clientes, cuentas y transacciones — e incluye mockups de servicios IWS para ilustrar cómo se integraría con un AS400 real. El módulo inicial cubre el registro y autenticación de usuarios.

Todo el código reside íntegramente dentro de esta subcarpeta (`tallerjsp/`) para garantizar el aislamiento total respecto a otras aplicaciones del workspace.

---

## Tecnologías

| Tecnología | Versión | Rol |
|---|---|---|
| Java | 17 | Lenguaje de programación |
| Jakarta Servlet API | 6.0 | Controladores MVC |
| Jakarta JSTL | 3.0 | Vistas JSP |
| Apache Tomcat | 10.1 | Servidor de aplicaciones |
| H2 Database | 2.2.x | Base de datos embebida |
| Maven | 3.x | Gestión de dependencias y build |
| Docker | 24+ | Contenerización |
| JUnit 5 | 5.10.x | Pruebas unitarias |
| jqwik | 1.8.x | Property-based testing |
| Mockito | 5.x | Mocking en pruebas |
| AssertJ | 3.x | Aserciones fluidas |

---

## Prerrequisitos

- **Docker** 24+ y **Docker Compose** v2 (para ejecutar con contenedor)
- **Maven** 3.9+ (para compilar y ejecutar pruebas localmente)
- **JDK 17** (para desarrollo local sin Docker)

---

## Estructura del proyecto

```
tallerjsp/
├── Dockerfile                          # Imagen Docker basada en tomcat:10.1-jdk17
├── docker-compose.yml                  # Servicio Docker Compose
├── pom.xml                             # Configuración Maven
├── README.md                           # Este archivo
├── ARCHITECTURE.md                     # Descripción del patrón MVC y flujo HTTP
├── .gitignore
└── src/
    └── main/
        ├── java/
        │   └── com/tallerjsp/
        │       ├── config/             # DatabaseConfig (pool H2 + inicialización)
        │       ├── filter/             # AuthFilter (seguridad de rutas)
        │       ├── model/              # POJOs: Usuario, Cliente, Cuenta, Transaccion
        │       ├── dao/                # Capa de acceso a datos (JDBC + H2)
        │       ├── servlet/            # Controladores MVC
        │       └── api/                # Mockups de servicios IWS
        ├── resources/
        │   ├── schema.sql              # DDL de tablas
        │   └── data.sql                # Datos de prueba
        └── webapp/
            ├── WEB-INF/
            │   ├── web.xml             # Configuración de sesión (timeout 30 min)
            │   └── views/              # Vistas JSP (login, registro, dashboard, etc.)
            └── css/
                └── styles.css
```

---

## Cómo ejecutar

### Con Docker (recomendado)

```bash
# Desde dentro de la carpeta tallerjsp/
cd tallerjsp

# Construir la imagen y levantar el contenedor
docker-compose up --build

# La aplicación estará disponible en:
# http://localhost:8080/tallerJSP
```

Para detener el contenedor:

```bash
docker-compose down
```

### Sin Docker (desarrollo local)

Requiere JDK 17 y Maven 3.9+ instalados localmente.

```bash
# Desde dentro de la carpeta tallerjsp/
cd tallerjsp

# Compilar y empaquetar
mvn clean package

# Ejecutar pruebas
mvn test

# Desplegar el WAR generado en un Tomcat 10.1 local:
# Copiar target/tallerJSP.war al directorio webapps/ de Tomcat
cp target/tallerJSP.war /ruta/a/tomcat/webapps/
```

---

## Datos de prueba

Al arrancar la aplicación, la base de datos H2 se inicializa automáticamente con:

- **3 clientes** de ejemplo con datos bancarios ficticios
- **5 cuentas** (corriente y ahorros) asociadas a los clientes
- **10 transacciones** (débitos y créditos) distribuidas entre las cuentas
- **2 usuarios** de prueba:
  - `admin` / `admin123` — rol ADMIN
  - `usuario1` / `pass123` — rol USER

> **Nota**: Las contraseñas se almacenan como hash SHA-256. Los valores anteriores son las contraseñas en texto plano para uso en el taller.

---

## Convención de commits

Este proyecto sigue la especificación [Conventional Commits](https://www.conventionalcommits.org/):

| Prefijo | Uso |
|---|---|
| `feat:` | Nueva funcionalidad |
| `fix:` | Corrección de bug |
| `docs:` | Cambios en documentación |
| `chore:` | Tareas de mantenimiento (build, dependencias, estructura) |
| `test:` | Adición o corrección de pruebas |
| `refactor:` | Refactorización sin cambio de comportamiento |
| `style:` | Cambios de formato o estilo de código |

Ejemplo:
```
feat: implementar LoginServlet con validación de credenciales SHA-256
fix: corregir redirección tras logout cuando la sesión ya expiró
docs: agregar comentarios Javadoc a ClienteDAO
```

El historial de commits sirve como guía de progreso del taller: cada commit representa un paso concreto en la construcción de la aplicación.
