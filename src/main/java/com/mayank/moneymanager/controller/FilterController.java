package com.mayank.moneymanager.controller;

import com.mayank.moneymanager.dto.ExpenseDTO;
import com.mayank.moneymanager.dto.FilterDTO;
import com.mayank.moneymanager.dto.IncomeDTO;
import com.mayank.moneymanager.service.ExpenseService;
import com.mayank.moneymanager.service.IncomeService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/filter"})
@RequiredArgsConstructor
public class FilterController {
   private final IncomeService incomeService;
   private final ExpenseService expenseService;

   @PostMapping
   public ResponseEntity<?> filterTransactions(@RequestBody FilterDTO filter) {
      LocalDate startDate = filter.getStartDate() != null ? filter.getStartDate() : LocalDate.MIN;
      LocalDate endDate = filter.getEndDate() != null ? filter.getEndDate() : LocalDate.now();
      String keyword = filter.getKeyword() != null ? filter.getKeyword() : "";
      String sortField = filter.getSortField() != null ? filter.getSortField() : "date";
      Sort.Direction direction = "desc".equalsIgnoreCase(filter.getSortOrder()) ? Direction.DESC : Direction.ASC;
      Sort sort = Sort.by(direction, new String[]{sortField});
      if ("income".equals(filter.getType())) {
         List<IncomeDTO> incomes = this.incomeService.filterIncomes(startDate, endDate, keyword, sort);
         return ResponseEntity.ok(incomes);
      } else if ("expense".equalsIgnoreCase(filter.getType())) {
         List<ExpenseDTO> expenses = this.expenseService.filterExpenses(startDate, endDate, keyword, sort);
         return ResponseEntity.ok(expenses);
      } else {
         return ResponseEntity.badRequest().body("Invalid type. Must be income or expense");
      }
   }

}
