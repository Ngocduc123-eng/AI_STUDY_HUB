package com.devteria.ai_study_hub.Dto.response;

import com.devteria.ai_study_hub.Models.Role;
import jakarta.persistence.Id;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level =  AccessLevel.PRIVATE)
public class AccountResponse {
     Long id;
     String userName;
     String passwordHash;
     String fullName;
     String email;
     LocalDate dob;
     String gender;
     String avatarUrl;
     String bio;
     Set<Role> role;
}
