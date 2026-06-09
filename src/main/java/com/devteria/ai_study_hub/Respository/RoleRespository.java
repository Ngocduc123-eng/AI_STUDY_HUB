package com.devteria.ai_study_hub.Respository;

import com.devteria.ai_study_hub.Models.Account;
import com.devteria.ai_study_hub.Models.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRespository extends JpaRepository<Role, String> {
    Role findRoleByRoleId(String roleId);
}
