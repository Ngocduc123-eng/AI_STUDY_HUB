package com.devteria.ai_study_hub.Service;

import com.devteria.ai_study_hub.Dto.request.ForgetPasswordRequest;
import com.devteria.ai_study_hub.Dto.request.ResetPasswordRequest;
import com.devteria.ai_study_hub.Exception.AppException;
import com.devteria.ai_study_hub.Exception.ErrorCode;
import com.devteria.ai_study_hub.Models.OtpVerification;
import com.devteria.ai_study_hub.Respository.AccountRespository;
import com.devteria.ai_study_hub.Respository.OtpVerificationRespository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OtpService {
    OtpVerificationRespository otpVerificationRespository;
    AccountRespository accountRespository;
    EmailService emailService;

    //Chong spam
    Map<String, LocalDateTime> cooldown = new HashMap<>();

    //Kiem tra so lan user nhap sai
    Map<String, Integer> attempts = new HashMap<>();

    private String generarteOtp(){
        Random random = new Random();
        int otp = 100000 + (random.nextInt(900000));
        return String.valueOf(otp);
    }

    //Forget Password

    public void forgetPassword(ForgetPasswordRequest request){
        var account = accountRespository.findAccountByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.EMAIL_NOT_EXITS));

        if(cooldown.containsKey(request.getEmail())){
            if(cooldown.get(request.getEmail()).isAfter(LocalDateTime.now())){
                throw  new AppException(ErrorCode.TOO_MANY_REQUEST);
            }
        }

        cooldown.put(request.getEmail(), LocalDateTime.now().plusMinutes(1));

        String otp = generarteOtp();

        otpVerificationRespository.save(OtpVerification.builder()
                        .gmail(request.getEmail())
                        .otp(otp)
                        .expireTime(LocalDateTime.now().plus(1, ChronoUnit.MINUTES))
                        .build());

        emailService.sendGmail(
                request.getEmail(),
                "Reset Password OTP" ,
                "Your OTP is: " + otp + "(valid in 1 minute)"
        );
    }

    //Reset Password
    public void resetPassword(ResetPasswordRequest request){
        var otpData = otpVerificationRespository.findById(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_OTP));

        // 1. check expire
        if(otpData.getExpireTime().isBefore(LocalDateTime.now())){
            otpVerificationRespository.delete(otpData);
            throw new AppException(ErrorCode.INVALID_OTP);
        }

        // 2. init attempts
        int count = attempts.getOrDefault(request.getEmail(), 0);
        if(count >= 5){
            throw new AppException(ErrorCode.TOO_MANY_REQUEST);
        }

        // 3. check OTP
        if(!otpData.getOtp().equals(request.getOtp())){
            attempts.put(request.getEmail(), count + 1);
            throw new AppException(ErrorCode.INVALID_OTP);
        }

        // 4. check password confirm
        if(!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new AppException(ErrorCode.NEW_PASSWORD_INCORRECTLY);
        }

        // 5. update password
        var account = accountRespository.findAccountByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXITS));

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        account.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        accountRespository.save(account);

        otpVerificationRespository.delete(otpData);
        attempts.remove(request.getEmail());

    }
}
