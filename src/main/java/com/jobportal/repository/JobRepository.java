package com.jobportal.repository;

import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

// =====================================================
// FILE: src/main/java/com/jobportal/repository/JobRepository.java
//
// CONCEPT: Advanced queries + Pagination (Madan Reddy - Databases & JPA)
// PURPOSE: Database operations for Job entity
//
// PAGINATION EXPLAINED:
//   Instead of loading ALL jobs (could be 10,000+), we load page by page
//   Pageable pageable = PageRequest.of(0, 10) → first page, 10 items per page
//   Returns Page<Job> which includes: content, totalElements, totalPages, etc.
//
// JPQL vs SQL:
//   SQL  → SELECT * FROM jobs WHERE is_active = 1
//   JPQL → SELECT j FROM Job j WHERE j.isActive = true
//   JPQL works with Java class names, not table names — database independent
// =====================================================

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // Paginated list of all active jobs
    Page<Job> findByIsActiveTrue(Pageable pageable);

    // All jobs posted by a specific employer
    Page<Job> findByPostedByAndIsActiveTrue(User postedBy, Pageable pageable);

    // Advanced search — keyword matches title, description, or company
    // LOWER() makes it case-insensitive
    // CONCAT('%', :keyword, '%') makes it partial match (contains)
    @Query("SELECT j FROM Job j WHERE j.isActive = true AND " +
           "(:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.company) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:company IS NULL OR LOWER(j.company) LIKE LOWER(CONCAT('%', :company, '%'))) AND " +
           "(:jobType IS NULL OR CAST(j.jobType AS string) = :jobType)")
    Page<Job> searchJobs(
        @Param("keyword") String keyword,
        @Param("location") String location,
        @Param("company") String company,
        @Param("jobType") String jobType,
        Pageable pageable
    );
}
