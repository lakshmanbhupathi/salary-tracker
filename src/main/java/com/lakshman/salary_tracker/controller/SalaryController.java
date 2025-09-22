package com.lakshman.salary_tracker.controller;

import com.lakshman.salary_tracker.config.CustomOAuth2User;
import com.lakshman.salary_tracker.dto.SalaryDto;
import com.lakshman.salary_tracker.service.SalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/salaries")
@CrossOrigin(origins = "*")
public class SalaryController {
    
    @Autowired
    private SalaryService salaryService;
    
    /**
     * Upload Salary Excel
     * POST /api/salaries/upload
     */
    @PostMapping("/upload")
    public ResponseEntity<List<SalaryDto>> uploadSalaryExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "baseCurrency", defaultValue = "USD") String baseCurrency,
            @AuthenticationPrincipal CustomOAuth2User user) {
        
        try {
            List<SalaryDto> salaries = salaryService.uploadSalaryExcel(file, user.getUserId(), baseCurrency);
            return ResponseEntity.ok(salaries);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Fetch Salary by Year
     * GET /api/salaries/{year}
     */
    @GetMapping("/{year}")
    public ResponseEntity<SalaryDto> getSalaryByYear(
            @PathVariable Integer year,
            @AuthenticationPrincipal CustomOAuth2User user) {
        
        try {
            SalaryDto salary = salaryService.getSalaryByYear(user.getUserId(), year);
            return ResponseEntity.ok(salary);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Salary Growth Trend (Graph)
     * GET /api/salaries/trend?baseCurrency=USD
     */
    @GetMapping("/trend")
    public ResponseEntity<List<Map<String, Object>>> getSalaryTrend(
            @RequestParam(value = "baseCurrency", defaultValue = "USD") String baseCurrency,
            @AuthenticationPrincipal CustomOAuth2User user) {
        
        try {
            List<Map<String, Object>> trend = salaryService.getSalaryTrend(user.getUserId(), baseCurrency);
            return ResponseEntity.ok(trend);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Latest Salary (Current Job)
     * GET /api/salaries/latest?baseCurrency=AED
     */
    @GetMapping("/latest")
    public ResponseEntity<SalaryDto> getLatestSalary(
            @RequestParam(value = "baseCurrency", defaultValue = "USD") String baseCurrency,
            @AuthenticationPrincipal CustomOAuth2User user) {
        
        try {
            SalaryDto salary = salaryService.getLatestSalary(user.getUserId(), baseCurrency);
            return ResponseEntity.ok(salary);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Update Salary Hike
     * PUT /api/salaries/{year}/hike
     */
    @PutMapping("/{year}/hike")
    public ResponseEntity<SalaryDto> updateSalaryHike(
            @PathVariable Integer year,
            @RequestParam BigDecimal hikePercentage,
            @AuthenticationPrincipal CustomOAuth2User user) {
        
        try {
            SalaryDto salary = salaryService.updateSalaryHike(user.getUserId(), year, hikePercentage);
            return ResponseEntity.ok(salary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Update Company Switch
     * POST /api/salaries/switch
     */
    @PostMapping("/switch")
    public ResponseEntity<SalaryDto> addCompanySwitch(
            @RequestBody SalaryDto salaryDto,
            @AuthenticationPrincipal CustomOAuth2User user) {
        
        try {
            SalaryDto salary = salaryService.addCompanySwitch(user.getUserId(), salaryDto);
            return ResponseEntity.ok(salary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Compare Salary Across Companies
     * GET /api/salaries/compare?baseCurrency=USD
     */
    @GetMapping("/compare")
    public ResponseEntity<List<Map<String, Object>>> compareSalaryAcrossCompanies(
            @RequestParam(value = "baseCurrency", defaultValue = "USD") String baseCurrency,
            @AuthenticationPrincipal CustomOAuth2User user) {
        
        try {
            List<Map<String, Object>> comparison = salaryService.compareSalaryAcrossCompanies(user.getUserId(), baseCurrency);
            return ResponseEntity.ok(comparison);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get All Salaries
     * GET /api/salaries
     */
    @GetMapping
    public ResponseEntity<List<SalaryDto>> getAllSalaries(@AuthenticationPrincipal CustomOAuth2User user) {
        try {
            List<SalaryDto> salaries = salaryService.getAllSalaries(user.getUserId());
            return ResponseEntity.ok(salaries);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
