package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.AlbaraProveidorDTO;
import cat.copernic.EasyTraza.model.MateriaPrimera;
import cat.copernic.EasyTraza.model.Proveidor;
import cat.copernic.EasyTraza.repository.MateriaPrimeraRepository;
import cat.copernic.EasyTraza.repository.ProveidorRepository;
import cat.copernic.EasyTraza.service.AlbaraProveidorService;
import cat.copernic.EasyTraza.service.MateriaPrimeraService;
import cat.copernic.EasyTraza.service.OcrService;
import cat.copernic.EasyTraza.service.ProveidorService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.*;

/**
 * Controlador web (Thymeleaf) per a la gestió d'albarans de proveïdor. Gestiona
 * les vistes HTML per al CRUD complet sota la ruta /web/albara-proveidor.
 * Inclou un endpoint REST per a l'OCR via Google Gemini AI Studio que resol o
 * crea automàticament les entitats Proveidor i MateriaPrimera si no existeixen.
 */
@Controller
@RequestMapping("/web/albara-proveidor")
public class AlbaraProveidorWebController {

    private final AlbaraProveidorService service;
    private final ProveidorService proveidorService;
    private final MateriaPrimeraService materiaPrimeraService;
    private final OcrService ocrService;
    private final ProveidorRepository proveidorRepository;
    private final MateriaPrimeraRepository materiaPrimeraRepository;
    private final MessageSource messageSource;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final Logger log = LoggerFactory.getLogger(AlbaraProveidorWebController.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param service el servei d'albarans de proveïdor
     * @param proveidorService el servei de proveïdors (per a selects)
     * @param materiaPrimeraService el servei de matèries primeres (per a
     * selects)
     * @param ocrService el servei d'OCR per a escaneig d'albarans
     * @param proveidorRepository el repositori de proveïdors (per a creació
     * OCR)
     * @param materiaPrimeraRepository el repositori de matèries primeres (per a
     * creació OCR)
     * @param objectMapper el mapeador JSON de Jackson
     */
    public AlbaraProveidorWebController(AlbaraProveidorService service,
            ProveidorService proveidorService,
            MateriaPrimeraService materiaPrimeraService,
            OcrService ocrService,
            ProveidorRepository proveidorRepository,
            MateriaPrimeraRepository materiaPrimeraRepository,
            MessageSource messageSource) {
        this.service = service;
        this.proveidorService = proveidorService;
        this.materiaPrimeraService = materiaPrimeraService;
        this.ocrService = ocrService;
        this.proveidorRepository = proveidorRepository;
        this.materiaPrimeraRepository = materiaPrimeraRepository;
        this.messageSource = messageSource;
    }

    // ── Helpers de model ───────────────────────────────────────────────────────
    /**
     * Afegeix al model les llistes de proveïdors i matèries primeres
     * necessàries per als selects del formulari.
     *
     * @param model el model Thymeleaf
     */
    private void omplirSelects(Model model) {
        model.addAttribute("proveidors", proveidorService.findAll());
        model.addAttribute("materiesPrimeres", materiaPrimeraService.findAll());
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────
    /**
     * Mostra el llistat complet d'albarans de proveïdor.
     *
     * @param model el model Thymeleaf
     * @return la vista "albara-proveidor-list"
     */
    @GetMapping
    public String list(Model model) {
        log.info("Mostrant llistat d'albarans de proveïdor");
        model.addAttribute("albarans", service.findAll());
        return "albara-proveidor-list";
    }

    /**
     * Mostra el formulari per crear un nou albarà de proveïdor.
     *
     * @param model el model Thymeleaf
     * @return la vista "albara-proveidor-form"
     */
    @GetMapping("/nou")
    public String showCreateForm(Model model) {
        model.addAttribute("albara", new AlbaraProveidorDTO());
        model.addAttribute("accio", "Crear");
        omplirSelects(model);
        return "albara-proveidor-form";
    }

    /**
     * Processa el formulari de creació d'un nou albarà de proveïdor.
     *
     * @param dto les dades del formulari
     * @param bindingResult resultat de la validació
     * @param fitxers
     * @param model el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si
     * hi ha errors
     */
    @PostMapping(consumes = {"multipart/form-data"})
    public String create(
            @Valid @ModelAttribute("albara") AlbaraProveidorDTO dto,
            BindingResult bindingResult,
            @RequestParam(value = "fitxers", required = false) List<MultipartFile> fitxers,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            omplirSelects(model);
            return "albara-proveidor-form";
        }

        try {
            AlbaraProveidorDTO creat = service.create(dto, fitxers);
            String msg = messageSource.getMessage("flash.albaraproveidor.created", new Object[]{creat.getId()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            omplirSelects(model);
            return "albara-proveidor-form";
        }

        return "redirect:/web/albara-proveidor";
    }

    /**
     * Mostra el formulari per editar un albarà de proveïdor existent.
     *
     * @param id l'identificador de l'albarà
     * @param model el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "albara-proveidor-form", o redirect al llistat si no es
     * troba
     */
    @GetMapping("/{id}/editar")
    public String showEditForm(@PathVariable Long id, Model model,
            RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("albara", service.findById(id));
            model.addAttribute("accio", "Editar");
            omplirSelects(model);
            return "albara-proveidor-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/albara-proveidor";
        }
    }

    /**
     * Processa el formulari d'edició d'un albarà de proveïdor.
     *
     * @param id l'identificador de l'albarà
     * @param dto les noves dades
     * @param bindingResult resultat de la validació
     * @param fitxers
     * @param model el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si
     * hi ha errors
     */
    @PostMapping(value = "/{id}/editar", consumes = {"multipart/form-data"})
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("albara") AlbaraProveidorDTO dto,
            BindingResult bindingResult,
            @RequestParam(value = "fitxers", required = false) List<MultipartFile> fitxers,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            omplirSelects(model);
            return "albara-proveidor-form";
        }

        try {
            service.update(id, dto, fitxers);
            String msg = messageSource.getMessage("flash.albaraproveidor.updated", new Object[]{id}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            omplirSelects(model);
            return "albara-proveidor-form";
        }

        return "redirect:/web/albara-proveidor";
    }

    /**
     * Elimina un albarà de proveïdor per id.
     *
     * @param id l'identificador de l'albarà
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            String msg = messageSource.getMessage("flash.albaraproveidor.deleted", new Object[]{id}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/albara-proveidor";
    }

    // ── OCR ───────────────────────────────────────────────────────────────────
    /**
     * Endpoint REST per a l'escaneig OCR d'un albarà de proveïdor via Gemini.
     * Rep una imatge, la processa amb l'API de Google Gemini i retorna un JSON
     * enriquit amb les dades extretes i els IDs de proveïdor i matèries
     * primeres resolts o creats. Si el proveïdor o matèria primera no
     * existeixen a la BD, es creen automàticament.
     *
     * @param imatge el fitxer d'imatge a analitzar
     * @return {@code 200 OK} amb el JSON enriquit, o {@code 400/500} amb el
     * missatge d'error
     */
    @PostMapping("/ocr")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> ocr(
            @RequestParam("imatge") MultipartFile imatge) {

        if (imatge.isEmpty()) {
            String errorMsg = messageSource.getMessage("error.ocr.imatge_buida", null, LocaleContextHolder.getLocale());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", errorMsg));
        }

        try {
            // 1. Cridem Gemini i obtenim el JSON brut
            String jsonBrut = ocrService.analitzarAlbara(imatge);
            log.info("OCR Gemini completat. JSON brut: {}", jsonBrut);

            // 2. Netejem possibles fences de markdown que pugui retornar el model
            String jsonNet = jsonBrut.trim()
                    .replaceAll("(?i)^```json\\s*", "")
                    .replaceAll("(?i)^```\\s*", "")
                    .replaceAll("```$", "")
                    .trim();

            // 3. Parsegem el JSON a un Map mutable
            Map<String, Object> resultat = OBJECT_MAPPER.readValue(
                    jsonNet, new TypeReference<Map<String, Object>>() {
            });

            // 4. Resolem el proveïdor (sense crear)
            String nomProveidor = (String) resultat.get("nomProveidor");
            String cifProveidor = (String) resultat.get("cifProveidor");
            Proveidor proveidor = resoldreProveidor(cifProveidor, nomProveidor);
            if (proveidor != null) {
                resultat.put("proveidorId", proveidor.getCif());
                resultat.put("proveidorNou", false);
            } else {
                // No existeix — informem el frontend perquè ho mostri i ho creï al desar
                resultat.put("proveidorId", null);
                resultat.put("proveidorNou", true);
                log.info("Proveïdor no trobat, es crearà al desar: nom={}, cif={}", nomProveidor, cifProveidor);
            }

            // 5. Resolem la matèria primera per a cada línia (sense crear)
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> linies = (List<Map<String, Object>>) resultat.get("linies");
            if (linies != null) {
                List<Map<String, Object>> liniesEnriquides = new ArrayList<>();
                for (Map<String, Object> linia : linies) {
                    Map<String, Object> liniaEnriquida = new LinkedHashMap<>(linia);
                    String nomMP = (String) linia.get("nomMateriaPrimera");
                    MateriaPrimera mp = resoldreMateriaPrimera(nomMP);
                    if (mp != null) {
                        liniaEnriquida.put("materiaPrimeraId", mp.getId());
                        liniaEnriquida.put("materiaPrimeraNova", false);
                    } else {
                        liniaEnriquida.put("materiaPrimeraId", null);
                        liniaEnriquida.put("materiaPrimeraNova", true);
                        log.info("Matèria primera no trobada, es crearà al desar: nom={}", nomMP);
                    }
                    liniesEnriquides.add(liniaEnriquida);
                }
                resultat.put("linies", liniesEnriquides);
            }

            return ResponseEntity.ok(resultat);

        } catch (IllegalStateException e) {
            log.warn("Clau API no configurada: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error OCR: {}", e.getMessage(), e);
            String errorMsg = messageSource.getMessage("error.ocr.inesperat", new Object[]{e.getMessage()}, LocaleContextHolder.getLocale());
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", errorMsg));
        }
    }

    // ── Mètodes privats de resolució d'entitats ────────────────────────────────
    /**
     * Busca un proveïdor existent per CIF o per nom (cerca bidireccional
     * insensible a majúscules). Si no en troba cap, crea un proveïdor
     * provisional amb les dades disponibles.
     *
     * @param cif el CIF extret per l'OCR, pot ser null
     * @param nom el nom extret per l'OCR, pot ser null
     * @return el proveïdor trobat o creat, o null si no hi ha cap dada per
     * cercar
     */
    private Proveidor resoldreProveidor(String cif, String nom) {
        if (cif != null && !cif.isBlank()) {
            Optional<Proveidor> perCif = proveidorRepository.findByCif(cif.trim().toUpperCase());
            if (perCif.isPresent()) {
                return perCif.get();
            }
        }
        if (nom != null && !nom.isBlank()) {
            String nomLow = nom.trim().toLowerCase();
            return proveidorRepository.findAll().stream()
                    .filter(p -> {
                        String dbLow = p.getNom().trim().toLowerCase();
                        return dbLow.contains(nomLow) || nomLow.contains(dbLow);
                    })
                    .findFirst().orElse(null);
        }
        return null;
    }

    /**
     * Busca una matèria primera existent per nom (cerca bidireccional
     * insensible a majúscules). Si no en troba cap, crea una matèria primera
     * provisional.
     *
     * @param nom el nom extret per l'OCR, pot ser null
     * @return la matèria primera trobada o creada, o null si el nom és buit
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
                .findFirst().orElse(null);
    }
}
