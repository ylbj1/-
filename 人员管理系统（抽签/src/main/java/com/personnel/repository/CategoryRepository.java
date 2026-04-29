package com.personnel.repository;

import com.personnel.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByIsActiveTrueOrderBySortAsc();
    Category findByName(String name);
    long countByIsActiveTrue();
}