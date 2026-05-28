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
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Controlador web (Thymeleaf) per a la gestió de proveïdors.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/proveidors.
 */
@Controller
@RequestMapping("/web/proveidors")
public class ProveidorWebController {

    private final ProveidorService service;
    private final MessageSource messageSource;
    private static final Logger log = LoggerFactory.getLogger(ProveidorWebController.class);

    /**
     * Constructor amb injecció de dependències.
     * @param service el servei de proveïdors
     */
    public ProveidorWebController(ProveidorService service, MessageSource messageSource) {
        this.service = service;
        this.messageSource = messageSource;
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
            String msg = messageSource.getMessage("flash.proveidor.created", new Object[]{dto.getNom()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            return "proveidor-form";
        }
        return "redirect:/web/proveidors";
    }

    /**
     * Mostra el formulari per editar un proveïdor existent.
     * @param cif                el CIF del proveïdor
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "proveidor-form", o redirect al llistat si no es troba
     */
    @GetMapping("/{cif}/editar")
    public String showEditForm(@PathVariable String cif, Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("proveidor", service.findById(cif));
            model.addAttribute("accio", "Editar");
            return "proveidor-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/proveidors";
        }
    }

    /**
     * Processa el formulari d'edició d'un proveïdor.
     * @param cif                el CIF del proveïdor
     * @param dto                les noves dades
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{cif}/editar")
    public String update(
            @PathVariable String cif,
            @Valid @ModelAttribute("proveidor") ProveidorDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            return "proveidor-form";
        }
        try {
            service.update(cif, dto);
            String msg = messageSource.getMessage("flash.proveidor.updated", new Object[]{dto.getNom()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            return "proveidor-form";
        }
        return "redirect:/web/proveidors";
    }

    /**
     * Elimina un proveïdor pel seu CIF.
     * @param cif                el CIF del proveïdor
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{cif}/eliminar")
    public String delete(@PathVariable String cif, RedirectAttributes redirectAttributes) {
        try {
            ProveidorDTO dto = service.findById(cif);
            service.delete(cif);
            String msg = messageSource.getMessage("flash.proveidor.deleted", new Object[]{dto.getNom()}, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/proveidors";
    }
}