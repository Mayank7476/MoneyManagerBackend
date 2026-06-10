package com.mayank.moneymanager.service;

import com.mayank.moneymanager.dto.ExpenseDTO;
import com.mayank.moneymanager.dto.IncomeDTO;
import com.mayank.moneymanager.dto.RecentTransactionDTO;
import com.mayank.moneymanager.entity.ProfileEntity;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Generated;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {
   private final ProfileService profileService;
   private final IncomeService incomeService;
   private final ExpenseService expenseService;

   public Map<String, Object> getDashboardData() {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      Map<String, Object> returnValue = new LinkedHashMap();
      List<IncomeDTO> latestIncomes = this.incomeService.getLatest5IncomeForCurrentUser();
      List<ExpenseDTO> latestExpenses = this.expenseService.getLatest5ExpenseForCurrentUser();
      List<RecentTransactionDTO> recentTransactions = (List)Stream.concat(latestIncomes.stream().map((income) -> RecentTransactionDTO.builder().id(income.getId()).profileId(profile.getId()).icon(income.getIcon()).name(income.getName()).amount(income.getAmount()).date(income.getDate()).createdAt(income.getCreatedAt()).updatedAt(income.getUpdatedAt()).type("income").build()), latestExpenses.stream().map((expense) -> RecentTransactionDTO.builder().id(expense.getId()).profileId(profile.getId()).icon(expense.getIcon()).name(expense.getName()).amount(expense.getAmount()).date(expense.getDate()).createdAt(expense.getCreatedAt()).updatedAt(expense.getUpdatedAt()).type("expense").build())).sorted((a, b) -> {
         int cmp = b.getDate().compareTo(a.getDate());
         return cmp == 0 && a.getCreatedAt() != null && b.getCreatedAt() != null ? b.getCreatedAt().compareTo(a.getCreatedAt()) : cmp;
      }).collect(Collectors.toList());
      returnValue.put("TotalBalance", this.incomeService.getTotalIncomeForCurrentUser().subtract(this.expenseService.getTotalExpenseForCurrentUser()));
      returnValue.put("totalIncome", this.incomeService.getTotalIncomeForCurrentUser());
      returnValue.put("totalExpense", this.expenseService.getTotalExpenseForCurrentUser());
      returnValue.put("recent5Expenses", latestExpenses);
      returnValue.put("recent5Income", latestIncomes);
      returnValue.put("recentTransaction", recentTransactions);
      return returnValue;
   }

   @Generated
   public DashboardService(final ProfileService profileService, final IncomeService incomeService, final ExpenseService expenseService) {
      this.profileService = profileService;
      this.incomeService = incomeService;
      this.expenseService = expenseService;
   }
}
