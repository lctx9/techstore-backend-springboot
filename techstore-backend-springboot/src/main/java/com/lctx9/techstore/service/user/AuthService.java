package com.lctx9.techstore.service.user;

import com.lctx9.techstore.dto.request.user.LoginRequest;
import com.lctx9.techstore.dto.request.user.RegisterRequest;
import com.lctx9.techstore.dto.response.user.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
