package cat.copernic.EasyTraza.repository;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.model.ResetTokenContrasenya;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositori JPA per als tokens de recuperació de contrasenya (RF26).
 */
@Repository
public interface ResetTokenContrasenyaRepository extends JpaRepository<ResetTokenContrasenya, Long> {

    /**
     * Cerca un token pel seu valor UUID.
     *
     * @param token el token UUID
     * @return el token si existeix
     */
    Optional<ResetTokenContrasenya> findByToken(String token);

    /**
     * Elimina tots els tokens associats a un email.
     * S'usa per evitar tokens antics quan es genera un de nou.
     *
     * @param email l'email de l'usuari
     */
    void deleteByEmail(String email);
}
