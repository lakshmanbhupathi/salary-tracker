package com.lakshman.salary_tracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "salaries")
public class Salary {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @Column(name = "year", nullable = false)
    private Integer year;
    
    @NotNull
    @Column(name = "fixed_ctc", nullable = false, precision = 19, scale = 2)
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal fixedCtc;
    
    @Column(name = "variable", precision = 19, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal variable = BigDecimal.ZERO;
    
    @Column(name = "deductions", precision = 19, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal deductions = BigDecimal.ZERO;
    
    @NotNull
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;
    
    @Column(name = "base_currency", length = 3)
    private String baseCurrency = "USD";
    
    @Column(name = "converted_amount", precision = 19, scale = 2)
    private BigDecimal convertedAmount;
    
    @Column(name = "exchange_rate", precision = 10, scale = 6)
    private BigDecimal exchangeRate;
    
    @Column(name = "is_current_job")
    private Boolean isCurrentJob = false;
    
    @Column(name = "hike_percentage", precision = 5, scale = 2)
    private BigDecimal hikePercentage;
    
    @Column(name = "notes")
    private String notes;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @OneToMany(mappedBy = "salary", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<SalaryComponent> components;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Constructors
    public Salary() {}
    
    public Salary(Integer year, BigDecimal fixedCtc, String currency, User user, Company company) {
        this.year = year;
        this.fixedCtc = fixedCtc;
        this.currency = currency;
        this.user = user;
        this.company = company;
    }
    
    // Helper methods
    public BigDecimal getFullCtc() {
        return fixedCtc.add(variable != null ? variable : BigDecimal.ZERO);
    }
    
    public BigDecimal getNetSalary() {
        return getFullCtc().subtract(deductions != null ? deductions : BigDecimal.ZERO);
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
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Company getCompany() {
        return company;
    }
    
    public void setCompany(Company company) {
        this.company = company;
    }
    
    public Set<SalaryComponent> getComponents() {
        return components;
    }
    
    public void setComponents(Set<SalaryComponent> components) {
        this.components = components;
    }
}
