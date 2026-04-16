package cat.copernic.EasyTraza.controller;

/**
 * @author bharr
 */

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Gestor global d'excepcions per a tots els controladors REST.
 * Captura les excepcions llançades pels serveis i retorna respostes HTTP
 * amb codis d'estat i missatges llegibles per l'usuari en català.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Gestiona el cas en que no es troba una entitat (404).
     * @param ex l'excepció llançada
     * @return resposta amb codi 404 i missatge descriptiu
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleEntityNotFound(EntityNotFoundException ex) {
        log.warn("Entitat no trobada: {}", ex.getMessage());
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Gestiona arguments il·legals, com ara duplicats de nom (400).
     * @param ex l'excepció llançada
     * @return resposta amb codi 400 i missatge descriptiu
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Argument no vàlid: {}", ex.getMessage());
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Gestiona errors de validació de camps (@Valid / @NotBlank, etc.) (400).
     * Agrupa tots els errors de camp en un sol missatge.
     * @param ex l'excepció de validació
     * @return resposta amb codi 400 i llista de camps invàlids
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.toList());

        log.warn("Errors de validació: {}", errors);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Dades no vàlides");
        body.put("missatge", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Gestiona qualsevol altra excepció no controlada (500).
     * @param ex l'excepció inesperada
     * @return resposta amb codi 500 i missatge genèric
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        log.error("Error inesperat: {}", ex.getMessage(), ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                "S'ha produït un error intern. Si us plau, contacteu amb l'administrador.");
    }

    /**
     * Construeix el cos de la resposta d'error estàndard.
     * @param status el codi HTTP
     * @param missatge el missatge d'error
     * @return el ResponseEntity formatat
     */
    private ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String missatge) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("missatge", missatge);
        return ResponseEntity.status(status).body(body);
    }
}
