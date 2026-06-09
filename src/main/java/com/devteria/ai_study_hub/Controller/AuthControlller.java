package com.devteria.ai_study_hub.Controller;

import com.devteria.ai_study_hub.Dto.request.ApiResponse;
import com.devteria.ai_study_hub.Dto.request.ForgetPasswordRequest;
import com.devteria.ai_study_hub.Dto.request.ResetPasswordRequest;
import com.devteria.ai_study_hub.Service.OtpService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthControlller {
    OtpService otpService;

    @PostMapping("/forgot-password")
    ApiResponse<Void> forgetPassword(@RequestBody ForgetPasswordRequest request){
        otpService.forgetPassword(request);
        return ApiResponse.<Void>builder()
                .message("OTP sent")
                .build();
    }

    @PostMapping("/reset-password")
    ApiResponse<Void> resetPassword(@RequestBody ResetPasswordRequest request){
        otpService.resetPassword(request);
        return ApiResponse.<Void>builder()
                .message("Password reset successful!!!!")
                .build();
    }
}
