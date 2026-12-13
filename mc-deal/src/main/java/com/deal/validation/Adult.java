package com.deal.validation;

import com.deal.validation.validator.AdultValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AdultValidator.class)
@Documented
public @interface Adult {
    String message() default "{Adult.invalid}";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };
}
