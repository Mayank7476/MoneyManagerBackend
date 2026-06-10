package com.mayank.moneymanager.controller;

import com.mayank.moneymanager.service.ExcelService;
import com.mayank.moneymanager.service.ExpenseService;
import com.mayank.moneymanager.service.IncomeService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.Generated;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/excel"})
@RequiredArgsConstructor
public class ExcelController {
   private final ExcelService excelService;
   private final IncomeService incomeService;
   private final ExpenseService expenseService;

   @GetMapping({"/download/income"})
   public void downloadIncomeExcel(HttpServletResponse response) throws IOException {
      response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
      response.setHeader("Content-Disposition", "attachment; filename=income.xlsx");
      this.excelService.writeIncomesToExcel(response.getOutputStream(), this.incomeService.getCurrentMonthIncomesForCurrentUser());
   }

   @GetMapping({"/download/expense"})
   public void downloadExpenseExcel(HttpServletResponse response) throws IOException {
      response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
      response.setHeader("Content-Disposition", "attachment; filename=expense.xlsx");
      this.excelService.writeExpensesToExcel(response.getOutputStream(), this.expenseService.getCurrentMonthExpensesForCurrentUser());
   }
   
}
