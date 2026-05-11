package cat.copernic.EasyTraza.dto;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.enums.EstatLot;
import java.time.LocalDate;

/**
 * DTO de transferència per a l'entitat Lot.
 * Inclou informació desnormalitzada del proveïdor i la matèria primera
 * per evitar crides addicionals des del client.
 */
public class LotDTO {

    private Long id;
    private String idLot;
    private EstatLot estat;
    private Long materiaPrimeraId;
    private String materiaPrimeraNom;
    private String proveidorId;
    private String proveidorNom;
    private LocalDate dataRecepcio;
    private LocalDate dataObertura;
    private LocalDate dataAcabament;

    /** Constructor per defecte. */
    public LotDTO() {}

    /**
     * Constructor complet.
     *
     * @param id               identificador del lot
     * @param idLot            codi de lot de l'embalatge
     * @param estat            estat actual
     * @param materiaPrimeraId id de la matèria primera
     * @param materiaPrimeraNom nom de la matèria primera
     * @param proveidorId      id del proveïdor
     * @param proveidorNom     nom del proveïdor
     * @param dataRecepcio     data de recepció
     * @param dataObertura     data d'obertura (pot ser nul·la)
     * @param dataAcabament    data d'acabament (pot ser nul·la)
     */
    public LotDTO(Long id, String idLot, EstatLot estat,
                  Long materiaPrimeraId, String materiaPrimeraNom,
                  String proveidorId, String proveidorNom,
                  LocalDate dataRecepcio, LocalDate dataObertura, LocalDate dataAcabament) {
        this.id = id;
        this.idLot = idLot;
        this.estat = estat;
        this.materiaPrimeraId = materiaPrimeraId;
        this.materiaPrimeraNom = materiaPrimeraNom;
        this.proveidorId = proveidorId;
        this.proveidorNom = proveidorNom;
        this.dataRecepcio = dataRecepcio;
        this.dataObertura = dataObertura;
        this.dataAcabament = dataAcabament;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIdLot() { return idLot; }
    public void setIdLot(String idLot) { this.idLot = idLot; }

    public EstatLot getEstat() { return estat; }
    public void setEstat(EstatLot estat) { this.estat = estat; }

    public Long getMateriaPrimeraId() { return materiaPrimeraId; }
    public void setMateriaPrimeraId(Long materiaPrimeraId) { this.materiaPrimeraId = materiaPrimeraId; }

    public String getMateriaPrimeraNom() { return materiaPrimeraNom; }
    public void setMateriaPrimeraNom(String materiaPrimeraNom) { this.materiaPrimeraNom = materiaPrimeraNom; }

    public String getProveidorId() { return proveidorId; }
    public void setProveidorId(String proveidorId) { this.proveidorId = proveidorId; }

    public String getProveidorNom() { return proveidorNom; }
    public void setProveidorNom(String proveidorNom) { this.proveidorNom = proveidorNom; }

    public LocalDate getDataRecepcio() { return dataRecepcio; }
    public void setDataRecepcio(LocalDate dataRecepcio) { this.dataRecepcio = dataRecepcio; }

    public LocalDate getDataObertura() { return dataObertura; }
    public void setDataObertura(LocalDate dataObertura) { this.dataObertura = dataObertura; }

    public LocalDate getDataAcabament() { return dataAcabament; }
    public void setDataAcabament(LocalDate dataAcabament) { this.dataAcabament = dataAcabament; }
}
