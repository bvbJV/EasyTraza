package cat.copernic.EasyTraza.service;

/**
 * @author bharr
 */

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servei d'OCR basat en Google Gemini (AI Studio).
 * Envia una imatge d'un albarà de proveïdor a l'API de Gemini i retorna
 * les dades estructurades extretes (proveïdor, data, lots i quantitats).
 */
@Service
public class OcrService {

    private static final Logger log = LoggerFactory.getLogger(OcrService.class);

    private static final String GEMINI_URL =
    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent?key=";

    private static final String PROMPT = """
            Analitza aquesta imatge d'un albarà de proveïdor i extreu la informació.
            Retorna ÚNICAMENT un objecte JSON vàlid (sense markdown, sense ```json) amb exactament aquesta estructura:
            {
              "dataRecepcio": "YYYY-MM-DD",
              "nomProveidor": "nom del proveïdor o null si no es veu",
              "cifProveidor": "CIF del proveïdor (format A12345678) o null si no es veu",
              "linies": [
                {
                  "idLot": "identificador del lot",
                  "nomMateriaPrimera": "nom de la matèria primera",
                  "quantitat": 0.0,
                  "unitats": "kg"
                }
              ]
            }
            Si no pots identificar un camp, deixa'l null. La data ha d'estar en format ISO 8601.
            El CIF és el codi fiscal del proveïdor que apareix normalment al capçal del document.
            """;

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate;

    /**
     * Constructor amb injecció del {@link RestTemplate}.
     * @param restTemplate client HTTP per a les crides a l'API de Gemini
     */
    public OcrService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Analitza la imatge d'un albarà i retorna les dades extretes com a String JSON.
     * El JSON retornat segueix l'estructura descrita al prompt intern.
     *
     * @param imatge la imatge de l'albarà a analitzar
     * @return String amb el JSON de les dades extretes
     * @throws IllegalStateException si la clau de l'API no està configurada
     * @throws RuntimeException      si l'API de Gemini retorna un error
     */
    public String analitzarAlbara(MultipartFile imatge) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "La clau de l'API de Gemini no està configurada (gemini.api.key).");
        }

        try {
            String base64 = Base64.getEncoder().encodeToString(imatge.getBytes());
            String mediaType = imatge.getContentType() != null ? imatge.getContentType() : "image/jpeg";

            // Construeix el cos de la petició Gemini
            Map<String, Object> imagePart = new HashMap<>();
            Map<String, Object> inlineData = new HashMap<>();
            inlineData.put("mime_type", mediaType);
            inlineData.put("data", base64);
            imagePart.put("inline_data", inlineData);

            Map<String, Object> textPart = new HashMap<>();
            textPart.put("text", PROMPT);

            Map<String, Object> content = new HashMap<>();
            content.put("parts", List.of(imagePart, textPart));

            Map<String, Object> body = new HashMap<>();
            body.put("contents", List.of(content));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    GEMINI_URL + apiKey, entity, Map.class);

            if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
                throw new RuntimeException("Error a la resposta de Gemini: " + response.getStatusCode());
            }

            // Extreu el text de la resposta
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> candidates =
                    (List<Map<String, Object>>) response.getBody().get("candidates");
            @SuppressWarnings("unchecked")
            Map<String, Object> contentResp = (Map<String, Object>) candidates.get(0).get("content");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> parts = (List<Map<String, Object>>) contentResp.get("parts");
            String text = (String) parts.get(0).get("text");

            log.info("OCR Gemini completat correctament");
            return text.trim();

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error durant l'OCR amb Gemini: {}", e.getMessage(), e);
            throw new RuntimeException("No s'ha pogut analitzar la imatge: " + e.getMessage(), e);
        }
    }
}