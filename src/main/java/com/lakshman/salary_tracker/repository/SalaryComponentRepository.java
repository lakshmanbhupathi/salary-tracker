package com.lakshman.salary_tracker.repository;

import com.lakshman.salary_tracker.entity.SalaryComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalaryComponentRepository extends JpaRepository<SalaryComponent, Long> {
    
    List<SalaryComponent> findBySalaryId(Long salaryId);
    
    List<SalaryComponent> findBySalaryIdAndComponentType(Long salaryId, SalaryComponent.ComponentType componentType);
    
    @Query("SELECT sc FROM SalaryComponent sc WHERE sc.salary.id = :salaryId ORDER BY sc.componentType, sc.componentName")
    List<SalaryComponent> findBySalaryIdOrderByTypeAndName(@Param("salaryId") Long salaryId);
    
    @Query("SELECT sc FROM SalaryComponent sc WHERE sc.salary.user.id = :userId AND sc.salary.year = :year")
    List<SalaryComponent> findByUserIdAndYear(@Param("userId") Long userId, @Param("year") Integer year);
}
