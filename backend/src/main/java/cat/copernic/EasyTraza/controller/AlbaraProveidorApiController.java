package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.OcrLiniaRespostaDTO;
import cat.copernic.EasyTraza.dto.OcrRespostaDTO;
import cat.copernic.EasyTraza.model.MateriaPrimera;
import cat.copernic.EasyTraza.model.Proveidor;
import cat.copernic.EasyTraza.repository.MateriaPrimeraRepository;
import cat.copernic.EasyTraza.repository.ProveidorRepository;
import cat.copernic.EasyTraza.service.OcrService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import cat.copernic.EasyTraza.dto.AlbaraProveidorDTO;
import cat.copernic.EasyTraza.dto.MateriaPrimeraDTO;
import cat.copernic.EasyTraza.dto.ProveidorDTO;
import cat.copernic.EasyTraza.service.AlbaraProveidorService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Controlador REST per al client mòbil Android.
 *
 * <p>
 * Exposa el endpoint {@code POST /api/albara-proveidor/ocr} que permet al mòbil
 * enviar la fotografia d'un albarà de proveïdor i obtenir les dades extretes
 * per Google Gemini, enriquides amb la resolució de proveïdor i matèries
 * primeres contra la base de dades.</p>
 *
 * <p>
 * A diferència del controlador web Thymeleaf (que opera sota
 * {@code /web/albara-proveidor}), aquest controlador retorna exclusivament JSON
 * tipat amb {@link OcrRespostaDTO} i no modifica cap entitat de la BD: si el
 * proveïdor o una matèria primera no existeixen, ho informa al mòbil mitjançant
 * els camps {@code proveidorNou} i {@code materiaPrimeraNova}.</p>
 *
 * @author bharr
 * @see OcrService
 * @see OcrRespostaDTO
 */
@RestController
@RequestMapping("/api/albara-proveidor")
public class AlbaraProveidorApiController {

    private static final Logger log = LoggerFactory.getLogger(AlbaraProveidorApiController.class);

    /**
     * Instància compartida d'ObjectMapper per al parseig del JSON brut de
     * Gemini. Thread-safe un cop configurada.
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final OcrService ocrService;
    private final ProveidorRepository proveidorRepository;
    private final MateriaPrimeraRepository materiaPrimeraRepository;
    private final AlbaraProveidorService albaraProveidorService;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param ocrService servei d'OCR que crida Google Gemini
     * @param proveidorRepository repositori de proveïdors per a la resolució
     * @param materiaPrimeraRepository repositori de matèries primeres per a la
     * resolució
     * @param albaraProveidorService servei de negoci per crear i gestionar
     * albarans
     */
    public AlbaraProveidorApiController(OcrService ocrService,
            ProveidorRepository proveidorRepository,
            MateriaPrimeraRepository materiaPrimeraRepository,
            AlbaraProveidorService albaraProveidorService) {
        this.ocrService = ocrService;
        this.proveidorRepository = proveidorRepository;
        this.materiaPrimeraRepository = materiaPrimeraRepository;
        this.albaraProveidorService = albaraProveidorService;
    }

