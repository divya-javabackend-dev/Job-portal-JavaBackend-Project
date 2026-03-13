package com.jobportal.repository;

import com.jobportal.entity.Job;
import com.jobportal.entity.JobApplication;
import com.jobportal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// =====================================================
// FILE: src/main/java/com/jobportal/repository/JobApplicationRepository.java
// CONCEPT: Repository pattern (Madan Reddy - Databases & JPA)
// =====================================================

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByApplicant(User applicant);
    List<JobApplication> findByJob(Job job);
    boolean existsByJobAndApplicant(Job job, User applicant);
    Optional<JobApplication> findByJobAndApplicant(Job job, User applicant);
}
