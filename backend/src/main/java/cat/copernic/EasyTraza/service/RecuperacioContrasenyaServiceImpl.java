package cat.copernic.EasyTraza.service;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.model.ResetTokenContrasenya;
import cat.copernic.EasyTraza.model.Usuari;
import cat.copernic.EasyTraza.repository.ResetTokenContrasenyaRepository;
import cat.copernic.EasyTraza.repository.UsuariRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementació del servei de recuperació de contrasenya (RF26).
 */
@Service
public class RecuperacioContrasenyaServiceImpl implements RecuperacioContrasenyaService {

    private static final int MINUTS_CADUCITAT = 30;

    private final UsuariRepository usuariRepository;
    private final ResetTokenContrasenyaRepository tokenRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    // Injectat des d'application.properties
    @org.springframework.beans.factory.annotation.Value("${app.base-url}")
    private String baseUrl;

    @org.springframework.beans.factory.annotation.Value("${spring.mail.username}")
    private String remitent;

    /**
     * Constructor amb injecció de dependències.
     * @param usuariRepository
     * @param tokenRepository
     * @param mailSender
     * @param passwordEncoder
     */
    public RecuperacioContrasenyaServiceImpl(UsuariRepository usuariRepository,
                                              ResetTokenContrasenyaRepository tokenRepository,
                                              JavaMailSender mailSender,
                                              PasswordEncoder passwordEncoder) {
        this.usuariRepository = usuariRepository;
        this.tokenRepository = tokenRepository;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * {@inheritDoc}
     * Si l'email no existeix, no fa res (per seguretat).
     * Si ja hi ha un token anterior per aquest email, l'elimina abans de crear-ne un de nou.
     */
    @Override
    @Transactional
    public void processarSolicitudRecuperacio(String email) {
        Optional<Usuari> optUsuari = usuariRepository.findByEmail(email);
        if (optUsuari.isEmpty()) {
            return;
        }

        // Eliminar tokens anteriors del mateix email
        tokenRepository.deleteByEmail(email);

        // Generar nou token
        String token = UUID.randomUUID().toString();
        LocalDateTime expiracio = LocalDateTime.now().plusMinutes(MINUTS_CADUCITAT);
        tokenRepository.save(new ResetTokenContrasenya(token, email, expiracio));

        // Enviar email
        String link = baseUrl + "/nova-contrasenya?token=" + token;
        SimpleMailMessage missatge = new SimpleMailMessage();
        missatge.setFrom(remitent);
        missatge.setTo(email);
        missatge.setSubject("EasyTraza – Recuperació de contrasenya");
        missatge.setText(
            "Hola " + optUsuari.get().getNom() + ",\n\n" +
            "Has sol·licitat recuperar la contrasenya d'EasyTraza.\n\n" +
            "Fes clic al següent enllaç per crear una nova contrasenya " +
            "(vàlid durant " + MINUTS_CADUCITAT + " minuts):\n\n" +
            link + "\n\n" +
            "Si no has sol·licitat aquest canvi, ignora aquest correu.\n\n" +
            "EasyTraza · Institut Nicolau Copèrnic"
        );
        mailSender.send(missatge);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean esTokenValid(String token) {
        return tokenRepository.findByToken(token)
                .map(t -> t.getDataExpiracio().isAfter(LocalDateTime.now()))
                .orElse(false);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void actualitzarContrasenya(String token, String novaContrasenya) {
        ResetTokenContrasenya resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token no vàlid"));

        Usuari usuari = usuariRepository.findByEmail(resetToken.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        usuari.setContrasenya(passwordEncoder.encode(novaContrasenya));
        usuariRepository.save(usuari);

        tokenRepository.delete(resetToken);
    }
}
