package com.devteria.ai_study_hub.Mapper;

import com.devteria.ai_study_hub.Dto.request.AccountCreateRequest;
import com.devteria.ai_study_hub.Dto.request.AccountUpdateRequest;
import com.devteria.ai_study_hub.Dto.response.AccountResponse;
import com.devteria.ai_study_hub.Models.Account;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    Account toAccount(AccountCreateRequest request);
    AccountResponse toAccountResponse(Account account);

    void toUpdateAccount(AccountUpdateRequest request , @MappingTarget Account account);

}
