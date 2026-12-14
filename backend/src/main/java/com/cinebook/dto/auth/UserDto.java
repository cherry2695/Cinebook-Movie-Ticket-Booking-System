package com.cinebook.dto.auth;

import com.cinebook.entity.enums.UserRole;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserDto {
    private Long id;
    private String fullName;
    private String email;
    private String mobileNumber;
    private UserRole role;
    private Boolean active;
    private LocalDateTime createdAt;
}
