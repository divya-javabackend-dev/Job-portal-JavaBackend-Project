package com.jobportal.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

// =====================================================
// FILE: src/main/java/com/jobportal/entity/User.java
//
// CONCEPT: Entity mappings + JPA Relationships (Madan Reddy - Databases & JPA)
// PURPOSE: Maps to `users` table in MySQL
//
// JPA ANNOTATIONS EXPLAINED:
//   @Entity        → This class is a database table
//   @Table         → Specify exact table name
//   @Id            → Primary key
//   @GeneratedValue → Auto-increment
//   @Column        → Customize column properties
//   @OneToMany     → One user can have many jobs/applications
//   @CreationTimestamp → Auto-set when record is created
//   @UpdateTimestamp   → Auto-update whenever record changes
// =====================================================

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 255)
    private String password; // BCrypt encrypted — NEVER plain text

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // One employer can post many jobs
    @OneToMany(mappedBy = "postedBy", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<Job> postedJobs;

    // One jobseeker can have many applications
    @OneToMany(mappedBy = "applicant", fetch = FetchType.LAZY)
    @ToString.Exclude
    private List<JobApplication> applications;
}
