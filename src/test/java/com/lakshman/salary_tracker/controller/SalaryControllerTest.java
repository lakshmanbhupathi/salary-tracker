package com.lakshman.salary_tracker.controller;

import com.lakshman.salary_tracker.config.CustomOAuth2User;
import com.lakshman.salary_tracker.dto.SalaryDto;
import com.lakshman.salary_tracker.entity.User;
import com.lakshman.salary_tracker.service.SalaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalaryControllerTest {
    
    @Mock
    private SalaryService salaryService;
    
    @InjectMocks
    private SalaryController salaryController;
    
    private CustomOAuth2User testUser;
    private SalaryDto testSalaryDto;
    
    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setName("Test User");
        
        testUser = new CustomOAuth2User(null, user);
        
        testSalaryDto = new SalaryDto();
        testSalaryDto.setId(1L);
        testSalaryDto.setYear(2023);
        testSalaryDto.setFixedCtc(new BigDecimal("100000"));
        testSalaryDto.setVariable(new BigDecimal("10000"));
        testSalaryDto.setCurrency("USD");
    }
    
    @Test
    void testGetSalaryByYear_Success() {
        when(salaryService.getSalaryByYear(1L, 2023))
            .thenReturn(testSalaryDto);
        
        ResponseEntity<SalaryDto> response = salaryController.getSalaryByYear(2023, testUser);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2023, response.getBody().getYear());
    }
    
    @Test
    void testGetSalaryByYear_NotFound() {
        when(salaryService.getSalaryByYear(1L, 2023))
            .thenThrow(new RuntimeException("Salary not found"));
        
        ResponseEntity<SalaryDto> response = salaryController.getSalaryByYear(2023, testUser);
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
    
    @Test
    void testGetSalaryTrend_Success() {
        List<Map<String, Object>> trendData = Arrays.asList(
            Map.of("year", 2023, "fixedCTC", 100000, "variable", 10000)
        );
        when(salaryService.getSalaryTrend(1L, "USD"))
            .thenReturn(trendData);
        
        ResponseEntity<List<Map<String, Object>>> response = 
            salaryController.getSalaryTrend("USD", testUser);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }
    
    @Test
    void testGetLatestSalary_Success() {
        when(salaryService.getLatestSalary(1L, "USD"))
            .thenReturn(testSalaryDto);
        
        ResponseEntity<SalaryDto> response = salaryController.getLatestSalary("USD", testUser);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
    
    @Test
    void testUpdateSalaryHike_Success() {
        when(salaryService.updateSalaryHike(1L, 2023, new BigDecimal("10")))
            .thenReturn(testSalaryDto);
        
        ResponseEntity<SalaryDto> response = salaryController.updateSalaryHike(2023, new BigDecimal("10"), testUser);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
    
    @Test
    void testAddCompanySwitch_Success() {
        when(salaryService.addCompanySwitch(1L, testSalaryDto))
            .thenReturn(testSalaryDto);
        
        ResponseEntity<SalaryDto> response = salaryController.addCompanySwitch(testSalaryDto, testUser);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
    
    @Test
    void testCompareSalaryAcrossCompanies_Success() {
        List<Map<String, Object>> comparisonData = Arrays.asList(
            Map.of("company", "Company A", "averageSalary", 100000)
        );
        when(salaryService.compareSalaryAcrossCompanies(1L, "USD"))
            .thenReturn(comparisonData);
        
        ResponseEntity<List<Map<String, Object>>> response = 
            salaryController.compareSalaryAcrossCompanies("USD", testUser);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }
    
    @Test
    void testGetAllSalaries_Success() {
        List<SalaryDto> salaries = Arrays.asList(testSalaryDto);
        when(salaryService.getAllSalaries(1L))
            .thenReturn(salaries);
        
        ResponseEntity<List<SalaryDto>> response = salaryController.getAllSalaries(testUser);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }
}
