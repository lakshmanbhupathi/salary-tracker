package com.lakshman.salary_tracker.service;

import com.lakshman.salary_tracker.dto.SalaryDto;
import com.lakshman.salary_tracker.entity.*;
import com.lakshman.salary_tracker.repository.CompanyRepository;
import com.lakshman.salary_tracker.repository.SalaryComponentRepository;
import com.lakshman.salary_tracker.repository.SalaryRepository;
import com.lakshman.salary_tracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class SalaryService {
    
    @Autowired
    private SalaryRepository salaryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CompanyRepository companyRepository;
    
    @Autowired
    private SalaryComponentRepository salaryComponentRepository;
    
    @Autowired
    private CurrencyConversionService currencyConversionService;
    
    @Autowired
    private ExcelParsingService excelParsingService;
    
    /**
     * Upload and parse Excel file with salary data
     */
    public List<SalaryDto> uploadSalaryExcel(MultipartFile file, Long userId, String baseCurrency) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<SalaryDto> salaryData = excelParsingService.parseSalaryExcel(file);
        
        List<Salary> savedSalaries = new ArrayList<>();
        
        for (SalaryDto salaryDto : salaryData) {
            // Find or create company
            Company company = findOrCreateCompany(salaryDto.getCompany().getName());
            
            // Create salary entity
            Salary salary = new Salary();
            salary.setYear(salaryDto.getYear());
            salary.setFixedCtc(salaryDto.getFixedCtc());
            salary.setVariable(salaryDto.getVariable());
            salary.setDeductions(salaryDto.getDeductions());
            salary.setCurrency(salaryDto.getCurrency());
            salary.setBaseCurrency(baseCurrency);
            salary.setUser(user);
            salary.setCompany(company);
            salary.setNotes(salaryDto.getNotes());
            
            // Convert currency if needed
            if (!salaryDto.getCurrency().equals(baseCurrency)) {
                BigDecimal convertedAmount = currencyConversionService.convertCurrency(
                    salary.getFixedCtc().add(salary.getVariable() != null ? salary.getVariable() : BigDecimal.ZERO),
                    salaryDto.getCurrency(),
                    baseCurrency
                );
                salary.setConvertedAmount(convertedAmount);
                salary.setExchangeRate(currencyConversionService.getExchangeRate(
                    salaryDto.getCurrency(), baseCurrency));
            } else {
                salary.setConvertedAmount(salary.getFixedCtc().add(salary.getVariable() != null ? salary.getVariable() : BigDecimal.ZERO));
                salary.setExchangeRate(BigDecimal.ONE);
            }
            
            // Mark as current job if it's the latest year
            Integer latestYear = salaryRepository.findLatestYearByUserId(userId).orElse(0);
            if (salaryDto.getYear() >= latestYear) {
                salary.setIsCurrentJob(true);
                // Mark other salaries as not current job
                salaryRepository.findByUserIdOrderByYearDesc(userId).stream()
                    .filter(s -> s.getIsCurrentJob() != null && s.getIsCurrentJob())
                    .forEach(s -> {
                        s.setIsCurrentJob(false);
                        salaryRepository.save(s);
                    });
            }
            
            savedSalaries.add(salaryRepository.save(salary));
        }
        
        return savedSalaries.stream()
            .map(SalaryDto::new)
            .collect(Collectors.toList());
    }
    
    /**
     * Get salary details for a specific year
     */
    public SalaryDto getSalaryByYear(Long userId, Integer year) {
        Salary salary = salaryRepository.findSalaryByUserAndYear(userId, year)
            .orElseThrow(() -> new RuntimeException("Salary not found for year: " + year));
        
        return new SalaryDto(salary);
    }
    
    /**
     * Get salary trend data for chart visualization
     */
    public List<Map<String, Object>> getSalaryTrend(Long userId, String baseCurrency) {
        List<Salary> salaries = salaryRepository.findByUserId(userId);
        
        // Convert currencies if needed
        for (Salary salary : salaries) {
            if (!salary.getCurrency().equals(baseCurrency)) {
                BigDecimal convertedAmount = currencyConversionService.convertCurrency(
                    salary.getFixedCtc().add(salary.getVariable() != null ? salary.getVariable() : BigDecimal.ZERO),
                    salary.getCurrency(),
                    baseCurrency
                );
                salary.setConvertedAmount(convertedAmount);
                salary.setBaseCurrency(baseCurrency);
            }
        }
        
        return salaries.stream()
            .sorted((a, b) -> a.getYear().compareTo(b.getYear()))
            .map(salary -> {
                Map<String, Object> trendData = new HashMap<>();
                trendData.put("year", salary.getYear());
                trendData.put("fixedCTC", salary.getFixedCtc());
                trendData.put("variable", salary.getVariable() != null ? salary.getVariable() : BigDecimal.ZERO);
                trendData.put("fullCTC", salary.getFixedCtc().add(salary.getVariable() != null ? salary.getVariable() : BigDecimal.ZERO));
                trendData.put("deductions", salary.getDeductions() != null ? salary.getDeductions() : BigDecimal.ZERO);
                trendData.put("currency", salary.getCurrency());
                trendData.put("convertedAmount", salary.getConvertedAmount());
                trendData.put("company", salary.getCompany().getName());
                return trendData;
            })
            .collect(Collectors.toList());
    }
    
    /**
     * Get latest salary (current job)
     */
    public SalaryDto getLatestSalary(Long userId, String baseCurrency) {
        Salary salary = salaryRepository.findCurrentJobSalaryByUser(userId)
            .orElseThrow(() -> new RuntimeException("No current job salary found"));
        
        // Convert to requested base currency if different
        if (!salary.getBaseCurrency().equals(baseCurrency)) {
            BigDecimal convertedAmount = currencyConversionService.convertCurrency(
                salary.getFixedCtc().add(salary.getVariable() != null ? salary.getVariable() : BigDecimal.ZERO),
                salary.getCurrency(),
                baseCurrency
            );
            salary.setConvertedAmount(convertedAmount);
            salary.setBaseCurrency(baseCurrency);
            salary.setExchangeRate(currencyConversionService.getExchangeRate(
                salary.getCurrency(), baseCurrency));
        }
        
        return new SalaryDto(salary);
    }
    
    /**
     * Update salary hike for a specific year
     */
    public SalaryDto updateSalaryHike(Long userId, Integer year, BigDecimal hikePercentage) {
        Salary salary = salaryRepository.findSalaryByUserAndYear(userId, year)
            .orElseThrow(() -> new RuntimeException("Salary not found for year: " + year));
        
        // Calculate new amounts
        BigDecimal hikeMultiplier = BigDecimal.ONE.add(hikePercentage.divide(new BigDecimal("100")));
        salary.setFixedCtc(salary.getFixedCtc().multiply(hikeMultiplier));
        if (salary.getVariable() != null) {
            salary.setVariable(salary.getVariable().multiply(hikeMultiplier));
        }
        salary.setHikePercentage(hikePercentage);
        
        // Recalculate converted amount
        BigDecimal convertedAmount = currencyConversionService.convertCurrency(
            salary.getFixedCtc().add(salary.getVariable() != null ? salary.getVariable() : BigDecimal.ZERO),
            salary.getCurrency(),
            salary.getBaseCurrency()
        );
        salary.setConvertedAmount(convertedAmount);
        
        return new SalaryDto(salaryRepository.save(salary));
    }
    
    /**
     * Add new salary record when switching companies
     */
    public SalaryDto addCompanySwitch(Long userId, SalaryDto salaryDto) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Company company = findOrCreateCompany(salaryDto.getCompany().getName());
        
        // Mark all previous salaries as not current job
        salaryRepository.findByUserIdOrderByYearDesc(userId).stream()
            .filter(s -> s.getIsCurrentJob() != null && s.getIsCurrentJob())
            .forEach(s -> {
                s.setIsCurrentJob(false);
                salaryRepository.save(s);
            });
        
        // Create new salary record
        Salary salary = new Salary();
        salary.setYear(salaryDto.getYear());
        salary.setFixedCtc(salaryDto.getFixedCtc());
        salary.setVariable(salaryDto.getVariable());
        salary.setDeductions(salaryDto.getDeductions());
        salary.setCurrency(salaryDto.getCurrency());
        salary.setBaseCurrency(salaryDto.getBaseCurrency());
        salary.setUser(user);
        salary.setCompany(company);
        salary.setNotes(salaryDto.getNotes());
        salary.setIsCurrentJob(true);
        
        // Convert currency
        BigDecimal convertedAmount = currencyConversionService.convertCurrency(
            salary.getFixedCtc().add(salary.getVariable() != null ? salary.getVariable() : BigDecimal.ZERO),
            salary.getCurrency(),
            salary.getBaseCurrency()
        );
        salary.setConvertedAmount(convertedAmount);
        salary.setExchangeRate(currencyConversionService.getExchangeRate(
            salary.getCurrency(), salary.getBaseCurrency()));
        
        return new SalaryDto(salaryRepository.save(salary));
    }
    
    /**
     * Compare salary across companies
     */
    public List<Map<String, Object>> compareSalaryAcrossCompanies(Long userId, String baseCurrency) {
        List<Salary> salaries = salaryRepository.findByUserId(userId);
        
        // Group by company and calculate average
        Map<String, List<Salary>> companySalaries = salaries.stream()
            .collect(Collectors.groupingBy(salary -> salary.getCompany().getName()));
        
        return companySalaries.entrySet().stream()
            .map(entry -> {
                Map<String, Object> comparison = new HashMap<>();
                String companyName = entry.getKey();
                List<Salary> companySalaryList = entry.getValue();
                
                // Calculate average converted amount
                BigDecimal averageSalary = companySalaryList.stream()
                    .map(salary -> salary.getConvertedAmount() != null ? salary.getConvertedAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(companySalaryList.size()), 2, RoundingMode.HALF_UP);
                
                comparison.put("company", companyName);
                comparison.put("averageSalary", averageSalary);
                comparison.put("baseCurrency", baseCurrency);
                return comparison;
            })
            .sorted((a, b) -> ((BigDecimal) b.get("averageSalary")).compareTo((BigDecimal) a.get("averageSalary")))
            .collect(Collectors.toList());
    }
    
    /**
     * Get all salaries for a user
     */
    public List<SalaryDto> getAllSalaries(Long userId) {
        return salaryRepository.findByUserIdOrderByYearDesc(userId).stream()
            .map(SalaryDto::new)
            .collect(Collectors.toList());
    }
    
    /**
     * Helper method to find or create company
     */
    private Company findOrCreateCompany(String companyName) {
        return companyRepository.findByNameIgnoreCase(companyName)
            .orElseGet(() -> {
                Company company = new Company();
                company.setName(companyName);
                return companyRepository.save(company);
            });
    }
}
