package com.tallerjsp.model;

import java.time.LocalDateTime;

/**
 * Entidad que representa un cliente bancario en el sistema tallerJSP.
 *
 * <p>Forma parte del <strong>Modelo</strong> en el patrón MVC. Un cliente es
 * una persona natural o jurídica titular de productos bancarios. Puede tener
 * una o más {@link Cuenta}s asociadas y, opcionalmente, un {@link Usuario}
 * del sistema vinculado a él.</p>
 *
 * <p>Los campos {@code documento} y {@code email} son únicos en la base de
 * datos para garantizar la integridad de los datos del cliente.</p>
 */
public class Cliente {

    /**
     * Identificador único del cliente, generado automáticamente por la base de datos.
     */
    private int id;

    /**
     * Nombre(s) del cliente. No puede ser nulo ni estar vacío.
     */
    private String nombre;

    /**
     * Apellido(s) del cliente. No puede ser nulo ni estar vacío.
     */
    private String apellido;

    /**
     * Número de documento de identidad del cliente (cédula, NIT, pasaporte, etc.).
     * Debe ser único en el sistema.
     */
    private String documento;

    /**
     * Dirección de correo electrónico del cliente. Debe ser única en el sistema
     * y se utiliza como canal de comunicación.
     */
    private String email;

    /**
     * Fecha y hora en que el cliente fue registrado en el sistema.
     * Se asigna automáticamente por la base de datos al momento de la inserción.
     */
    private LocalDateTime fechaCreacion;

    // -------------------------------------------------------------------------
    // Constructores
    // -------------------------------------------------------------------------

    /**
     * Constructor vacío requerido por frameworks de serialización y reflexión.
     */
    public Cliente() {
    }

    /**
     * Constructor con todos los campos.
     *
     * @param id            identificador único del cliente
     * @param nombre        nombre(s) del cliente
     * @param apellido      apellido(s) del cliente
     * @param documento     número de documento de identidad único
     * @param email         correo electrónico único del cliente
     * @param fechaCreacion fecha y hora de registro en el sistema
     */
    public Cliente(int id, String nombre, String apellido, String documento,
                   String email, LocalDateTime fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.documento = documento;
        this.email = email;
        this.fechaCreacion = fechaCreacion;
    }

    // -------------------------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------------------------

    /**
     * Retorna el identificador único del cliente.
     *
     * @return id del cliente
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único del cliente.
     *
     * @param id id del cliente
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retorna el nombre del cliente.
     *
     * @return nombre del cliente
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre del cliente.
     *
     * @param nombre nombre del cliente
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Retorna el apellido del cliente.
     *
     * @return apellido del cliente
     */
    public String getApellido() {
        return apellido;
    }

    /**
     * Establece el apellido del cliente.
     *
     * @param apellido apellido del cliente
     */
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    /**
     * Retorna el número de documento de identidad del cliente.
     *
     * @return documento de identidad
     */
    public String getDocumento() {
        return documento;
    }

    /**
     * Establece el número de documento de identidad del cliente.
     *
     * @param documento número de documento único
     */
    public void setDocumento(String documento) {
        this.documento = documento;
    }

    /**
     * Retorna el correo electrónico del cliente.
     *
     * @return email del cliente
     */
    public String getEmail() {
        return email;
    }

    /**
     * Establece el correo electrónico del cliente.
     *
     * @param email correo electrónico único del cliente
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Retorna la fecha y hora de creación del registro del cliente.
     *
     * @return fecha de creación
     */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /**
     * Establece la fecha y hora de creación del registro del cliente.
     *
     * @param fechaCreacion fecha y hora de registro
     */
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    /**
     * Representación textual del cliente para depuración.
     *
     * @return cadena con los campos principales del cliente
     */
    @Override
    public String toString() {
        return "Cliente{"
                + "id=" + id
                + ", nombre='" + nombre + '\''
                + ", apellido='" + apellido + '\''
                + ", documento='" + documento + '\''
                + ", email='" + email + '\''
                + ", fechaCreacion=" + fechaCreacion
                + '}';
    }
}
