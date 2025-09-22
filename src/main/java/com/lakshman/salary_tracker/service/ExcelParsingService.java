package com.lakshman.salary_tracker.service;

import com.lakshman.salary_tracker.dto.CompanyDto;
import com.lakshman.salary_tracker.dto.SalaryComponentDto;
import com.lakshman.salary_tracker.dto.SalaryDto;
import com.lakshman.salary_tracker.entity.SalaryComponent;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelParsingService {
    
    /**
     * Parse Excel file containing salary data
     * Expected format: Each sheet represents a year, with columns for company, fixed CTC, variable, deductions, currency, etc.
     */
    public List<SalaryDto> parseSalaryExcel(MultipartFile file) {
        List<SalaryDto> salaryData = new ArrayList<>();
        
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            int numberOfSheets = workbook.getNumberOfSheets();
            
            for (int i = 0; i < numberOfSheets; i++) {
                Sheet sheet = workbook.getSheetAt(i);
                String sheetName = sheet.getSheetName();
                
                // Extract year from sheet name (assuming format like "2021", "2022", etc.)
                Integer year = extractYearFromSheetName(sheetName);
                if (year == null) {
                    continue; // Skip sheets that don't represent years
                }
                
                // Parse salary data from this sheet
                List<SalaryDto> yearSalaries = parseYearSheet(sheet, year);
                salaryData.addAll(yearSalaries);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error parsing Excel file: " + e.getMessage(), e);
        }
        
        return salaryData;
    }
    
    /**
     * Parse a single year sheet
     */
    private List<SalaryDto> parseYearSheet(Sheet sheet, Integer year) {
        List<SalaryDto> salaries = new ArrayList<>();
        
        // Skip if sheet is empty
        if (sheet.getLastRowNum() < 1) {
            return salaries;
        }
        
        // Get header row
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            return salaries;
        }
        
        // Find column indices
        int companyCol = findColumnIndex(headerRow, "company", "company name", "employer");
        int fixedCtcCol = findColumnIndex(headerRow, "fixed ctc", "fixed", "base salary", "ctc");
        int variableCol = findColumnIndex(headerRow, "variable", "bonus", "incentive");
        int deductionsCol = findColumnIndex(headerRow, "deductions", "tax", "pf", "provident fund");
        int currencyCol = findColumnIndex(headerRow, "currency", "curr");
        int notesCol = findColumnIndex(headerRow, "notes", "comments", "remarks");
        
        // Parse data rows
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;
            
            try {
                SalaryDto salary = parseSalaryRow(row, year, companyCol, fixedCtcCol, variableCol, 
                    deductionsCol, currencyCol, notesCol);
                if (salary != null) {
                    salaries.add(salary);
                }
            } catch (Exception e) {
                // Log error but continue processing other rows
                System.err.println("Error parsing row " + (rowIndex + 1) + ": " + e.getMessage());
            }
        }
        
        return salaries;
    }
    
    /**
     * Parse a single salary row
     */
    private SalaryDto parseSalaryRow(Row row, Integer year, int companyCol, int fixedCtcCol, 
                                   int variableCol, int deductionsCol, int currencyCol, int notesCol) {
        
        // Get company name
        String companyName = getCellValueAsString(row.getCell(companyCol));
        if (companyName == null || companyName.trim().isEmpty()) {
            return null; // Skip rows without company name
        }
        
        // Get fixed CTC
        BigDecimal fixedCtc = getCellValueAsBigDecimal(row.getCell(fixedCtcCol));
        if (fixedCtc == null || fixedCtc.compareTo(BigDecimal.ZERO) <= 0) {
            return null; // Skip rows without valid fixed CTC
        }
        
        // Get variable amount
        BigDecimal variable = getCellValueAsBigDecimal(row.getCell(variableCol));
        if (variable == null) {
            variable = BigDecimal.ZERO;
        }
        
        // Get deductions
        BigDecimal deductions = getCellValueAsBigDecimal(row.getCell(deductionsCol));
        if (deductions == null) {
            deductions = BigDecimal.ZERO;
        }
        
        // Get currency
        String currency = getCellValueAsString(row.getCell(currencyCol));
        if (currency == null || currency.trim().isEmpty()) {
            currency = "USD"; // Default currency
        }
        
        // Get notes
        String notes = getCellValueAsString(row.getCell(notesCol));
        
        // Create salary DTO
        SalaryDto salary = new SalaryDto();
        salary.setYear(year);
        salary.setFixedCtc(fixedCtc);
        salary.setVariable(variable);
        salary.setDeductions(deductions);
        salary.setCurrency(currency.toUpperCase());
        salary.setNotes(notes);
        
        // Create company DTO
        CompanyDto company = new CompanyDto();
        company.setName(companyName.trim());
        salary.setCompany(company);
        
        return salary;
    }
    
    /**
     * Find column index by header name (case-insensitive)
     */
    private int findColumnIndex(Row headerRow, String... possibleNames) {
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            if (cell != null) {
                String cellValue = getCellValueAsString(cell).toLowerCase().trim();
                for (String name : possibleNames) {
                    if (cellValue.contains(name.toLowerCase())) {
                        return i;
                    }
                }
            }
        }
        return -1; // Column not found
    }
    
    /**
     * Extract year from sheet name
     */
    private Integer extractYearFromSheetName(String sheetName) {
        try {
            // Try to extract 4-digit year
            String yearStr = sheetName.replaceAll("[^0-9]", "");
            if (yearStr.length() >= 4) {
                return Integer.parseInt(yearStr.substring(0, 4));
            }
        } catch (NumberFormatException e) {
            // Ignore and return null
        }
        return null;
    }
    
    /**
     * Get cell value as string
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return null;
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }
    
    /**
     * Get cell value as BigDecimal
     */
    private BigDecimal getCellValueAsBigDecimal(Cell cell) {
        if (cell == null) {
            return null;
        }
        
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return BigDecimal.valueOf(cell.getNumericCellValue());
                case STRING:
                    String stringValue = cell.getStringCellValue().trim();
                    if (stringValue.isEmpty()) {
                        return null;
                    }
                    // Remove currency symbols and commas
                    stringValue = stringValue.replaceAll("[^0-9.-]", "");
                    return new BigDecimal(stringValue);
                case FORMULA:
                    // Try to evaluate formula
                    return BigDecimal.valueOf(cell.getNumericCellValue());
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
