package com.example.cardealer.service;

import com.example.cardealer.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountService extends BaseService<Account, Long>{
    Optional<Account> findByEmail(String email);
    List<Account> findByNameContaining(String keyword);

}
