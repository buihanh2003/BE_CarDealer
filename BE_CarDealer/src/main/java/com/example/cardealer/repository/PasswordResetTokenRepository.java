package com.example.cardealer.repository;


import com.example.cardealer.model.PasswordResetToken;

import java.util.Optional;

public interface PasswordResetTokenRepository extends BaseRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
}

