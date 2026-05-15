package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.validation.ValidNIF;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO per transferir dades d'usuari entre capes. Evita exposar directament
 * l'entitat del model a la capa de presentació. Inclou validacions per garantir
 * la integritat de les dades.
 * <p>
 * Nota sobre la contrasenya: en creació és obligatòria i ha de tenir mínim 8
 * caràcters (validat manualment al controlador). En edició, si es deixa en
 * blanc, es conserva la contrasenya existent; si s'informa, ha de tenir mínim 8
 * caràcters.
 */
public class UsuariDTO {

    private Long id;

    /**
     * NIF de l'usuari. Format: 8 dígits seguits d'1 lletra (p.ex. 12345678A).
     */
    @NotBlank(message = "El NIF és obligatori")
    @ValidNIF(message = "NIF no vàlid")
    private String nif;

    /**
     * Nom de l'usuari. Obligatori.
     */
    @NotBlank(message = "El nom és obligatori")
    @Size(max = 100, message = "El nom no pot superar els 100 caràcters")
    private String nom;

    /**
     * Cognoms de l'usuari. Obligatoris.
     */
    @NotBlank(message = "Els cognoms són obligatoris")
    @Size(max = 150, message = "Els cognoms no poden superar els 150 caràcters")
    private String cognoms;

    /**
     * Correu electrònic únic, usat per al login. Obligatori.
     */
    @NotBlank(message = "El correu electrònic és obligatori")
    @Email(message = "El format del correu electrònic no és vàlid")
    @Size(max = 200, message = "El correu no pot superar els 200 caràcters")
    private String email;

    /**
     * Contrasenya en text pla (entrada de dades; el servei l'hasheja amb
     * BCrypt). No porta @Size aquí: la validació de longitud mínima es fa
     * manualment al controlador, de manera diferenciada entre creació
     * (obligatòria) i edició (opcional; si s'omple ha de tenir mínim 8
     * caràcters).
     */
    private String contrasenya;

    /**
     * Adreça de l'usuari. Obligatòria.
     */
    @Size(max = 300, message = "L'adreça no pot superar els 300 caràcters")
    private String adreca;

    /**
     * Telèfon de contacte. Camp opcional.
     */
    @Size(max = 20, message = "El telèfon no pot superar els 20 caràcters")
    @Pattern(regexp = "^$|^[+]?[0-9\\s\\-().]{6,20}$",
            message = "Format de telèfon no vàlid")
    private String telefon;

    /**
     * Ruta relativa de la foto/avatar guardat al servidor. Exemple:
     * {@code /uploads/avatars/abc123.jpg}. Camp opcional: pot ser null si
     * l'usuari no ha pujat cap foto.
     */
    @Size(max = 500, message = "La ruta de l'avatar no pot superar els 500 caràcters")
    private String avatar;

    /**
     * Indica si l'usuari té rol d'administrador.
     */
    private boolean esAdmin;

    /**
     * Indica si l'usuari pot autenticar-se amb contrasenya (RF25). Si és false,
     * l'usuari només pot identificar-se (RF29).
     */
    private boolean autenticacioActiva;

    private boolean teLinies;

    /**
     * Constructor per defecte. autenticacioActiva comença activada per als nous
     * usuaris.
     */
    public UsuariDTO() {
        this.autenticacioActiva = true;
    }

    /**
     * Constructor complet.
     *
     * @param id identificador
     * @param nif NIF
     * @param nom nom
     * @param cognoms cognoms
     * @param email correu
     * @param contrasenya contrasenya (null en lectura)
     * @param adreca adreça
     * @param telefon
     * @param avatar ruta de l'avatar
     * @param esAdmin té rol d'administrador
     * @param autenticacioActiva autenticació habilitada
     */
    public UsuariDTO(Long id, String nif, String nom, String cognoms, String email,
            String contrasenya, String adreca, String telefon, String avatar,
            boolean esAdmin, boolean autenticacioActiva) {
        this.id = id;
        this.nif = nif;
        this.nom = nom;
        this.cognoms = cognoms;
        this.email = email;
        this.contrasenya = contrasenya;
        this.adreca = adreca;
        this.avatar = avatar;
        this.esAdmin = esAdmin;
        this.autenticacioActiva = autenticacioActiva;
        this.telefon = telefon;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNif() {
        return nif;
    }

    public void setNif(String nif) {
        this.nif = nif;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCognoms() {
        return cognoms;
    }

    public void setCognoms(String cognoms) {
        this.cognoms = cognoms;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasenya() {
        return contrasenya;
    }

    public void setContrasenya(String contrasenya) {
        this.contrasenya = contrasenya;
    }

    public String getAdreca() {
        return adreca;
    }

    public void setAdreca(String adreca) {
        this.adreca = adreca;
    }

    // getter i setter:
    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public boolean isEsAdmin() {
        return esAdmin;
    }

    public void setEsAdmin(boolean esAdmin) {
        this.esAdmin = esAdmin;
    }

    public boolean isAutenticacioActiva() {
        return autenticacioActiva;
    }

    public void setAutenticacioActiva(boolean autenticacioActiva) {
        this.autenticacioActiva = autenticacioActiva;
    }

    public boolean isTeLinies() {
        return teLinies;
    }

    public void setTeLinies(boolean v) {
        this.teLinies = v;
    }
}
