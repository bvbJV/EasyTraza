package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.ProveidorDTO;
import java.util.List;

/**
 * Interfície de servei per a la gestió de proveïdors.
 * Defineix les operacions CRUD disponibles.
 */
public interface ProveidorService {

    List<ProveidorDTO> findAll();

    ProveidorDTO findById(String cif);

    ProveidorDTO create(ProveidorDTO dto);

    ProveidorDTO update(String cif, ProveidorDTO dto);

    void delete(String cif);
}