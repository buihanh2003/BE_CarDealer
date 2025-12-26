package com.example.cardealer.model.dto;

import com.example.cardealer.enums.AccountRole;
import com.example.cardealer.model.OrderItem;
import com.example.cardealer.model.Orders;
import com.example.cardealer.model.UserProfile;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountResponseSaveDTO {
    private String username;
    private String password;
    private String email;
    private boolean enabled;
}
