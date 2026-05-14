package cat.copernic.EasyTraza.repository;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.model.AlbaraProveidor;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositori JPA per a la gestió d'albarans de proveïdor. Proporciona
 * operacions CRUD sobre l'entitat {@link AlbaraProveidor}.
 */
@Repository
public interface AlbaraProveidorRepository extends JpaRepository<AlbaraProveidor, Long> {

    /**
     * Cerca tots els albarans d'un proveïdor determinat.
     *
     * @param cif
     * @return llista d'albarans del proveïdor
     */
    List<AlbaraProveidor> findByProveidorCif(String cif);

    /**
     * Cerca albarans del mateix proveïdor i data de recepció. Usat per detectar
     * albarans duplicats abans de crear-ne un de nou.
     *
     * @param cif CIF del proveïdor
     * @param dataRecepcio data de recepció
     * @return llista d'albarans coincidents (normalment buida o amb un element)
     */
    List<AlbaraProveidor> findByProveidorCifAndDataRecepcio(String cif, LocalDate dataRecepcio);
    
        boolean existsByProveidorCif(String cif);


}
