package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.ProducteDTO;
import java.util.List;

/**
 * Interfície de servei per a la gestió de productes.
 * Defineix les operacions CRUD disponibles.
 */
public interface ProducteService {

    List<ProducteDTO> findAll();

    ProducteDTO findById(Long id);

    ProducteDTO create(ProducteDTO dto);

    ProducteDTO update(Long id, ProducteDTO dto);

    void delete(Long id);
}