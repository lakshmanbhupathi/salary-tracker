package com.lakshman.salary_tracker.dto;

import com.lakshman.salary_tracker.entity.Company;

public class CompanyDto {
    private Long id;
    private String name;
    private String industry;
    private String location;
    private String website;
    
    // Constructors
    public CompanyDto() {}
    
    public CompanyDto(Company company) {
        this.id = company.getId();
        this.name = company.getName();
        this.industry = company.getIndustry();
        this.location = company.getLocation();
        this.website = company.getWebsite();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getIndustry() {
        return industry;
    }
    
    public void setIndustry(String industry) {
        this.industry = industry;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getWebsite() {
        return website;
    }
    
    public void setWebsite(String website) {
        this.website = website;
    }
}
