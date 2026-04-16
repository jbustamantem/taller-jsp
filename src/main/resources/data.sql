-- =============================================================================
-- data.sql — Datos de prueba para tallerJSP
--
-- Este script inserta datos ficticios realistas para uso didáctico.
-- Es ejecutado automáticamente por DatabaseConfig después de schema.sql.
-- Incluye: 3 clientes, 5 cuentas, 10 transacciones y 2 usuarios.
--
-- NOTA: Los hashes de contraseña son SHA-256 en hexadecimal:
--   admin123 → 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
--   pass123  → 9b8769a4a742959a2d0298c36fb70623f2dfacda8436237df08d8dfd5b37374c
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Clientes de prueba
-- Tres clientes con datos ficticios pero realistas para el contexto colombiano.
-- -----------------------------------------------------------------------------
INSERT INTO CLIENTES (nombre, apellido, documento, email) VALUES
    ('Carlos Andrés', 'Ramírez Torres',  '10234567',  'carlos.ramirez@ejemplo.co'),
    ('María Fernanda', 'López Herrera',  '20345678',  'maria.lopez@ejemplo.co'),
    ('Jorge Enrique',  'Martínez Ruiz',  '30456789',  'jorge.martinez@ejemplo.co');

-- -----------------------------------------------------------------------------
-- Cuentas de prueba
-- Cinco cuentas distribuidas entre los tres clientes:
--   - Cliente 1 (Carlos): una cuenta corriente y una de ahorros
--   - Cliente 2 (María):  una cuenta corriente y una de ahorros
--   - Cliente 3 (Jorge):  una cuenta de ahorros
-- -----------------------------------------------------------------------------
INSERT INTO CUENTAS (numero_cuenta, tipo, saldo, cliente_id) VALUES
    ('001-100001', 'corriente', 5000000.00, 1),
    ('001-100002', 'ahorros',   12500000.00, 1),
    ('002-200001', 'corriente', 3200000.00, 2),
    ('002-200002', 'ahorros',   8750000.00, 2),
    ('003-300001', 'ahorros',   21000000.00, 3);

-- -----------------------------------------------------------------------------
-- Transacciones de prueba
-- Diez transacciones distribuidas entre las cuentas, con mix de débitos y créditos.
-- Los montos reflejan operaciones bancarias típicas en pesos colombianos (COP).
-- -----------------------------------------------------------------------------
INSERT INTO TRANSACCIONES (cuenta_id, tipo, monto, descripcion) VALUES
    -- Cuenta corriente de Carlos (001-100001)
    (1, 'credito', 2000000.00, 'Depósito inicial'),
    (1, 'debito',  500000.00,  'Pago servicios públicos'),
    (1, 'credito', 3500000.00, 'Transferencia recibida'),

    -- Cuenta de ahorros de Carlos (001-100002)
    (2, 'credito', 10000000.00, 'Apertura cuenta ahorros'),
    (2, 'credito', 2500000.00,  'Abono intereses mensuales'),

    -- Cuenta corriente de María (002-200001)
    (3, 'credito', 5000000.00, 'Consignación nómina'),
    (3, 'debito',  1800000.00, 'Retiro cajero automático'),

    -- Cuenta de ahorros de María (002-200002)
    (4, 'credito', 8750000.00, 'Depósito programado'),

    -- Cuenta de ahorros de Jorge (003-300001)
    (5, 'credito', 20000000.00, 'Apertura cuenta ahorros'),
    (5, 'credito', 1000000.00,  'Rendimiento trimestral');

-- -----------------------------------------------------------------------------
-- Usuarios del sistema
-- Dos usuarios de prueba:
--   - admin: rol ADMIN, sin cliente asociado (gestión del sistema)
--   - usuario1: rol USER, vinculado al cliente 1 (Carlos Ramírez)
--
-- Contraseñas (SHA-256 hex):
--   admin    → password: admin123
--   usuario1 → password: pass123
-- -----------------------------------------------------------------------------
INSERT INTO USUARIOS (username, password_hash, rol, cliente_id) VALUES
    ('admin',    '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', NULL),
    ('usuario1', '9b8769a4a742959a2d0298c36fb70623f2dfacda8436237df08d8dfd5b37374c', 'USER',  1);
