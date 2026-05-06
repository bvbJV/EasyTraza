package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.ProveidorDTO;
import cat.copernic.EasyTraza.model.Proveidor;
import cat.copernic.EasyTraza.repository.ProveidorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementació del servei de proveïdors.
 * Conté la lògica de negoci per a les operacions CRUD.
 */
@Service
public class ProveidorServiceImpl implements ProveidorService {

    private final ProveidorRepository repository;

    private static final Logger log = LoggerFactory.getLogger(ProveidorServiceImpl.class);

    /**
     * Constructor amb injecció de dependències.
     * @param repository el repositori de proveïdors
     */
    public ProveidorServiceImpl(ProveidorRepository repository) {
        this.repository = repository;
    }

    /**
     * Retorna tots els proveïdors del sistema.
     * @return llista de {@link ProveidorDTO}
     */
    @Override
    public List<ProveidorDTO> findAll() {
        log.info("Obtenint tots els proveïdors");
        return repository.findAllByOrderByNomAsc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cerca un proveïdor per identificador.
     * @param id l'identificador del proveïdor
     * @return el {@link ProveidorDTO} corresponent
     * @throws EntityNotFoundException si no es troba cap proveïdor amb l'id indicat
     */
    @Override
    public ProveidorDTO findById(Long id) {
        log.info("Cercant proveïdor amb id: {}", id);
        Proveidor p = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Proveïdor no trobat amb id: " + id));
        return toDTO(p);
    }

    /**
     * Crea un nou proveïdor al sistema.
     * @param dto les dades del nou proveïdor
     * @return el {@link ProveidorDTO} del proveïdor creat
     * @throws IllegalArgumentException si ja existeix un proveïdor amb el mateix CIF
     */
    @Override
    public ProveidorDTO create(ProveidorDTO dto) {
        log.info("Creant proveïdor: {}", dto.getNom());
        if (repository.existsByCif(dto.getCif())) {
            throw new IllegalArgumentException(
                    "Ja existeix un proveïdor amb el CIF: " + dto.getCif());
        }
        Proveidor saved = repository.save(toEntity(dto));
        return toDTO(saved);
    }

    /**
     * Actualitza les dades d'un proveïdor existent.
     * @param id  l'identificador del proveïdor a actualitzar
     * @param dto les noves dades
     * @return el {@link ProveidorDTO} actualitzat
     * @throws EntityNotFoundException  si no es troba cap proveïdor amb l'id indicat
     * @throws IllegalArgumentException si el CIF ja pertany a un altre proveïdor
     */
    @Override
    public ProveidorDTO update(Long id, ProveidorDTO dto) {
        log.info("Actualitzant proveïdor amb id: {}", id);
        Proveidor existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Proveïdor no trobat amb id: " + id));

        if (repository.existsByCifAndIdNot(dto.getCif(), id)) {
            throw new IllegalArgumentException(
                    "Ja existeix un altre proveïdor amb el CIF: " + dto.getCif());
        }

        existing.setCif(dto.getCif());
        existing.setNom(dto.getNom());
        existing.setAdreca(dto.getAdreca());
        existing.setRegistreSanitari(dto.getRegistreSanitari());
        return toDTO(repository.save(existing));
    }

    /**
     * Elimina un proveïdor per identificador.
     * @param id l'identificador del proveïdor a eliminar
     * @throws EntityNotFoundException si no es troba cap proveïdor amb l'id indicat
     */
    @Override
    public void delete(Long id) {
        log.info("Eliminant proveïdor amb id: {}", id);
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Proveïdor no trobat amb id: " + id);
        }
        repository.deleteById(id);
    }

    /**
     * Converteix una entitat {@link Proveidor} a {@link ProveidorDTO}.
     * @param p l'entitat
     * @return el DTO
     */
    private ProveidorDTO toDTO(Proveidor p) {
        return new ProveidorDTO(p.getId(), p.getCif(), p.getNom(), p.getAdreca(), p.getRegistreSanitari());
    }

    /**
     * Converteix un {@link ProveidorDTO} a entitat {@link Proveidor}.
     * @param dto el DTO
     * @return l'entitat
     */
    private Proveidor toEntity(ProveidorDTO dto) {
        return new Proveidor(null, dto.getCif(), dto.getNom(), dto.getAdreca(), dto.getRegistreSanitari());
    }
}