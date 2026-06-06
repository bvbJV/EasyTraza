package cat.copernic.EasyTraza.controller;

import cat.copernic.EasyTraza.dto.UsuariDTO;
import cat.copernic.EasyTraza.security.UsuariPrincipal;
import cat.copernic.EasyTraza.service.AvatarService;
import cat.copernic.EasyTraza.service.UsuariService;
import cat.copernic.EasyTraza.service.UsuariUserDetailsService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.io.IOException;

@Controller
@RequestMapping("/web/perfil")
public class EditarPerfilController {

    private final UsuariService usuariService;
    private final UsuariUserDetailsService userDetailsService;
    private final MessageSource messageSource;
    private final AvatarService avatarService;
    private static final Logger log = LoggerFactory.getLogger(EditarPerfilController.class);

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public EditarPerfilController(UsuariService usuariService,
            UsuariUserDetailsService userDetailsService,
            MessageSource messageSource,
            AvatarService avatarService) {
        this.usuariService = usuariService;
        this.userDetailsService = userDetailsService;
        this.messageSource = messageSource;
        this.avatarService = avatarService;
    }

    @GetMapping
    public String mostrarPerfil(@AuthenticationPrincipal UsuariPrincipal principal,
            Model model) {
        UsuariDTO dto = usuariService.findById(principal.getUsuari().getId());
        model.addAttribute("usuari", dto);
        return "perfil-form";
    }

    /**
     * Processa el formulari d'edició de perfil. Ara amb @Valid per validar el
     * NIF i gestió d'avatar.
     *
     * @param principal
     * @param dto
     * @param bindingResult
     * @param avatarFitxer
     * @param model
     * @param redirectAttributes
     * @return
     */
    @PostMapping(consumes = {"multipart/form-data"})
    public String desarPerfil(@AuthenticationPrincipal UsuariPrincipal principal,
            @Valid @ModelAttribute("usuari") UsuariDTO dto,
            BindingResult bindingResult,
            @RequestParam(value = "avatarFitxer", required = false) MultipartFile avatarFitxer,
            @RequestParam(value = "eliminarAvatar", required = false) boolean eliminarAvatar,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Validació de contrasenya manual
        if (StringUtils.hasText(dto.getContrasenya()) && dto.getContrasenya().length() < 8) {
            bindingResult.rejectValue("contrasenya", "Size",
                    messageSource.getMessage("error.usuari.pwd.size", null, LocaleContextHolder.getLocale()));
        }

        if (bindingResult.hasErrors()) {
            // Recuperem avatar actual per mostrar-lo si hi ha errors
            UsuariDTO actual = usuariService.findById(principal.getUsuari().getId());
            dto.setAvatar(actual.getAvatar());
            model.addAttribute("usuari", dto);
            return "perfil-form";
        }

        try {
            // Gestió de l'avatar
            if (eliminarAvatar) {
                // L'usuari vol tornar a l'avatar de lletra predeterminat
                dto.setAvatar(null);
            } else if (avatarFitxer != null && !avatarFitxer.isEmpty()) {
                dto.setAvatar(avatarService.desarAvatar(avatarFitxer));
            } else {
                // Conservar l'avatar existent
                UsuariDTO actual = usuariService.findById(principal.getUsuari().getId());
                dto.setAvatar(actual.getAvatar());
            }

            usuariService.editarPerfil(principal.getUsuari().getId(), dto);

            UserDetails updatedDetails = userDetailsService.loadUserByUsername(dto.getEmail());
            UsernamePasswordAuthenticationToken newAuth
                    = new UsernamePasswordAuthenticationToken(
                            updatedDetails,
                            updatedDetails.getPassword(),
                            updatedDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(newAuth);

            log.info("Perfil actualitzat per a: {}", dto.getEmail());
            redirectAttributes.addFlashAttribute("missatgeOk",
                    messageSource.getMessage("flash.perfil.updated", null, LocaleContextHolder.getLocale()));

        } catch (IllegalArgumentException | EntityNotFoundException e) {
            model.addAttribute("usuari", dto);
            model.addAttribute("missatgeError", e.getMessage());
            return "perfil-form";
        } catch (IOException e) {
            model.addAttribute("usuari", dto);
            model.addAttribute("missatgeError", "Error en desar la imatge: " + e.getMessage());
            return "perfil-form";
        }

        return "redirect:/web/perfil";
    }
}