package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.AlbaraProveidorDTO;
import cat.copernic.EasyTraza.dto.LiniaAlbaraProveidorDTO;
import cat.copernic.EasyTraza.service.AlbaraProveidorService;
import cat.copernic.EasyTraza.service.MateriaPrimeraService;
import cat.copernic.EasyTraza.service.OcrService;
import cat.copernic.EasyTraza.service.ProveidorService;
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

import java.util.Map;

/**
 * Controlador web (Thymeleaf) per a la gestió d'albarans de proveïdor.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/albara-proveidor.
 * Inclou un endpoint REST per a l'OCR via Google Gemini AI Studio.
 */
@Controller
@RequestMapping("/web/albara-proveidor")
public class AlbaraProveidorWebController {

    private final AlbaraProveidorService service;
    private final ProveidorService proveidorService;
    private final MateriaPrimeraService materiaPrimeraService;
    private final OcrService ocrService;

    private static final Logger log = LoggerFactory.getLogger(AlbaraProveidorWebController.class);

    /**
     * Constructor amb injecció de dependències.
     * @param service              el servei d'albarans de proveïdor
     * @param proveidorService     el servei de proveïdors (per a selects)
     * @param materiaPrimeraService el servei de matèries primeres (per a selects)
     * @param ocrService           el servei d'OCR per a escaneig d'albarans
     */
    public AlbaraProveidorWebController(AlbaraProveidorService service,
                                         ProveidorService proveidorService,
                                         MateriaPrimeraService materiaPrimeraService,
                                         OcrService ocrService) {
        this.service = service;
        this.proveidorService = proveidorService;
        this.materiaPrimeraService = materiaPrimeraService;
        this.ocrService = ocrService;
    }

    // ── Helpers de model ───────────────────────────────────────────────────────

    /**
     * Afegeix al model les llistes de proveïdors i matèries primeres necessàries
     * per als selects del formulari.
     * @param model el model Thymeleaf
     */
    private void omplirSelects(Model model) {
        model.addAttribute("proveidors", proveidorService.findAll());
        model.addAttribute("materiesPrimeres", materiaPrimeraService.findAll());
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /**
     * Mostra el llistat complet d'albarans de proveïdor.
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
     * @param dto                les dades del formulari
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("albara") AlbaraProveidorDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            omplirSelects(model);
            return "albara-proveidor-form";
        }

        try {
            AlbaraProveidorDTO creat = service.create(dto);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Albarà #" + creat.getId() + " creat correctament.");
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
     * @param id                 l'identificador de l'albarà
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "albara-proveidor-form", o redirect al llistat si no es troba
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
     * @param id                 l'identificador de l'albarà
     * @param dto                les noves dades
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{id}/editar")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("albara") AlbaraProveidorDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            omplirSelects(model);
            return "albara-proveidor-form";
        }

        try {
            service.update(id, dto);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Albarà #" + id + " actualitzat correctament.");
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            omplirSelects(model);
            return "albara-proveidor-form";
        }

        return "redirect:/web/albara-proveidor";
    }

    /**
     * Elimina un albarà de proveïdor per id.
     * @param id                 l'identificador de l'albarà
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Albarà #" + id + " eliminat correctament.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/albara-proveidor";
    }

    // ── OCR ───────────────────────────────────────────────────────────────────

    /**
     * Endpoint REST per a l'escaneig OCR d'un albarà de proveïdor via Gemini.
     * Rep una imatge, la processa amb l'API de Google Gemini i retorna un JSON
     * amb les dades extretes (data, proveïdor, lots i quantitats).
     *
     * @param imatge el fitxer d'imatge a analitzar
     * @return {@code 200 OK} amb el JSON extret, o {@code 400/500} amb el missatge d'error
     */
    @PostMapping("/ocr")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> ocr(
            @RequestParam("imatge") MultipartFile imatge) {

        if (imatge.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Cal seleccionar una imatge per a l'escaneig."));
        }

        try {
            String json = ocrService.analitzarAlbara(imatge);
            log.info("OCR completat, dades extretes: {}", json);
            return ResponseEntity.ok(Map.of("resultat", json));
        } catch (IllegalStateException e) {
            log.warn("Clau API no configurada: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Error OCR: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Error en l'escaneig: " + e.getMessage()));
        }
    }
}