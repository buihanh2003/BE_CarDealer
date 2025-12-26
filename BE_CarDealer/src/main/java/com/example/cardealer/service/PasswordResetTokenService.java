package com.example.cardealer.service;

import com.example.cardealer.model.PasswordResetToken;

import java.util.Optional;

public interface PasswordResetTokenService extends BaseService<PasswordResetToken, Long>{
    Optional<PasswordResetToken> findByToken(String token);
}
