package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.UsuariDTO;
import cat.copernic.EasyTraza.service.UsuariService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Controlador web (Thymeleaf) per a la gestió d'usuaris.
 * Gestiona les vistes HTML per al CRUD complet sota la ruta /web/usuaris.
 * Suporta pujada de fitxers per a la foto/avatar (problema 1).
 */
@Controller
@RequestMapping("/web/usuaris")
public class UsuariWebController {

    private final UsuariService service;
    private static final Logger log = LoggerFactory.getLogger(UsuariWebController.class);

    /** Directori on es guarden els avatars pujats. Configurable via application.properties. */
    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param service el servei d'usuaris
     */
    public UsuariWebController(UsuariService service) {
        this.service = service;
    }

    /**
     * Mostra el llistat complet d'usuaris.
     *
     * @param model el model Thymeleaf
     * @return la vista "usuari-list"
     */
    @GetMapping
    public String list(Model model) {
        log.info("Mostrant llistat d'usuaris");
        model.addAttribute("usuaris", service.findAll());
        return "usuari-list";
    }

    /**
     * Mostra el formulari per crear un nou usuari.
     *
     * @param model el model Thymeleaf
     * @return la vista "usuari-form"
     */
    @GetMapping("/nou")
    public String showCreateForm(Model model) {
        UsuariDTO dto = new UsuariDTO();
        dto.setAutenticacioActiva(true);
        model.addAttribute("usuari", dto);
        model.addAttribute("accio", "Crear");
        return "usuari-form";
    }

