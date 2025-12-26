package com.example.cardealer.model;

import com.example.cardealer.enums.AccountRole;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Account extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String email;

    @Enumerated(EnumType.STRING)
    private AccountRole role;

    private boolean enabled;

    @OneToMany(mappedBy = "account")
    private List<Orders> orders;

    @OneToMany(mappedBy = "account")
    @ToString.Exclude
    @JsonIgnore
    private List<OrderItem> orderItems;
    @OneToMany(mappedBy = "account")
    @ToString.Exclude
    private List<CartItem> cartItems;
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "userProfile_id")
    private UserProfile userProfile;
    private String name;
}
