package cat.copernic.EasyTraza.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author bharr
 */
// CIFValidator.java
public class CIFValidator implements ConstraintValidator<ValidCIF, String> {

    // Letra de control para el dígito final (si es letra)
    private static final String LETRAS_CONTROL = "JABCDEFGHI";
    private static final Pattern CIF_PATTERN = 
        Pattern.compile("^([ABCDEFGHJKLMNPQRSUVW])(\\d{7})([0-9A-J])$");

    @Override
    public boolean isValid(String cif, ConstraintValidatorContext context) {
        if (cif == null || cif.isBlank()) return true;

        String cifUpper = cif.toUpperCase();
        Matcher m = CIF_PATTERN.matcher(cifUpper);
        if (!m.matches()) return false;

        String digits = m.group(2);
        char control = m.group(3).charAt(0);

        int sumaPares = 0;
        for (int i = 1; i < 7; i += 2) {          // posiciones pares (índice 1,3,5)
            sumaPares += digits.charAt(i) - '0';
        }

        int sumaImpares = 0;
        for (int i = 0; i < 7; i += 2) {          // posiciones impares (índice 0,2,4,6)
            int doble = (digits.charAt(i) - '0') * 2;
            sumaImpares += (doble > 9) ? doble - 9 : doble;
        }

        int total = sumaPares + sumaImpares;
        int digitoControl = (10 - (total % 10)) % 10;

        // Letras K, P, Q, S → control siempre letra
        // Letras A, B, E, H → control siempre número
        // El resto → puede ser ambos
        char letra = m.group(1).charAt(0);
        if ("KPQSabcdefghi".indexOf(letra) >= 0 || "KPQS".indexOf(letra) >= 0) {
            return control == LETRAS_CONTROL.charAt(digitoControl);
        } else if ("ABEH".indexOf(letra) >= 0) {
            return control == (char)('0' + digitoControl);
        } else {
            return control == (char)('0' + digitoControl) 
                || control == LETRAS_CONTROL.charAt(digitoControl);
        }
    }
}
