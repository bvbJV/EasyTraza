package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.ProducteDTO;
import cat.copernic.EasyTraza.service.ProducteService;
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
 * Controlador web (Thymeleaf) per a la gestió de productes.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/productes.
 */
@Controller
@RequestMapping("/web/productes")
public class ProducteWebController {

    private final ProducteService service;
    private final MessageSource messageSource;
    private static final Logger log = LoggerFactory.getLogger(ProducteWebController.class);

    /**
     * Constructor amb injecció de dependències.
     * @param service el servei de productes
     */
    public ProducteWebController(ProducteService service, MessageSource messageSource) {
        this.service = service;
        this.messageSource = messageSource;
    }

    /**
     * Mostra el llistat complet de productes.
     * @param model el model Thymeleaf
     * @return la vista "producte-list"
     */
    @GetMapping
    public String list(Model model) {
        log.info("Mostrant llistat de productes");
        model.addAttribute("productes", service.findAll());
        return "producte-list";
    }

    /**
     * Mostra el formulari per crear un nou producte.
     * @param model el model Thymeleaf
     * @return la vista "producte-form"
     */
    @GetMapping("/nou")
    public String showCreateForm(Model model) {
        model.addAttribute("producte", new ProducteDTO());
        model.addAttribute("accio", "Crear");
        return "producte-form";
    }

    /**
     * Processa el formulari de creació d'un nou producte.
     * Si hi ha errors de validació, torna al formulari amb els missatges d'error.
     * @param dto                el DTO amb les dades del formulari
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("producte") ProducteDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            return "producte-form";
        }

        try {
            service.create(dto);
            String msg = messageSource.getMessage("flash.producte.created", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            return "producte-form";
        }

        return "redirect:/web/productes";
    }

    /**
     * Mostra el formulari per editar un producte existent.
     * @param id                 l'identificador del producte
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "producte-form", o redirect al llistat si no es troba
     */
    @GetMapping("/{id}/editar")
    public String showEditForm(@PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("producte", service.findById(id));
            model.addAttribute("accio", "Editar");
            return "producte-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/productes";
        }
    }

    /**
     * Processa el formulari d'edició d'un producte.
     * Si hi ha errors de validació, torna al formulari.
     * @param id                 l'identificador del producte
     * @param dto                les noves dades
     * @param bindingResult      resultat de la validació
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{id}/editar")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("producte") ProducteDTO dto,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            return "producte-form";
        }

        try {
            service.update(id, dto);
            String msg = messageSource.getMessage("flash.producte.updated", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            return "producte-form";
        }

        return "redirect:/web/productes";
    }

    /**
     * Elimina un producte per id.
     * Si no es troba, redirigeix al llistat amb missatge d'error.
     * @param id                 l'identificador del producte
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.delete(id);
            String msg = messageSource.getMessage("flash.producte.deleted", null, LocaleContextHolder.getLocale());
            redirectAttributes.addFlashAttribute("missatgeOk", msg);
        } catch (EntityNotFoundException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/productes";
    }
}