package com.mayank.moneymanager.controller;

import com.mayank.moneymanager.dto.AuthDTO;
import com.mayank.moneymanager.dto.ProfileDTO;
import com.mayank.moneymanager.service.ProfileService;
import java.util.Map;
import lombok.Generated;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProfileController {
   private final ProfileService profileService;

   @PostMapping({"/register"})
   public ResponseEntity<ProfileDTO> registerProfile(@RequestBody ProfileDTO profileDTO) {
      ProfileDTO registeredProfile = this.profileService.registerProfile(profileDTO);
      return ResponseEntity.status(HttpStatus.CREATED).body(registeredProfile);
   }

   @GetMapping({"/activate"})
   public ResponseEntity<String> activeProfile(@RequestParam String token) {
      boolean isActivated = this.profileService.activateProfile(token);
      return isActivated ? ResponseEntity.ok("Profile activated successfully") : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Activation token not found or already used");
   }

   @PostMapping({"/login"})
   public ResponseEntity<Map<String, Object>> login(@RequestBody AuthDTO authDTO) {
      try {
         if (!this.profileService.isAccountActive(authDTO.getEmail())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Account is not active.please activate"));
         } else {
            Map<String, Object> response = this.profileService.authenticateAndGenerateToken(authDTO);
            return ResponseEntity.ok(response);
         }
      } catch (Exception e) {
         return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
      }
   }

   @GetMapping({"/test"})
   public String test() {
      return "test successful";
   }

   @GetMapping({"/profile"})
   public ResponseEntity<ProfileDTO> getPublicProfile() {
      ProfileDTO profile = this.profileService.getPublicProfile((String)null);
      return ResponseEntity.ok(profile);
   }

}
