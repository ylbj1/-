package com.personnel.entity;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "extraction_record")
public class ExtractionRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "extraction_name")
    private String extractionName;
    
    @Column(name = "extraction_type")
    private String extractionType; // RANDOM, FILTERED_RANDOM, SPECIFIED
    
    @Column(name = "filter_conditions", columnDefinition = "text")
    private String filterConditions;
    
    @Column(name = "extraction_count")
    private Integer extractionCount;
    
    @Column(name = "extraction_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date extractionTime = new Date();
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @Column(name = "status")
    private String status; // COMPLETED, FAILED
    
    @ManyToMany
    @JoinTable(
        name = "extraction_result",
        joinColumns = @JoinColumn(name = "record_id"),
        inverseJoinColumns = @JoinColumn(name = "person_id")
    )
    private List<Person> extractedPersons;
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getExtractionName() {
        return extractionName;
    }
    
    public void setExtractionName(String extractionName) {
        this.extractionName = extractionName;
    }
    
    public String getExtractionType() {
        return extractionType;
    }
    
    public void setExtractionType(String extractionType) {
        this.extractionType = extractionType;
    }
    
    public String getFilterConditions() {
        return filterConditions;
    }
    
    public void setFilterConditions(String filterConditions) {
        this.filterConditions = filterConditions;
    }
    
    public Integer getExtractionCount() {
        return extractionCount;
    }
    
    public void setExtractionCount(Integer extractionCount) {
        this.extractionCount = extractionCount;
    }
    
    public Date getExtractionTime() {
        return extractionTime;
    }
    
    public void setExtractionTime(Date extractionTime) {
        this.extractionTime = extractionTime;
    }
    
    public User getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public List<Person> getExtractedPersons() {
        return extractedPersons;
    }
    
    public void setExtractedPersons(List<Person> extractedPersons) {
        this.extractedPersons = extractedPersons;
    }
}