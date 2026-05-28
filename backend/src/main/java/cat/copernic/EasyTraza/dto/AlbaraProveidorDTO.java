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

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * DTO per transferir les dades d'un albarà de proveïdor entre capes. Conté la
 * capçalera (data, proveïdor) i els lots rebuts.
 */
public class AlbaraProveidorDTO {

    private Long id;

    /**
     * Data de recepció de l'albarà.
     */
    @NotNull(message = "{validation.albaraproveidor.datarecepcio.null}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataRecepcio;

    /**
     * Identificador del proveïdor associat.
     */
    @NotNull(message = "{validation.albaraproveidor.proveidor.null}")
    private String proveidorId;

    /**
     * Nom del proveïdor (sols per a la vista).
     */
    private String proveidorNom;

    /**
     * Lots de l'albarà. Cal que hi hagi almenys un lot per desar l'albarà.
     */
    @NotEmpty(message = "{validation.albaraproveidor.lots.empty}")
    @Valid
    private List<LiniaAlbaraProveidorDTO> lots = new ArrayList<>();

    private boolean teLotsActius;

    public AlbaraProveidorDTO() {
        // Inicialitza amb un lot buit per facilitar el binding del formulari
        this.lots.add(new LiniaAlbaraProveidorDTO());
    }

    public AlbaraProveidorDTO(Long id, LocalDate dataRecepcio, String proveidorId, String proveidorNom) {
        this.id = id;
        this.dataRecepcio = dataRecepcio;
        this.proveidorId = proveidorId;
        this.proveidorNom = proveidorNom;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDataRecepcio() {
        return dataRecepcio;
    }

    public void setDataRecepcio(LocalDate dataRecepcio) {
        this.dataRecepcio = dataRecepcio;
    }

    public String getProveidorId() {
        return proveidorId;
    }

    public void setProveidorId(String proveidorId) {
        this.proveidorId = proveidorId;
    }

    public String getProveidorNom() {
        return proveidorNom;
    }

    public void setProveidorNom(String proveidorNom) {
        this.proveidorNom = proveidorNom;
    }

    public List<LiniaAlbaraProveidorDTO> getLots() {
        return lots;
    }

    public void setLots(List<LiniaAlbaraProveidorDTO> lots) {
        this.lots = lots;
    }
    
    public boolean isTeLotsActius()               { return teLotsActius; }
    public void setTeLotsActius(boolean v)        { this.teLotsActius = v; }

}
