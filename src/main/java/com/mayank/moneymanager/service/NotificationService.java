package com.mayank.moneymanager.service;

import com.mayank.moneymanager.dto.ExpenseDTO;
import com.mayank.moneymanager.entity.ProfileEntity;
import com.mayank.moneymanager.repository.ProfileRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
   @Generated
   private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
   private final ProfileRepository profileRepository;
   private final ExpenseService expenseService;
   private final EmailService emailService;
   @Value("${money.manager.frontend.url}")
   private String frontendUrl;

   @Scheduled(
      cron = "0 0 22 * * *",
      zone = "IST"
   )
   public void sendDailyIncomeExpenseReminder() {
      log.info("Job started:sendDailyIncomeExpenseReminder()");

      for(ProfileEntity profile : this.profileRepository.findAll()) {
         String var10000 = profile.getFullName();
         String body = "Hi " + var10000 + ",<br><br>This is a friendly reminder to  add your income and expenses for today in Money Manager.<br><br><a href=" + this.frontendUrl + " style='display:inline-block;padding:10px 20px;background-color:#4CAF50;color:#fff;text-decoration:none;border-radius:5px;font-weight:bold;'>Go to Money Manager</a><br><br>Best regards,<br> Money Manager Team";
         this.emailService.sendEmail(profile.getEmail(), "Daily Reminder:Add your Income or Expenses", body);
      }

      log.info("Job Done:sendDailyIncomeExpenseReminder()");
   }

   @Scheduled(
      cron = "0 0 22 * * *",
      zone = "IST"
   )
   public void sendDailyExpenseSummary() {
      log.info("Job started:sendDailyExpenseSummary()");

      for(ProfileEntity profile : this.profileRepository.findAll()) {
         List<ExpenseDTO> todayExpenses = this.expenseService.getExpensesForUserOnDate(profile.getId(), LocalDate.now());
         if (!todayExpenses.isEmpty()) {
            StringBuilder table = new StringBuilder();
            table.append("<table style='border-collapse:collapse;width:100%;'>");
            table.append("<tr background-color='#f2f2f2;'><th style='border:1px solid #ddd;padding:8px;'>S.No.</th><th style='border:1px solid #ddd;padding:8px;'>Name</th><th style='border:1px solid #ddd;padding:8px;'>Amount</th><th style='border:1px solid #ddd;padding:8px;'>Category</th></tr>");
            int i = 1;

            for(ExpenseDTO expense : todayExpenses) {
               table.append("<tr>");
               table.append("<td style='border: 1px solid #ddd;padding:8px;'>").append(i++).append("</td>");
               table.append("<td style='border: 1px solid #ddd;padding:8px';>").append(expense.getName()).append("</td>");
               table.append("<td style='border: 1px solid #ddd;padding:8px';>").append(expense.getAmount()).append("</td>");
               table.append("<td style='border: 1px solid #ddd;padding:8px';>").append(expense.getCategoryId() != null ? expense.getCategoryName() : "N/A").append("</td>");
               table.append("</tr>");
            }

            table.append("</table>");
            String var10 = profile.getFullName();
            String body = "Hi " + var10 + ",<br><br> Here is the summary of your expense of today:<br><br>" + String.valueOf(table) + "<br><br> Best regards,<br>Money Manager Team";
            this.emailService.sendEmail(profile.getEmail(), "Your Daily Expense Summary", body);
         }
      }

      log.info("Job done:sendDailyExpenseSummary()");
   }

   @Generated
   public NotificationService(final ProfileRepository profileRepository, final ExpenseService expenseService, final EmailService emailService) {
      this.profileRepository = profileRepository;
      this.expenseService = expenseService;
      this.emailService = emailService;
   }
}
