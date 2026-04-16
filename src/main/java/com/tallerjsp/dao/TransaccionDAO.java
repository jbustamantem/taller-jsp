package com.tallerjsp.dao;

import com.tallerjsp.config.DatabaseConfig;
import com.tallerjsp.model.Transaccion;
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
 * DAO (Data Access Object) para la entidad {@link Transaccion}.
 *
 * <p>Encapsula todas las operaciones JDBC sobre la tabla {@code TRANSACCIONES}.
 * Implementa {@link BaseDAO} con operaciones CRUD estándar y añade un método
 * específico para consultar los movimientos de una cuenta concreta.</p>
 *
 * <p>Las transacciones son registros inmutables por naturaleza: una vez
 * registradas no se modifican ni eliminan en condiciones normales de operación.
 * Los métodos {@link #update(Transaccion)} y {@link #delete(int)} se proveen
 * para completar el contrato de {@link BaseDAO}, pero su uso en producción
 * debe ser excepcional y controlado.</p>
 *
 * <p>Todas las consultas usan {@link PreparedStatement} parametrizado para
 * prevenir inyección SQL. Las conexiones se obtienen mediante
 * {@link DatabaseConfig#getConnection(ServletContext)} y se cierran
 * automáticamente con try-with-resources.</p>
 *
 * <h2>Uso típico desde un Servlet</h2>
 * <pre>{@code
 * TransaccionDAO transaccionDAO = new TransaccionDAO(getServletContext());
 * List<Transaccion> movimientos = transaccionDAO.findByCuentaId(cuentaId);
 * }</pre>
 */
public class TransaccionDAO implements BaseDAO<Transaccion> {

    /** Contexto de la aplicación web, usado para obtener el DataSource. */
    private final ServletContext servletContext;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Crea una nueva instancia de {@code TransaccionDAO}.
     *
     * @param servletContext contexto de la aplicación web que contiene el
     *                       atributo {@code "dataSource"} inicializado por
     *                       {@link DatabaseConfig}
     */
    public TransaccionDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    // -------------------------------------------------------------------------
    // Implementación de BaseDAO
    // -------------------------------------------------------------------------

    /**
     * Busca una transacción por su identificador primario.
     *
     * @param id identificador único de la transacción
     * @return {@link Optional} con la transacción si existe, o vacío si no se encontró
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public Optional<Transaccion> findById(int id) throws SQLException {
        String sql = "SELECT id, cuenta_id, tipo, monto, descripcion, fecha_transaccion FROM TRANSACCIONES WHERE id = ?";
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
     * Retorna todas las transacciones almacenadas en la tabla {@code TRANSACCIONES},
     * ordenadas por fecha descendente (más recientes primero).
     *
     * @return lista (posiblemente vacía) con todas las transacciones
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public List<Transaccion> findAll() throws SQLException {
        String sql = "SELECT id, cuenta_id, tipo, monto, descripcion, fecha_transaccion FROM TRANSACCIONES ORDER BY fecha_transaccion DESC";
        List<Transaccion> transacciones = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                transacciones.add(mapRow(rs));
            }
        }
        return transacciones;
    }

    /**
     * Inserta una nueva transacción en la base de datos.
     *
     * <p>El campo {@code id} de la entidad es ignorado; la base de datos genera
     * el identificador automáticamente. El campo {@code fechaTransaccion} también
     * es gestionado por la BD mediante {@code DEFAULT CURRENT_TIMESTAMP}.</p>
     *
     * @param transaccion entidad con los datos de la nueva transacción
     * @return identificador generado por la base de datos
     * @throws SQLException si ocurre un error de acceso a la base de datos
     *                      o si la cuenta referenciada no existe (violación de FK)
     */
    @Override
    public int save(Transaccion transaccion) throws SQLException {
        String sql = "INSERT INTO TRANSACCIONES (cuenta_id, tipo, monto, descripcion) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, transaccion.getCuentaId());
            ps.setString(2, transaccion.getTipo());
            ps.setDouble(3, transaccion.getMonto());
            ps.setString(4, transaccion.getDescripcion());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID generado para la nueva transacción.");
    }

    /**
     * Actualiza los datos de una transacción existente en la base de datos.
     *
     * <p><strong>Nota:</strong> las transacciones son registros inmutables por
     * naturaleza contable. Este método se provee para completar el contrato de
     * {@link BaseDAO}, pero su uso debe ser excepcional y controlado.</p>
     *
     * @param transaccion entidad con los nuevos valores; el campo {@code id} identifica
     *                    el registro a actualizar
     * @return {@code true} si se actualizó al menos una fila, {@code false} si
     *         no se encontró ninguna transacción con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public boolean update(Transaccion transaccion) throws SQLException {
        String sql = "UPDATE TRANSACCIONES SET cuenta_id = ?, tipo = ?, monto = ?, descripcion = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transaccion.getCuentaId());
            ps.setString(2, transaccion.getTipo());
            ps.setDouble(3, transaccion.getMonto());
            ps.setString(4, transaccion.getDescripcion());
            ps.setInt(5, transaccion.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina una transacción de la base de datos por su identificador.
     *
     * <p><strong>Nota:</strong> las transacciones son registros inmutables por
     * naturaleza contable. Este método se provee para completar el contrato de
     * {@link BaseDAO}, pero su uso debe ser excepcional y controlado.</p>
     *
     * @param id identificador único de la transacción a eliminar
     * @return {@code true} si se eliminó al menos una fila, {@code false} si
     *         no se encontró ninguna transacción con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM TRANSACCIONES WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cuenta el número total de transacciones registradas en el sistema.
     *
     * <p>Usado por el dashboard para mostrar el conteo de transacciones.</p>
     *
     * @return número de registros en la tabla {@code TRANSACCIONES}
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM TRANSACCIONES";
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
    // Métodos adicionales específicos de Transaccion
    // -------------------------------------------------------------------------

    /**
     * Retorna todas las transacciones asociadas a una cuenta específica,
     * ordenadas por fecha descendente (más recientes primero).
     *
     * <p>Se usa en la vista de extracto de cuenta para mostrar el historial
     * de movimientos, y en los mockups IWS para verificar que una transacción
     * fue registrada correctamente.</p>
     *
     * @param cuentaId identificador de la cuenta cuyas transacciones se consultan
     * @return lista (posiblemente vacía) con las transacciones de la cuenta
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public List<Transaccion> findByCuentaId(int cuentaId) throws SQLException {
        String sql = "SELECT id, cuenta_id, tipo, monto, descripcion, fecha_transaccion "
                   + "FROM TRANSACCIONES WHERE cuenta_id = ? ORDER BY fecha_transaccion DESC";
        List<Transaccion> transacciones = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cuentaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transacciones.add(mapRow(rs));
                }
            }
        }
        return transacciones;
    }

    // -------------------------------------------------------------------------
    // Método privado de mapeo ResultSet → Transaccion
    // -------------------------------------------------------------------------

    /**
     * Convierte la fila actual del {@link ResultSet} en un objeto {@link Transaccion}.
     *
     * <p>Mapea las columnas de la tabla {@code TRANSACCIONES} a los campos del POJO:
     * {@code cuenta_id} → {@code cuentaId}, {@code fecha_transaccion} → {@code fechaTransaccion}.
     * La columna {@code fecha_transaccion} (tipo {@code TIMESTAMP}) se convierte a
     * {@link java.time.LocalDateTime} mediante {@link Timestamp#toLocalDateTime()}.</p>
     *
     * @param rs ResultSet posicionado en la fila a mapear
     * @return instancia de {@link Transaccion} con los datos de la fila
     * @throws SQLException si ocurre un error al leer las columnas del ResultSet
     */
    private Transaccion mapRow(ResultSet rs) throws SQLException {
        Transaccion transaccion = new Transaccion();
        transaccion.setId(rs.getInt("id"));
        transaccion.setCuentaId(rs.getInt("cuenta_id"));
        transaccion.setTipo(rs.getString("tipo"));
        transaccion.setMonto(rs.getDouble("monto"));
        transaccion.setDescripcion(rs.getString("descripcion"));
        Timestamp fechaTransaccion = rs.getTimestamp("fecha_transaccion");
        if (fechaTransaccion != null) {
            transaccion.setFechaTransaccion(fechaTransaccion.toLocalDateTime());
        }
        return transaccion;
    }
}