    /**
     * Processa el formulari de creació d'un nou usuari.
     * Valida que la contrasenya no sigui buida i tingui mínim 8 caràcters.
     * Si s'ha pujat un avatar, el desa al directori de pujades.
     *
     * @param dto                les dades del formulari
     * @param bindingResult      resultat de la validació de Bean Validation
     * @param avatarFile         fitxer d'avatar pujat (opcional)
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String create(
            @Valid @ModelAttribute("usuari") UsuariDTO dto,
            BindingResult bindingResult,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Validació manual: contrasenya obligatòria i mínim 8 caràcters en creació
        if (!StringUtils.hasText(dto.getContrasenya())) {
            bindingResult.rejectValue("contrasenya", "NotBlank",
                    "La contrasenya és obligatòria en crear un usuari");
        } else if (dto.getContrasenya().length() < 8) {
            bindingResult.rejectValue("contrasenya", "Size",
                    "La contrasenya ha de tenir com a mínim 8 caràcters");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Crear");
            return "usuari-form";
        }

        // Processar avatar si s'ha pujat
        String avatarPath = processarAvatar(avatarFile, null, bindingResult, model, "Crear");
        if (avatarPath == null && avatarFile != null && !avatarFile.isEmpty()) {
            return "usuari-form"; // hi ha hagut un error processant l'avatar
        }
        dto.setAvatar(avatarPath);

        try {
            service.create(dto);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Usuari '" + dto.getNom() + " " + dto.getCognoms() + "' creat correctament.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Crear");
            return "usuari-form";
        }

        return "redirect:/web/usuaris";
    }

    /**
     * Mostra el formulari per editar un usuari existent.
     * La contrasenya no es pre-omple per seguretat.
     *
     * @param id                 l'identificador de l'usuari
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return la vista "usuari-form", o redirect al llistat si no es troba
     */
    @GetMapping("/{id}/editar")
    public String showEditForm(@PathVariable Long id, Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("usuari", service.findById(id));
            model.addAttribute("accio", "Editar");
            return "usuari-form";
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
            return "redirect:/web/usuaris";
        }
    }

    /**
     * Processa el formulari d'edició d'un usuari.
     * Si la contrasenya es deixa en blanc, es conserva l'existent.
     * Si s'informa, ha de tenir mínim 8 caràcters i es guardarà hashejada.
     * Si s'ha pujat un avatar nou, reemplaça l'anterior.
     *
     * @param id                 l'identificador de l'usuari
     * @param dto                les noves dades
     * @param bindingResult      resultat de la validació
     * @param avatarFile         fitxer d'avatar pujat (opcional)
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat si tot és correcte, o torna al formulari si hi ha errors
     */
    @PostMapping("/{id}/editar")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("usuari") UsuariDTO dto,
            BindingResult bindingResult,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Validació manual: si s'informa contrasenya nova, mínim 8 caràcters
        if (StringUtils.hasText(dto.getContrasenya()) && dto.getContrasenya().length() < 8) {
            bindingResult.rejectValue("contrasenya", "Size",
                    "La contrasenya ha de tenir com a mínim 8 caràcters");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("accio", "Editar");
            return "usuari-form";
        }

        // Recuperar avatar actual per si no en pugen un de nou
        String avatarActual = null;
        try {
            avatarActual = service.findById(id).getAvatar();
        } catch (EntityNotFoundException ignored) { }

        // Processar nou avatar si s'ha pujat; si no, conservar l'actual
        if (avatarFile != null && !avatarFile.isEmpty()) {
            String nouAvatar = processarAvatar(avatarFile, avatarActual, bindingResult, model, "Editar");
            if (nouAvatar == null) return "usuari-form";
            dto.setAvatar(nouAvatar);
        } else {
            dto.setAvatar(avatarActual);
        }

        try {
            service.update(id, dto);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Usuari '" + dto.getNom() + " " + dto.getCognoms() + "' actualitzat correctament.");
        } catch (EntityNotFoundException | IllegalArgumentException e) {
            model.addAttribute("missatgeError", e.getMessage());
            model.addAttribute("accio", "Editar");
            return "usuari-form";
        }

        return "redirect:/web/usuaris";
    }

    /**
     * Elimina un usuari per id.
     *
     * @param id                 l'identificador de l'usuari
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            UsuariDTO dto = service.findById(id);
            service.delete(id);
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Usuari '" + dto.getNom() + " " + dto.getCognoms() + "' eliminat correctament.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/usuaris";
    }

    /**
     * Activa o desactiva l'autenticació d'un usuari (RF29).
     *
     * @param id                 l'identificador de l'usuari
     * @param activa             true per activar, false per desactivar
     * @param redirectAttributes atributs per al redirect
     * @return redirect al llistat
     */
    @PostMapping("/{id}/autenticacio")
    public String toggleAutenticacio(@PathVariable Long id,
                                     @RequestParam boolean activa,
                                     RedirectAttributes redirectAttributes) {
        try {
            UsuariDTO dto = service.findById(id);
            service.toggleAutenticacio(id, activa);
            String estat = activa ? "activada" : "desactivada";
            redirectAttributes.addFlashAttribute("missatgeOk",
                    "Autenticació " + estat + " per a l'usuari '" + dto.getNom() + " " + dto.getCognoms() + "'.");
        } catch (EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("missatgeError", e.getMessage());
        }
        return "redirect:/web/usuaris";
    }

    // ─── Mètodes privats ──────────────────────────────────────────────────────

    /**
     * Processa la pujada d'un fitxer d'avatar.
     * Valida el tipus MIME (imatge), genera un nom únic i el desa al disc.
     * Si hi havia un avatar anterior, l'elimina.
     *
     * @param fitxer        el {@link MultipartFile} pujat
     * @param avatarAnterior ruta de l'avatar anterior a eliminar (pot ser null)
     * @param bindingResult  per afegir errors de validació
     * @param model          el model Thymeleaf
     * @param accio          "Crear" o "Editar" (per al model en cas d'error)
     * @return la ruta relativa de l'avatar desat (p.ex. {@code /uploads/avatars/uuid.jpg}),
     *         o {@code null} si el fitxer és buit o hi ha hagut un error
     */
    private String processarAvatar(MultipartFile fitxer, String avatarAnterior,
                                   BindingResult bindingResult, Model model, String accio) {
        if (fitxer == null || fitxer.isEmpty()) {
            return null;
        }

        String contentType = fitxer.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            bindingResult.rejectValue("avatar", "invalid",
                    "El fitxer ha de ser una imatge (JPG, PNG, GIF, WEBP).");
            model.addAttribute("accio", accio);
            return null;
        }

        try {
            // Crear directori si no existeix
            Path avatarsDir = Paths.get(uploadDir, "avatars");
            Files.createDirectories(avatarsDir);

            // Generar nom únic conservant l'extensió original
            String originalFilename = fitxer.getOriginalFilename();
            String extensio = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extensio = originalFilename.substring(originalFilename.lastIndexOf('.'));
            }
            String nomFitxer = UUID.randomUUID() + extensio;
            Path desti = avatarsDir.resolve(nomFitxer);
            fitxer.transferTo(desti);

            // Eliminar avatar anterior si existia
            if (StringUtils.hasText(avatarAnterior)) {
                eliminarFitxerAvatar(avatarAnterior);
            }

            log.info("Avatar desat: {}", desti.toAbsolutePath());
            return "/uploads/avatars/" + nomFitxer;

        } catch (IOException e) {
            log.error("Error desant l'avatar", e);
            model.addAttribute("missatgeError",
                    "No s'ha pogut desar la imatge. Torna-ho a intentar.");
            model.addAttribute("accio", accio);
            return null;
        }
    }

    /**
     * Elimina el fitxer físic d'un avatar del disc.
     * Si el fitxer no existeix o hi ha un error, només es registra un avís.
     *
     * @param rutaRelativa la ruta relativa de l'avatar (p.ex. {@code /uploads/avatars/uuid.jpg})
     */
    private void eliminarFitxerAvatar(String rutaRelativa) {
        try {
            // La ruta relativa comença per /uploads/avatars/nomfitxer
            String nomFitxer = Paths.get(rutaRelativa).getFileName().toString();
            Path fitxer = Paths.get(uploadDir, "avatars", nomFitxer);
            Files.deleteIfExists(fitxer);
            log.info("Avatar anterior eliminat: {}", fitxer.toAbsolutePath());
        } catch (IOException e) {
            log.warn("No s'ha pogut eliminar l'avatar anterior: {}", rutaRelativa, e);
        }
    }
}
