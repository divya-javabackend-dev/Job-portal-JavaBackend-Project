package com.jobportal.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// =====================================================
// FILE: src/main/java/com/jobportal/config/CacheConfig.java
//
// CONCEPT: Caching (Madan Reddy - Production-Ready Features)
// PURPOSE: Configures in-memory cache for the application
//
// HOW CACHING WORKS:
//   1. First request → hits database → result stored in cache
//   2. Second request → served from cache → database NOT hit
//   3. When data changes → cache is evicted → next request hits DB again
//
// CACHE NAMES:
//   "jobs"      → used by GET /api/jobs (all jobs list)
//   "jobSearch" → used by GET /api/jobs/search
//   "job"       → used by GET /api/jobs/{id} (single job)
//
// IN PRODUCTION: Replace ConcurrentMapCacheManager with Redis
//   for distributed caching across multiple servers
// =====================================================

@Configuration
@EnableCaching  // Activates @Cacheable, @CacheEvict, @CachePut annotations
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        // ConcurrentMapCacheManager = simple in-memory cache
        // Good for: single server, development, moderate traffic
        // For 12+ LPA production: use Redis instead
        return new ConcurrentMapCacheManager("jobs", "jobSearch", "job");
    }
}
