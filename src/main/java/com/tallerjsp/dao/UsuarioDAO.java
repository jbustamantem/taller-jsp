package com.tallerjsp.dao;

import com.tallerjsp.config.DatabaseConfig;
import com.tallerjsp.model.Usuario;
import jakarta.servlet.ServletContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO (Data Access Object) para la entidad {@link Usuario}.
 *
 * <p>Encapsula todas las operaciones JDBC sobre la tabla {@code USUARIOS}.
 * Implementa {@link BaseDAO} con operaciones CRUD estándar y añade métodos
 * específicos para la autenticación: búsqueda por username y verificación
 * de disponibilidad.</p>
 *
 * <p>Todas las consultas usan {@link PreparedStatement} parametrizado para
 * prevenir inyección SQL. Las conexiones se obtienen mediante
 * {@link DatabaseConfig#getConnection(ServletContext)} y se cierran
 * automáticamente con try-with-resources.</p>
 *
 * <h2>Uso típico desde un Servlet</h2>
 * <pre>{@code
 * UsuarioDAO usuarioDAO = new UsuarioDAO(getServletContext());
 * Optional<Usuario> usuario = usuarioDAO.findByUsername("admin");
 * }</pre>
 */
public class UsuarioDAO implements BaseDAO<Usuario> {

    /** Contexto de la aplicación web, usado para obtener el DataSource. */
    private final ServletContext servletContext;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Crea una nueva instancia de {@code UsuarioDAO}.
     *
     * @param servletContext contexto de la aplicación web que contiene el
     *                       atributo {@code "dataSource"} inicializado por
     *                       {@link DatabaseConfig}
     */
    public UsuarioDAO(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    // -------------------------------------------------------------------------
    // Implementación de BaseDAO
    // -------------------------------------------------------------------------

    /**
     * Busca un usuario por su identificador primario.
     *
     * @param id identificador único del usuario
     * @return {@link Optional} con el usuario si existe, o vacío si no se encontró
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public Optional<Usuario> findById(int id) throws SQLException {
        String sql = "SELECT id, username, password_hash, rol, cliente_id FROM USUARIOS WHERE id = ?";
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
     * Retorna todos los usuarios almacenados en la tabla {@code USUARIOS}.
     *
     * @return lista (posiblemente vacía) con todos los usuarios
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public List<Usuario> findAll() throws SQLException {
        String sql = "SELECT id, username, password_hash, rol, cliente_id FROM USUARIOS ORDER BY id";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mapRow(rs));
            }
        }
        return usuarios;
    }

    /**
     * Inserta un nuevo usuario en la base de datos.
     *
     * <p>El campo {@code id} de la entidad es ignorado; la base de datos genera
     * el identificador automáticamente. El campo {@code passwordHash} debe
     * contener el hash SHA-256 de la contraseña antes de llamar a este método.</p>
     *
     * @param usuario entidad con los datos del nuevo usuario
     * @return identificador generado por la base de datos
     * @throws SQLException si ocurre un error de acceso a la base de datos
     *                      o si el username ya existe (violación de UNIQUE)
     */
    @Override
    public int save(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO USUARIOS (username, password_hash, rol, cliente_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPasswordHash());
            ps.setString(3, usuario.getRol());
            if (usuario.getClienteId() != null) {
                ps.setInt(4, usuario.getClienteId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el ID generado para el nuevo usuario.");
    }

    /**
     * Actualiza los datos de un usuario existente en la base de datos.
     *
     * <p>Actualiza todos los campos excepto el {@code id}. Si se desea cambiar
     * la contraseña, el campo {@code passwordHash} debe contener el nuevo hash
     * SHA-256 antes de llamar a este método.</p>
     *
     * @param usuario entidad con los nuevos valores; el campo {@code id} identifica
     *                el registro a actualizar
     * @return {@code true} si se actualizó al menos una fila, {@code false} si
     *         no se encontró ningún usuario con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public boolean update(Usuario usuario) throws SQLException {
        String sql = "UPDATE USUARIOS SET username = ?, password_hash = ?, rol = ?, cliente_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPasswordHash());
            ps.setString(3, usuario.getRol());
            if (usuario.getClienteId() != null) {
                ps.setInt(4, usuario.getClienteId());
            } else {
                ps.setNull(4, java.sql.Types.INTEGER);
            }
            ps.setInt(5, usuario.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Elimina un usuario de la base de datos por su identificador.
     *
     * @param id identificador único del usuario a eliminar
     * @return {@code true} si se eliminó al menos una fila, {@code false} si
     *         no se encontró ningún usuario con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM USUARIOS WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cuenta el número total de usuarios registrados en el sistema.
     *
     * @return número de registros en la tabla {@code USUARIOS}
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM USUARIOS";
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
    // Métodos adicionales específicos de Usuario
    // -------------------------------------------------------------------------

    /**
     * Busca un usuario por su nombre de usuario (username).
     *
     * <p>Se usa principalmente durante el proceso de autenticación para
     * recuperar el hash almacenado y compararlo con la contraseña ingresada.</p>
     *
     * @param username nombre de usuario a buscar
     * @return {@link Optional} con el usuario si existe, o vacío si no se encontró
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public Optional<Usuario> findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, rol, cliente_id FROM USUARIOS WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Verifica si ya existe un usuario con el username indicado.
     *
     * <p>Se usa durante el registro para validar la disponibilidad del username
     * antes de intentar la inserción, evitando excepciones por violación de UNIQUE.</p>
     *
     * @param username nombre de usuario a verificar
     * @return {@code true} si el username ya está en uso, {@code false} si está disponible
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM USUARIOS WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection(servletContext);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Método privado de mapeo ResultSet → Usuario
    // -------------------------------------------------------------------------

    /**
     * Convierte la fila actual del {@link ResultSet} en un objeto {@link Usuario}.
     *
     * <p>Mapea las columnas de la tabla {@code USUARIOS} a los campos del POJO:
     * {@code password_hash} → {@code passwordHash}, {@code cliente_id} → {@code clienteId}.
     * El campo {@code cliente_id} puede ser NULL en la BD, por lo que se usa
     * {@link ResultSet#getObject(String, Class)} para obtener un {@link Integer} nullable.</p>
     *
     * @param rs ResultSet posicionado en la fila a mapear
     * @return instancia de {@link Usuario} con los datos de la fila
     * @throws SQLException si ocurre un error al leer las columnas del ResultSet
     */
    private Usuario mapRow(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setUsername(rs.getString("username"));
        usuario.setPasswordHash(rs.getString("password_hash"));
        usuario.setRol(rs.getString("rol"));
        // cliente_id puede ser NULL en la BD → usar getObject para obtener Integer nullable
        int clienteId = rs.getInt("cliente_id");
        usuario.setClienteId(rs.wasNull() ? null : clienteId);
        return usuario;
    }
}
