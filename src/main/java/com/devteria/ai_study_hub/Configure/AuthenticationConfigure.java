package com.devteria.ai_study_hub.Configure;

import com.devteria.ai_study_hub.Exception.AppException;
import com.devteria.ai_study_hub.Exception.ErrorCode;
import com.devteria.ai_study_hub.Models.Account;
import com.devteria.ai_study_hub.Models.Role;
import com.devteria.ai_study_hub.Respository.AccountRespository;
import com.devteria.ai_study_hub.Respository.RoleRespository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;

@Configuration
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthenticationConfigure {
    RoleRespository roleRespository;
    AccountRespository accountRespository;


    @Bean
    ApplicationRunner applicationRunner (){
        return args -> {

            if(accountRespository.findAccountByUserName("Admin").isEmpty()){

                HashSet<Role> roles = new HashSet<>();
                Role adminRole = roleRespository.findRoleByRoleId("ADMIN");
                if(adminRole == null){
                    throw new AppException(ErrorCode.NOT_FOUND);
                }
                roles.add(adminRole);

                PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);


                Account account = Account.builder()
                        .userName("Admin")
                        .passwordHash(passwordEncoder.encode("12345"))
                        .fullName("Tran Ngoc Duc")
                        .dob(LocalDate.of(2004, 12, 10))
                        .gender("MALE")
                        .email("tnducc7ntmkhai@gmail.com")
                        .avatarUrl(null)
                        .bio("AI STUDY HUB DEVELOPERS")
                        .createdAt(LocalDateTime.now())
                        .accountStatus("ACTIVE")
                        .roles(roles)
                        .build();

                accountRespository.save(account);
                log.warn("admin human has been created with default password: admin,please change it ");

            }

        };
    }

}
