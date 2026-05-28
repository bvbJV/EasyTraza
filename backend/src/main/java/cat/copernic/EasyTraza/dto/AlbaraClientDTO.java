package cat.copernic.EasyTraza.dto;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.enums.EstatAlbaraClient;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * DTO per transferir les dades d'un albarà de client entre capes.
 * Conté la capçalera (data, client, estat) i les línies de producció.
 */
public class AlbaraClientDTO {

    private Long id;

    /** Data i hora del lliurament. Obligatòria. */
    @NotNull(message = "{validation.albaraclient.datahora.null}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime dataHora;

    /** NIF del client destinatari. Obligatori. */
    @NotNull(message = "{validation.albaraclient.client.null}")
    private String clientNif;

    /** Nom complet del client (sols per a la vista). */
    private String clientNom;

    /** Estat de l'albarà. PENDENT per defecte en creació. */
    private EstatAlbaraClient estat;

    /**
     * Línies de producció. Cal almenys una per desar l'albarà.
     */
    @NotEmpty(message = "{validation.albaraclient.linies.empty}")
    @Valid
    private List<LiniaAlbaraClientDTO> linies = new ArrayList<>();

    /** Constructor per defecte: estat inicial PENDENT, una línia buida. */
    public AlbaraClientDTO() {
        this.estat = EstatAlbaraClient.PENDENT;
        this.linies.add(new LiniaAlbaraClientDTO());
    }

    /**
     * Constructor per a la capa de servei (sense línies; s'afegeixen via setter).
     *
     * @param id        identificador
     * @param dataHora  data i hora
     * @param clientNif NIF del client
     * @param clientNom nom del client
     * @param estat     estat de l'albarà
     */
    public AlbaraClientDTO(Long id, LocalDateTime dataHora,
                            String clientNif, String clientNom,
                            EstatAlbaraClient estat) {
        this.id        = id;
        this.dataHora  = dataHora;
        this.clientNif = clientNif;
        this.clientNom = clientNom;
        this.estat     = estat;
    }

    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }
    public LocalDateTime getDataHora()           { return dataHora; }
    public void setDataHora(LocalDateTime d)     { this.dataHora = d; }
    public String getClientNif()                 { return clientNif; }
    public void setClientNif(String nif)         { this.clientNif = nif; }
    public String getClientNom()                 { return clientNom; }
    public void setClientNom(String nom)         { this.clientNom = nom; }
    public EstatAlbaraClient getEstat()          { return estat; }
    public void setEstat(EstatAlbaraClient e)    { this.estat = e; }
    public List<LiniaAlbaraClientDTO> getLinies(){ return linies; }
    public void setLinies(List<LiniaAlbaraClientDTO> l) { this.linies = l; }
}
