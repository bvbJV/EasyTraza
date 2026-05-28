package cat.copernic.EasyTraza.validation;

/**
 *
 * @author bharr
 */
// ValidNIFoCIF.java

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NIFoCIFValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidNIFoCIF {
    String message() default "{validation.nifocif.invalid}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}