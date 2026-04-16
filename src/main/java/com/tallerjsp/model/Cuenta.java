package com.tallerjsp.model;

import java.time.LocalDateTime;

/**
 * Entidad que representa una cuenta bancaria en el sistema tallerJSP.
 *
 * <p>Forma parte del <strong>Modelo</strong> en el patrón MVC. Una cuenta es
 * un producto bancario (corriente o de ahorros) asociado a un {@link Cliente}.
 * Cada cuenta tiene un número único y registra su saldo actual. Las
 * {@link Transaccion}es se aplican sobre las cuentas modificando su saldo.</p>
 *
 * <p>El campo {@code tipo} acepta únicamente los valores {@code "corriente"}
 * o {@code "ahorros"}, validados a nivel de base de datos mediante una
 * restricción CHECK.</p>
 */
public class Cuenta {

    /**
     * Identificador único de la cuenta, generado automáticamente por la base de datos.
     */
    private int id;

    /**
     * Número de cuenta bancaria único en el sistema (p. ej. {@code "001-123456"}).
     * Se utiliza como identificador externo visible para el cliente.
     */
    private String numeroCuenta;

    /**
     * Tipo de cuenta bancaria. Valores permitidos: {@code "corriente"} o {@code "ahorros"}.
     */
    private String tipo;

    /**
     * Saldo actual de la cuenta expresado en la moneda local (COP).
     * Se actualiza con cada {@link Transaccion} registrada.
     */
    private double saldo;

    /**
     * Identificador del {@link Cliente} propietario de esta cuenta.
     * Corresponde a la clave foránea {@code cliente_id} en la tabla {@code CUENTAS}.
     */
    private int clienteId;

    /**
     * Fecha y hora en que la cuenta fue abierta en el sistema.
     * Se asigna automáticamente por la base de datos al momento de la inserción.
     */
    private LocalDateTime fechaApertura;

    // -------------------------------------------------------------------------
    // Constructores
    // -------------------------------------------------------------------------

    /**
     * Constructor vacío requerido por frameworks de serialización y reflexión.
     */
    public Cuenta() {
    }

    /**
     * Constructor con todos los campos.
     *
     * @param id            identificador único de la cuenta
     * @param numeroCuenta  número de cuenta único
     * @param tipo          tipo de cuenta ({@code "corriente"} o {@code "ahorros"})
     * @param saldo         saldo actual de la cuenta
     * @param clienteId     identificador del cliente propietario
     * @param fechaApertura fecha y hora de apertura de la cuenta
     */
    public Cuenta(int id, String numeroCuenta, String tipo, double saldo,
                  int clienteId, LocalDateTime fechaApertura) {
        this.id = id;
        this.numeroCuenta = numeroCuenta;
        this.tipo = tipo;
        this.saldo = saldo;
        this.clienteId = clienteId;
        this.fechaApertura = fechaApertura;
    }

    // -------------------------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------------------------

    /**
     * Retorna el identificador único de la cuenta.
     *
     * @return id de la cuenta
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único de la cuenta.
     *
     * @param id id de la cuenta
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retorna el número de cuenta bancaria.
     *
     * @return número de cuenta único
     */
    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    /**
     * Establece el número de cuenta bancaria.
     *
     * @param numeroCuenta número de cuenta único
     */
    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    /**
     * Retorna el tipo de cuenta.
     *
     * @return tipo de cuenta ({@code "corriente"} o {@code "ahorros"})
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Establece el tipo de cuenta.
     *
     * @param tipo tipo de cuenta ({@code "corriente"} o {@code "ahorros"})
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Retorna el saldo actual de la cuenta.
     *
     * @return saldo en moneda local (COP)
     */
    public double getSaldo() {
        return saldo;
    }

    /**
     * Establece el saldo actual de la cuenta.
     *
     * @param saldo saldo en moneda local (COP)
     */
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    /**
     * Retorna el identificador del cliente propietario de la cuenta.
     *
     * @return clienteId del propietario
     */
    public int getClienteId() {
        return clienteId;
    }

    /**
     * Establece el identificador del cliente propietario de la cuenta.
     *
     * @param clienteId identificador del cliente
     */
    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    /**
     * Retorna la fecha y hora de apertura de la cuenta.
     *
     * @return fecha de apertura
     */
    public LocalDateTime getFechaApertura() {
        return fechaApertura;
    }

    /**
     * Establece la fecha y hora de apertura de la cuenta.
     *
     * @param fechaApertura fecha y hora de apertura
     */
    public void setFechaApertura(LocalDateTime fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    /**
     * Representación textual de la cuenta para depuración.
     *
     * @return cadena con los campos principales de la cuenta
     */
    @Override
    public String toString() {
        return "Cuenta{"
                + "id=" + id
                + ", numeroCuenta='" + numeroCuenta + '\''
                + ", tipo='" + tipo + '\''
                + ", saldo=" + saldo
                + ", clienteId=" + clienteId
                + ", fechaApertura=" + fechaApertura
                + '}';
    }
}
