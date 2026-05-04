package cat.copernic.EasyTraza.dto;

/**
 * @author bharr
 */
import cat.copernic.EasyTraza.validation.ProveidorOmplert;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO per transferir les dades d'un albarà de proveïdor entre capes. Conté la
 * capçalera (data, proveïdor) i els lots rebuts.
 */
@ProveidorOmplert
public class AlbaraProveidorDTO {

    private Long id;

    /**
     * Data de recepció de l'albarà.
     */
    @NotNull(message = "La data de recepció és obligatòria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataRecepcio;

    /**
     * Identificador del proveïdor associat.
     */
    private Long proveidorId;

    /**
     * Nom del proveïdor (sols per a la vista).
     */
    private String proveidorNom;

    /**
     * Nom del proveïdor nou (quan no existeix a la BD, per crear-lo al desar).
     */
    private String nomProveidorNou;

    /**
     * CIF del proveïdor nou (quan no existeix a la BD, per crear-lo al desar).
     */
    private String cifProveidorNou;

    /**
     * Lots de l'albarà. Cal que hi hagi almenys un lot per desar l'albarà.
     */
    @NotEmpty(message = "Cal afegir almenys un lot a l'albarà")
    @Valid
    private List<LiniaAlbaraProveidorDTO> lots = new ArrayList<>();

    public AlbaraProveidorDTO() {
        // Inicialitza amb un lot buit per facilitar el binding del formulari
        this.lots.add(new LiniaAlbaraProveidorDTO());
    }

    public AlbaraProveidorDTO(Long id, LocalDate dataRecepcio, Long proveidorId, String proveidorNom) {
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

    public Long getProveidorId() {
        return proveidorId;
    }

    public void setProveidorId(Long proveidorId) {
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

    public String getNomProveidorNou() {
        return nomProveidorNou;
    }

    public void setNomProveidorNou(String nomProveidorNou) {
        this.nomProveidorNou = nomProveidorNou;
    }

    public String getCifProveidorNou() {
        return cifProveidorNou;
    }

    public void setCifProveidorNou(String cifProveidorNou) {
        this.cifProveidorNou = cifProveidorNou;
    }
}
