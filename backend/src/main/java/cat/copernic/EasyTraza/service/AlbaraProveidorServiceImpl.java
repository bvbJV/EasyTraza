package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.AlbaraProveidorDTO;
import cat.copernic.EasyTraza.dto.LiniaAlbaraProveidorDTO;
import cat.copernic.EasyTraza.model.AlbaraProveidor;
import cat.copernic.EasyTraza.model.DocumentAlbara;
import cat.copernic.EasyTraza.model.LiniaAlbaraProveidor;
import cat.copernic.EasyTraza.model.MateriaPrimera;
import cat.copernic.EasyTraza.model.Proveidor;
import cat.copernic.EasyTraza.repository.AlbaraProveidorRepository;
import cat.copernic.EasyTraza.repository.MateriaPrimeraRepository;
import cat.copernic.EasyTraza.repository.ProveidorRepository;
import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.multipart.MultipartFile;

import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.model.Lot;
import cat.copernic.EasyTraza.repository.LotRepository;

/**
 * Implementació del servei d'albarans de proveïdor. Conté la lògica de negoci
 * per a les operacions CRUD, incloent la gestió dels lots associats a cada
 * albarà.
 */
@Service
public class AlbaraProveidorServiceImpl implements AlbaraProveidorService {

    private final AlbaraProveidorRepository repository;
    private final ProveidorRepository proveidorRepository;
    private final MateriaPrimeraRepository materiaPrimeraRepository;
    private final LotRepository lotRepository;

