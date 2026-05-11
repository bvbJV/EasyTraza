package cat.copernic.EasyTraza.model;
 
/**
 * @author bharr
 */
 
import jakarta.persistence.*;
 
/**
 * Entitat que representa un proveïdor del sistema EasyTraza.
 * Un proveïdor és l'empresa o persona que subministra matèries primeres.
 * Disposa de registre sanitari, CIF, nom i adreça.
 */
@Entity
@Table(name = "proveidors")
public class Proveidor { 
 
    @Id
    @Column(nullable = false)
    private String cif;
 
    @Column(nullable = false)
    private String nom;
 
    @Column
    private String adreca;
 
    @Column(name = "registre_sanitari")
    private String registreSanitari;
 
    public Proveidor() {
    }
 
    public Proveidor(String cif, String nom, String adreca, String registreSanitari) {
        this.cif = cif;
        this.nom = nom;
        this.adreca = adreca;
        this.registreSanitari = registreSanitari;
    }
 
    public String getCif() {
        return cif;
    }
 
    public void setCif(String cif) {
        this.cif = cif;
    }
 
    public String getNom() {
        return nom;
    }
 
    public void setNom(String nom) {
        this.nom = nom;
    }
 
    public String getAdreca() {
        return adreca;
    }
 
    public void setAdreca(String adreca) {
        this.adreca = adreca;
    }
 
    public String getRegistreSanitari() {
        return registreSanitari;
    }
 
    public void setRegistreSanitari(String registreSanitari) {
        this.registreSanitari = registreSanitari;
    }
}