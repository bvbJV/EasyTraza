package cat.copernic.EasyTraza.controller;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.UsuariDTO;
import cat.copernic.EasyTraza.model.Usuari;
import cat.copernic.EasyTraza.security.UsuariPrincipal;
import cat.copernic.EasyTraza.service.UsuariService;
import cat.copernic.EasyTraza.service.UsuariUserDetailsService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Controlador per a l'edició del perfil de l'usuari autenticat (RF27).
 * Accessible per a tots els usuaris autenticats (admin i operari).
 * Després de desar, re-autentica l'usuari en memòria per mantenir
 * la sessió sincronitzada si ha canviat l'email.
 */
@Controller
@RequestMapping("/web/perfil")
public class EditarPerfilController {

    private final UsuariService usuariService;
    private final UsuariUserDetailsService userDetailsService;
    private final MessageSource messageSource;
    private static final Logger log = LoggerFactory.getLogger(EditarPerfilController.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param usuariService      servei d'usuaris
     * @param userDetailsService servei de càrrega de UserDetails per a la re-autenticació
     */
    public EditarPerfilController(UsuariService usuariService,
                            UsuariUserDetailsService userDetailsService,
                            MessageSource messageSource) {
        this.usuariService = usuariService;
        this.userDetailsService = userDetailsService;
        this.messageSource = messageSource;
    }

    /**
     * Mostra el formulari de perfil de l'usuari autenticat.
     *
     * @param principal l'usuari autenticat injectat per Spring Security
     * @param model     el model Thymeleaf
     * @return la vista "perfil-form"
     */
    @GetMapping
    public String mostrarPerfil(@AuthenticationPrincipal UsuariPrincipal principal,
                                Model model) {
        UsuariDTO dto = usuariService.findById(principal.getUsuari().getId());
        model.addAttribute("usuari", dto);
        return "perfil-form";
    }

    /**
     * Processa el formulari d'edició de perfil.
     * Si la contrasenya es deixa en blanc, es conserva l'existent.
     * Després de desar, re-autentica l'usuari en memòria (Opció A) per evitar
     * desincronitzacions si ha canviat l'email (username de Spring Security).
     *
     * @param principal          l'usuari autenticat
     * @param dto                les noves dades del formulari
     * @param model              el model Thymeleaf
     * @param redirectAttributes atributs per al redirect
     * @return redirect al perfil amb missatge d'èxit, o torna al formulari si hi ha errors
     */
    @PostMapping
    public String desarPerfil(@AuthenticationPrincipal UsuariPrincipal principal,
                              @ModelAttribute("usuari") UsuariDTO dto,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        // Validació manual de contrasenya
        if (StringUtils.hasText(dto.getContrasenya()) && dto.getContrasenya().length() < 8) {
            model.addAttribute("usuari", dto);
            model.addAttribute("missatgeError",
                    messageSource.getMessage("error.usuari.pwd.size", null, LocaleContextHolder.getLocale()));
            return "perfil-form";
        }

        try {
            usuariService.editarPerfil(principal.getUsuari().getId(), dto);

            // Re-autenticació en memòria (Opció A):
            // Si l'email ha canviat, el username de Spring Security queda desincronitzat.
            // Recarreguem el UserDetails amb el nou email i actualitzem el SecurityContext.
            UserDetails updatedDetails = userDetailsService.loadUserByUsername(dto.getEmail());
            UsernamePasswordAuthenticationToken newAuth =
                    new UsernamePasswordAuthenticationToken(
                            updatedDetails,
                            updatedDetails.getPassword(),
                            updatedDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(newAuth);

            log.info("Perfil actualitzat i sessió re-autenticada per a: {}", dto.getEmail());
            redirectAttributes.addFlashAttribute("missatgeOk",
                    messageSource.getMessage("flash.perfil.updated", null, LocaleContextHolder.getLocale()));

        } catch (IllegalArgumentException | EntityNotFoundException e) {
            model.addAttribute("usuari", dto);
            model.addAttribute("missatgeError", e.getMessage());
            return "perfil-form";
        }

        return "redirect:/web/perfil";
    }
}
