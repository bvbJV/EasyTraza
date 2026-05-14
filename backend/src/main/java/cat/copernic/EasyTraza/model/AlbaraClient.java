package cat.copernic.EasyTraza.model;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.enums.EstatAlbaraClient;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

/**
 * Entitat que representa un albarà de client del sistema EasyTraza.
 * Recull el lliurament d'un o més productes a un client en un moment determinat.
 * Un albarà en estat {@link EstatAlbaraClient#LLIURAT} no pot ser modificat
 * ni eliminat.
 */
@Entity
@Table(name = "albarans_client")
public class AlbaraClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Data i hora del lliurament. */
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    /** Client al qual es lliura el producte. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_nif", nullable = false)
    private Client client;

    /** Estat actual de l'albarà. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstatAlbaraClient estat;

    /**
     * Línies de producció de l'albarà.
     * En eliminar l'albarà, s'eliminen les seves línies (orphanRemoval).
     */
    @OneToMany(mappedBy = "albaraClient",
               cascade = CascadeType.ALL,
               orphanRemoval = true)
    private List<LiniaAlbaraClient> linies = new ArrayList<>();
    
    /**
 * Lots oberts en el moment del lliurament d'aquest albarà.
 * Aquesta relació és la base de la traçabilitat (RF20).
 * S'omple automàticament quan l'albarà passa a estat LLIURAT.
 */
@ManyToMany
@JoinTable(
    name = "albara_client_lots",
    joinColumns = @JoinColumn(name = "albara_client_id"),
    inverseJoinColumns = @JoinColumn(name = "lot_id")
)
private Set<Lot> lots = new HashSet<>();

    /** Constructor per defecte requerit per JPA. */
    public AlbaraClient() {
    }

    /**
     * Constructor complet.
     *
     * @param id       identificador generat per la BD
     * @param dataHora data i hora del lliurament
     * @param client   client destinatari
     * @param estat    estat inicial de l'albarà
     */
    public AlbaraClient(Long id, LocalDateTime dataHora, Client client,
                        EstatAlbaraClient estat) {
        this.id      = id;
        this.dataHora = dataHora;
        this.client  = client;
        this.estat   = estat;
    }

    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }
    public LocalDateTime getDataHora()            { return dataHora; }
    public void setDataHora(LocalDateTime d)      { this.dataHora = d; }
    public Client getClient()                     { return client; }
    public void setClient(Client c)               { this.client = c; }
    public EstatAlbaraClient getEstat()           { return estat; }
    public void setEstat(EstatAlbaraClient e)     { this.estat = e; }
    public List<LiniaAlbaraClient> getLinies()    { return linies; }
    public void setLinies(List<LiniaAlbaraClient> l) { this.linies = l; }
    public Set<Lot> getLots() { return lots; }
public void setLots(Set<Lot> lots) { this.lots = lots; }
}
