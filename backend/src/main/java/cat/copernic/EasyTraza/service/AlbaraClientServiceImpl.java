package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.AlbaraClientDTO;
import cat.copernic.EasyTraza.dto.LiniaAlbaraClientDTO;
import cat.copernic.EasyTraza.enums.EstatAlbaraClient;
import cat.copernic.EasyTraza.model.*;
import cat.copernic.EasyTraza.repository.*;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cat.copernic.EasyTraza.enums.EstatLot;
import cat.copernic.EasyTraza.repository.LotRepository;
import java.util.HashSet;
import cat.copernic.EasyTraza.dto.GraficRespostaDTO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Set;

/**
 * Implementació del servei d'albarans de client. Conté la lògica de negoci per
 * a les operacions CRUD i el lliurament d'albarans.
 *
 * <p>
 * Regles de negoci principals:</p>
 * <ul>
 * <li>Un albarà es crea sempre en estat {@link EstatAlbaraClient#PENDENT}.</li>
 * <li>Un albarà {@link EstatAlbaraClient#LLIURAT} no pot ser modificat ni
 * eliminat.</li>
 * <li>La traçabilitat lot-albarà es deriva temporalment per dates: tots els
 * lots oberts en el moment del lliurament queden associats implícitament a
 * aquest albarà (consulta de RF20).</li>
 * </ul>
 */
@Service
public class AlbaraClientServiceImpl implements AlbaraClientService {

    private static final Logger log = LoggerFactory.getLogger(AlbaraClientServiceImpl.class);

    private final AlbaraClientRepository repository;
    private final ClientRepository clientRepository;
    private final ProducteRepository producteRepository;
    private final UsuariRepository usuariRepository;
    private final LotRepository lotRepository;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository repositori d'albarans de client
     * @param clientRepository repositori de clients
     * @param producteRepository repositori de productes
     * @param usuariRepository repositori d'usuaris (operaris)
     * @param lotRepository
     */
    public AlbaraClientServiceImpl(AlbaraClientRepository repository,
            ClientRepository clientRepository,
            ProducteRepository producteRepository,
            UsuariRepository usuariRepository,
            LotRepository lotRepository) {
        this.repository = repository;
        this.clientRepository = clientRepository;
        this.producteRepository = producteRepository;
        this.usuariRepository = usuariRepository;
        this.lotRepository = lotRepository;
    }

    // ── Lectura ───────────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<AlbaraClientDTO> findAll() {
        log.info("Obtenint tots els albarans de client");
        return repository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public AlbaraClientDTO findById(Long id) {
        log.info("Cercant albarà de client amb id: {}", id);
        return toDTO(repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Albarà de client no trobat amb id: " + id)));
    }

    // ── Creació ───────────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
     *
     * <p>
     * L'estat s'estableix forçosament a {@link EstatAlbaraClient#PENDENT},
     * independentment del valor enviat pel formulari.</p>
     */
    @Override
    @Transactional
    public AlbaraClientDTO create(AlbaraClientDTO dto) {
        log.info("Creant albarà de client per al client NIF: {}", dto.getClientNif());

        Client client = clientRepository.findById(dto.getClientNif())
                .orElseThrow(() -> new EntityNotFoundException(
                "Client no trobat amb NIF: " + dto.getClientNif()));

        AlbaraClient albara = new AlbaraClient(
                null, dto.getDataHora(), client, EstatAlbaraClient.PENDENT);

        afegirLinies(albara, dto);

        AlbaraClient saved = repository.save(albara);
        log.info("Albarà de client #{} creat en estat PENDENT", saved.getId());
        return toDTO(saved);
    }

    // ── Actualització ─────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public AlbaraClientDTO update(Long id, AlbaraClientDTO dto) {
        log.info("Actualitzant albarà de client amb id: {}", id);

        AlbaraClient albara = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Albarà de client no trobat amb id: " + id));

        validarNoLliurat(albara, "modificar");

        Client client = clientRepository.findById(dto.getClientNif())
                .orElseThrow(() -> new EntityNotFoundException(
                "Client no trobat amb NIF: " + dto.getClientNif()));

        albara.setDataHora(dto.getDataHora());
        albara.setClient(client);
        albara.getLinies().clear();  // orphanRemoval elimina les línies antigues
        afegirLinies(albara, dto);

        AlbaraClient saved = repository.save(albara);
        log.info("Albarà de client #{} actualitzat correctament", id);
        return toDTO(saved);
    }

    // ── Eliminació ────────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Eliminant albarà de client amb id: {}", id);

        AlbaraClient albara = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Albarà de client no trobat amb id: " + id));

        validarNoLliurat(albara, "eliminar");

        repository.delete(albara);
        log.info("Albarà de client #{} eliminat correctament", id);
    }

