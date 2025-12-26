package com.example.cardealer.security;

import com.example.cardealer.enums.AccountRole;
import com.example.cardealer.model.Account;
import com.example.cardealer.model.UserProfile;
import com.example.cardealer.model.dto.CustomOauth2User;
import com.example.cardealer.repository.AccountRepository;
import com.example.cardealer.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomOAuth2UserService extends OidcUserService {

    @Autowired
    private TokenProvider tokenProvider;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AuthenticationManagerBuilder authenticationManagerBuilder;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        String email = oidcUser.getAttribute("email");
        String name = oidcUser.getAttribute("name");
        Optional<Account> account = accountRepository.findByEmailOrUsernameAndEnabled(email, email, true);
        if(account.isPresent()) {}
        else {
            UserProfile userProfile = UserProfile.builder()
                    .fullName(name)
                    .avatarUrl(oidcUser.getAttribute("picture"))
                    .build();
            assert email != null;
            Account accountReq = Account.builder()
                    .email(email)
                    .username(email.substring(0, email.indexOf("@")))
                    .userProfile(userProfile)
                    .password(passwordEncoder.encode("123"))
                    .role(AccountRole.USER)
                    .enabled(true)
                    .build();
            accountReq = accountRepository.save(accountReq);
        }
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(email, "123");
        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.createToken(authentication);
        return new CustomOauth2User(oidcUser, jwt);
    }
}
