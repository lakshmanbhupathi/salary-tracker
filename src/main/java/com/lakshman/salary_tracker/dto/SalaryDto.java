package com.lakshman.salary_tracker.dto;

import com.lakshman.salary_tracker.entity.Salary;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class SalaryDto {
    private Long id;
    private Integer year;
    private BigDecimal fixedCtc;
    private BigDecimal variable;
    private BigDecimal deductions;
    private String currency;
    private String baseCurrency;
    private BigDecimal convertedAmount;
    private BigDecimal exchangeRate;
    private Boolean isCurrentJob;
    private BigDecimal hikePercentage;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private CompanyDto company;
    private List<SalaryComponentDto> components;
    
    // Constructors
    public SalaryDto() {}
    
    public SalaryDto(Salary salary) {
        this.id = salary.getId();
        this.year = salary.getYear();
        this.fixedCtc = salary.getFixedCtc();
        this.variable = salary.getVariable();
        this.deductions = salary.getDeductions();
        this.currency = salary.getCurrency();
        this.baseCurrency = salary.getBaseCurrency();
        this.convertedAmount = salary.getConvertedAmount();
        this.exchangeRate = salary.getExchangeRate();
        this.isCurrentJob = salary.getIsCurrentJob();
        this.hikePercentage = salary.getHikePercentage();
        this.notes = salary.getNotes();
        this.createdAt = salary.getCreatedAt();
        this.updatedAt = salary.getUpdatedAt();
        this.company = salary.getCompany() != null ? new CompanyDto(salary.getCompany()) : null;
        this.components = salary.getComponents() != null ? 
            salary.getComponents().stream()
                .map(SalaryComponentDto::new)
                .collect(Collectors.toList()) : null;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Integer getYear() {
        return year;
    }
    
    public void setYear(Integer year) {
        this.year = year;
    }
    
    public BigDecimal getFixedCtc() {
        return fixedCtc;
    }
    
    public void setFixedCtc(BigDecimal fixedCtc) {
        this.fixedCtc = fixedCtc;
    }
    
    public BigDecimal getVariable() {
        return variable;
    }
    
    public void setVariable(BigDecimal variable) {
        this.variable = variable;
    }
    
    public BigDecimal getDeductions() {
        return deductions;
    }
    
    public void setDeductions(BigDecimal deductions) {
        this.deductions = deductions;
    }
    
    public String getCurrency() {
        return currency;
    }
    
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    public String getBaseCurrency() {
        return baseCurrency;
    }
    
    public void setBaseCurrency(String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }
    
    public BigDecimal getConvertedAmount() {
        return convertedAmount;
    }
    
    public void setConvertedAmount(BigDecimal convertedAmount) {
        this.convertedAmount = convertedAmount;
    }
    
    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }
    
    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }
    
    public Boolean getIsCurrentJob() {
        return isCurrentJob;
    }
    
    public void setIsCurrentJob(Boolean isCurrentJob) {
        this.isCurrentJob = isCurrentJob;
    }
    
    public BigDecimal getHikePercentage() {
        return hikePercentage;
    }
    
    public void setHikePercentage(BigDecimal hikePercentage) {
        this.hikePercentage = hikePercentage;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public CompanyDto getCompany() {
        return company;
    }
    
    public void setCompany(CompanyDto company) {
        this.company = company;
    }
    
    public List<SalaryComponentDto> getComponents() {
        return components;
    }
    
    public void setComponents(List<SalaryComponentDto> components) {
        this.components = components;
    }
    
    // Helper methods
    public BigDecimal getFullCtc() {
        return fixedCtc.add(variable != null ? variable : BigDecimal.ZERO);
    }
    
    public BigDecimal getNetSalary() {
        return getFullCtc().subtract(deductions != null ? deductions : BigDecimal.ZERO);
    }
}
