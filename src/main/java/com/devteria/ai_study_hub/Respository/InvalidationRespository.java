package com.devteria.ai_study_hub.Respository;

import com.devteria.ai_study_hub.Models.InvalidatedtokenSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvalidationRespository extends JpaRepository<InvalidatedtokenSession, String> {
}
