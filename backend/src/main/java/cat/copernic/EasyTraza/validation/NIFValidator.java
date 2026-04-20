package cat.copernic.EasyTraza.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author bharr
 */
// NIFValidator.java
public class NIFValidator implements ConstraintValidator<ValidNIF, String> {

    private static final String LETRAS = "TRWAGMYFPDXBNJZSQVHLCKE";
    private static final Pattern NIF_PATTERN = Pattern.compile("^(\\d{8})([A-Z])$");

    @Override
    public boolean isValid(String nif, ConstraintValidatorContext context) {
        if (nif == null || nif.isBlank()) return true; // @NotBlank lo gestiona otra anotación

        String nifUpper = nif.toUpperCase();
        Matcher m = NIF_PATTERN.matcher(nifUpper);
        if (!m.matches()) return false;

        int numero = Integer.parseInt(m.group(1));
        char letraEsperada = LETRAS.charAt(numero % 23);
        char letraIntroducida = m.group(2).charAt(0);

        return letraIntroducida == letraEsperada;
    }
}
