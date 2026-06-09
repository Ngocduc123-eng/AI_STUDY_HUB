package com.devteria.ai_study_hub.Validation;

import com.nimbusds.jose.Payload;

public @interface EmailContraints {
    String message() default "Your email no valid , please check your email again!!!";

    Class<?>[] groups() default { };

    Class<? extends Payload>[] payload() default { };

}
