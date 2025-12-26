package com.example.cardealer;

import com.example.cardealer.config.AuditorAwareImpl;
import com.example.cardealer.enums.AccountRole;
import com.example.cardealer.model.Account;
import com.example.cardealer.model.Car;
import com.example.cardealer.repository.AccountRepository;
import com.example.cardealer.repository.CarRepository;
import com.example.cardealer.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableJpaAuditing
@EnableFeignClients
public class CarDealerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarDealerApplication.class, args);
    }

    @Bean
    public AuditorAware<String> auditorProvider() {return new AuditorAwareImpl();
    }
    @Autowired
    CarService carService;
//    @Bean
//    public CommandLineRunner initProject(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
//        return agr -> {
//            if(!accountRepository.findByEmail("admin1@gmail.com").isPresent()){
//                Account account = Account.builder()
//                        .email("admin1@gmail.com")
//                        .password(passwordEncoder.encode("123456"))
//                        .username("admin1")
//                        .role(AccountRole.ADMIN)
//                        .build();
//                accountRepository.save(account);
//            }
//        };
//    }
}
