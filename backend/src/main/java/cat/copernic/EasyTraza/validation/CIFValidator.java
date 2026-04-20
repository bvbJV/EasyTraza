package cat.copernic.EasyTraza.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author bharr
 */
public class CIFValidator implements ConstraintValidator<ValidCIF, String> {

    private static final String LETRAS_CONTROL = "JABCDEFGHI";
    private static final Pattern CIF_PATTERN =
        Pattern.compile("^([ABCDEFGHJKLMNPQRSUVW])(\\d{7})([0-9A-J])$");

    @Override
    public boolean isValid(String cif, ConstraintValidatorContext context) {
        if (cif == null || cif.isBlank()) return true;

        String cifUpper = cif.toUpperCase();
        Matcher m = CIF_PATTERN.matcher(cifUpper);

        if (!m.matches()) {
            if (context != null) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "Format de CIF incorrecte. Ha de ser: 1 lletra + 7 dígits + 1 dígit o lletra (p.ex. B1234567J)"
                ).addConstraintViolation();
            }
            return false;
        }

        String digits = m.group(2);
        char control = m.group(3).charAt(0);

        int sumaPares = 0;
        for (int i = 1; i < 7; i += 2) {
            sumaPares += digits.charAt(i) - '0';
        }

        int sumaImpares = 0;
        for (int i = 0; i < 7; i += 2) {
            int doble = (digits.charAt(i) - '0') * 2;
            sumaImpares += (doble > 9) ? doble - 9 : doble;
        }

        int total = sumaPares + sumaImpares;
        int digitoControl = (10 - (total % 10)) % 10;

        char letra = m.group(1).charAt(0);
        boolean controlValid;
        if ("KPQS".indexOf(letra) >= 0) {
            controlValid = control == LETRAS_CONTROL.charAt(digitoControl);
        } else if ("ABEH".indexOf(letra) >= 0) {
            controlValid = control == (char)('0' + digitoControl);
        } else {
            controlValid = control == (char)('0' + digitoControl)
                || control == LETRAS_CONTROL.charAt(digitoControl);
        }

        if (!controlValid) {
            if (context != null) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(
                    "El dígit de control del CIF no és correcte"
                ).addConstraintViolation();
            }
            return false;
        }

        return true;
    }
}