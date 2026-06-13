package com.devteria.ai_study_hub.Service;

import com.devteria.ai_study_hub.Dto.request.AccountCreateRequest;
import com.devteria.ai_study_hub.Dto.request.AccountUpdateRequest;
import com.devteria.ai_study_hub.Dto.request.ChangePasswordRequest;
import com.devteria.ai_study_hub.Dto.response.AccountResponse;
import com.devteria.ai_study_hub.Dto.response.ChangePasswordResponse;
import com.devteria.ai_study_hub.Exception.AppException;
import com.devteria.ai_study_hub.Exception.ErrorCode;
import com.devteria.ai_study_hub.Mapper.AccountMapper;
import com.devteria.ai_study_hub.Models.Account;
import com.devteria.ai_study_hub.Models.Role;
import com.devteria.ai_study_hub.Respository.AccountRespository;
import com.devteria.ai_study_hub.Respository.RoleRespository;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class AccountService {
    AccountRespository accountRespository;
    RoleRespository roleRespository;

    AccountMapper accountMapper;

    public AccountResponse createAccount(AccountCreateRequest request){
        try{
            if(accountRespository.existsAccountsByEmail(request.getEmail()))
                throw  new AppException((ErrorCode.EMAIL_EXITED));

            Account account = accountMapper.toAccount(request);

            PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
            account.setPasswordHash(passwordEncoder.encode(request.getPasswordHash()));

            HashSet<Role> roles = new HashSet<>();
            Role userRole = roleRespository.findById("USER")
                    .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

            roles.add(userRole);
            account.setRoles(roles);

            account.setCreatedAt(LocalDateTime.now());

            account.setAccountStatus("ACTIVE");

            account = accountRespository.save(account);

            return accountMapper.toAccountResponse(account);

        }catch (DataIntegrityViolationException exception){
            log.error("Database integrity violation during account creation", exception);
            throw new AppException(ErrorCode.USERNAME_EXITED);
        }
    }
    public AccountResponse updateAccount(AccountUpdateRequest request , Long id){
        Account account = accountRespository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXITS));

        accountMapper.toUpdateAccount(request, account);

        accountRespository.save(account);

        return accountMapper.toAccountResponse(account);
    }
    public void deleteAccount(Long id){
        Account account = accountRespository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ACCOUNT_NOT_EXITS));

        accountRespository.delete(account);
    }
    public List<Account> getAllAccount(){
        return accountRespository.findAll();
    }

    public ChangePasswordResponse changePassword(ChangePasswordRequest request){

        //kiem tra co dung nguoi dung ko do ben SecurityContextHollder giu
       var userName = SecurityContextHolder.getContext().getAuthentication().getName();

       Account account = accountRespository.findAccountByUserName(userName)
               .orElseThrow(() -> new AppException(ErrorCode.USERNAME_NOT_EXITED));

       PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

       //Kiem tra mk cu co dung voi mk cu trong he thong hay ko
       boolean isOldPasswordCorrect = passwordEncoder
               .matches(request.getOldPassword(), account.getPasswordHash());

       if(!isOldPasswordCorrect){
           throw new AppException(ErrorCode.PASSWORD_INCORRECTLY);
       }

       //kiem tra 1 lan nua la confirm lai mk moi
       if(!request.getNewPassword().equals(request.getConfirmNewPassword())){
           throw new AppException(ErrorCode.NEW_PASSWORD_INCORRECTLY);
       }

       //Ma hoa mk moi
       String newPasswordHash = passwordEncoder.encode(request.getNewPassword());

       account.setPasswordHash(newPasswordHash);

       accountRespository.save(account);

       return ChangePasswordResponse.builder()
               .changed(true)
               .build();
    }

    public AccountResponse createAccountByAdmin(AccountCreateRequest request){
        var account = accountMapper.toAccount(request);

        if(accountRespository.existsAccountsByUserName(request.getUserName())){
            throw new AppException(ErrorCode.USERNAME_EXITED);
        }

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        account.setPasswordHash(passwordEncoder.encode(request.getPasswordHash()));

        HashSet<Role> roles = new HashSet<>();
        Role managerRole = roleRespository.findById("MANAGER")
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND));

        roles.add(managerRole);

        account.setRoles(roles);

        return accountMapper.toAccountResponse(accountRespository.save(account));

    }
}
