package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.MateriaPrimeraDTO;
import cat.copernic.EasyTraza.model.MateriaPrimera;
import cat.copernic.EasyTraza.repository.MateriaPrimeraRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementació del servei de matèries primeres.
 * Conté la lògica de negoci per a les operacions CRUD.
 */
@Service
public class MateriaPrimeraServiceImpl implements MateriaPrimeraService {

    private final MateriaPrimeraRepository repository;

    private static final Logger log = LoggerFactory.getLogger(MateriaPrimeraServiceImpl.class);

    public MateriaPrimeraServiceImpl(MateriaPrimeraRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<MateriaPrimeraDTO> findAll() {
        log.info("Obtenint totes les matèries primeres");
        return repository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MateriaPrimeraDTO findById(Long id) {
        log.info("Cercant matèria primera amb id: {}", id);
        MateriaPrimera mp = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Matèria primera no trobada amb id: " + id));
        return toDTO(mp);
    }

    @Override
    public MateriaPrimeraDTO create(MateriaPrimeraDTO dto) {
        log.info("Creant matèria primera: {}", dto.getNom());
        if (repository.existsByNom(dto.getNom())) {
            throw new IllegalArgumentException(
                    "Ja existeix una matèria primera amb el nom: " + dto.getNom());
        }
        MateriaPrimera saved = repository.save(toEntity(dto));
        return toDTO(saved);
    }

    @Override
    public MateriaPrimeraDTO update(Long id, MateriaPrimeraDTO dto) {
        log.info("Actualitzant matèria primera amb id: {}", id);
        MateriaPrimera existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Matèria primera no trobada amb id: " + id));
        existing.setNom(dto.getNom());
        existing.setDescripcio(dto.getDescripcio());
        return toDTO(repository.save(existing));
    }

    @Override
    public void delete(Long id) {
        log.info("Eliminant matèria primera amb id: {}", id);
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Matèria primera no trobada amb id: " + id);
        }
        repository.deleteById(id);
    }

    /**
     * Converteix una entitat {@link MateriaPrimera} a {@link MateriaPrimeraDTO}.
     * @param mp l'entitat
     * @return el DTO
     */
    private MateriaPrimeraDTO toDTO(MateriaPrimera mp) {
        return new MateriaPrimeraDTO(mp.getId(), mp.getNom(), mp.getDescripcio());
    }

    /**
     * Converteix un {@link MateriaPrimeraDTO} a entitat {@link MateriaPrimera}.
     * @param dto el DTO
     * @return l'entitat
     */
    private MateriaPrimera toEntity(MateriaPrimeraDTO dto) {
        return new MateriaPrimera(null, dto.getNom(), dto.getDescripcio());
    }
}
