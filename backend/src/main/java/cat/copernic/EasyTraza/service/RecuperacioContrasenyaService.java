package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */

/**
 * Servei per a la recuperació de contrasenya (RF26).
 */
public interface RecuperacioContrasenyaService {

    /**
     * Gestiona la sol·licitud de recuperació: genera token, guarda a BD i envia email.
     * Si l'email no existeix al sistema, no fa res (per seguretat, no revela si l'email existeix).
     *
     * @param email l'email introduït per l'usuari
     */
    void processarSolicitudRecuperacio(String email);

    /**
     * Valida si un token existeix i no ha caducat.
     *
     * @param token el token UUID
     * @return true si és vàlid, false si no existeix o ha caducat
     */
    boolean esTokenValid(String token);

    /**
     * Actualitza la contrasenya de l'usuari associat al token i elimina el token.
     *
     * @param token          el token UUID vàlid
     * @param novaContrasenya la nova contrasenya en clar (es xifrarà amb BCrypt)
     */
    void actualitzarContrasenya(String token, String novaContrasenya);
}
