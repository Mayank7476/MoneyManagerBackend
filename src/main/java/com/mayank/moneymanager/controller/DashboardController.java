package com.mayank.moneymanager.controller;

import com.mayank.moneymanager.service.DashboardService;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping({"/dashboard"})
public class DashboardController {
   private final DashboardService dashboardService;

   @GetMapping
   public ResponseEntity<Map<String, Object>> getDashboardData() {
      Map<String, Object> dashboardData = this.dashboardService.getDashboardData();
      return ResponseEntity.ok(dashboardData);
   }

}
