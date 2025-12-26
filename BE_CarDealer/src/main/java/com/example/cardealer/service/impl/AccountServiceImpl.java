package com.example.cardealer.service.impl;

import com.example.cardealer.model.Account;
import com.example.cardealer.repository.AccountRepository;
import com.example.cardealer.service.AccountService;
import org.springframework.stereotype.Service;
import java.util.List;


import java.util.Optional;

@Service
public class AccountServiceImpl extends BaseServiceImpl<Account, Long, AccountRepository> implements AccountService {
    private final AccountRepository accountRepository;


    public AccountServiceImpl(AccountRepository accountRepository) {
        super();
        this.accountRepository = accountRepository;
    }
    public List<Account> findByNameContaining(String keyword) {
        return accountRepository.findByUsernameContainingIgnoreCase(keyword);
    }


    @Override
    public Optional<Account> findByEmail(String email) {
        return accountRepository.findByEmail(email);
    }
}
