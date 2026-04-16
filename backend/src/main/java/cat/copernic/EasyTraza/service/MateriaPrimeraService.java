package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.MateriaPrimeraDTO;
import java.util.List;

/**
 * Interfície de servei per a la gestió de matèries primeres.
 * Defineix les operacions CRUD disponibles.
 */
public interface MateriaPrimeraService {


    List<MateriaPrimeraDTO> findAll();

    MateriaPrimeraDTO findById(Long id);

    MateriaPrimeraDTO create(MateriaPrimeraDTO dto);

    MateriaPrimeraDTO update(Long id, MateriaPrimeraDTO dto);

    void delete(Long id);
}
