package com.backend.itjob.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.auth.dto.request.*;
import com.backend.itjob.auth.dto.response.AuthResponse;
import com.backend.itjob.auth.entity.UserAccount;

public interface AuthService extends IService<UserAccount> {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    void logout(LogoutRequest request);

    void changePassword(ChangePasswordRequest request);

    AuthResponse googleAuth(GoogleAuthRequest request);

    com.backend.itjob.auth.dto.response.AccountResponse getAccount();
}
