package com.backend.itjob.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.backend.itjob.auth.dto.response.AuthResponse;
import com.backend.itjob.auth.entity.RefreshToken;
import com.backend.itjob.auth.entity.UserAccount;

public interface TokenService extends IService<RefreshToken> {

    AuthResponse issueTokens(UserAccount userAccount);

    AuthResponse refreshTokens(String refreshToken);
}
