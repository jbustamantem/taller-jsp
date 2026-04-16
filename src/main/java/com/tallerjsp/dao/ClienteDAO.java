package com.tallerjsp.dao;

import com.tallerjsp.config.DatabaseConfig;
import com.tallerjsp.model.Cliente;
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
 * DAO (Data Access Object) para la entidad {@link Cliente}.
 *
 * <p>Encapsula todas las operaciones JDBC sobre la tabla {@code CLIENTES}.
 * Implementa {@link BaseDAO} con operaciones CRUD estándar para gestionar
 * los clientes bancarios del sistema.</p>
 *
 * <p>Todas las consultas usan {@link PreparedStatement} parametrizado para
 * prevenir inyección SQL. Las conexiones se obtienen mediante
 * {@link DatabaseConfig#getConnection(ServletContext)} y se cierran
 * automáticamente con try-with-resources.</p>
 *
 * <h2>Uso típico desde un Servlet</h2>
 * <pre>{@code
 * ClienteDAO clienteDAO = new ClienteDAO(getServletContext());
 * List<Cliente> clientes = clienteDAO.findAll();
 * }</pre>
 */
public class ClienteDAO implements BaseDAO<Cliente> {

    /** Contexto de la aplicación web, usado para obtener el DataSource. */
    private final ServletContext servletContext;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Crea una nueva instancia de {@code ClienteDAO}.
     *
     * @param servletContext contexto de la aplicación web que contiene el
     *                       atributo {@code "dataSource"} inicializado por
     *                       {@link DatabaseConfig}
     */
    public ClienteDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    // -------------------------------------------------------------------------
    // Implementación de BaseDAO
    // -------------------------------------------------------------------------

    /**
     * Busca un cliente por su identificador primario.
     *
     * @param id identificador único del cliente
     * @return {@link Optional} con el cliente si existe, o vacío si no se encontró
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public Optional<Cliente> findById(int id) throws SQLException {
        String sql = "SELECT id, nombre, apellido, documento, email, fecha_creacion FROM CLIENTES WHERE id = ?";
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
     * Retorna todos los clientes almacenados en la tabla {@code CLIENTES},
     * ordenados por identificador ascendente.
     *
     * @return lista (posiblemente vacía) con todos los clientes
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public List<Cliente> findAll() throws SQLException {
        String sql = "SELECT id, nombre, apellido, documento, email, fecha_creacion FROM CLIENTES ORDER BY id";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapRow(rs));
            }
        }
        return clientes;
    }

    /**
     * Inserta un nuevo cliente en la base de datos.
     *
     * <p>El campo {@code id} de la entidad es ignorado; la base de datos genera
     * el identificador automáticamente. El campo {@code fechaCreacion} también
     * es gestionado por la BD mediante {@code DEFAULT CURRENT_TIMESTAMP}.</p>
     *
     * @param cliente entidad con los datos del nuevo cliente
     * @return identificador generado por la base de datos
     * @throws SQLException si ocurre un error de acceso a la base de datos
     *                      o si el documento o email ya existen (violación de UNIQUE)
     */
    @Override
    public int save(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO CLIENTES (nombre, apellido, documento, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getDocumento());
            ps.setString(4, cliente.getEmail());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID generado para el nuevo cliente.");
    }

    /**
     * Actualiza los datos de un cliente existente en la base de datos.
     *
     * <p>Actualiza los campos {@code nombre}, {@code apellido}, {@code documento}
     * y {@code email}. El campo {@code fechaCreacion} no se modifica.</p>
     *
     * @param cliente entidad con los nuevos valores; el campo {@code id} identifica
     *                el registro a actualizar
     * @return {@code true} si se actualizó al menos una fila, {@code false} si
     *         no se encontró ningún cliente con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public boolean update(Cliente cliente) throws SQLException {
        String sql = "UPDATE CLIENTES SET nombre = ?, apellido = ?, documento = ?, email = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getDocumento());
            ps.setString(4, cliente.getEmail());
            ps.setInt(5, cliente.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina un cliente de la base de datos por su identificador.
     *
     * <p><strong>Atención:</strong> si el cliente tiene cuentas asociadas,
     * la eliminación fallará por la restricción de clave foránea en la tabla
     * {@code CUENTAS}.</p>
     *
     * @param id identificador único del cliente a eliminar
     * @return {@code true} si se eliminó al menos una fila, {@code false} si
     *         no se encontró ningún cliente con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     *                      o si existen cuentas asociadas al cliente
     */
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM CLIENTES WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cuenta el número total de clientes registrados en el sistema.
     *
     * <p>Usado por el dashboard para mostrar el conteo de clientes.</p>
     *
     * @return número de registros en la tabla {@code CLIENTES}
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM CLIENTES";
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
    // Método privado de mapeo ResultSet → Cliente
    // -------------------------------------------------------------------------

    /**
     * Convierte la fila actual del {@link ResultSet} en un objeto {@link Cliente}.
     *
     * <p>Mapea las columnas de la tabla {@code CLIENTES} a los campos del POJO.
     * La columna {@code fecha_creacion} (tipo {@code TIMESTAMP}) se convierte a
     * {@link java.time.LocalDateTime} mediante {@link Timestamp#toLocalDateTime()}.</p>
     *
     * @param rs ResultSet posicionado en la fila a mapear
     * @return instancia de {@link Cliente} con los datos de la fila
     * @throws SQLException si ocurre un error al leer las columnas del ResultSet
     */
    private Cliente mapRow(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setId(rs.getInt("id"));
        cliente.setNombre(rs.getString("nombre"));
        cliente.setApellido(rs.getString("apellido"));
        cliente.setDocumento(rs.getString("documento"));
        cliente.setEmail(rs.getString("email"));
        Timestamp fechaCreacion = rs.getTimestamp("fecha_creacion");
        if (fechaCreacion != null) {
            cliente.setFechaCreacion(fechaCreacion.toLocalDateTime());
        }
        return cliente;
    }
}
