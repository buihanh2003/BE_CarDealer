package com.example.cardealer.security;

import com.example.cardealer.model.dto.CustomOauth2User;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.net.URI;

@Configuration
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfiguration {
    private final TokenProvider tokenProvider;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, CustomOAuth2UserService customOAuth2UserService) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                        .requestMatchers("/api/login").permitAll()
                        .requestMatchers("/api/login/**").permitAll()
                        .requestMatchers("/api/register").permitAll()
//                        .requestMatchers("/api/cars").permitAll()
                        .requestMatchers("/api/carType").permitAll()
                        .requestMatchers("/api/cars/**").permitAll()
                        .requestMatchers("/api/cart").hasAuthority("USER")
                        .requestMatchers("/api/momo/**").permitAll()
                        .requestMatchers("/api/carType/**").hasAuthority("ADMIN")
                        .requestMatchers("/api/cart/**").hasAuthority("USER")
//                        .requestMatchers("/api/account/**").hasAuthority("ADMIN")
                        .requestMatchers("/api/account").hasAuthority("ADMIN")
                        .anyRequest().authenticated()).httpBasic(Customizer.withDefaults())
                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(customOAuth2UserService)).successHandler((request, response, authentication) -> {
                            CustomOauth2User user = (CustomOauth2User) authentication.getPrincipal();
                            String token = user.getToken();
                            response.setContentType("application/json");
                            URI redirectUrl = URI.create("http://127.0.0.1:5502/oauth2/redirect.html?token=" + token);
                            response.sendRedirect(redirectUrl.toString());
                        }))
        ;
        http.addFilterBefore(new JWTFilter(tokenProvider), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
