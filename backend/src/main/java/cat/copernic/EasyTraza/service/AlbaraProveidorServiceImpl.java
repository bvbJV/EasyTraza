package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.AlbaraProveidorDTO;
import cat.copernic.EasyTraza.dto.LiniaAlbaraProveidorDTO;
import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.model.*;
import cat.copernic.EasyTraza.repository.*;
import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Implementació del servei d'albarans de proveïdor. Conté la lògica de negoci
 * per a les operacions CRUD, incloent la gestió dels lots associats a cada
 * albarà mitjançant el patró "find-or-create": si el lot ja existeix a la BD
 * (mateixa clau de negoci: idLot + proveïdor + matèria primera), es reutilitza
 * el registre existent en lloc de crear-ne un de duplicat.
 */
@Service
public class AlbaraProveidorServiceImpl implements AlbaraProveidorService {

    private static final Logger log = LoggerFactory.getLogger(AlbaraProveidorServiceImpl.class);

    private final AlbaraProveidorRepository repository;
    private final ProveidorRepository proveidorRepository;
    private final MateriaPrimeraRepository materiaPrimeraRepository;
    private final LotRepository lotRepository;
    private final LiniaAlbaraProveidorRepository liniaRepository;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository repositori d'albarans de proveïdor
     * @param proveidorRepository repositori de proveïdors
     * @param materiaPrimeraRepository repositori de matèries primeres
     * @param lotRepository repositori de lots
     * @param liniaRepository repositori de línies d'albarà de proveïdor
     */
    public AlbaraProveidorServiceImpl(AlbaraProveidorRepository repository,
            ProveidorRepository proveidorRepository,
            MateriaPrimeraRepository materiaPrimeraRepository,
            LotRepository lotRepository,
            LiniaAlbaraProveidorRepository liniaRepository) {
        this.repository = repository;
        this.proveidorRepository = proveidorRepository;
        this.materiaPrimeraRepository = materiaPrimeraRepository;
        this.lotRepository = lotRepository;
        this.liniaRepository = liniaRepository;
    }

