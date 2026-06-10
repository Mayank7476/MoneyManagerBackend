package com.mayank.moneymanager.controller;

import com.mayank.moneymanager.dto.IncomeDTO;
import com.mayank.moneymanager.service.IncomeService;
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
@RequestMapping({"/incomes"})
@RequiredArgsConstructor
public class IncomeController {
   private final IncomeService incomeService;

   @PostMapping
   public ResponseEntity<IncomeDTO> addIncome(@RequestBody IncomeDTO dto) {
      IncomeDTO saved = this.incomeService.addIncome(dto);
      return ResponseEntity.status(HttpStatus.CREATED).body(saved);
   }

   @GetMapping
   public ResponseEntity<List<IncomeDTO>> getExpenses() {
      List<IncomeDTO> responses = this.incomeService.getCurrentMonthIncomesForCurrentUser();
      return ResponseEntity.ok(responses);
   }

   @DeleteMapping({"/{id}"})
   public ResponseEntity<Void> deleteIncome(@PathVariable Long id) {
      this.incomeService.deleteIncome(id);
      return ResponseEntity.noContent().build();
   }

}
