package com.Dipu.FinanceTracker.service;

import com.Dipu.FinanceTracker.entity.ProfileEntity;
import com.Dipu.FinanceTracker.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AppUserDetailService implements UserDetailsService {

    private final ProfileRepository repository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        ProfileEntity entity = repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Profile Not Found: "+email));
        if (!entity.getIsActive()) {
            throw new UsernameNotFoundException("Account not activated: " + email);
        }
        return User.builder()
                .username(entity.getEmail())
                .password(entity.getPassword())
                .authorities(Collections.emptyList())
                .build();
    }
}
