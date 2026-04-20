package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */

import cat.copernic.EasyTraza.validation.ValidCIF;
import cat.copernic.EasyTraza.validation.ValidNIFoCIF;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO per transferir dades de proveïdor entre capes.
 * Evita exposar directament l'entitat del model a la capa de presentació.
 * Inclou validacions per garantir la integritat de les dades.
 */
public class ProveidorDTO {

    private Long id;

    /** CIF del proveïdor. Ha de començar per lletra i tenir exactament 9 caràcters. És únic. */
    @NotBlank(message = "El CIF és obligatori")
    @ValidNIFoCIF(message = "CIF o NIF no vàlid")  // cuando lo necesites
    private String cif;

    /** Nom del proveïdor. No pot estar buit ni superar 150 caràcters. */
    @NotBlank(message = "El nom és obligatori")
    @Size(max = 150, message = "El nom no pot superar els 150 caràcters")
    private String nom;

    /** Adreça del proveïdor. Obligatòria. */
    @NotBlank(message = "L'adreça és obligatòria")
    @Size(max = 300, message = "L'adreça no pot superar els 300 caràcters")
    private String adreca;

    /** Registre sanitari del proveïdor. Obligatori. */
    @NotBlank(message = "El registre sanitari és obligatori")
    @Size(max = 100, message = "El registre sanitari no pot superar els 100 caràcters")
    private String registreSanitari;

    public ProveidorDTO() {
    }

    public ProveidorDTO(Long id, String cif, String nom, String adreca, String registreSanitari) {
        this.id = id;
        this.cif = cif;
        this.nom = nom;
        this.adreca = adreca;
        this.registreSanitari = registreSanitari;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCif() { return cif; }
    public void setCif(String cif) { this.cif = cif; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getAdreca() { return adreca; }
    public void setAdreca(String adreca) { this.adreca = adreca; }

    public String getRegistreSanitari() { return registreSanitari; }
    public void setRegistreSanitari(String registreSanitari) { this.registreSanitari = registreSanitari; }
}