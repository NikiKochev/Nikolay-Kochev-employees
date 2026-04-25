package com.nikolay.kochev.employees.controller;

import com.nikolay.kochev.employees.config.RestApiRoutes;
import com.nikolay.kochev.employees.dto.auth.LoginProcessInput;
import com.nikolay.kochev.employees.dto.auth.LoginRequest;
import com.nikolay.kochev.employees.dto.auth.LoginResponse;
import com.nikolay.kochev.employees.service.AuthProcessor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class AuthController {

    private final AuthProcessor authProcessor;

    @PostMapping(RestApiRoutes.LOGIN)
    @Operation(summary = "Authenticate user and return JWT token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Success",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest body) {
        var result = authProcessor.login(LoginProcessInput.builder()
                .username(body.getUsername())
                .password(body.getPassword())
                .build());
        return ResponseEntity.ok(LoginResponse.builder()
                .token(result)
                .build());
    }

}
