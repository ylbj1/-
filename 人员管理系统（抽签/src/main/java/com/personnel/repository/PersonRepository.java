package com.personnel.repository;

import com.personnel.entity.Person;
import com.personnel.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PersonRepository extends JpaRepository<Person, Long>, JpaSpecificationExecutor<Person> {
    long countByIsActiveTrue();
    
    long countByCreateByIdAndIsActiveTrue(Long createById);
    
    @Query(value = "SELECT COUNT(*) FROM person_info p WHERE p.create_by = :userId AND p.is_active = true " +
            "AND YEAR(p.create_time) = YEAR(CURDATE()) AND MONTH(p.create_time) = MONTH(CURDATE())", nativeQuery = true)
    long countCurrentMonthByCreator(@Param("userId") Long userId);
    
    @Query("SELECT p FROM Person p WHERE p.isActive = true AND (p.name LIKE %:keyword% OR p.phone LIKE %:keyword% OR p.email LIKE %:keyword%)")
    List<Person> findByKeyword(@Param("keyword") String keyword);
    
    List<Person> findByCategoryAndIsActiveTrue(Category category);
    
    List<Person> findByTitleAndIsActiveTrue(String title);
    
    List<Person> findByStatusAndIsActiveTrue(String status);
    
    @Query(value = "SELECT * FROM person_info WHERE is_active = true ORDER BY RAND() LIMIT :count", nativeQuery = true)
    List<Person> findRandomPersons(@Param("count") Integer count);

    @Query("SELECT DISTINCT p.department FROM Person p WHERE p.isActive = true AND p.department IS NOT NULL AND p.department <> '' ORDER BY p.department")
    List<String> findDistinctDepartments();

    @Query("SELECT DISTINCT p.title FROM Person p WHERE p.isActive = true AND p.title IS NOT NULL AND p.title <> '' ORDER BY p.title")
    List<String> findDistinctTitles();

    @Query("SELECT DISTINCT p.specialty FROM Person p WHERE p.isActive = true AND p.specialty IS NOT NULL AND p.specialty <> '' ORDER BY p.specialty")
    List<String> findDistinctSpecialties();
}