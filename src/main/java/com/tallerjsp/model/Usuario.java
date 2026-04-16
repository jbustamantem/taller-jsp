package com.tallerjsp.model;

/**
 * Entidad que representa un usuario del sistema tallerJSP.
 *
 * <p>Forma parte del <strong>Modelo</strong> en el patrón MVC. Un usuario
 * puede tener el rol {@code ADMIN} (acceso total) o {@code USER} (acceso
 * restringido a sus propios datos). Opcionalmente está vinculado a un
 * {@link Cliente} mediante {@code clienteId}.</p>
 *
 * <p>Las contraseñas nunca se almacenan en texto plano; el campo
 * {@code passwordHash} contiene el resultado de aplicar SHA-256 a la
 * contraseña original, representado como cadena hexadecimal de 64 caracteres.</p>
 */
public class Usuario {

    /**
     * Identificador único del usuario, generado automáticamente por la base de datos.
     */
    private int id;

    /**
     * Nombre de usuario único utilizado para autenticarse en el sistema.
     * No puede ser nulo ni estar vacío.
     */
    private String username;

    /**
     * Hash SHA-256 de la contraseña del usuario, almacenado como cadena
     * hexadecimal de 64 caracteres. Nunca contiene la contraseña en texto plano.
     */
    private String passwordHash;

    /**
     * Rol del usuario dentro del sistema. Valores permitidos: {@code "ADMIN"} o {@code "USER"}.
     * Determina los permisos de acceso a las distintas funcionalidades.
     */
    private String rol;

    /**
     * Identificador del {@link Cliente} asociado a este usuario. Puede ser
     * {@code null} cuando el usuario es administrador y no corresponde a
     * ningún cliente bancario.
     */
    private Integer clienteId;

    // -------------------------------------------------------------------------
    // Constructores
    // -------------------------------------------------------------------------

    /**
     * Constructor vacío requerido por frameworks de serialización y reflexión.
     */
    public Usuario() {
    }

    /**
     * Constructor con todos los campos.
     *
     * @param id           identificador único del usuario
     * @param username     nombre de usuario único
     * @param passwordHash hash SHA-256 de la contraseña en formato hexadecimal
     * @param rol          rol del usuario ({@code "ADMIN"} o {@code "USER"})
     * @param clienteId    identificador del cliente asociado, o {@code null}
     */
    public Usuario(int id, String username, String passwordHash, String rol, Integer clienteId) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.clienteId = clienteId;
    }

    // -------------------------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------------------------

    /**
     * Retorna el identificador único del usuario.
     *
     * @return id del usuario
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único del usuario.
     *
     * @param id id del usuario
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retorna el nombre de usuario.
     *
     * @return username del usuario
     */
    public String getUsername() {
        return username;
    }

    /**
     * Establece el nombre de usuario.
     *
     * @param username nombre de usuario único
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Retorna el hash SHA-256 de la contraseña.
     *
     * @return hash de la contraseña en formato hexadecimal
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Establece el hash SHA-256 de la contraseña.
     *
     * @param passwordHash hash de la contraseña en formato hexadecimal
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Retorna el rol del usuario.
     *
     * @return rol ({@code "ADMIN"} o {@code "USER"})
     */
    public String getRol() {
        return rol;
    }

    /**
     * Establece el rol del usuario.
     *
     * @param rol rol del usuario ({@code "ADMIN"} o {@code "USER"})
     */
    public void setRol(String rol) {
        this.rol = rol;
    }

    /**
     * Retorna el identificador del cliente asociado, o {@code null} si no aplica.
     *
     * @return clienteId o {@code null}
     */
    public Integer getClienteId() {
        return clienteId;
    }

    /**
     * Establece el identificador del cliente asociado.
     *
     * @param clienteId identificador del cliente, o {@code null}
     */
    public void setClienteId(Integer clienteId) {
        this.clienteId = clienteId;
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    /**
     * Representación textual del usuario para depuración.
     * No incluye el hash de la contraseña por razones de seguridad.
     *
     * @return cadena con los campos principales del usuario
     */
    @Override
    public String toString() {
        return "Usuario{"
                + "id=" + id
                + ", username='" + username + '\''
                + ", rol='" + rol + '\''
                + ", clienteId=" + clienteId
                + '}';
    }
}
