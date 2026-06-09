package com.devteria.ai_study_hub.Respository;

import com.devteria.ai_study_hub.Models.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtpVerificationRespository extends JpaRepository<OtpVerification, String> {
}
