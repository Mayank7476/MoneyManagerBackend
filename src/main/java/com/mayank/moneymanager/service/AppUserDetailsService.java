package com.mayank.moneymanager.service;

import com.mayank.moneymanager.entity.ProfileEntity;
import com.mayank.moneymanager.repository.ProfileRepository;
import java.util.Collections;
import lombok.Generated;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {
   private final ProfileRepository profileRepository;

   public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
      ProfileEntity existingProfile = (ProfileEntity)this.profileRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Profile not found with email " + email));
      return User.builder().username(existingProfile.getEmail()).password(existingProfile.getPassword()).authorities(Collections.emptyList()).build();
   }

   @Generated
   public AppUserDetailsService(final ProfileRepository profileRepository) {
      this.profileRepository = profileRepository;
   }
}
