package cat.copernic.EasyTraza.validation;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.LiniaAlbaraProveidorDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MateriaPrimeraOmplertaValidator 
        implements ConstraintValidator<MateriaPrimeraOmplerta, LiniaAlbaraProveidorDTO> {

    @Override
    public boolean isValid(LiniaAlbaraProveidorDTO dto, ConstraintValidatorContext context) {
        if (dto == null) return true;

        boolean teId  = dto.getMateriaPrimeraId() != null;
        boolean teNom = dto.getNomMateriaPrimeraNova() != null 
                     && !dto.getNomMateriaPrimeraNova().isBlank();

        if (teId || teNom) return true;

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("La matèria primera és obligatòria")
               .addPropertyNode("materiaPrimeraId")
               .addConstraintViolation();
        return false;
    }
}
