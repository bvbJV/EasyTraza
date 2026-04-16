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

    ProveidorDTO findById(Long id);

    ProveidorDTO create(ProveidorDTO dto);

    ProveidorDTO update(Long id, ProveidorDTO dto);

    void delete(Long id);
}