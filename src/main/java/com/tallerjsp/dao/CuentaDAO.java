package com.tallerjsp.dao;

import com.tallerjsp.config.DatabaseConfig;
import com.tallerjsp.model.Cuenta;
import jakarta.servlet.ServletContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO (Data Access Object) para la entidad {@link Cuenta}.
 *
 * <p>Encapsula todas las operaciones JDBC sobre la tabla {@code CUENTAS}.
 * Implementa {@link BaseDAO} con operaciones CRUD estándar y añade métodos
 * específicos para la gestión de cuentas bancarias: búsqueda por número de
 * cuenta, listado por cliente y actualización de saldo.</p>
 *
 * <p>Todas las consultas usan {@link PreparedStatement} parametrizado para
 * prevenir inyección SQL. Las conexiones se obtienen mediante
 * {@link DatabaseConfig#getConnection(ServletContext)} y se cierran
 * automáticamente con try-with-resources.</p>
 *
 * <h2>Uso típico desde un Servlet</h2>
 * <pre>{@code
 * CuentaDAO cuentaDAO = new CuentaDAO(getServletContext());
 * Optional<Cuenta> cuenta = cuentaDAO.findByNumeroCuenta("001-123456");
 * }</pre>
 */
public class CuentaDAO implements BaseDAO<Cuenta> {

    /** Contexto de la aplicación web, usado para obtener el DataSource. */
    private final ServletContext servletContext;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Crea una nueva instancia de {@code CuentaDAO}.
     *
     * @param servletContext contexto de la aplicación web que contiene el
     *                       atributo {@code "dataSource"} inicializado por
     *                       {@link DatabaseConfig}
     */
    public CuentaDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    // -------------------------------------------------------------------------
    // Implementación de BaseDAO
    // -------------------------------------------------------------------------

    /**
     * Busca una cuenta por su identificador primario.
     *
     * @param id identificador único de la cuenta
     * @return {@link Optional} con la cuenta si existe, o vacío si no se encontró
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public Optional<Cuenta> findById(int id) throws SQLException {
        String sql = "SELECT id, numero_cuenta, tipo, saldo, cliente_id, fecha_apertura FROM CUENTAS WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Retorna todas las cuentas almacenadas en la tabla {@code CUENTAS},
     * ordenadas por identificador ascendente.
     *
     * @return lista (posiblemente vacía) con todas las cuentas
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public List<Cuenta> findAll() throws SQLException {
        String sql = "SELECT id, numero_cuenta, tipo, saldo, cliente_id, fecha_apertura FROM CUENTAS ORDER BY id";
        List<Cuenta> cuentas = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cuentas.add(mapRow(rs));
            }
        }
        return cuentas;
    }

    /**
     * Inserta una nueva cuenta en la base de datos.
     *
     * <p>El campo {@code id} de la entidad es ignorado; la base de datos genera
     * el identificador automáticamente. El campo {@code fechaApertura} también
     * es gestionado por la BD mediante {@code DEFAULT CURRENT_TIMESTAMP}.</p>
     *
     * @param cuenta entidad con los datos de la nueva cuenta
     * @return identificador generado por la base de datos
     * @throws SQLException si ocurre un error de acceso a la base de datos
     *                      o si el número de cuenta ya existe (violación de UNIQUE)
     */
    @Override
    public int save(Cuenta cuenta) throws SQLException {
        String sql = "INSERT INTO CUENTAS (numero_cuenta, tipo, saldo, cliente_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cuenta.getNumeroCuenta());
            ps.setString(2, cuenta.getTipo());
            ps.setDouble(3, cuenta.getSaldo());
            ps.setInt(4, cuenta.getClienteId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID generado para la nueva cuenta.");
    }

    /**
     * Actualiza los datos de una cuenta existente en la base de datos.
     *
     * <p>Actualiza los campos {@code numero_cuenta}, {@code tipo}, {@code saldo}
     * y {@code cliente_id}. El campo {@code fechaApertura} no se modifica.</p>
     *
     * @param cuenta entidad con los nuevos valores; el campo {@code id} identifica
     *               el registro a actualizar
     * @return {@code true} si se actualizó al menos una fila, {@code false} si
     *         no se encontró ninguna cuenta con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public boolean update(Cuenta cuenta) throws SQLException {
        String sql = "UPDATE CUENTAS SET numero_cuenta = ?, tipo = ?, saldo = ?, cliente_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cuenta.getNumeroCuenta());
            ps.setString(2, cuenta.getTipo());
            ps.setDouble(3, cuenta.getSaldo());
            ps.setInt(4, cuenta.getClienteId());
            ps.setInt(5, cuenta.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina una cuenta de la base de datos por su identificador.
     *
     * <p><strong>Atención:</strong> si la cuenta tiene transacciones asociadas,
     * la eliminación fallará por la restricción de clave foránea en la tabla
     * {@code TRANSACCIONES}.</p>
     *
     * @param id identificador único de la cuenta a eliminar
     * @return {@code true} si se eliminó al menos una fila, {@code false} si
     *         no se encontró ninguna cuenta con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     *                      o si existen transacciones asociadas a la cuenta
     */
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM CUENTAS WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cuenta el número total de cuentas registradas en el sistema.
     *
     * <p>Usado por el dashboard para mostrar el conteo de cuentas.</p>
     *
     * @return número de registros en la tabla {@code CUENTAS}
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM CUENTAS";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // -------------------------------------------------------------------------
    // Métodos adicionales específicos de Cuenta
    // -------------------------------------------------------------------------

    /**
     * Busca una cuenta por su número de cuenta único.
     *
     * <p>Se usa principalmente en los mockups IWS para consultar el saldo
     * de una cuenta a partir de su número externo.</p>
     *
     * @param numeroCuenta número de cuenta a buscar (p. ej. {@code "001-123456"})
     * @return {@link Optional} con la cuenta si existe, o vacío si no se encontró
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public Optional<Cuenta> findByNumeroCuenta(String numeroCuenta) throws SQLException {
        String sql = "SELECT id, numero_cuenta, tipo, saldo, cliente_id, fecha_apertura FROM CUENTAS WHERE numero_cuenta = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numeroCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Retorna todas las cuentas asociadas a un cliente específico.
     *
     * <p>Se usa en la vista de detalle de cliente para listar sus productos
     * bancarios, y en los mockups IWS para validar la propiedad de una cuenta.</p>
     *
     * @param clienteId identificador del cliente propietario de las cuentas
     * @return lista (posiblemente vacía) con las cuentas del cliente, ordenadas por id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public List<Cuenta> findByClienteId(int clienteId) throws SQLException {
        String sql = "SELECT id, numero_cuenta, tipo, saldo, cliente_id, fecha_apertura FROM CUENTAS WHERE cliente_id = ? ORDER BY id";
        List<Cuenta> cuentas = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cuentas.add(mapRow(rs));
                }
            }
        }
        return cuentas;
    }

    /**
     * Actualiza únicamente el saldo de una cuenta específica.
     *
     * <p>Este método es más eficiente que {@link #update(Cuenta)} cuando solo
     * se necesita modificar el saldo, ya que evita leer y reescribir todos los
     * campos. Se usa en los mockups IWS después de registrar una transacción.</p>
     *
     * @param cuentaId    identificador de la cuenta cuyo saldo se actualizará
     * @param nuevoSaldo  nuevo valor del saldo (puede ser 0 o positivo)
     * @return {@code true} si se actualizó al menos una fila, {@code false} si
     *         no se encontró ninguna cuenta con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public boolean updateSaldo(int cuentaId, double nuevoSaldo) throws SQLException {
        String sql = "UPDATE CUENTAS SET saldo = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, nuevoSaldo);
            ps.setInt(2, cuentaId);
            return ps.executeUpdate() > 0;
        }
    }

    // -------------------------------------------------------------------------
    // Método privado de mapeo ResultSet → Cuenta
    // -------------------------------------------------------------------------

    /**
     * Convierte la fila actual del {@link ResultSet} en un objeto {@link Cuenta}.
     *
     * <p>Mapea las columnas de la tabla {@code CUENTAS} a los campos del POJO:
     * {@code numero_cuenta} → {@code numeroCuenta}, {@code cliente_id} → {@code clienteId},
     * {@code fecha_apertura} → {@code fechaApertura}. La columna {@code fecha_apertura}
     * (tipo {@code TIMESTAMP}) se convierte a {@link java.time.LocalDateTime} mediante
     * {@link Timestamp#toLocalDateTime()}.</p>
     *
     * @param rs ResultSet posicionado en la fila a mapear
     * @return instancia de {@link Cuenta} con los datos de la fila
     * @throws SQLException si ocurre un error al leer las columnas del ResultSet
     */
    private Cuenta mapRow(ResultSet rs) throws SQLException {
        Cuenta cuenta = new Cuenta();
        cuenta.setId(rs.getInt("id"));
        cuenta.setNumeroCuenta(rs.getString("numero_cuenta"));
        cuenta.setTipo(rs.getString("tipo"));
        cuenta.setSaldo(rs.getDouble("saldo"));
        cuenta.setClienteId(rs.getInt("cliente_id"));
        Timestamp fechaApertura = rs.getTimestamp("fecha_apertura");
        if (fechaApertura != null) {
            cuenta.setFechaApertura(fechaApertura.toLocalDateTime());
        }
        return cuenta;
    }
}