    // ── Lectura ───────────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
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
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public AlbaraProveidorDTO findById(Long id) {
        log.info("Cercant albarà de proveïdor amb id: {}", id);
        return toDTO(repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Albarà de proveïdor no trobat amb id: " + id)));
    }

    // ── Creació ───────────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
     *
     * <p>
     * Valida que no existeixi un albarà idèntic (mateix proveïdor, mateixa data
     * i exactament el mateix conjunt d'identificadors de lot) abans de
     * persistir. Per a cada línia, aplica el patró "find-or-create" sobre la
     * taula de lots: si el lot ja existeix es reutilitza; si no, es crea en
     * estat EN_ESTOC.</p>
     */
    @Override
    @Transactional
    public AlbaraProveidorDTO create(AlbaraProveidorDTO dto, List<MultipartFile> fitxers) {
        log.info("Creant albarà de proveïdor per a proveïdor id: {}", dto.getProveidorId());

        Proveidor proveidor = proveidorRepository.findById(dto.getProveidorId())
                .orElseThrow(() -> new EntityNotFoundException(
                "Proveïdor no trobat amb id: " + dto.getProveidorId()));

        validarNoEsDuplica(proveidor.getCif(), dto);

        AlbaraProveidor albara = new AlbaraProveidor(null, dto.getDataRecepcio(), proveidor);
        afegirLiniesAmbLots(albara, dto, proveidor);
        afegirDocuments(albara, fitxers);

        AlbaraProveidor saved = repository.save(albara);
        log.info("Albarà #{} creat correctament", saved.getId());
        return toDTO(saved);
    }

    // ── Actualització ────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public AlbaraProveidorDTO update(Long id, AlbaraProveidorDTO dto,
            List<MultipartFile> fitxers) {
        log.info("Actualitzant albarà de proveïdor amb id: {}", id);

        if (liniaRepository.existsByAlbaraProveidorIdAndLotEstatIn(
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
        albara.getLinies().clear();   // orphanRemoval elimina les línies antigues
        afegirLiniesAmbLots(albara, dto, proveidor);
        afegirDocuments(albara, fitxers);

        return toDTO(repository.save(albara));
    }

    // ── Eliminació ────────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
     *
     * <p>
     * Elimina únicament els lots en estat EN_ESTOC que no siguin referenciats
     * per cap altre albarà. Els lots OBERT o ACABAT (i els compartits) es
     * mantenen intactes.</p>
     */
    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminant albarà de proveïdor amb id: {}", id);

        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Albarà de proveïdor no trobat amb id: " + id);
        }

        if (liniaRepository.existsByAlbaraProveidorIdAndLotEstatIn(
                id, List.of(EstatLot.OBERT, EstatLot.ACABAT))) {
            throw new IllegalStateException(
                    "No es pot eliminar l'albarà #" + id
                    + " perquè té lots que ja han estat iniciats o finalitzats.");
        }

        // 1. Recollir lots EN_ESTOC exclusius ABANS d'eliminar les línies
        List<Lot> lotsAEliminar = liniaRepository.findByAlbaraProveidorId(id).stream()
                .map(LiniaAlbaraProveidor::getLot)
                .filter(lot -> lot != null
                && lot.getEstat() == EstatLot.EN_ESTOC
                && !liniaRepository.existsByLotIdAndAlbaraProveidorIdNot(lot.getId(), id))
                .collect(Collectors.toList());

        // 2. Eliminar les línies explícitament (evita que Hibernate posi lot_id = NULL)
        liniaRepository.deleteByAlbaraProveidorId(id);

        // 3. Eliminar els lots orfes (ara ja no tenen línies que els referencien)
        lotsAEliminar.forEach(lot -> {
            lotRepository.delete(lot);
            log.info("Lot {} eliminat per ser exclusiu de l'albarà #{}", lot.getIdLot(), id);
        });

        // 4. Eliminar l'albarà
        repository.deleteById(id);
    }

    // ── Helpers privats ───────────────────────────────────────────────────────
    /**
     * Valida que no existeixi cap albarà amb el mateix proveïdor, la mateixa
     * data de recepció i exactament el mateix conjunt d'identificadors de lot.
     *
     * @param proveidorCif CIF del proveïdor
     * @param dto dades del nou albarà
     * @throws IllegalArgumentException si es detecta un duplicat
     */
    private void validarNoEsDuplica(String proveidorCif, AlbaraProveidorDTO dto) {
        List<AlbaraProveidor> candidats = repository
                .findByProveidorCifAndDataRecepcio(proveidorCif, dto.getDataRecepcio());

        if (candidats.isEmpty()) {
            return;
        }

        Set<String> idsNous = dto.getLots().stream()
                .map(l -> l.getIdLot().trim().toUpperCase() + "_" + l.getMateriaPrimeraId())
                .collect(Collectors.toSet());

        for (AlbaraProveidor existent : candidats) {
            Set<String> idsExistents = existent.getLinies().stream()
                    .map(l -> l.getIdLot().trim().toUpperCase() + "_" + l.getMateriaPrimera().getId())
                    .collect(Collectors.toSet());

            if (idsExistents.equals(idsNous)) {
                throw new IllegalArgumentException(
                        "Ja existeix l'albarà #" + existent.getId()
                        + " del mateix proveïdor, data i lots idèntics. "
                        + "Si es tracta d'una entrega diferent, modifica els identificadors de lot.");
            }
        }
    }

    /**
     * Afegeix les línies del DTO a l'albarà aplicant el patró find-or-create
     * sobre la taula de lots: si el lot ja existeix (mateixa clau de negoci:
     * idLot + proveïdor + matèria primera), es reutilitza el registre existent;
     * en cas contrari, es crea un nou lot en estat EN_ESTOC.
     *
     * @param albara entitat destí
     * @param dto DTO amb les línies
     * @param proveidor proveïdor resolt
     */
    private void afegirLiniesAmbLots(AlbaraProveidor albara,
            AlbaraProveidorDTO dto,
            Proveidor proveidor) {
        for (LiniaAlbaraProveidorDTO ldto : dto.getLots()) {
            MateriaPrimera mp = materiaPrimeraRepository.findById(ldto.getMateriaPrimeraId())
                    .orElseThrow(() -> new EntityNotFoundException(
                    "Matèria primera no trobada amb id: " + ldto.getMateriaPrimeraId()));

            Lot lot = trobarOCrearLot(ldto.getIdLot(), mp, proveidor, albara, ldto.getDataCaducitat());

            // Passa lot directament al constructor de 7 paràmetres — elimina el setLot() posterior
            LiniaAlbaraProveidor linia = new LiniaAlbaraProveidor(
                    null, ldto.getIdLot(), mp, ldto.getQuantitat(), ldto.getUnitats(), albara, lot);
            albara.getLinies().add(linia);
        }
    }

    /**
     * Cerca un lot existent per la seva clau de negoci
     * {@code (idLot, proveidorCif, materiaPrimeraId)}. Si no existeix, crea un
     * nou lot en estat EN_ESTOC.
     *
     * @param idLot identificador del lot de l'embalatge
     * @param mp matèria primera associada
     * @param proveidor proveïdor associat
     * @param albara albarà de context (per als logs)
     * @return el lot existent o el nou lot persistit
     */
    private Lot trobarOCrearLot(String idLot, MateriaPrimera mp,
            Proveidor proveidor, AlbaraProveidor albara, LocalDate dataCaducitat) {
        String idLotNormalitzat = idLot.trim().toUpperCase();

        return lotRepository
                .findByIdLotAndProveidorCifAndMateriaPrimeraId(
                        idLotNormalitzat, proveidor.getCif(), mp.getId())
                .map(lotExistent -> {
                    log.info("Lot {} reutilitzat (id BD: {})", idLotNormalitzat, lotExistent.getId());
                    return lotExistent;
                })
                .orElseGet(() -> {
                    Lot nou = new Lot(null, idLotNormalitzat, EstatLot.EN_ESTOC,
                            mp, proveidor, dataCaducitat, null, null);
                    Lot saved = lotRepository.save(nou);
                    log.info("Lot {} creat en estat EN_ESTOC (id BD: {})",
                            idLotNormalitzat, saved.getId());
                    return saved;
                });
    }

    /**
     * Afegeix els documents adjunts a l'albarà. Ignora els fitxers buits.
     *
     * @param albara entitat destí
     * @param fitxers llista de fitxers (pot ser nul·la)
     */
    private void afegirDocuments(AlbaraProveidor albara, List<MultipartFile> fitxers) {
        if (fitxers == null) {
            return;
        }
        for (MultipartFile f : fitxers) {
            if (!f.isEmpty()) {
                try {
                    albara.getDocuments().add(new DocumentAlbara(
                            f.getOriginalFilename(), f.getContentType(), f.getBytes(), albara));
                } catch (IOException e) {
                    log.error("Error llegint fitxer {}: {}", f.getOriginalFilename(), e.getMessage());
                    throw new RuntimeException("Error en llegir el fitxer: " + f.getOriginalFilename());
                }
            }
        }
    }

    /**
     * Converteix una entitat {@link AlbaraProveidor} al seu DTO.
     *
     * @param a l'entitat
     * @return el DTO corresponent
     */
    private AlbaraProveidorDTO toDTO(AlbaraProveidor a) {

        AlbaraProveidorDTO dto = new AlbaraProveidorDTO(
                a.getId(),
                a.getDataRecepcio(),
                a.getProveidor().getCif(),
                a.getProveidor().getNom());

        dto.setLots(a.getLinies().stream()
                .map(l -> new LiniaAlbaraProveidorDTO(
                l.getId(), l.getIdLot(),
                l.getMateriaPrimera().getId(), l.getMateriaPrimera().getNom(),
                l.getQuantitat(), l.getUnitats(),
                l.getLot() != null ? l.getLot().getDataCaducitat() : null))
                .collect(Collectors.toList()));

        dto.setTeLotsActius(
                liniaRepository.existsByAlbaraProveidorIdAndLotEstatIn(
                        a.getId(),
                        List.of(EstatLot.OBERT, EstatLot.ACABAT)));

        return dto;
    }
}
