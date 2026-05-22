package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.ProducteDTO;
import cat.copernic.EasyTraza.model.Producte;
import cat.copernic.EasyTraza.repository.AlbaraClientRepository;
import cat.copernic.EasyTraza.repository.ProducteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementació del servei de productes. Conté la lògica de negoci per a les
 * operacions CRUD.
 */
@Service
public class ProducteServiceImpl implements ProducteService {

    private final ProducteRepository repository;
    private final AlbaraClientRepository albaraClientRepository;

    private static final Logger log = LoggerFactory.getLogger(ProducteServiceImpl.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository el repositori de productes
     */
    public ProducteServiceImpl(ProducteRepository repository,
            AlbaraClientRepository albaraClientRepository) {
        this.repository = repository;
        this.albaraClientRepository = albaraClientRepository;
    }

    /**
     * Retorna tots els productes del sistema.
     *
     * @return llista de {@link ProducteDTO}
     */
    @Override
    public List<ProducteDTO> findAll() {
        log.info("Obtenint tots els productes ordenats per nom");
        return repository.findAllByOrderByNomAsc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cerca un producte per identificador.
     *
     * @param id l'identificador del producte
     * @return el {@link ProducteDTO} corresponent
     * @throws EntityNotFoundException si no es troba el producte
     */
    @Override
    public ProducteDTO findById(Long id) {
        log.info("Cercant producte amb id: {}", id);
        Producte producte = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Producte no trobat amb id: " + id));
        return toDTO(producte);
    }

    /**
     * Crea un nou producte.
     *
     * @param dto les dades del producte a crear
     * @return el {@link ProducteDTO} del producte creat
     */
    @Override
    public ProducteDTO create(ProducteDTO dto) {
        log.info("Creant producte: {}", dto.getDescripcio());
        if (repository.existsByNom(dto.getNom())) {
            throw new IllegalArgumentException(
                    "Ja existeix un producte amb el nom: " + dto.getNom());
        }
        Producte saved = repository.save(toEntity(dto));
        return toDTO(saved);
    }

    /**
     * Actualitza un producte existent.
     *
     * @param id l'identificador del producte a actualitzar
     * @param dto les noves dades
     * @return el {@link ProducteDTO} actualitzat
     * @throws EntityNotFoundException si no es troba el producte
     */
    @Override
    public ProducteDTO update(Long id, ProducteDTO dto) {
        log.info("Actualitzant producte amb id: {}", id);
        Producte existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Producte no trobat amb id: " + id));

        if (repository.existsByNomAndIdNot(dto.getNom(), id)) {
            throw new IllegalArgumentException(
                    "Ja existeix un altre producte amb el nom: " + dto.getNom());
        }
        existing.setNom(dto.getNom());
        existing.setDescripcio(dto.getDescripcio());
        return toDTO(repository.save(existing));
    }

    /**
     * Elimina un producte per identificador.
     *
     * @param id l'identificador del producte a eliminar
     * @throws EntityNotFoundException si no es troba el producte
     */
    @Override
    public void delete(Long id) {
        log.info("Eliminant producte amb id: {}", id);
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Producte no trobat amb id: " + id);
        }
        if (albaraClientRepository.existsByLiniesProducteId(id)) {
            throw new IllegalStateException(
                    "No es pot eliminar el producte perquè està referenciat en albarans de client.");
        }
        repository.deleteById(id);
    }

    /**
     * Converteix una entitat {@link Producte} a {@link ProducteDTO}.
     *
     * @param p l'entitat
     * @return el DTO
     */
    private ProducteDTO toDTO(Producte p) {
        ProducteDTO dto = new ProducteDTO(p.getId(), p.getNom(), p.getDescripcio());
        dto.setTeLinies(albaraClientRepository.existsByLiniesProducteId(p.getId()));
        return dto;
    }

    /**
     * Converteix un {@link ProducteDTO} a entitat {@link Producte}.
     *
     * @param dto el DTO
     * @return l'entitat
     */
    private Producte toEntity(ProducteDTO dto) {
        return new Producte(null, dto.getNom(), dto.getDescripcio());
    }
}
