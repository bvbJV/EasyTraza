package cat.copernic.EasyTraza.model;

/**
 * @author bharr
 */
import jakarta.persistence.*;

/**
 * Entitat que representa un usuari (operari) del sistema EasyTraza. Un usuari
 * pot crear línies de producció, identificar-se i autenticar-se. Disposa de
 * NIF, dades administratives, credencials i control d'accés.
 */
@Entity
@Table(name = "usuaris")
public class Usuari {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * NIF únic de l'usuari (8 dígits + 1 lletra).
     */
    @Column(nullable = false, unique = true)
    private String nif;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String cognoms;

    /**
     * Correu electrònic únic, usat per al login (RF25).
     */
    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Contrasenya emmagatzemada amb hash BCrypt (RN63).
     */
    @Column(nullable = false)
    private String contrasenya;

    @Column
    private String adreca;

    @Column
    private String telefon;

    /**
     * URL o ruta de la foto/avatar de l'usuari. Camp opcional.
     */
    @Column
    private String avatar;

    /**
     * Indica si l'usuari té rol d'administrador.
     */
    @Column(nullable = false)
    private boolean esAdmin;

    /**
     * Controla si l'usuari pot autenticar-se amb contrasenya (RF25). Si és
     * false, l'usuari només pot identificar-se sense contrasenya (RF29).
     */
    @Column(nullable = false)
    private boolean autenticacioActiva;

    public Usuari() {
        this.esAdmin = false;
        this.autenticacioActiva = true;
    }

    public Usuari(Long id, String nif, String nom, String cognoms, String email,
            String contrasenya, String adreca, String telefon, String avatar,
            boolean esAdmin, boolean autenticacioActiva) {
        this.id = id;
        this.nif = nif;
        this.nom = nom;
        this.cognoms = cognoms;
        this.email = email;
        this.contrasenya = contrasenya;
        this.adreca = adreca;
        this.telefon = telefon;
        this.avatar = avatar;
        this.esAdmin = esAdmin;
        this.autenticacioActiva = autenticacioActiva;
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
}
