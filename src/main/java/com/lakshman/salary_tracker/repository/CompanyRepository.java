package com.lakshman.salary_tracker.repository;

import com.lakshman.salary_tracker.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    
    Optional<Company> findByName(String name);
    
    List<Company> findByNameContainingIgnoreCase(String name);
    
    @Query("SELECT c FROM Company c WHERE LOWER(c.name) = LOWER(:name)")
    Optional<Company> findByNameIgnoreCase(@Param("name") String name);
    
    @Query("SELECT DISTINCT c FROM Company c JOIN c.salaries s WHERE s.user.id = :userId ORDER BY c.name")
    List<Company> findCompaniesByUserId(@Param("userId") Long userId);
}
