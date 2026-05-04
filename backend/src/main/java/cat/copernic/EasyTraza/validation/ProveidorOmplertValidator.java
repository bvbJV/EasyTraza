package cat.copernic.EasyTraza.validation;

/**
 *
 * @author bharr
 */

import cat.copernic.EasyTraza.dto.AlbaraProveidorDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ProveidorOmplertValidator 
        implements ConstraintValidator<ProveidorOmplert, AlbaraProveidorDTO> {

    @Override
    public boolean isValid(AlbaraProveidorDTO dto, ConstraintValidatorContext context) {
        if (dto == null) return true;

        boolean teId  = dto.getProveidorId() != null;
        boolean teNom = dto.getNomProveidorNou() != null 
                     && !dto.getNomProveidorNou().isBlank();

        if (teId || teNom) return true;

        // Associem l'error al camp proveidorId per a que Thymeleaf el mostri
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("El proveïdor és obligatori")
               .addPropertyNode("proveidorId")
               .addConstraintViolation();
        return false;
    }
}