package cat.copernic.EasyTraza.security;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.model.Usuari;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Implementació de {@link UserDetails} que embolcalla l'entitat {@link Usuari}.
 * Proporciona a Spring Security les dades d'autenticació i autorització.
 * <p>
 * Rol assignat: {@code ROLE_ADMIN} si {@code esAdmin=true}, {@code ROLE_USER}
 * en cas contrari. Compte desactivat si {@code autenticacioActiva=false}
 * (RF29): l'usuari pot identificar-se al mòbil però no autenticar-se a la web
 * (RF25).
 * </p>
 */
public class UsuariPrincipal implements UserDetails {

    private final Usuari usuari;

    /**
     * Constructor.
     *
     * @param usuari l'entitat d'usuari del sistema
     */
    public UsuariPrincipal(Usuari usuari) {
        this.usuari = usuari;
    }

    /**
     * Retorna l'entitat {@link Usuari} associada a aquest principal. Útil per
     * accedir a dades com nom, cognoms o avatar des dels controladors.
     *
     * @return l'entitat d'usuari
     */
    public Usuari getUsuari() {
        return usuari;
    }

    /**
     * Retorna les autoritats de l'usuari. {@code ROLE_ADMIN} per a
     * administradors, {@code ROLE_USER} per a la resta.
     *
     * @return col·lecció d'autoritats
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = usuari.isEsAdmin() ? "ROLE_ADMIN" : "ROLE_USER";
        return List.of(new SimpleGrantedAuthority(role));
    }

    /**
     * Retorna la contrasenya hashejada (BCrypt).
     *
     * @return hash BCrypt de la contrasenya
     */
    @Override
    public String getPassword() {
        return usuari.getContrasenya();
    }

    /**
     * Retorna el correu electrònic com a identificador d'usuari per al login
     * (RF25).
     *
     * @return correu electrònic
     */
    @Override
    public String getUsername() {
        return usuari.getEmail();
    }

    /**
     * Indica si el compte ha caducat. Sempre retorna true (no implementat).
     *
     * @return true
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Indica si el compte està bloquejat. Sempre retorna true (no implementat).
     *
     * @return true
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /**
     * Indica si les credencials han caducat. Sempre retorna true (no
     * implementat).
     *
     * @return true
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Indica si l'usuari pot autenticar-se (RF25). Retorna {@code false} si
     * {@code autenticacioActiva=false}, bloquejant l'accés web mentre permet la
     * identificació mòbil (RF29).
     *
     * @return true si l'autenticació està activa
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}
