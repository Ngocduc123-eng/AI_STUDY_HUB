package com.devteria.ai_study_hub.Respository;
import com.devteria.ai_study_hub.Dto.request.AccountCreateRequest;
import com.devteria.ai_study_hub.Models.Account;
import com.devteria.ai_study_hub.Models.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface AccountRespository extends JpaRepository<Account, Long> {
    Boolean existsAccountsByUserName(String userName);
    Boolean existsAccountsByEmail(String email);
    Optional<Account> findAccountByUserName(String userName);
    Optional<Account> findAccountByEmail(String email);
}
