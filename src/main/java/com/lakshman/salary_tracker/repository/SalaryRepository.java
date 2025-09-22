package com.lakshman.salary_tracker.repository;

import com.lakshman.salary_tracker.entity.Salary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalaryRepository extends JpaRepository<Salary, Long> {
    
    List<Salary> findByUserIdOrderByYearDesc(Long userId);
    
    List<Salary> findByUserIdAndYear(Long userId, Integer year);
    
    Optional<Salary> findByUserIdAndYearAndCompanyId(Long userId, Integer year, Long companyId);
    
    @Query("SELECT s FROM Salary s WHERE s.user.id = :userId AND s.year = :year")
    Optional<Salary> findSalaryByUserAndYear(@Param("userId") Long userId, @Param("year") Integer year);
    
    @Query("SELECT s FROM Salary s WHERE s.user.id = :userId ORDER BY s.year DESC")
    List<Salary> findSalariesByUserOrderByYearDesc(@Param("userId") Long userId);
    
    @Query("SELECT s FROM Salary s WHERE s.user.id = :userId AND s.isCurrentJob = true")
    Optional<Salary> findCurrentJobSalaryByUser(@Param("userId") Long userId);
    
    @Query("SELECT s FROM Salary s WHERE s.user.id = :userId ORDER BY s.year ASC")
    List<Salary> findSalaryTrendByUser(@Param("userId") Long userId);
    
    // Removed problematic method - using findSalaryTrendByUser instead
    
    List<Salary> findByUserId(Long userId);
    
    long countByUserIdAndYear(Long userId, Integer year);
    
    Optional<Integer> findLatestYearByUserId(Long userId);
}
