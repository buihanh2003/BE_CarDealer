package com.example.cardealer.repository;

import com.example.cardealer.model.Account;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends BaseRepository<Account, Long> {
    Optional<Account> findByEmail(String email);
    Optional<Account> findByEmailOrUsernameAndEnabled(String email, String username, boolean isEnabled);
    List<Account> findByUsernameContainingIgnoreCase(String keyword);
}
