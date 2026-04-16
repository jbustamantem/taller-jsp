# =============================================================================
# Dockerfile — tallerJSP
# Aplicación web didáctica: Servlets + JSP + Tomcat 10.1 + JDK 17
#
# Usa un build multi-stage para mantener la imagen final liviana:
#   Stage 1 (build)   : compila el proyecto Maven y genera el WAR
#   Stage 2 (runtime) : copia solo el WAR al servidor Tomcat
# =============================================================================

# -----------------------------------------------------------------------------
# Stage 1: BUILD
# Imagen base con Maven 3.9 y Eclipse Temurin JDK 17 para compilar el proyecto
# -----------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-17 AS build

# Establecemos el directorio de trabajo dentro del contenedor de build
WORKDIR /app

# Copiamos primero el descriptor del proyecto (pom.xml) para aprovechar
# la caché de capas de Docker: si pom.xml no cambia, las dependencias
# descargadas en el paso siguiente se reutilizan sin re-descargar.
COPY pom.xml .

# Descargamos todas las dependencias declaradas en pom.xml.
# El flag -B activa el modo "batch" (sin interactividad) y
# dependency:go-offline garantiza que todo esté disponible offline.
RUN mvn -B dependency:go-offline

# Copiamos el código fuente completo al contenedor de build
COPY src ./src

# Compilamos el proyecto y empaquetamos el WAR.
# -DskipTests omite la ejecución de pruebas durante el build de imagen
# para acelerar el proceso; las pruebas se ejecutan por separado en CI.
RUN mvn -B clean package -DskipTests

# -----------------------------------------------------------------------------
# Stage 2: RUNTIME
# Imagen base oficial de Apache Tomcat 10.1 con JDK 17.
# Tomcat 10.1 implementa Jakarta EE 10 (Servlet 6.0), compatible con
# las dependencias jakarta.servlet declaradas en pom.xml.
# -----------------------------------------------------------------------------
FROM tomcat:10.1-jdk17

# Eliminamos las aplicaciones de ejemplo que vienen por defecto en Tomcat
# para reducir la superficie de ataque y mantener el entorno limpio.
RUN rm -rf $CATALINA_HOME/webapps/*

# Copiamos el WAR generado en el stage de build al directorio webapps/ de Tomcat.
# Tomcat desplegará automáticamente el WAR al arrancar el contenedor.
# El nombre del WAR (tallerJSP.war) determina el context path: /tallerJSP
COPY --from=build /app/target/tallerJSP.war $CATALINA_HOME/webapps/tallerJSP.war

# Exponemos el puerto 8080, que es el puerto HTTP por defecto de Tomcat.
# Este EXPOSE es informativo; el mapeo real se define en docker-compose.yml.
EXPOSE 8080

# Tomcat se inicia automáticamente con el CMD heredado de la imagen base
# (catalina.sh run), por lo que no es necesario redefinirlo aquí.