    // ── Endpoint ──────────────────────────────────────────────────────────────
    /**
     * Analitza la imatge d'un albarà de proveïdor amb OCR via Google Gemini i
     * retorna les dades extretes enriquides amb la resolució de BD.
     *
     * <p>
     * Flux:</p>
     * <ol>
     * <li>Rep la imatge com a {@code multipart/form-data} amb el camp
     * {@code imatge}.</li>
     * <li>Delega l'extracció a
     * {@link OcrService#analitzarAlbara(MultipartFile)}.</li>
     * <li>Neteja possibles fences de Markdown del JSON retornat per
     * Gemini.</li>
     * <li>Parseja el JSON i resol el proveïdor (per CIF o per nom).</li>
     * <li>Resol cada matèria primera de les línies (per nom).</li>
     * <li>Retorna un {@link OcrRespostaDTO} tipat amb els flags
     * {@code proveidorNou} i {@code materiaPrimeraNova} si alguna entitat no
     * existeix a la BD.</li>
     * </ol>
     *
     * <p>
     * Codis de resposta HTTP:</p>
     * <ul>
     * <li>{@code 200 OK} — extracció correcta; el mòbil pot mostrar el
     * formulari prefomplert i comprovar els flags d'entitats noves.</li>
     * <li>{@code 400 Bad Request} — imatge buida o clau API de Gemini no
     * configurada.</li>
     * <li>{@code 500 Internal Server Error} — error inesperat durant
     * l'OCR.</li>
     * </ul>
     *
     * @param imatge fitxer d'imatge de l'albarà (JPEG, PNG, etc.) enviat pel
     * mòbil
     * @return {@link ResponseEntity} amb l'{@link OcrRespostaDTO} en cas
     * d'èxit, o codi d'error HTTP sense cos
     */
    @PostMapping(value = "/ocr", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OcrRespostaDTO> ocr(
            @RequestParam("imatge") MultipartFile imatge) {

        if (imatge.isEmpty()) {
            log.warn("OCR API: la imatge rebuda és buida");
            return ResponseEntity.badRequest().build();
        }

        try {
            // 1. Cridem Gemini i obtenim el JSON brut
            String jsonBrut = ocrService.analitzarAlbara(imatge);
            log.info("OCR API: Gemini ha retornat resposta. Mida aprox.: {} caràcters",
                    jsonBrut.length());

            // 2. Netejem possibles fences de Markdown que pot retornar el model
            String jsonNet = jsonBrut.trim()
                    .replaceAll("(?i)^```json\\s*", "")
                    .replaceAll("(?i)^```\\s*", "")
                    .replaceAll("```$", "")
                    .trim();

            // 3. Parsegem el JSON brut a un Map per extreure els camps
            Map<String, Object> raw = OBJECT_MAPPER.readValue(
                    jsonNet, new TypeReference<>() {
            });

            // 4. Construïm la capçalera del DTO
            OcrRespostaDTO resposta = new OcrRespostaDTO();
            resposta.setDataRecepcio((String) raw.get("dataRecepcio"));
            resposta.setNomProveidor((String) raw.get("nomProveidor"));
            resposta.setCifProveidor((String) raw.get("cifProveidor"));

            // 5. Resolem el proveïdor contra la BD (sense crear)
            Proveidor proveidor = resoldreProveidor(
                    resposta.getCifProveidor(), resposta.getNomProveidor());
            if (proveidor != null) {
                resposta.setProveidorId(proveidor.getId());
                resposta.setProveidorNou(false);
                log.info("OCR API: proveïdor resolt → id={}", proveidor.getId());
            } else {
                resposta.setProveidorId(null);
                resposta.setProveidorNou(true);
                log.info("OCR API: proveïdor no trobat a la BD (nom='{}', cif='{}')",
                        resposta.getNomProveidor(), resposta.getCifProveidor());
            }

            // 6. Resolem la matèria primera de cada línia (sense crear)
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> liniesRaw
                    = (List<Map<String, Object>>) raw.get("linies");

            List<OcrLiniaRespostaDTO> linies = new ArrayList<>();
            if (liniesRaw != null) {
                for (Map<String, Object> liniaRaw : liniesRaw) {
                    OcrLiniaRespostaDTO linia = construirLinia(liniaRaw);
                    linies.add(linia);
                }
            }
            resposta.setLinies(linies);

            return ResponseEntity.ok(resposta);

        } catch (IllegalStateException e) {
            // Clau API de Gemini no configurada al servidor
            log.warn("OCR API: clau API no configurada — {}", e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (Exception e) {
            log.error("OCR API: error inesperat — {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    // ── Mètodes privats d'ajuda ───────────────────────────────────────────────
    /**
     * Construeix un {@link OcrLiniaRespostaDTO} a partir del mapa brut d'una
     * línia retornat per Gemini, resolent la matèria primera contra la BD.
     *
     * @param liniaRaw mapa amb les claus {@code idLot},
     * {@code nomMateriaPrimera}, {@code quantitat} i {@code unitats}
     * @return el DTO de la línia enriquit amb {@code materiaPrimeraId} i
     * {@code materiaPrimeraNova}
     */
    private OcrLiniaRespostaDTO construirLinia(Map<String, Object> liniaRaw) {
        OcrLiniaRespostaDTO linia = new OcrLiniaRespostaDTO();
        linia.setIdLot((String) liniaRaw.get("idLot"));
        linia.setNomMateriaPrimera((String) liniaRaw.get("nomMateriaPrimera"));
        linia.setUnitats((String) liniaRaw.get("unitats"));

        // La quantitat pot venir com Integer o Double depenent del JSON
        Object q = liniaRaw.get("quantitat");
        if (q instanceof Number n) {
            linia.setQuantitat(n.doubleValue());
        }

        // Resolució de la matèria primera contra la BD
        MateriaPrimera mp = resoldreMateriaPrimera(linia.getNomMateriaPrimera());
        if (mp != null) {
            linia.setMateriaPrimeraId(mp.getId());
            linia.setMateriaPrimeraNova(false);
            log.info("OCR API: matèria primera resolta → id={}", mp.getId());
        } else {
            linia.setMateriaPrimeraId(null);
            linia.setMateriaPrimeraNova(true);
            log.info("OCR API: matèria primera no trobada a la BD (nom='{}')",
                    linia.getNomMateriaPrimera());
        }

        return linia;
    }

    /**
     * Cerca un proveïdor existent per CIF (exacte, insensible a majúscules) o,
     * si no es troba, per nom (cerca bidireccional insensible a majúscules).
     *
     * <p>
     * No crea cap entitat nova. Si cap cerca és fructífera, retorna
     * {@code null} perquè el caller pugui activar el flag
     * {@code proveidorNou}.</p>
     *
     * @param cif el CIF extret per l'OCR; pot ser {@code null} o buit
     * @param nom el nom extret per l'OCR; pot ser {@code null} o buit
     * @return el {@link Proveidor} trobat, o {@code null} si no existeix a la
     * BD
     */
    private Proveidor resoldreProveidor(String cif, String nom) {
        // Cerca per CIF (prioritat màxima: identifica de forma unívoca)
        if (cif != null && !cif.isBlank()) {
            Optional<Proveidor> perCif = proveidorRepository.findByCif(cif.trim().toUpperCase());
            if (perCif.isPresent()) {
                return perCif.get();
            }
        }
        // Cerca per nom (bidireccional, insensible a majúscules)
        if (nom != null && !nom.isBlank()) {
            String nomLow = nom.trim().toLowerCase();
            return proveidorRepository.findAll().stream()
                    .filter(p -> {
                        String dbLow = p.getNom().trim().toLowerCase();
                        return dbLow.contains(nomLow) || nomLow.contains(dbLow);
                    })
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    /**
     * Cerca una matèria primera existent per nom (cerca bidireccional
     * insensible a majúscules).
     *
     * <p>
     * No crea cap entitat nova. Si no es troba cap coincidència, retorna
     * {@code null} perquè el caller pugui activar el flag
     * {@code materiaPrimeraNova}.</p>
     *
     * @param nom el nom extret per l'OCR; pot ser {@code null} o buit
     * @return la {@link MateriaPrimera} trobada, o {@code null} si no existeix
     * a la BD
     */
    private MateriaPrimera resoldreMateriaPrimera(String nom) {
        if (nom == null || nom.isBlank()) {
            return null;
        }
        String nomLow = nom.trim().toLowerCase();
        return materiaPrimeraRepository.findAll().stream()
                .filter(mp -> {
                    String dbLow = mp.getNom().trim().toLowerCase();
                    return dbLow.contains(nomLow) || nomLow.contains(dbLow);
                })
                .findFirst()
                .orElse(null);
    }

    /**
     * Crea un nou albarà de proveïdor a partir de les dades revisades pel mòbil
     * després de l'OCR (o d'entrada manual).
     *
     * <p>
     * El proveïdor i totes les matèries primeres han d'existir prèviament a la
     * BD. En cas contrari, retorna {@code 400 Bad Request}.</p>
     *
     * <p>
     * Codis de resposta HTTP:</p>
     * <ul>
     * <li>{@code 201 Created} — albarà creat correctament.</li>
     * <li>{@code 400 Bad Request} — dades invàlides o entitats no
     * trobades.</li>
     * <li>{@code 500 Internal Server Error} — error inesperat.</li>
     * </ul>
     *
     * @param dto dades de l'albarà a crear
     * @return {@link ResponseEntity} amb l'{@link AlbaraProveidorDTO} creat
     */
    @PostMapping(value = "", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AlbaraProveidorDTO> crear(
            @RequestBody @Valid AlbaraProveidorDTO dto) {
        try {
            AlbaraProveidorDTO creat = albaraProveidorService.create(dto, null);
            log.info("Albarà creat via API mòbil → id={}", creat.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(creat);
        } catch (EntityNotFoundException e) {
            log.warn("Crear albarà API: entitat no trobada — {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Crear albarà API: error inesperat — {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Retorna la llista de tots els proveïdors (id, cif, nom) per als
     * desplegables del mòbil.
     *
     * @return llista de {@link ProveidorDTO}
     */
    @GetMapping("/proveidors")
    public ResponseEntity<List<ProveidorDTO>> llistarProveidors() {
        List<ProveidorDTO> llista = proveidorRepository.findAll().stream()
                .map(p -> new ProveidorDTO(p.getId(), p.getCif(), p.getNom(), p.getAdreca(), p.getRegistreSanitari()))
                .toList();
        return ResponseEntity.ok(llista);
    }

    /**
     * Retorna la llista de totes les matèries primeres (id, nom) per als
     * desplegables del mòbil.
     *
     * @return llista de {@link MateriaPrimeraDTO}
     */
    @GetMapping("/materies-primeres")
    public ResponseEntity<List<MateriaPrimeraDTO>> llistarMateriesPrimeres() {
        List<MateriaPrimeraDTO> llista = materiaPrimeraRepository.findAll().stream()
                .map(mp -> new MateriaPrimeraDTO(mp.getId(), mp.getNom(), mp.getDescripcio()))
                .toList();
        return ResponseEntity.ok(llista);
    }
}
