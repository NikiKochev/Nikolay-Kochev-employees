package com.nikolay.kochev.employees.service;

import com.nikolay.kochev.employees.dto.auth.LoginProcessInput;

public interface AuthProcessor {
    String login(LoginProcessInput input);

    boolean isValidToken(String token);

    boolean isValidTokenSignature(String token);
}