    // ── Lliurament ────────────────────────────────────────────────────────────
    /**
     * {@inheritDoc}
     *
     * <p>
     * En el moment del lliurament, tots els lots en estat
     * {@link EstatLot#OBERT} queden associats a aquest albarà. Aquesta
     * associació és la base de la traçabilitat (RF20): permet saber quins
     * clients van rebre producte fabricat amb un lot concret.</p>
     */
    @Override
    @Transactional
    public AlbaraClientDTO lliurar(Long id) {
        log.info("Lliurant albarà de client amb id: {}", id);

        AlbaraClient albara = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                "Albarà de client no trobat amb id: " + id));

        if (albara.getEstat() == EstatAlbaraClient.LLIURAT) {
            throw new IllegalStateException(
                    "L'albarà #" + id + " ja ha estat lliurat prèviament.");
        }

        // RF20: associar tots els lots oberts en aquest moment
        LocalDate dataLliurament = albara.getDataHora().toLocalDate();
        List<Lot> lotsOberts = lotRepository.findByEstat(EstatLot.OBERT);
        List<Lot> lotsAcabatsAvui = lotRepository.findByEstatAndDataAcabament(
                EstatLot.ACABAT, dataLliurament);
        Set<Lot> totsLots = new HashSet<>(lotsOberts);
        totsLots.addAll(lotsAcabatsAvui);
        albara.setLots(totsLots);
        log.info("Albarà #{}: associats {} lots (oberts: {}, tancats avui: {}) per a traçabilitat",
                id, totsLots.size(), lotsOberts.size(), lotsAcabatsAvui.size());

        albara.setEstat(EstatAlbaraClient.LLIURAT);
        AlbaraClient saved = repository.save(albara);
        log.info("Albarà de client #{} marcat com a LLIURAT", id);
        return toDTO(saved);
    }

    // ── Helpers privats ───────────────────────────────────────────────────────
    /**
     * Afegeix les línies del DTO a l'entitat albarà, resolent les referències a
     * producte i operari des dels repositoris.
     *
     * @param albara entitat destí
     * @param dto DTO amb les línies a afegir
     * @throws EntityNotFoundException si algun producte o operari no existeix
     */
    private void afegirLinies(AlbaraClient albara, AlbaraClientDTO dto) {
        for (LiniaAlbaraClientDTO ldto : dto.getLinies()) {
            Producte producte = producteRepository.findById(ldto.getProducteId())
                    .orElseThrow(() -> new EntityNotFoundException(
                    "Producte no trobat amb id: " + ldto.getProducteId()));

            Usuari operari = usuariRepository.findById(ldto.getOperariId())
                    .orElseThrow(() -> new EntityNotFoundException(
                    "Operari no trobat amb id: " + ldto.getOperariId()));

            albara.getLinies().add(
                    new LiniaAlbaraClient(null, producte, operari,
                            ldto.getQuantitat(), albara));
        }
    }

    /**
     * Comprova que l'albarà no sigui LLIURAT. Llança
     * {@link IllegalStateException} amb un missatge clar si ho és.
     *
     * @param albara l'albarà a comprovar
     * @param accio text descriptiu de l'acció ("modificar" o "eliminar")
     */
    private void validarNoLliurat(AlbaraClient albara, String accio) {
        if (albara.getEstat() == EstatAlbaraClient.LLIURAT) {
            throw new IllegalStateException(
                    "No es pot " + accio + " l'albarà #" + albara.getId()
                    + " perquè ja ha estat lliurat.");
        }
    }

    /**
     * Converteix una entitat {@link AlbaraClient} al seu
     * {@link AlbaraClientDTO}.
     *
     * @param a l'entitat
     * @return el DTO corresponent
     */
    private AlbaraClientDTO toDTO(AlbaraClient a) {
        AlbaraClientDTO dto = new AlbaraClientDTO(
                a.getId(),
                a.getDataHora(),
                a.getClient().getNif(),
                a.getClient().getNom() + " " + a.getClient().getCognoms(),
                a.getEstat());

        dto.setLinies(a.getLinies().stream()
                .map(l -> new LiniaAlbaraClientDTO(
                l.getId(),
                l.getProducte().getId(),
                l.getProducte().getNom(),
                l.getOperari().getId(),
                l.getOperari().getNom() + " " + l.getOperari().getCognoms(),
                l.getQuantitat()))
                .collect(Collectors.toList()));

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public GraficRespostaDTO getGraficMensual(int any, int mes,
            Long producteId, String etiqueta) {
        log.info("Gràfic mensual: any={}, mes={}, producteId={}", any, mes, producteId);

        YearMonth ym = YearMonth.of(any, mes);
        LocalDateTime inici = ym.atDay(1).atStartOfDay();
        LocalDateTime fi = ym.plusMonths(1).atDay(1).atStartOfDay();
        int diesDelMes = ym.lengthOfMonth();

        List<Object[]> raw = (producteId == null)
                ? repository.findVendesDiariesTotal(inici, fi)
                : repository.findVendesDiariesPerProducte(inici, fi, producteId);

        double[] dades = new double[diesDelMes];
        double total = 0.0;
        for (Object[] row : raw) {
            int dia = ((Number) row[0]).intValue();
            double q = ((Number) row[1]).doubleValue();
            if (dia >= 1 && dia <= diesDelMes) {
                dades[dia - 1] = q;
                total += q;
            }
        }

        List<Double> llistaDades = new ArrayList<>();
        for (double d : dades) {
            llistaDades.add(d);
        }

        log.info("Gràfic mensual: {} punts, total={}", llistaDades.size(), total);
        return new GraficRespostaDTO(llistaDades, total, etiqueta);
    }
}
