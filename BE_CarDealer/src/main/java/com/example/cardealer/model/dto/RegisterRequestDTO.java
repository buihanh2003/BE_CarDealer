package com.example.cardealer.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequestDTO {
    private String fullName;
    private String address;
    private LocalDate dob;
    private String email;
    private String username;
    private String phoneNumber;
    private String password;
}
