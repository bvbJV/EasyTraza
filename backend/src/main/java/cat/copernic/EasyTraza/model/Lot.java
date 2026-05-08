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
 */
@Entity
@Table(name = "lots")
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
     * Data en què es va recepcionar el lot (extreta de l'albarà de proveïdor).
     */
    @Column(name = "data_recepcio", nullable = false)
    private LocalDate dataRecepcio;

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

    // Camp nou (afegir als existents)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "albara_proveidor_id", nullable = false)
    private AlbaraProveidor albaraProveidor;

    /**
     * Constructor per defecte requerit per JPA.
     */
    public Lot() {
    }

    /**
     * Constructor complet.
     *
     * @param id identificador generat per la BD
     * @param idLot codi del lot de l'embalatge
     * @param estat estat inicial del lot
     * @param materiaPrimera matèria primera associada
     * @param proveidor proveïdor d'origen
     * @param dataRecepcio data de recepció de l'albarà
     * @param dataObertura data d'inici (pot ser nul·la)
     * @param dataAcabament data de finalització (pot ser nul·la)
     * @param albaraProveidor
     */
    public Lot(Long id, String idLot, EstatLot estat, MateriaPrimera materiaPrimera,
            Proveidor proveidor, LocalDate dataRecepcio,
            LocalDate dataObertura, LocalDate dataAcabament,
            AlbaraProveidor albaraProveidor) {
        this.id = id;
        this.idLot = idLot;
        this.estat = estat;
        this.materiaPrimera = materiaPrimera;
        this.proveidor = proveidor;
        this.dataRecepcio = dataRecepcio;
        this.dataObertura = dataObertura;
        this.dataAcabament = dataAcabament;
        this.albaraProveidor = albaraProveidor;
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

    public void setMateriaPrimera(MateriaPrimera materiaPrimera) {
        this.materiaPrimera = materiaPrimera;
    }

    public Proveidor getProveidor() {
        return proveidor;
    }

    public void setProveidor(Proveidor proveidor) {
        this.proveidor = proveidor;
    }

    public LocalDate getDataRecepcio() {
        return dataRecepcio;
    }

    public void setDataRecepcio(LocalDate dataRecepcio) {
        this.dataRecepcio = dataRecepcio;
    }

    public LocalDate getDataObertura() {
        return dataObertura;
    }

    public void setDataObertura(LocalDate dataObertura) {
        this.dataObertura = dataObertura;
    }

    public LocalDate getDataAcabament() {
        return dataAcabament;
    }

    public void setDataAcabament(LocalDate dataAcabament) {
        this.dataAcabament = dataAcabament;
    }

    public AlbaraProveidor getAlbaraProveidor() {
        return albaraProveidor;
    }

    public void setAlbaraProveidor(AlbaraProveidor albaraProveidor) {
        this.albaraProveidor = albaraProveidor;
    }
}
