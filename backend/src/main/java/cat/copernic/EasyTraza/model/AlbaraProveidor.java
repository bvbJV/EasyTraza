package cat.copernic.EasyTraza.model;

/**
 * @author bharr
 */

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entitat que representa un albarà de proveïdor del sistema EasyTraza.
 * Un albarà de proveïdor recull la recepció d'un o més lots de matèria primera
 * en un moment determinat, associat a un proveïdor concret.
 */
@Entity
@Table(name = "albarans_proveidor")
public class AlbaraProveidor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Data de recepció de l'albarà. */
    @Column(name = "data_recepcio", nullable = false)
    private LocalDate dataRecepcio;

    /** Proveïdor associat a aquest albarà. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveidor_id", nullable = false)
    private Proveidor proveidor;

    /**
     * Línies de l'albarà, cadascuna amb un lot identificat, la matèria primera
     * i la quantitat rebuda. En eliminar l'albarà, s'eliminen les seves línies.
     */
    @OneToMany(mappedBy = "albaraProveidor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LiniaAlbaraProveidor> linies = new ArrayList<>();
    
    @OneToMany(mappedBy = "albaraProveidor",
           cascade = CascadeType.ALL, orphanRemoval = true)
private List<DocumentAlbara> documents = new ArrayList<>();

    public AlbaraProveidor() {
    }

    public AlbaraProveidor(Long id, LocalDate dataRecepcio, Proveidor proveidor) {
        this.id = id;
        this.dataRecepcio = dataRecepcio;
        this.proveidor = proveidor;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDataRecepcio() { return dataRecepcio; }
    public void setDataRecepcio(LocalDate dataRecepcio) { this.dataRecepcio = dataRecepcio; }

    public Proveidor getProveidor() { return proveidor; }
    public void setProveidor(Proveidor proveidor) { this.proveidor = proveidor; }

    public List<LiniaAlbaraProveidor> getLinies() { return linies; }
    public void setLinies(List<LiniaAlbaraProveidor> linies) { this.linies = linies; }
    
    public List<DocumentAlbara> getDocuments() { return documents; }
public void setDocuments(List<DocumentAlbara> documents) { this.documents = documents; }
}