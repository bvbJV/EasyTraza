package cat.copernic.EasyTraza.controller;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.UsuariDTO;
import cat.copernic.EasyTraza.service.UsuariService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST per a la gestió d'usuaris des del client mòbil.
 * Proporciona la llista d'operaris per a la pantalla d'identificació (RF29).
 */
@RestController
@RequestMapping("/api/usuaris")
public class UsuariApiController {

    private final UsuariService usuariService;
    private static final Logger log = LoggerFactory.getLogger(UsuariApiController.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param usuariService el servei d'usuaris
     */
    public UsuariApiController(UsuariService usuariService) {
        this.usuariService = usuariService;
    }

    /**
     * Retorna la llista de tots els usuaris per a la pantalla d'identificació (RF29).
     * La contrasenya no s'inclou al DTO retornat.
     *
     * @return llista d'usuaris
     */
    @GetMapping
    public List<UsuariDTO> findAll() {
        log.info("API mòbil: obtenint llista d'operaris per a identificació (RF29)");
        return usuariService.findAll();
    }
}
