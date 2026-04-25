package com.nikolay.kochev.employees.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Setter
@Getter
public class LoginRequest {
    @Schema(description = "User's username", example = "admin")
    private String username;

    @Schema(description = "User's password", example = "1234")
    private String password;
}
