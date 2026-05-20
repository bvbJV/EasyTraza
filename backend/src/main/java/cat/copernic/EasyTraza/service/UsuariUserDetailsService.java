package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.model.Usuari;
import cat.copernic.EasyTraza.repository.UsuariRepository;
import cat.copernic.EasyTraza.security.UsuariPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Servei d'autenticació de Spring Security.
 * Carrega un usuari per correu electrònic i el retorna com a {@link UsuariPrincipal}
 * per al procés de login web (RF25).
 * <p>
 * Spring Security utilitza automàticament aquest bean quan detecta
 * que implementa {@link UserDetailsService}.
 * </p>
 */
@Service
public class UsuariUserDetailsService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UsuariUserDetailsService.class);

    private final UsuariRepository repository;

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository el repositori d'usuaris
     */
    public UsuariUserDetailsService(UsuariRepository repository) {
        this.repository = repository;
    }

    /**
     * Carrega un usuari pel seu correu electrònic (camp {@code username} del formulari de login).
     * Si {@code autenticacioActiva=false}, Spring Security llençarà {@link org.springframework.security.authentication.DisabledException}
     * perquè {@link UsuariPrincipal#isEnabled()} retornarà false.
     *
     * @param email el correu electrònic introduït al formulari de login
     * @return el {@link UsuariPrincipal} corresponent
     * @throws UsernameNotFoundException si no existeix cap usuari amb aquell correu
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.info("Intent de login per al correu: {}", email);
        Usuari usuari = repository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Login fallit: correu no trobat → {}", email);
                    return new UsernameNotFoundException(
                            "No s'ha trobat cap usuari amb el correu: " + email);
                });
        return new UsuariPrincipal(usuari);
    }
}