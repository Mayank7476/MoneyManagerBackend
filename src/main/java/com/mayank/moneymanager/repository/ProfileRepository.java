package com.mayank.moneymanager.repository;

import com.mayank.moneymanager.entity.ProfileEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<ProfileEntity, Long> {
   Optional<ProfileEntity> findByEmail(String email);

   Optional<ProfileEntity> findByActivationToken(String activationToken);
}
