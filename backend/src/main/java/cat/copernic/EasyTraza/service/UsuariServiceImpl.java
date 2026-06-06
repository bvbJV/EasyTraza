package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.dto.UsuariDTO;
import cat.copernic.EasyTraza.model.Usuari;
import cat.copernic.EasyTraza.repository.LiniaAlbaraClientRepository;
import cat.copernic.EasyTraza.repository.UsuariRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Implementació del servei d'usuaris. Conté la lògica de negoci per a les
 * operacions CRUD. La contrasenya s'emmagatzema sempre hashejada amb BCrypt
 * (RN63).
 */
@Service
public class UsuariServiceImpl implements UsuariService {

    private final UsuariRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final LiniaAlbaraClientRepository liniaAlbaraClientRepository;
    private final MessageSource messageSource;

    private static final Logger log = LoggerFactory.getLogger(UsuariServiceImpl.class);

    /**
     * Constructor amb injecció de dependències.
     *
     * @param repository el repositori d'usuaris
     * @param passwordEncoder el codificador BCrypt de contrasenyes (RN63)
     */
    public UsuariServiceImpl(UsuariRepository repository,
            PasswordEncoder passwordEncoder,
            LiniaAlbaraClientRepository liniaAlbaraClientRepository,
            MessageSource messageSource) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.liniaAlbaraClientRepository = liniaAlbaraClientRepository;
        this.messageSource = messageSource;
    }

    /**
     * Retorna tots els usuaris del sistema. La contrasenya no s'inclou al DTO
     * retornat.
     *
     * @return llista de {@link UsuariDTO}
     */
    @Override
    public List<UsuariDTO> findAll() {
        log.info("Obtenint tots els usuaris ordenats per nom");
        return repository.findAllByOrderByNomAsc().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Cerca un usuari per identificador.
     *
     * @param id l'identificador de l'usuari
     * @return el {@link UsuariDTO} corresponent (sense contrasenya)
     * @throws EntityNotFoundException si no es troba cap usuari amb l'id
     * indicat
     */
    @Override
    public UsuariDTO findById(Long id) {
        log.info("Cercant usuari amb id: {}", id);
        Usuari u = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                messageSource.getMessage("error.usuari.notfound", new Object[]{id}, LocaleContextHolder.getLocale())));
        return toDTO(u);
    }

    /**
     * Crea un nou usuari al sistema hashejant la contrasenya amb BCrypt (RN63).
     *
     * @param dto les dades del nou usuari (contrasenya en text pla)
     * @return el {@link UsuariDTO} de l'usuari creat (sense contrasenya)
     * @throws IllegalArgumentException si ja existeix un usuari amb el mateix
     * NIF o email
     */
    @Override
    public UsuariDTO create(UsuariDTO dto) {
        log.info("Creant usuari: {}", dto.getEmail());

        if (repository.existsByNif(dto.getNif())) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.usuari.exists_nif", new Object[]{dto.getNif()}, LocaleContextHolder.getLocale()));
        }
        if (repository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.usuari.exists_email", new Object[]{dto.getEmail()}, LocaleContextHolder.getLocale()));
        }

        Usuari usuari = toEntity(dto);
        // Hash BCrypt de la contrasenya (RN63)
        usuari.setContrasenya(passwordEncoder.encode(dto.getContrasenya()));
        return toDTO(repository.save(usuari));
    }

    /**
     * Actualitza les dades d'un usuari existent. Si la contrasenya del DTO ve
     * buida, es conserva la contrasenya actual hashejada. Si ve informada, es
     * torna a hashjar amb BCrypt (RN63).
     *
     * @param id l'identificador de l'usuari a actualitzar
     * @param dto les noves dades
     * @return el {@link UsuariDTO} actualitzat (sense contrasenya)
     * @throws EntityNotFoundException si no es troba cap usuari amb l'id
     * indicat
     * @throws IllegalArgumentException si el NIF o email ja pertanyen a un
     * altre usuari
     */
    @Override
    public UsuariDTO update(Long id, UsuariDTO dto) {
        log.info("Actualitzant usuari amb id: {}", id);
        Usuari existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                messageSource.getMessage("error.usuari.notfound", new Object[]{id}, LocaleContextHolder.getLocale())));

        if (repository.existsByNifAndIdNot(dto.getNif(), id)) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.usuari.exists_other_nif", new Object[]{dto.getNif()}, LocaleContextHolder.getLocale()));
        }
        if (repository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.usuari.exists_other_email", new Object[]{dto.getEmail()}, LocaleContextHolder.getLocale()));
        }

        existing.setNif(dto.getNif());
        existing.setNom(dto.getNom());
        existing.setCognoms(dto.getCognoms());
        existing.setEmail(dto.getEmail());
        existing.setAdreca(dto.getAdreca());
        existing.setTelefon(dto.getTelefon());
        existing.setAvatar(dto.getAvatar());
        existing.setEsAdmin(dto.isEsAdmin());
        existing.setAutenticacioActiva(dto.isAutenticacioActiva());

        if (StringUtils.hasText(dto.getContrasenya())) {
            log.info("Actualitzant contrasenya (BCrypt) de l'usuari id: {}", id);
            existing.setContrasenya(passwordEncoder.encode(dto.getContrasenya()));
        }

        return toDTO(repository.save(existing));
    }

    /**
     * Elimina un usuari per identificador.
     *
     * @param id l'identificador de l'usuari a eliminar
     * @throws EntityNotFoundException si no es troba cap usuari amb l'id
     * indicat
     */
    @Override
    public void delete(Long id) {
        log.info("Eliminant usuari amb id: {}", id);
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException(messageSource.getMessage("error.usuari.notfound", new Object[]{id}, LocaleContextHolder.getLocale()));
        }
        if (liniaAlbaraClientRepository.existsByOperariId(id)) {
            throw new IllegalStateException(
                    messageSource.getMessage("error.usuari.delete.has_linies", null, LocaleContextHolder.getLocale()));
        }
        repository.deleteById(id);
    }

    /**
     * Activa o desactiva l'autenticació d'un usuari sense modificar la resta de
     * dades.
     *
     * @param id l'identificador de l'usuari
     * @param activa true per activar l'autenticació, false per desactivar-la
     * @throws EntityNotFoundException si no es troba cap usuari amb l'id
     * indicat
     */
    @Override
    public void toggleAutenticacio(Long id, boolean activa) {
        log.info("Canviant autenticació de l'usuari id: {} → {}", id, activa);
        Usuari u = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                messageSource.getMessage("error.usuari.notfound", new Object[]{id}, LocaleContextHolder.getLocale())));
        u.setAutenticacioActiva(activa);
        repository.save(u);
    }

    /**
     * Converteix una entitat {@link Usuari} a {@link UsuariDTO}. La contrasenya
     * no s'inclou al DTO per seguretat.
     *
     * @param u l'entitat
     * @return el DTO
     */
    private UsuariDTO toDTO(Usuari u) {
        UsuariDTO dto = new UsuariDTO(
                u.getId(), u.getNif(), u.getNom(), u.getCognoms(),
                u.getEmail(), null, u.getAdreca(), u.getTelefon(), u.getAvatar(),
                u.isEsAdmin(), u.isAutenticacioActiva()
        );
        dto.setTeLinies(liniaAlbaraClientRepository.existsByOperariId(u.getId()));
        return dto;
    }

    /**
     * Converteix un {@link UsuariDTO} a entitat {@link Usuari}. La contrasenya
     * NO es codifica aquí; es fa explícitament al servei.
     *
     * @param dto el DTO
     * @return l'entitat
     */
    private Usuari toEntity(UsuariDTO dto) {
        return new Usuari(
                null, dto.getNif(), dto.getNom(), dto.getCognoms(),
                dto.getEmail(), null, dto.getAdreca(), dto.getTelefon(), dto.getAvatar(),
                dto.isEsAdmin(), dto.isAutenticacioActiva()
        );
    }

    /**
     * {@inheritDoc} El rol (esAdmin) i autenticacioActiva es conserven sempre
     * de l'entitat existent, l'usuari no pot escalar privilegis des del seu
     * propi perfil.
     */
    @Override
    public UsuariDTO editarPerfil(Long id, UsuariDTO dto) {
        log.info("Editant perfil de l'usuari id: {}", id);
        Usuari existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                messageSource.getMessage("error.usuari.notfound", new Object[]{id}, LocaleContextHolder.getLocale())));

        if (repository.existsByNifAndIdNot(dto.getNif(), id)) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.usuari.exists_other_nif", new Object[]{dto.getNif()}, LocaleContextHolder.getLocale()));
        }
        if (repository.existsByEmailAndIdNot(dto.getEmail(), id)) {
            throw new IllegalArgumentException(
                    messageSource.getMessage("error.usuari.exists_other_email", new Object[]{dto.getEmail()}, LocaleContextHolder.getLocale()));
        }

        existing.setNif(dto.getNif());
        existing.setNom(dto.getNom());
        existing.setCognoms(dto.getCognoms());
        existing.setEmail(dto.getEmail());
        existing.setAdreca(dto.getAdreca());
        existing.setAvatar(dto.getAvatar());  // ← AFEGIR
        existing.setTelefon(dto.getTelefon());
        // esAdmin i autenticacioActiva NO es toquen

        if (org.springframework.util.StringUtils.hasText(dto.getContrasenya())) {
            log.info("Actualitzant contrasenya (BCrypt) des del perfil, usuari id: {}", id);
            existing.setContrasenya(passwordEncoder.encode(dto.getContrasenya()));
        }

        return toDTO(repository.save(existing));
    }
}
