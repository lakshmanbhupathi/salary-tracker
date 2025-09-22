//package com.lakshman.salary_tracker.integration;
//
//import com.lakshman.salary_tracker.entity.Company;
//import com.lakshman.salary_tracker.entity.Salary;
//import com.lakshman.salary_tracker.entity.User;
//import com.lakshman.salary_tracker.repository.CompanyRepository;
//import com.lakshman.salary_tracker.repository.SalaryRepository;
//import com.lakshman.salary_tracker.repository.UserRepository;
//import com.lakshman.salary_tracker.service.CurrencyConversionService;
//import com.lakshman.salary_tracker.service.SalaryService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.util.List;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringBootTest
//@ActiveProfiles("test")
//@Transactional
//class SalaryTrackerIntegrationTest {
//
//    @Autowired
//    private SalaryService salaryService;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private CompanyRepository companyRepository;
//
//    @Autowired
//    private SalaryRepository salaryRepository;
//
//    @Autowired
//    private CurrencyConversionService currencyConversionService;
//
//    private User testUser;
//    private Company testCompany;
//
//    @BeforeEach
//    void setUp() {
//        // Create test user
//        testUser = new User();
//        testUser.setEmail("test@example.com");
//        testUser.setName("Test User");
//        testUser.setGoogleId("test-google-id");
//        testUser = userRepository.save(testUser);
//
//        // Create test company
//        testCompany = new Company();
//        testCompany.setName("Test Company");
//        testCompany = companyRepository.save(testCompany);
//    }
//
//    @Test
//    void testCompleteSalaryWorkflow() {
//        // Test currency conversion
//        BigDecimal convertedAmount = currencyConversionService.convertCurrency(
//            new BigDecimal("1000"), "USD", "EUR");
//        assertTrue(convertedAmount.compareTo(BigDecimal.ZERO) > 0);
//
//        // Test salary creation
//        Salary salary = new Salary();
//        salary.setYear(2023);
//        salary.setFixedCtc(new BigDecimal("100000"));
//        salary.setVariable(new BigDecimal("10000"));
//        salary.setCurrency("USD");
//        salary.setUser(testUser);
//        salary.setCompany(testCompany);
//        salary.setIsCurrentJob(true);
//
//        salary = salaryRepository.save(salary);
//        assertNotNull(salary.getId());
//
//        // Test salary retrieval
//        List<Salary> userSalaries = salaryRepository.findByUserIdOrderByYearDesc(testUser.getId());
//        assertEquals(1, userSalaries.size());
//        assertEquals(2023, userSalaries.get(0).getYear());
//    }
//
//    @Test
//    void testCurrencyConversionService() {
//        // Test same currency
//        BigDecimal sameCurrency = currencyConversionService.convertCurrency(
//            new BigDecimal("1000"), "USD", "USD");
//        assertEquals(new BigDecimal("1000"), sameCurrency);
//
//        // Test different currencies
//        BigDecimal usdToEur = currencyConversionService.convertCurrency(
//            new BigDecimal("1000"), "USD", "EUR");
//        assertTrue(usdToEur.compareTo(BigDecimal.ZERO) > 0);
//
//        // Test exchange rate
//        BigDecimal rate = currencyConversionService.getExchangeRate("USD", "EUR");
//        assertTrue(rate.compareTo(BigDecimal.ZERO) > 0);
//
//        // Test currency support
//        assertTrue(currencyConversionService.isCurrencySupported("USD"));
//        assertTrue(currencyConversionService.isCurrencySupported("EUR"));
//        assertFalse(currencyConversionService.isCurrencySupported("XYZ"));
//    }
//
//    @Test
//    void testSalaryHikeCalculation() {
//        // Create initial salary
//        Salary salary = new Salary();
//        salary.setYear(2023);
//        salary.setFixedCtc(new BigDecimal("100000"));
//        salary.setVariable(new BigDecimal("10000"));
//        salary.setCurrency("USD");
//        salary.setUser(testUser);
//        salary.setCompany(testCompany);
//        salary = salaryRepository.save(salary);
//
//        // Test hike calculation
//        BigDecimal hikePercentage = new BigDecimal("10");
//        BigDecimal hikeMultiplier = BigDecimal.ONE.add(hikePercentage.divide(new BigDecimal("100")));
//        BigDecimal newFixedCtc = salary.getFixedCtc().multiply(hikeMultiplier);
//        BigDecimal newVariable = salary.getVariable().multiply(hikeMultiplier);
//
//        assertEquals(new BigDecimal("110000"), newFixedCtc);
//        assertEquals(new BigDecimal("11000"), newVariable);
//    }
//}
