package cat.copernic.EasyTraza.dto;

/**
 * @author [bharr]
 */
import cat.copernic.EasyTraza.validation.ValidNIFoCIF;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO per transferir dades de client entre capes. Evita exposar directament
 * l'entitat del model a la capa de presentació. Inclou validacions per garantir
 * la integritat de les dades.
 */
public class ClientDTO {

    /**
     * NIF del client. Actua com a identificador únic i clau primària.
     */
    @NotBlank(message = "El NIF és obligatori")
    @ValidNIFoCIF(message = "NIF no vàlid")
    private String nif;

    /**
     * Nom del client. Obligatori.
     */
    @NotBlank(message = "El nom és obligatori")
    @Size(max = 150, message = "El nom no pot superar els 150 caràcters")
    private String nom;

    /**
     * Cognoms del client. Obligatoris.
     */
    @NotBlank(message = "Els cognoms són obligatoris")
    @Size(max = 150, message = "Els cognoms no poden superar els 150 caràcters")
    private String cognoms;

    /**
     * Adreça postal del client. Opcional.
     */
    @Size(max = 300, message = "L'adreça no pot superar els 300 caràcters")
    private String adreca;

    /**
     * Telèfon de contacte. Opcional. Format numèric bàsic.
     */
    @Pattern(
            regexp = "^$|^[+]?\\d[\\d\\s\\-()]{5,18}$",
            message = "El telèfon no és vàlid. Ha de tenir entre 6 i 20 caràcters "
            + "i ha de començar per un dígit o per +. "
            + "Exemples: 612 345 678 · +34 93 123 45 67 · (93) 123-45-67"
    )
    @Size(max = 20, message = "El telèfon no pot superar els 20 caràcters")
    private String telefon;

    /**
     * Correu electrònic del client. Opcional però ha de ser vàlid si s'informa.
     */
    @Email(message = "El correu electrònic no té un format vàlid")
    @Size(max = 200, message = "El correu no pot superar els 200 caràcters")
    private String correuElectronic;

    /**
     * Registre sanitari (RGS) del client. Opcional.
     */
    @Size(max = 100, message = "El registre sanitari no pot superar els 100 caràcters")
    private String registreSanitari;

    /**
     * Observacions generals del client. Opcional.
     */
    @Size(max = 500, message = "Les observacions no poden superar els 500 caràcters")
    private String observacions;

    private boolean teAlbarans;

    public ClientDTO() {
    }

    public ClientDTO(String nif, String nom, String cognoms, String adreca,
            String telefon, String correuElectronic,
            String registreSanitari, String observacions) {
        this.nif = nif;
        this.nom = nom;
        this.cognoms = cognoms;
        this.adreca = adreca;
        this.telefon = telefon;
        this.correuElectronic = correuElectronic;
        this.registreSanitari = registreSanitari;
        this.observacions = observacions;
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

    public String getCorreuElectronic() {
        return correuElectronic;
    }

    public void setCorreuElectronic(String correuElectronic) {
        this.correuElectronic = correuElectronic;
    }

    public String getRegistreSanitari() {
        return registreSanitari;
    }

    public void setRegistreSanitari(String registreSanitari) {
        this.registreSanitari = registreSanitari;
    }

    public String getObservacions() {
        return observacions;
    }

    public void setObservacions(String observacions) {
        this.observacions = observacions;
    }

    public boolean isTeAlbarans() {
        return teAlbarans;
    }

    public void setTeAlbarans(boolean v) {
        this.teAlbarans = v;
    }
}
