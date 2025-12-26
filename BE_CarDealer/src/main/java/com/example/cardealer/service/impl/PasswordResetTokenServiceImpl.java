package com.example.cardealer.service.impl;

import com.example.cardealer.model.Orders;
import com.example.cardealer.model.PasswordResetToken;
import com.example.cardealer.repository.OrdersRepository;
import com.example.cardealer.repository.PasswordResetTokenRepository;
import com.example.cardealer.service.OrdersService;
import com.example.cardealer.service.PasswordResetTokenService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PasswordResetTokenServiceImpl extends BaseServiceImpl<PasswordResetToken, Long, PasswordResetTokenRepository> implements PasswordResetTokenService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    public PasswordResetTokenServiceImpl(PasswordResetTokenRepository passwordResetTokenRepository) {
        super();
        this.passwordResetTokenRepository = passwordResetTokenRepository;
    }

    @Override
    public Optional<PasswordResetToken> findByToken(String token) {
        return passwordResetTokenRepository.findByToken(token);
    }
}
