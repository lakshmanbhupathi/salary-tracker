package com.lakshman.salary_tracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "salary_components")
public class SalaryComponent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(name = "component_name", nullable = false)
    private String componentName;
    
    @NotNull
    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false)
    private ComponentType componentType;
    
    @Column(name = "is_taxable")
    private Boolean isTaxable = true;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salary_id", nullable = false)
    private Salary salary;
    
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
    public SalaryComponent() {}
    
    public SalaryComponent(String componentName, BigDecimal amount, ComponentType componentType, Salary salary) {
        this.componentName = componentName;
        this.amount = amount;
        this.componentType = componentType;
        this.salary = salary;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getComponentName() {
        return componentName;
    }
    
    public void setComponentName(String componentName) {
        this.componentName = componentName;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public ComponentType getComponentType() {
        return componentType;
    }
    
    public void setComponentType(ComponentType componentType) {
        this.componentType = componentType;
    }
    
    public Boolean getIsTaxable() {
        return isTaxable;
    }
    
    public void setIsTaxable(Boolean isTaxable) {
        this.isTaxable = isTaxable;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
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
    
    public Salary getSalary() {
        return salary;
    }
    
    public void setSalary(Salary salary) {
        this.salary = salary;
    }
    
    public enum ComponentType {
        FIXED, VARIABLE, BONUS, ALLOWANCE, DEDUCTION, BENEFIT
    }
}
