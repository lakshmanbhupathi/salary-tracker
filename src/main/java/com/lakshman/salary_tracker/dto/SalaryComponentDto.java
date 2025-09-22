package com.lakshman.salary_tracker.dto;

import com.lakshman.salary_tracker.entity.SalaryComponent;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SalaryComponentDto {
    private Long id;
    private String componentName;
    private BigDecimal amount;
    private SalaryComponent.ComponentType componentType;
    private Boolean isTaxable;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Constructors
    public SalaryComponentDto() {}
    
    public SalaryComponentDto(SalaryComponent component) {
        this.id = component.getId();
        this.componentName = component.getComponentName();
        this.amount = component.getAmount();
        this.componentType = component.getComponentType();
        this.isTaxable = component.getIsTaxable();
        this.description = component.getDescription();
        this.createdAt = component.getCreatedAt();
        this.updatedAt = component.getUpdatedAt();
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
    
    public SalaryComponent.ComponentType getComponentType() {
        return componentType;
    }
    
    public void setComponentType(SalaryComponent.ComponentType componentType) {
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
}
