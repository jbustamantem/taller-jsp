package com.tallerjsp.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz genérica que define las operaciones CRUD básicas para todos los DAOs
 * del sistema tallerJSP.
 *
 * <p>Cada DAO concreto implementa esta interfaz parametrizada con la entidad
 * correspondiente ({@link com.tallerjsp.model.Usuario}, {@link com.tallerjsp.model.Cliente},
 * {@link com.tallerjsp.model.Cuenta}, {@link com.tallerjsp.model.Transaccion}).</p>
 *
 * <p>Todos los métodos declaran {@link SQLException} para que el llamador
 * (normalmente un Servlet) pueda manejar los errores de base de datos de forma
 * centralizada.</p>
 *
 * @param <T> tipo de la entidad gestionada por el DAO
 */
public interface BaseDAO<T> {

    /**
     * Busca una entidad por su identificador primario.
     *
     * @param id identificador único de la entidad
     * @return {@link Optional} con la entidad si existe, o vacío si no se encontró
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    Optional<T> findById(int id) throws SQLException;

    /**
     * Retorna todas las entidades almacenadas en la tabla correspondiente.
     *
     * @return lista (posiblemente vacía) con todas las entidades
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    List<T> findAll() throws SQLException;

    /**
     * Persiste una nueva entidad en la base de datos.
     *
     * @param entity entidad a insertar; el campo {@code id} es ignorado
     *               (la BD lo genera automáticamente)
     * @return identificador generado por la base de datos para la nueva entidad
     * @throws SQLException si ocurre un error de acceso a la base de datos
     *                      o si se viola alguna restricción de integridad
     */
    int save(T entity) throws SQLException;

    /**
     * Actualiza los datos de una entidad existente en la base de datos.
     *
     * @param entity entidad con los nuevos valores; el campo {@code id} identifica
     *               el registro a actualizar
     * @return {@code true} si se actualizó al menos una fila, {@code false} si
     *         no se encontró ningún registro con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    boolean update(T entity) throws SQLException;

    /**
     * Elimina una entidad de la base de datos por su identificador.
     *
     * @param id identificador único de la entidad a eliminar
     * @return {@code true} si se eliminó al menos una fila, {@code false} si
     *         no se encontró ningún registro con ese id
     * @throws SQLException si ocurre un error de acceso a la base de datos
     *                      o si se viola alguna restricción de integridad referencial
     */
    boolean delete(int id) throws SQLException;

    /**
     * Cuenta el número total de entidades almacenadas en la tabla.
     *
     * @return número de registros en la tabla
     * @throws SQLException si ocurre un error de acceso a la base de datos
     */
    int count() throws SQLException;
}
