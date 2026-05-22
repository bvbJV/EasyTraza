package cat.copernic.EasyTraza.model;

/**
 * @author bharr
 */
import jakarta.persistence.*;

/**
 * Entitat que representa un producte del sistema EasyTraza. Un producte és
 * quelcom que el negoci produeix o ven i que es lliura al client mitjançant un
 * albarà de client. D'un producte solament s'enregistra la seva descripció.
 */
@Entity
@Table(name = "productes")
public class Producte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Column(nullable = false)
    private String descripcio;

    public Producte() {
    }

    public Producte(Long id, String nom, String descripcio) {
        this.id = id;
        this.nom = nom;
        this.descripcio = descripcio;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescripcio() {
        return descripcio;
    }

    public void setDescripcio(String descripcio) {
        this.descripcio = descripcio;
    }
}
