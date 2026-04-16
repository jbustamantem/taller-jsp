package com.tallerjsp.model;

import java.time.LocalDateTime;

/**
 * Entidad que representa un movimiento financiero en el sistema tallerJSP.
 *
 * <p>Forma parte del <strong>Modelo</strong> en el patrón MVC. Una transacción
 * registra un débito o crédito aplicado sobre una {@link Cuenta}. Cada
 * transacción es inmutable una vez registrada: no se actualiza ni elimina,
 * solo se consulta.</p>
 *
 * <p>El campo {@code tipo} acepta únicamente los valores {@code "debito"}
 * o {@code "credito"}, validados a nivel de base de datos mediante una
 * restricción CHECK. El campo {@code monto} debe ser siempre positivo.</p>
 */
public class Transaccion {

    /**
     * Identificador único de la transacción, generado automáticamente por la base de datos.
     */
    private int id;

    /**
     * Identificador de la {@link Cuenta} sobre la que se aplica esta transacción.
     * Corresponde a la clave foránea {@code cuenta_id} en la tabla {@code TRANSACCIONES}.
     */
    private int cuentaId;

    /**
     * Tipo de movimiento financiero. Valores permitidos: {@code "debito"} (retiro/cargo)
     * o {@code "credito"} (depósito/abono).
     */
    private String tipo;

    /**
     * Monto de la transacción expresado en moneda local (COP). Siempre es un
     * valor positivo mayor que cero; el tipo de movimiento determina si se
     * suma o resta al saldo de la cuenta.
     */
    private double monto;

    /**
     * Descripción opcional del concepto o motivo de la transacción
     * (p. ej. "Pago de nómina", "Retiro cajero automático").
     * Puede ser {@code null} si no se especifica.
     */
    private String descripcion;

    /**
     * Fecha y hora en que se registró la transacción en el sistema.
     * Se asigna automáticamente por la base de datos al momento de la inserción.
     */
    private LocalDateTime fechaTransaccion;

    // -------------------------------------------------------------------------
    // Constructores
    // -------------------------------------------------------------------------

    /**
     * Constructor vacío requerido por frameworks de serialización y reflexión.
     */
    public Transaccion() {
    }

    /**
     * Constructor con todos los campos.
     *
     * @param id                identificador único de la transacción
     * @param cuentaId          identificador de la cuenta afectada
     * @param tipo              tipo de movimiento ({@code "debito"} o {@code "credito"})
     * @param monto             monto positivo de la transacción
     * @param descripcion       descripción opcional del concepto
     * @param fechaTransaccion  fecha y hora de registro de la transacción
     */
    public Transaccion(int id, int cuentaId, String tipo, double monto,
                       String descripcion, LocalDateTime fechaTransaccion) {
        this.id = id;
        this.cuentaId = cuentaId;
        this.tipo = tipo;
        this.monto = monto;
        this.descripcion = descripcion;
        this.fechaTransaccion = fechaTransaccion;
    }

    // -------------------------------------------------------------------------
    // Getters y Setters
    // -------------------------------------------------------------------------

    /**
     * Retorna el identificador único de la transacción.
     *
     * @return id de la transacción
     */
    public int getId() {
        return id;
    }

    /**
     * Establece el identificador único de la transacción.
     *
     * @param id id de la transacción
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retorna el identificador de la cuenta afectada por esta transacción.
     *
     * @return cuentaId de la cuenta
     */
    public int getCuentaId() {
        return cuentaId;
    }

    /**
     * Establece el identificador de la cuenta afectada por esta transacción.
     *
     * @param cuentaId identificador de la cuenta
     */
    public void setCuentaId(int cuentaId) {
        this.cuentaId = cuentaId;
    }

    /**
     * Retorna el tipo de movimiento financiero.
     *
     * @return tipo ({@code "debito"} o {@code "credito"})
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Establece el tipo de movimiento financiero.
     *
     * @param tipo tipo de movimiento ({@code "debito"} o {@code "credito"})
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Retorna el monto de la transacción.
     *
     * @return monto positivo en moneda local (COP)
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Establece el monto de la transacción.
     *
     * @param monto monto positivo de la transacción
     */
    public void setMonto(double monto) {
        this.monto = monto;
    }

    /**
     * Retorna la descripción del concepto de la transacción.
     *
     * @return descripción o {@code null} si no fue especificada
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Establece la descripción del concepto de la transacción.
     *
     * @param descripcion descripción opcional del concepto
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Retorna la fecha y hora de registro de la transacción.
     *
     * @return fecha de la transacción
     */
    public LocalDateTime getFechaTransaccion() {
        return fechaTransaccion;
    }

    /**
     * Establece la fecha y hora de registro de la transacción.
     *
     * @param fechaTransaccion fecha y hora de la transacción
     */
    public void setFechaTransaccion(LocalDateTime fechaTransaccion) {
        this.fechaTransaccion = fechaTransaccion;
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    /**
     * Representación textual de la transacción para depuración.
     *
     * @return cadena con los campos principales de la transacción
     */
    @Override
    public String toString() {
        return "Transaccion{"
                + "id=" + id
                + ", cuentaId=" + cuentaId
                + ", tipo='" + tipo + '\''
                + ", monto=" + monto
                + ", descripcion='" + descripcion + '\''
                + ", fechaTransaccion=" + fechaTransaccion
                + '}';
    }
}
