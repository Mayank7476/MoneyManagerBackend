package com.mayank.moneymanager.service;

import com.mayank.moneymanager.dto.ExpenseDTO;
import com.mayank.moneymanager.entity.CategoryEntity;
import com.mayank.moneymanager.entity.ExpenseEntity;
import com.mayank.moneymanager.entity.ProfileEntity;
import com.mayank.moneymanager.repository.CategoryRepository;
import com.mayank.moneymanager.repository.ExpenseRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Generated;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ExpenseService {
   private final CategoryRepository categoryRepository;
   private final ExpenseRepository expenseRepository;
   private final ProfileService profileService;

   private ExpenseEntity toEntity(ExpenseDTO dto, ProfileEntity profile, CategoryEntity category) {
      return ExpenseEntity.builder().name(dto.getName()).icon(dto.getIcon()).amount(dto.getAmount()).date(dto.getDate()).profile(profile).category(category).build();
   }

   private ExpenseDTO toDto(ExpenseEntity entity) {
      return ExpenseDTO.builder().id(entity.getId()).name(entity.getName()).icon(entity.getIcon()).amount(entity.getAmount()).categoryId(entity.getCategory() != null ? entity.getCategory().getId() : null).categoryName(entity.getCategory() != null ? entity.getCategory().getName() : "N/A").date(entity.getDate()).createdAt(entity.getCreatedAt()).updatedAt(entity.getUpdatedAt()).build();
   }

   public ExpenseDTO addExpense(ExpenseDTO dto) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      CategoryEntity category = (CategoryEntity)this.categoryRepository.findById(dto.getCategoryId()).orElseThrow(() -> new RuntimeException("Category Not Found"));
      ExpenseEntity newExpense = this.toEntity(dto, profile, category);
      newExpense = (ExpenseEntity)this.expenseRepository.save(newExpense);
      return this.toDto(newExpense);
   }

   public List<ExpenseDTO> getCurrentMonthExpensesForCurrentUser() {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      LocalDate now = LocalDate.now();
      LocalDate startDate = now.withDayOfMonth(1);
      LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());
      List<ExpenseEntity> list = this.expenseRepository.findByProfileIdAndDateBetween(profile.getId(), startDate, endDate);
      return list.stream().map(this::toDto).toList();
   }

   public void deleteExpense(Long expenseId) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      ExpenseEntity entity = (ExpenseEntity)this.expenseRepository.findById(expenseId).orElseThrow(() -> new RuntimeException("Expense Not Found"));
      if (!entity.getProfile().getId().equals(profile.getId())) {
         throw new RuntimeException("Unauthorized to delete expense");
      } else {
         this.expenseRepository.delete(entity);
      }
   }

   public List<ExpenseDTO> getLatest5ExpenseForCurrentUser() {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      List<ExpenseEntity> list = this.expenseRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
      return list.stream().map(this::toDto).toList();
   }

   public BigDecimal getTotalExpenseForCurrentUser() {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      BigDecimal total = this.expenseRepository.findTotalExpenseByProfileId(profile.getId());
      return total != null ? total : BigDecimal.ZERO;
   }

   public List<ExpenseDTO> filterExpenses(LocalDate startDate, LocalDate endDate, String keyword, Sort sort) {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      List<ExpenseEntity> list = this.expenseRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profile.getId(), startDate, endDate, keyword, sort);
      return list.stream().map(this::toDto).toList();
   }

   public List<ExpenseDTO> getExpensesForUserOnDate(Long profileId, LocalDate date) {
      List<ExpenseEntity> list = this.expenseRepository.findByProfileIdAndDate(profileId, date);
      return list.stream().map(this::toDto).toList();
   }

   @Generated
   public ExpenseService(final CategoryRepository categoryRepository, final ExpenseRepository expenseRepository, final ProfileService profileService) {
      this.categoryRepository = categoryRepository;
      this.expenseRepository = expenseRepository;
      this.profileService = profileService;
   }
}
