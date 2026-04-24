package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO per transferir les dades d'un albarà de proveïdor entre capes.
 * Conté la capçalera (data, proveïdor) i les línies de lot rebudes.
 */
public class AlbaraProveidorDTO {

    private Long id;

    /** Data de recepció de l'albarà. */
    @NotNull(message = "La data de recepció és obligatòria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataRecepcio;

    /** Identificador del proveïdor associat. */
    @NotNull(message = "El proveïdor és obligatori")
    private Long proveidorId;

    /** Nom del proveïdor (sols per a la vista). */
    private String proveidorNom;

    /**
     * Línies de l'albarà. Cal que hi hagi almenys una línia per desar l'albarà.
     */
    @NotEmpty(message = "Cal afegir almenys una línia a l'albarà")
    @Valid
    private List<LiniaAlbaraProveidorDTO> linies = new ArrayList<>();

    public AlbaraProveidorDTO() {
        // Inicialitza amb una línia buida per facilitar el binding del formulari
        this.linies.add(new LiniaAlbaraProveidorDTO());
    }

    public AlbaraProveidorDTO(Long id, LocalDate dataRecepcio, Long proveidorId, String proveidorNom) {
        this.id = id;
        this.dataRecepcio = dataRecepcio;
        this.proveidorId = proveidorId;
        this.proveidorNom = proveidorNom;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDataRecepcio() { return dataRecepcio; }
    public void setDataRecepcio(LocalDate dataRecepcio) { this.dataRecepcio = dataRecepcio; }

    public Long getProveidorId() { return proveidorId; }
    public void setProveidorId(Long proveidorId) { this.proveidorId = proveidorId; }

    public String getProveidorNom() { return proveidorNom; }
    public void setProveidorNom(String proveidorNom) { this.proveidorNom = proveidorNom; }

    public List<LiniaAlbaraProveidorDTO> getLinies() { return linies; }
    public void setLinies(List<LiniaAlbaraProveidorDTO> linies) { this.linies = linies; }
}