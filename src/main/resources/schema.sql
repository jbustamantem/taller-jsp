-- =============================================================================
-- schema.sql — DDL de inicialización de la base de datos H2 para tallerJSP
--
-- Este script crea las tablas del sistema bancario simulado.
-- Es ejecutado automáticamente por DatabaseConfig al arrancar la aplicación.
-- El uso de IF NOT EXISTS garantiza idempotencia: puede ejecutarse múltiples
-- veces sin producir errores.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Tabla CLIENTES
-- Almacena los datos personales de los clientes bancarios.
-- Un cliente puede tener múltiples cuentas y estar vinculado a un usuario.
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS CLIENTES (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    apellido        VARCHAR(100) NOT NULL,
    documento       VARCHAR(20)  NOT NULL UNIQUE,
    email           VARCHAR(150) NOT NULL UNIQUE,
    fecha_creacion  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

-- -----------------------------------------------------------------------------
-- Tabla CUENTAS
-- Almacena los productos bancarios (corriente o ahorros) de cada cliente.
-- La restricción CHECK garantiza que solo se acepten los tipos válidos.
-- La clave foránea cliente_id referencia a CLIENTES(id).
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS CUENTAS (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    numero_cuenta   VARCHAR(20)  NOT NULL UNIQUE,
    tipo            VARCHAR(10)  NOT NULL CHECK (tipo IN ('corriente','ahorros')),
    saldo           DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    cliente_id      INT          NOT NULL,
    fecha_apertura  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES CLIENTES(id)
);

-- -----------------------------------------------------------------------------
-- Tabla TRANSACCIONES
-- Registra los movimientos financieros (débitos y créditos) sobre las cuentas.
-- El monto siempre es positivo; el tipo determina si se suma o resta al saldo.
-- La clave foránea cuenta_id referencia a CUENTAS(id).
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS TRANSACCIONES (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    cuenta_id           INT          NOT NULL,
    tipo                VARCHAR(10)  NOT NULL CHECK (tipo IN ('debito','credito')),
    monto               DECIMAL(15,2) NOT NULL CHECK (monto > 0),
    descripcion         VARCHAR(255),
    fecha_transaccion   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cuenta_id) REFERENCES CUENTAS(id)
);

-- -----------------------------------------------------------------------------
-- Tabla USUARIOS
-- Almacena las credenciales de acceso al sistema.
-- El campo password_hash contiene el SHA-256 de la contraseña en hexadecimal.
-- El campo cliente_id es nullable: los administradores no tienen cliente asociado.
-- La clave foránea cliente_id referencia a CLIENTES(id).
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS USUARIOS (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   VARCHAR(64)  NOT NULL,
    rol             VARCHAR(10)  NOT NULL DEFAULT 'USER',
    cliente_id      INT,
    FOREIGN KEY (cliente_id) REFERENCES CLIENTES(id)
);
