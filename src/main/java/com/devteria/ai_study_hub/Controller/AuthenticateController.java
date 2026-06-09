package com.devteria.ai_study_hub.Controller;

import com.devteria.ai_study_hub.Dto.request.ApiResponse;
import com.devteria.ai_study_hub.Dto.request.AuthenticateRequest;
import com.devteria.ai_study_hub.Dto.request.IntroSpecRequest;
import com.devteria.ai_study_hub.Dto.request.LogoutRequest;
import com.devteria.ai_study_hub.Dto.response.AuthenticateResponse;
import com.devteria.ai_study_hub.Dto.response.IntroSpecResponse;
import com.devteria.ai_study_hub.Service.AuthenticateService;
import com.nimbusds.jose.JOSEException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/authen")
public class AuthenticateController {

    @Autowired
    AuthenticateService authenticateService;

    @PostMapping
    ApiResponse<AuthenticateResponse> authenticate (@RequestBody AuthenticateRequest request){
        var result = authenticateService.authenticate(request);
        return ApiResponse.<AuthenticateResponse>builder()
                .result(result)
                .build();
    }
    @PostMapping("/introspec")
    ApiResponse<IntroSpecResponse> introSpec (@RequestBody IntroSpecRequest request) throws ParseException, JOSEException {
        var result = authenticateService.introSpec(request);
        return ApiResponse.<IntroSpecResponse>builder()
                .result(result)
                .build();
    }
    @PostMapping("/logout")
    ApiResponse<Void> logout(@RequestBody LogoutRequest request) throws ParseException, JOSEException {
        authenticateService.logout(request);
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Logout Successfully!!!")
                .result(null)
                .build();
    }
}
