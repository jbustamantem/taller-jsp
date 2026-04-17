# Guía de Instalación — tallerJSP

Esta guía explica dos formas de distribuir el taller a los alumnos:

- **Opción A** — Con internet (los alumnos compilan desde el código fuente)
- **Opción B** — Sin internet (el instructor distribuye la imagen Docker pre-construida)

---

## Opción A — Distribución con código fuente (requiere internet)

### Lo que el instructor entrega

La carpeta `tallerjsp/` completa (código fuente + Dockerfile).

### Pasos para el alumno

**Prerrequisito:** Tener Docker Desktop instalado y corriendo.

```
1. Copiar la carpeta tallerjsp/ en su equipo

2. Abrir una terminal (CMD o PowerShell) y entrar a la carpeta:
   cd tallerjsp

3. Construir y levantar la aplicación:
   docker-compose up --build -d

   (La primera vez tarda 3-5 minutos descargando dependencias de internet)

4. Cuando termine, abrir el navegador en:
   http://localhost:8080/tallerJSP

5. Iniciar sesión con:
   Usuario: admin
   Contraseña: admin123
```

### Para detener la aplicación

```
docker-compose down
```

---

## Opción B — Distribución con imagen pre-construida (sin internet)

Con esta opción el instructor construye la imagen una sola vez y la distribuye
como archivo. Los alumnos no necesitan internet ni esperar la compilación.

### Paso 1 — El instructor construye y exporta la imagen

Ejecutar desde la carpeta `tallerjsp/`:

```
docker-compose build
docker save tallerjsp:latest -o tallerjsp-imagen.tar
```

Esto genera el archivo `tallerjsp-imagen.tar` en la carpeta `tallerjsp/`.
Ese archivo pesa aproximadamente 300-400 MB.

### Lo que el instructor entrega al alumno

Dos archivos dentro de una carpeta (por ejemplo `taller/`):

```
taller/
├── tallerjsp-imagen.tar     ← imagen Docker pre-construida
└── docker-compose.yml       ← archivo de configuración
```

El `docker-compose.yml` que se entrega al alumno es una versión simplificada
que NO hace build (solo usa la imagen cargada):

```yaml
version: "3.8"
services:
  tallerjsp:
    image: tallerjsp:latest
    container_name: tallerjsp-app
    ports:
      - "8080:8080"
    restart: unless-stopped
```

### Paso 2 — El alumno instala y levanta

**Prerrequisito:** Tener Docker Desktop instalado y corriendo.

```
1. Copiar la carpeta taller/ en su equipo

2. Abrir una terminal y entrar a la carpeta:
   cd taller

3. Cargar la imagen Docker (solo se hace una vez):
   docker load -i tallerjsp-imagen.tar

   (Tarda 1-2 minutos cargando el archivo)

4. Levantar la aplicación:
   docker-compose up -d

   (Sin --build porque la imagen ya está cargada)

5. Abrir el navegador en:
   http://localhost:8080/tallerJSP

6. Iniciar sesión con:
   Usuario: admin
   Contraseña: admin123
```

### Para detener la aplicación

```
docker-compose down
```

---

## Verificar que Docker está corriendo

Si el alumno no sabe si Docker está activo, puede verificarlo así:

```
docker --version
```

Si responde algo como `Docker version 24.x.x` — está instalado.

Si da error — necesita abrir Docker Desktop primero y esperar a que el ícono
de la ballena en la barra de tareas deje de animarse.

---

## Solución de problemas comunes

**El puerto 8080 ya está en uso:**
Otro programa está usando ese puerto. Opciones:
- Detener el otro programa
- Cambiar el puerto en docker-compose.yml: `"8081:8080"` y acceder en `http://localhost:8081/tallerJSP`

**La aplicación muestra 404 en http://localhost:8080/:**
Eso es normal. La aplicación vive en:
`http://localhost:8080/tallerJSP`  (con /tallerJSP al final)

**El contenedor se detiene solo:**
Ver los logs para identificar el error:
```
docker logs tallerjsp-app
```

**Quiero reiniciar desde cero (borrar datos):**
```
docker-compose down
docker-compose up -d
```
Como la base de datos es en memoria, al reiniciar el contenedor los datos
vuelven al estado inicial con los datos de prueba.

---

## Credenciales de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | admin123 | ADMIN |
| usuario1 | pass123 | USER |

## Cuentas bancarias de prueba

| Número | Tipo | Saldo |
|---|---|---|
| 001-100001 | corriente | $5.000.000 |
| 001-100002 | ahorros | $12.500.000 |
| 002-200001 | corriente | $3.200.000 |
| 002-200002 | ahorros | $8.750.000 |
| 003-300001 | ahorros | $21.000.000 |
