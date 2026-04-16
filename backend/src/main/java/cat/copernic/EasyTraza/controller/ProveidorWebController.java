package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.ProveidorDTO;
import cat.copernic.EasyTraza.service.ProveidorService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador web (Thymeleaf) per a la gestió de proveïdors.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/proveidors.
 */
@Controller
@RequestMapping("/web/proveidors")
public class ProveidorWebController {

    private final ProveidorService service;
    private static final Logger log = LoggerFactory.getLogger(ProveidorWebController.class);

    /**
     * Constructor amb injecció de dependències.
     * @param service el servei de proveïdors
     */
    public ProveidorWebController(ProveidorService service) {
        this.service = service;
    }

    /**
     * Mostra el llistat complet de proveïdors.
     * @param model el model Thymeleaf
     * @return la vista "proveidor-list"
     */
    @GetMapping
    public String list(Model model) {
        log.info("Mostrant llistat de proveïdors");
        model.addAttribute("proveidors", service.findAll());
        return "proveidor-list";
    }

    /**
     * Mostra el formulari per crear un nou proveïdor.
     * @param model el model Thymeleaf
     * @return la vista "proveidor-form"
     */
    @GetMapping("/nou")
    public String showCreateForm(Model model) {
        model.addAttribute("proveidor", new ProveidorDTO());
        model.addAttribute("accio", "Crear");
        return "proveidor-form";
    }

    /**
     * Processa el formulari de creació d'un nou proveïdor.
     * Si hi ha errors de validació, torna al formulari amb els missatges d'error.
     * @param dto                les dades del formulari
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("proveidor") ProveidorDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            return "proveidor-form";
        }

        try {
            service.create(dto);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Proveïdor '" + dto.getNom() + "' creat correctament.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            return "proveidor-form";
        }

        return "redirect:/web/proveidors";
    }

    /**
     * Mostra el formulari per editar un proveïdor existent.
     * @param id                 l'identificador del proveïdor
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "proveidor-form", o redirect al llistat si no es troba
     */
    @GetMapping("/{id}/editar")
    public String showEditForm(@PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("proveidor", service.findById(id));
            model.addAttribute("accio", "Editar");
            return "proveidor-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/proveidors";
        }
    }

    /**
     * Processa el formulari d'edició d'un proveïdor.
     * Si hi ha errors de validació, torna al formulari.
     * @param id                 l'identificador del proveïdor
     * @param dto                les noves dades
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{id}/editar")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("proveidor") ProveidorDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            return "proveidor-form";
        }

        try {
            service.update(id, dto);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Proveïdor '" + dto.getNom() + "' actualitzat correctament.");
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            return "proveidor-form";
        }

        return "redirect:/web/proveidors";
    }

    /**
     * Elimina un proveïdor per id.
     * Si no es troba, redirigeix al llistat amb missatge d'error.
     * @param id                 l'identificador del proveïdor
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ProveidorDTO dto = service.findById(id);
            service.delete(id);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Proveïdor '" + dto.getNom() + "' eliminat correctament.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/proveidors";
    }
}