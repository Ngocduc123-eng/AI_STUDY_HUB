package com.devteria.ai_study_hub.Dto.request;

import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ResetPasswordRequest {
     String email;
     String otp;
     @Size(min = 5 , message = "PASSWORD_INVALIDATION")
     String newPassword;
     @Size(min = 5 , message = "PASSWORD_INVALIDATION")
     String confirmPassword;
}
