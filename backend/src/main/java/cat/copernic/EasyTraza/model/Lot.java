package cat.copernic.EasyTraza.model;

/**
 *
 * @author bharr
 */
import cat.copernic.EasyTraza.enums.EstatLot;
import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Entitat que representa un lot de matèria primera. Un lot identifica una
 * recepció concreta de matèria primera provinent d'un proveïdor i permet la
 * traçabilitat des de l'origen fins al consumidor final. Pot trobar-se en tres
 * estats: EN_ESTOC, OBERT o ACABAT.
 *
 * <p>
 * La clau de negoci és la combinació
 * {@code (idLot, proveïdor, materiaPrimera)}: no pot existir dues vegades el
 * mateix lot del mateix proveïdor per a la mateixa matèria primera.</p>
 */
@Entity
@Table(name = "lots",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_lot_proveidor_mp",
                columnNames = {"id_lot", "proveidor_id", "materia_primera_id"}
        ))
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Identificador del lot tal com figura a l'embalatge del proveïdor.
     */
    @Column(name = "id_lot", nullable = false)
    private String idLot;

    /**
     * Estat actual del lot dins el seu cicle de vida.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstatLot estat;

    /**
     * Matèria primera associada a aquest lot.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "materia_primera_id", nullable = false)
    private MateriaPrimera materiaPrimera;

    /**
     * Proveïdor d'on prové aquest lot.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proveidor_id", nullable = false)
    private Proveidor proveidor;

    /**
     * Data de caducitat (extreta de l'albarà de proveïdor). Pot ser nul·la.
     */
    @Column(name = "data_caducitat")
    private LocalDate dataCaducitat;

    /**
     * Data en què es va iniciar el lot (passar a estat OBERT). Pot ser nul·la.
     */
    @Column(name = "data_obertura")
    private LocalDate dataObertura;

    /**
     * Data en què es va finalitzar el lot (passar a estat ACABAT). Pot ser
     * nul·la.
     */
    @Column(name = "data_acabament")
    private LocalDate dataAcabament;

    /**
     * Constructor per defecte requerit per JPA.
     */
    public Lot() {
    }

    /**
     * Constructor complet. Ja no inclou la referència a AlbaraProveidor: la
     * relació es gestiona a través de LiniaAlbaraProveidor.
     *
     * @param id identificador generat per la BD
     * @param idLot codi del lot de l'embalatge
     * @param estat estat inicial del lot
     * @param materiaPrimera matèria primera associada
     * @param proveidor proveïdor d'origen
     * @param dataCaducitat data de caducitat (pot ser nul·la)
     * @param dataObertura data d'inici (pot ser nul·la)
     * @param dataAcabament data de finalització (pot ser nul·la)
     */
    public Lot(Long id, String idLot, EstatLot estat,
            MateriaPrimera materiaPrimera, Proveidor proveidor,
            LocalDate dataCaducitat,
            LocalDate dataObertura, LocalDate dataAcabament) {
        this.id = id;
        this.idLot = idLot;
        this.estat = estat;
        this.materiaPrimera = materiaPrimera;
        this.proveidor = proveidor;
        this.dataCaducitat = dataCaducitat;
        this.dataObertura = dataObertura;
        this.dataAcabament = dataAcabament;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIdLot() {
        return idLot;
    }

    public void setIdLot(String idLot) {
        this.idLot = idLot;
    }

    public EstatLot getEstat() {
        return estat;
    }

    public void setEstat(EstatLot estat) {
        this.estat = estat;
    }

    public MateriaPrimera getMateriaPrimera() {
        return materiaPrimera;
    }

    public void setMateriaPrimera(MateriaPrimera m) {
        this.materiaPrimera = m;
    }

    public Proveidor getProveidor() {
        return proveidor;
    }

    public void setProveidor(Proveidor p) {
        this.proveidor = p;
    }

    public LocalDate getDataCaducitat() {
        return dataCaducitat;
    }

    public void setDataCaducitat(LocalDate d) {
        this.dataCaducitat = d;
    }

    public LocalDate getDataObertura() {
        return dataObertura;
    }

    public void setDataObertura(LocalDate d) {
        this.dataObertura = d;
    }

    public LocalDate getDataAcabament() {
        return dataAcabament;
    }

    public void setDataAcabament(LocalDate d) {
        this.dataAcabament = d;
    }
}
