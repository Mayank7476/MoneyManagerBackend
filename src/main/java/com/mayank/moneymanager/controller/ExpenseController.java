package com.mayank.moneymanager.controller;

import com.mayank.moneymanager.dto.ExpenseDTO;
import com.mayank.moneymanager.service.ExpenseService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/expenses"})
@RequiredArgsConstructor
public class ExpenseController {
   private final ExpenseService expenseService;

   @PostMapping
   public ResponseEntity<ExpenseDTO> addExpense(@RequestBody ExpenseDTO dto) {
      ExpenseDTO saved = this.expenseService.addExpense(dto);
      return ResponseEntity.status(HttpStatus.CREATED).body(saved);
   }

   @GetMapping
   public ResponseEntity<List<ExpenseDTO>> getExpenses() {
      List<ExpenseDTO> responses = this.expenseService.getCurrentMonthExpensesForCurrentUser();
      return ResponseEntity.ok(responses);
   }

   @DeleteMapping({"/{id}"})
   public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
      this.expenseService.deleteExpense(id);
      return ResponseEntity.noContent().build();
   }

}
