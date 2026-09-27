package e_commerce.com.auth.service;

import e_commerce.com.auth.dto.LoginRequest;
import e_commerce.com.auth.dto.LoginResponse;
import e_commerce.com.auth.dto.RegisterRequest;
import e_commerce.com.auth.dto.RegisterResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    RegisterResponse register(RegisterRequest request);
}
