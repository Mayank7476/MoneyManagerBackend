package com.mayank.moneymanager.service;

import com.mayank.moneymanager.dto.IncomeDTO;
import com.mayank.moneymanager.entity.CategoryEntity;
import com.mayank.moneymanager.entity.IncomeEntity;
import com.mayank.moneymanager.entity.ProfileEntity;
import com.mayank.moneymanager.repository.CategoryRepository;
import com.mayank.moneymanager.repository.IncomeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Generated;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class IncomeService {
   private final CategoryRepository categoryRepository;
   private final IncomeRepository incomeRepository;
   private final ProfileService profileService;

   private IncomeEntity toEntity(IncomeDTO dto, ProfileEntity profile, CategoryEntity category) {
      return IncomeEntity.builder().name(dto.getName()).icon(dto.getIcon()).amount(dto.getAmount()).date(dto.getDate()).profile(profile).category(category).build();
   }

   private IncomeDTO toDto(IncomeEntity entity) {
      return IncomeDTO.builder().id(entity.getId()).name(entity.getName()).icon(entity.getIcon()).amount(entity.getAmount()).categoryId(entity.getCategory() != null ? entity.getCategory().getId() : null).categoryName(entity.getCategory() != null ? entity.getCategory().getName() : "N/A").date(entity.getDate()).createdAt(entity.getCreatedAt()).updatedAt(entity.getUpdatedAt()).build();
   }

   public IncomeDTO addIncome(IncomeDTO dto) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      CategoryEntity category = (CategoryEntity)this.categoryRepository.findById(dto.getCategoryId()).orElseThrow(() -> new RuntimeException("Category Not Found"));
      IncomeEntity newExpense = this.toEntity(dto, profile, category);
      newExpense = (IncomeEntity)this.incomeRepository.save(newExpense);
      return this.toDto(newExpense);
   }

   public List<IncomeDTO> getCurrentMonthIncomesForCurrentUser() {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      LocalDate now = LocalDate.now();
      LocalDate startDate = now.withDayOfMonth(1);
      LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
      List<IncomeEntity> list = this.incomeRepository.findByProfileIdAndDateBetween(profile.getId(), startDate, endDate);
      return list.stream().map(this::toDto).toList();
   }

   public void deleteIncome(Long incomeId) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      IncomeEntity entity = (IncomeEntity)this.incomeRepository.findById(incomeId).orElseThrow(() -> new RuntimeException("Income Not Found"));
      if (!entity.getProfile().getId().equals(profile.getId())) {
         throw new RuntimeException("Unauthorized to delete Income");
      } else {
         this.incomeRepository.delete(entity);
      }
   }

   public List<IncomeDTO> getLatest5IncomeForCurrentUser() {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      List<IncomeEntity> list = this.incomeRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
      return list.stream().map(this::toDto).toList();
   }

   public BigDecimal getTotalIncomeForCurrentUser() {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      BigDecimal total = this.incomeRepository.findTotalIncomeByProfileId(profile.getId());
      return total != null ? total : BigDecimal.ZERO;
   }

   public List<IncomeDTO> filterIncomes(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      List<IncomeEntity> list = this.incomeRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profile.getId(), startDate, endDate, keyword, sort);
      return list.stream().map(this::toDto).toList();
   }

   @Generated
   public IncomeService(final CategoryRepository categoryRepository, final IncomeRepository incomeRepository, final ProfileService profileService) {
      this.categoryRepository = categoryRepository;
      this.incomeRepository = incomeRepository;
      this.profileService = profileService;
   }
}
