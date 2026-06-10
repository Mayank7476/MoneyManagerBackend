package com.mayank.moneymanager.service;

import com.mayank.moneymanager.dto.AuthDTO;
import com.mayank.moneymanager.dto.ProfileDTO;
import com.mayank.moneymanager.entity.ProfileEntity;
import com.mayank.moneymanager.repository.ProfileRepository;
import com.mayank.moneymanager.util.JwtUtil;
import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {
   private final ProfileRepository profileRepository;
   private final EmailService emailService;
   private final PasswordEncoder passwordEncoder;
   private final AuthenticationManager authenticationManager;
   private final JwtUtil jwtUtil;

   public ProfileDTO registerProfile(ProfileDTO profileDTO) {
      ProfileEntity newProfile = this.toEntity(profileDTO);
      newProfile.setActivationToken(UUID.randomUUID().toString());
      newProfile = (ProfileEntity)this.profileRepository.save(newProfile);
      String activationLink = "http://localhost:8080/api/.0/activate?token=" + newProfile.getActivationToken();
      String subject = "Activate your Money Manager account";
      String body = "click on the link to activate your account  " + activationLink;
      this.emailService.sendEmail(newProfile.getEmail(), subject, body);
      return this.toDTO(newProfile);
   }

   public ProfileEntity toEntity(ProfileDTO profileDTO) {
      return ProfileEntity.builder().id(profileDTO.getId()).fullName(profileDTO.getFullName()).email(profileDTO.getEmail()).password(this.passwordEncoder.encode(profileDTO.getPassword())).ImageUrl(profileDTO.getImageUrl()).createdAt(profileDTO.getCreatedAt()).updatedAt(profileDTO.getUpdatedAt()).build();
   }

   public ProfileDTO toDTO(ProfileEntity profileEntity) {
      return ProfileDTO.builder().id(profileEntity.getId()).fullName(profileEntity.getFullName()).email(profileEntity.getEmail()).ImageUrl(profileEntity.getImageUrl()).createdAt(profileEntity.getCreatedAt()).updatedAt(profileEntity.getUpdatedAt()).build();
   }

   public boolean activateProfile(String activationToken) {
      return (Boolean)this.profileRepository.findByActivationToken(activationToken).map((profile) -> {
         profile.setIsActive(true);
         this.profileRepository.save(profile);
         return true;
      }).orElse(false);
   }

   public boolean isAccountActive(String email) {
      return (Boolean)this.profileRepository.findByEmail(email).map(ProfileEntity::getIsActive).orElse(false);
   }

   public ProfileEntity getCurrentProfile() {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
      return (ProfileEntity)this.profileRepository.findByEmail(authentication.getName()).orElseThrow(() -> new UsernameNotFoundException("Profile not found with email " + authentication.getName()));
   }

   public ProfileDTO getPublicProfile(String email) {
      ProfileEntity currentUser = null;
      if (email == null) {
         currentUser = this.getCurrentProfile();
      } else {
         currentUser = (ProfileEntity)this.profileRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: " + email));
      }

      return ProfileDTO.builder().id(currentUser.getId()).fullName(currentUser.getFullName()).email(currentUser.getEmail()).ImageUrl(currentUser.getImageUrl()).createdAt(currentUser.getCreatedAt()).updatedAt(currentUser.getUpdatedAt()).build();
   }

   public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
      Authentication authentication = this.authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword()));
      SecurityContextHolder.getContext().setAuthentication(authentication);
      String token = this.jwtUtil.generateToken(authDTO.getEmail());
      return Map.of("token", token, "user", this.getPublicProfile(authDTO.getEmail()));
   }

   @Generated
   public ProfileService(final ProfileRepository profileRepository, final EmailService emailService, final PasswordEncoder passwordEncoder, final AuthenticationManager authenticationManager, final JwtUtil jwtUtil) {
      this.profileRepository = profileRepository;
      this.emailService = emailService;
      this.passwordEncoder = passwordEncoder;
      this.authenticationManager = authenticationManager;
      this.jwtUtil = jwtUtil;
   }
}
