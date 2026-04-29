package com.personnel.repository;

import com.personnel.entity.ExtractionRecord;
import com.personnel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExtractionRecordRepository extends JpaRepository<ExtractionRecord, Long> {
    List<ExtractionRecord> findByCreatedByOrderByExtractionTimeDesc(User user);
    List<ExtractionRecord> findByExtractionTypeOrderByExtractionTimeDesc(String extractionType);
}