    private static final Logger log = LoggerFactory.getLogger(AlbaraProveidorServiceImpl.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository el repositori d'albarans de proveïdor
     * @param proveidorRepository el repositori de proveïdors
     * @param materiaPrimeraRepository el repositori de matèries primeres
     */
    public AlbaraProveidorServiceImpl(AlbaraProveidorRepository repository,
            ProveidorRepository proveidorRepository,
            MateriaPrimeraRepository materiaPrimeraRepository,
            LotRepository lotRepository) {         // ← NOU
        this.repository = repository;
        this.proveidorRepository = proveidorRepository;
        this.materiaPrimeraRepository = materiaPrimeraRepository;
        this.lotRepository = lotRepository;                                    // ← NOU
    }

    /**
     * Retorna tots els albarans de proveïdor del sistema.
     *
     * @return llista de {@link AlbaraProveidorDTO}
     */
    @Override
    @Transactional(readOnly = true)
    public List<AlbaraProveidorDTO> findAll() {
        log.info("Obtenint tots els albarans de proveïdor");
        return repository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cerca un albarà de proveïdor per identificador.
     *
     * @param id l'identificador de l'albarà
     * @return el {@link AlbaraProveidorDTO} corresponent
     * @throws EntityNotFoundException si no es troba cap albarà amb l'id
     * indicat
     */
    @Override
    @Transactional(readOnly = true)
    public AlbaraProveidorDTO findById(Long id) {
        log.info("Cercant albarà de proveïdor amb id: {}", id);
        AlbaraProveidor albara = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Albarà de proveïdor no trobat amb id: " + id));
        return toDTO(albara);
    }

    /**
     * Crea un nou albarà de proveïdor amb els seus lots.
     *
     * @param dto les dades del nou albarà
     * @return el {@link AlbaraProveidorDTO} de l'albarà creat
     * @throws EntityNotFoundException si el proveïdor o alguna matèria primera
     * no existeix
     */
    @Override
    @Transactional
    public AlbaraProveidorDTO create(AlbaraProveidorDTO dto, List<MultipartFile> fitxers) {
        log.info("Creant albarà de proveïdor per a proveïdor id: {}", dto.getProveidorId());

        Proveidor proveidor = proveidorRepository.findById(dto.getProveidorId())
                .orElseThrow(() -> new EntityNotFoundException(
                "Proveïdor no trobat amb id: " + dto.getProveidorId()));

        AlbaraProveidor albara = new AlbaraProveidor(null, dto.getDataRecepcio(), proveidor);
        afegirLots(albara, dto);

        if (fitxers != null) {
            for (MultipartFile f : fitxers) {
                if (!f.isEmpty()) {
                    try {
                        DocumentAlbara doc = new DocumentAlbara(
                                f.getOriginalFilename(),
                                f.getContentType(),
                                f.getBytes(),
                                albara);
                        albara.getDocuments().add(doc);
                    } catch (IOException e) {
                        log.error("Error llegint fitxer {}: {}", f.getOriginalFilename(), e.getMessage());
                        throw new RuntimeException("Error en llegir el fitxer: " + f.getOriginalFilename());
                    }
                }
            }
        }

        AlbaraProveidor savedAlbara = repository.save(albara);

        for (LiniaAlbaraProveidor linia : savedAlbara.getLinies()) {
            Lot lot = new Lot(
                    null,
                    linia.getIdLot(),
                    EstatLot.EN_ESTOC,
                    linia.getMateriaPrimera(),
                    savedAlbara.getProveidor(),
                    savedAlbara.getDataRecepcio(),
                    null,
                    null,
                    savedAlbara);   // ← nou paràmetre
            lotRepository.save(lot);
            log.info("Lot {} creat en estat EN_ESTOC", linia.getIdLot());
        }

        return toDTO(savedAlbara);

    }

    /**
     * Actualitza les dades d'un albarà de proveïdor existent. Substitueix
     * completament els lots anteriors pels nous.
     *
     * @param id l'identificador de l'albarà a actualitzar
     * @param dto les noves dades
     * @return el {@link AlbaraProveidorDTO} actualitzat
     * @throws EntityNotFoundException si l'albarà, el proveïdor o alguna
     * matèria primera no existeix
     */
    @Override
    @Transactional
    public AlbaraProveidorDTO update(Long id, AlbaraProveidorDTO dto, List<MultipartFile> fitxers) {
        log.info("Actualitzant albarà de proveïdor amb id: {}", id);
        // Guarda: no es pot modificar si hi ha lots actius
        if (lotRepository.existsByAlbaraProveidorIdAndEstatIn(
                id, List.of(EstatLot.OBERT, EstatLot.ACABAT))) {
            throw new IllegalStateException(
                    "No es pot modificar l'albarà #" + id
                    + " perquè té lots que ja han estat iniciats o finalitzats.");
        }

        AlbaraProveidor albara = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Albarà de proveïdor no trobat amb id: " + id));

        Proveidor proveidor = proveidorRepository.findById(dto.getProveidorId())
                .orElseThrow(() -> new EntityNotFoundException(
                "Proveïdor no trobat amb id: " + dto.getProveidorId()));

        albara.setDataRecepcio(dto.getDataRecepcio());
        albara.setProveidor(proveidor);

        // Substitueix els lots existents pels nous
        albara.getLinies().clear();
        afegirLots(albara, dto);

        if (fitxers != null) {
            for (MultipartFile f : fitxers) {
                if (!f.isEmpty()) {
                    try {
                        DocumentAlbara doc = new DocumentAlbara(
                                f.getOriginalFilename(),
                                f.getContentType(),
                                f.getBytes(),
                                albara);
                        albara.getDocuments().add(doc);
                    } catch (IOException e) {
                        log.error("Error llegint fitxer {}: {}", f.getOriginalFilename(), e.getMessage());
                        throw new RuntimeException("Error en llegir el fitxer: " + f.getOriginalFilename());
                    }
                }
            }
        }

        return toDTO(repository.save(albara));
    }

    /**
     * Elimina un albarà de proveïdor per identificador.
     *
     * @param id l'identificador de l'albarà a eliminar
     * @throws EntityNotFoundException si no es troba cap albarà amb l'id
     * indicat
     */
    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminant albarà de proveïdor amb id: {}", id);
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Albarà de proveïdor no trobat amb id: " + id);
        }

        if (lotRepository.existsByAlbaraProveidorIdAndEstatIn(
                id, List.of(EstatLot.OBERT, EstatLot.ACABAT))) {
            throw new IllegalStateException(
                    "No es pot eliminar l'albarà #" + id
                    + " perquè té lots que ja han estat iniciats o finalitzats.");
        }

        // Eliminar els lots EN_ESTOC associats
        lotRepository.findByAlbaraProveidorId(id)
                .forEach(lotRepository::delete);

        repository.deleteById(id);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────
    /**
     * Afegeix els lots del DTO a l'entitat albarà, resolent les referències a
     * matèria primera des del repositori.
     *
     * @param albara l'entitat albarà destí
     * @param dto el DTO amb els lots a afegir
     */
    private void afegirLots(AlbaraProveidor albara, AlbaraProveidorDTO dto) {
        for (LiniaAlbaraProveidorDTO ldto : dto.getLots()) {
            MateriaPrimera mp = materiaPrimeraRepository.findById(ldto.getMateriaPrimeraId())
                    .orElseThrow(() -> new EntityNotFoundException(
                    "Matèria primera no trobada amb id: " + ldto.getMateriaPrimeraId()));

            LiniaAlbaraProveidor linia = new LiniaAlbaraProveidor(
                    null, ldto.getIdLot(), mp, ldto.getQuantitat(), ldto.getUnitats(), albara);
            albara.getLinies().add(linia);
        }
    }

    /**
     * Converteix una entitat {@link AlbaraProveidor} a
     * {@link AlbaraProveidorDTO}.
     *
     * @param a l'entitat
     * @return el DTO
     */
    private AlbaraProveidorDTO toDTO(AlbaraProveidor a) {
        AlbaraProveidorDTO dto = new AlbaraProveidorDTO(
                a.getId(),
                a.getDataRecepcio(),
                a.getProveidor().getCif(),
                a.getProveidor().getNom());
        dto.setLots(a.getLinies().stream()
                .map(l -> new LiniaAlbaraProveidorDTO(
                l.getId(),
                l.getIdLot(),
                l.getMateriaPrimera().getId(),
                l.getMateriaPrimera().getNom(),
                l.getQuantitat(),
                l.getUnitats()))
                .collect(Collectors.toList()));
        return dto;
    }
}
