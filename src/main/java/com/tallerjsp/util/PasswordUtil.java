package com.tallerjsp.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Clase utilitaria para el hashing de contraseñas.
 *
 * <p>Proporciona un método estático para transformar una contraseña en texto
 * plano a su representación hash SHA-256 en formato hexadecimal. Esta clase
 * no es instanciable; todos sus métodos son estáticos.</p>
 *
 * <p><strong>Nota pedagógica importante:</strong> En producción se usaría
 * BCrypt o Argon2 (con sal aleatoria y factor de costo configurable) en lugar
 * de SHA-256 puro. SHA-256 se usa aquí por simplicidad didáctica y para evitar
 * dependencias adicionales. BCrypt está disponible en Spring Security Crypto o
 * en la librería {@code org.mindrot:jbcrypt}.</p>
 *
 * <p>SHA-256 sin sal es vulnerable a ataques de diccionario y tablas rainbow.
 * Para un sistema bancario real, nunca se debe usar SHA-256 puro para
 * contraseñas.</p>
 *
 * @author tallerJSP
 * @version 1.0
 * @see java.security.MessageDigest
 */
public final class PasswordUtil {

    /**
     * Constructor privado para evitar instanciación de esta clase utilitaria.
     */
    private PasswordUtil() {
        throw new UnsupportedOperationException("Clase utilitaria, no instanciable.");
    }

    /**
     * Genera el hash SHA-256 de una contraseña y lo retorna como cadena
     * hexadecimal de 64 caracteres en minúsculas.
     *
     * <p>El proceso es el siguiente:</p>
     * <ol>
     *   <li>La contraseña se codifica en bytes usando UTF-8.</li>
     *   <li>Se aplica el algoritmo SHA-256 mediante {@link MessageDigest}.</li>
     *   <li>El arreglo de 32 bytes resultante se convierte a una cadena
     *       hexadecimal de 64 caracteres (2 caracteres hex por byte).</li>
     * </ol>
     *
     * <p><strong>Ejemplo de uso:</strong></p>
     * <pre>{@code
     * String hash = PasswordUtil.hashPassword("miContraseña123");
     * // hash es una cadena de 64 caracteres hexadecimales en minúsculas
     * }</pre>
     *
     * @param password la contraseña en texto plano a hashear; no debe ser
     *                 {@code null}
     * @return cadena hexadecimal de exactamente 64 caracteres (lowercase)
     *         representando el hash SHA-256 de la contraseña
     * @throws RuntimeException si el algoritmo SHA-256 no está disponible en
     *                          la JVM (no debería ocurrir en ningún JDK estándar)
     * @throws NullPointerException si {@code password} es {@code null}
     */
    public static String hashPassword(String password) {
        try {
            // Obtener instancia del algoritmo SHA-256 de la JVM
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            // Codificar la contraseña en bytes UTF-8 y calcular el hash
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            // Convertir el arreglo de bytes a cadena hexadecimal
            // Cada byte produce exactamente 2 caracteres hex → 32 bytes = 64 chars
            StringBuilder hexString = new StringBuilder(64);
            for (byte b : hashBytes) {
                // String.format("%02x", b) produce 2 dígitos hex en minúsculas
                // El "02" garantiza el relleno con cero a la izquierda si es necesario
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            // SHA-256 es obligatorio en todo JDK estándar (Java SE 7+),
            // por lo que esta excepción no debería ocurrir nunca en la práctica.
            throw new RuntimeException(
                "SHA-256 no está disponible en esta JVM. "
                + "Esto no debería ocurrir en ningún JDK estándar.", e);
        }
    }
}
