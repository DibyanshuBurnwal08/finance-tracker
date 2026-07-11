package com.Dipu.FinanceTracker.service;

import com.Dipu.FinanceTracker.dto.AuthDTO;
import com.Dipu.FinanceTracker.dto.profileDTO;
import com.Dipu.FinanceTracker.entity.ProfileEntity;
import com.Dipu.FinanceTracker.repository.ProfileRepository;
import com.Dipu.FinanceTracker.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager manager;
    private final JwtUtil jwtUtil;

    public profileDTO registerProfile(profileDTO profile) {
        ProfileEntity newProfile = toEntity(profile);
        newProfile.setActivationToken(UUID.randomUUID().toString());
        newProfile = profileRepository.save(newProfile);
        // send activation email
        String activationLink = "http://localhost:8080/api/v1.0/activate?token=" + newProfile.getActivationToken();
        String subject = "Activate your finance tracker account";
        String body = "Click on the following link to activate your account: "+ activationLink;
        emailService.sendEmail(newProfile.getEmail(), subject, body);
        return toDTO(newProfile);
    }

    private ProfileEntity toEntity(profileDTO profile) {
        return ProfileEntity.builder()
                .id(profile.getId())
                .name(profile.getName())
                .email(profile.getEmail())
                .password(passwordEncoder.encode(profile.getPassword()))
                .profileImgUrl(profile.getProfileImgUrl())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    private profileDTO toDTO(ProfileEntity profile) {
        return profileDTO.builder()
                .id(profile.getId())
                .name(profile.getName())
                .email(profile.getEmail())
                .profileImgUrl(profile.getProfileImgUrl())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    public boolean activateProfile(String activationToken) {
        Optional<ProfileEntity> entity = profileRepository.findByActivationToken(activationToken);
        return entity.map(profileEntity -> {
            profileEntity.setIsActive(true);
            profileRepository.save(profileEntity);
            return true;
        }).orElse(false);
    }

    public boolean isAccountActive(String email) {
        return profileRepository.findByEmail(email)
                .map(ProfileEntity::getIsActive)
                .orElse(false);
    }

    public ProfileEntity getCurrentProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        return profileRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Profile Not Found: "+authentication.getName()));
    }

    public profileDTO getPublicProfile(String email) {
        ProfileEntity currUser;
        if(email == null) {
            currUser = getCurrentProfile();
        } else {
            currUser = profileRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Profile Not Found:"+email));
        }
        return toDTO(currUser);
    }

    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
        try{
            manager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword()));
            //Generate Token
            String token = jwtUtil.generateToken(authDTO.getEmail());
            return Map.of(
                    "token",token,
                    "user", getPublicProfile(authDTO.getEmail())
            );
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }
    }
}
