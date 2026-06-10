package com.mayank.moneymanager.controller;

import com.mayank.moneymanager.entity.ProfileEntity;
import com.mayank.moneymanager.service.EmailService;
import com.mayank.moneymanager.service.ExcelService;
import com.mayank.moneymanager.service.ExpenseService;
import com.mayank.moneymanager.service.IncomeService;
import com.mayank.moneymanager.service.ProfileService;
import jakarta.mail.MessagingException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import lombok.Generated;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/email"})
@RequiredArgsConstructor
public class EmailController {
   private final ExcelService excelService;
   private final IncomeService incomeService;
   private final ExpenseService expenseService;
   private final EmailService emailService;
   private final ProfileService profileService;

   @GetMapping({"/income-excel"})
   public ResponseEntity<Void> emailIncomeExcel() throws IOException, MessagingException {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      ByteArrayOutputStream boas = new ByteArrayOutputStream();
      excelService.writeIncomesToExcel(boas, this.incomeService.getCurrentMonthIncomesForCurrentUser());
      emailService.sendEmailWithAttachment(profile.getEmail(), "Your Income Excel Report", "Please  find the attached youe income report", boas.toByteArray(), "income.xlsx");
      return ResponseEntity.ok(null);
   }

   @GetMapping({"/expense-excel"})
   public ResponseEntity<Void> emailExpenseExcel() throws IOException, MessagingException {
      ProfileEntity profile = this.profileService.getCurrentProfile();
      ByteArrayOutputStream boas = new ByteArrayOutputStream();
      this.excelService.writeExpensesToExcel(boas, this.expenseService.getCurrentMonthExpensesForCurrentUser());
      this.emailService.sendEmailWithAttachment(profile.getEmail(), "Your expense Excel Report", "Please  find the attached your expense report", boas.toByteArray(), "expense.xlsx");
      return ResponseEntity.ok(null);
   }
   
}
