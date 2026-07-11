package com.Dipu.FinanceTracker.controller;

import com.Dipu.FinanceTracker.dto.AuthDTO;
import com.Dipu.FinanceTracker.dto.profileDTO;
import com.Dipu.FinanceTracker.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/register")
    public ResponseEntity<profileDTO> registerProfile(@RequestBody profileDTO profile) {
        profileDTO registeredProfile =  profileService.registerProfile(profile);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredProfile);
    }

    @GetMapping("/activate")
    public ResponseEntity<String> activateProfile(@RequestParam String token) {
        boolean isActive = profileService.activateProfile(token);
        if(isActive) {
            return ResponseEntity.ok("Profile activated successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Token is used or activation token not found");
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody AuthDTO authDTO) {
        try {
            if(!profileService.isAccountActive(authDTO.getEmail())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("Message", "Account is not activated"));
            }
            Map<String, Object> response = profileService.authenticateAndGenerateToken(authDTO);
            System.out.println("Logged In");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("Message",e.getMessage()));
        }
    }

}
