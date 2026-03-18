package org.example.revhire.jobservice.repository;

import org.example.revhire.jobservice.enums.JobStatus;
import org.example.revhire.jobservice.model.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    Page<Job> findByStatus(JobStatus status, Pageable pageable);

    List<Job> findByEmployerIdOrderByCreatedAtDesc(Long employerId);

    @Query("SELECT j FROM Job j WHERE j.status = 'OPEN' AND " +
           "(:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:jobType IS NULL OR j.jobType = :jobType) AND " +
           "(:minSalary IS NULL OR j.salaryMax >= :minSalary) AND " +
           "(:maxSalary IS NULL OR j.salaryMin <= :maxSalary) AND " +
           "(:experience IS NULL OR j.experienceYears <= :experience)")
    Page<Job> searchJobs(
        @Param("keyword") String keyword,
        @Param("location") String location,
        @Param("jobType") String jobType,
        @Param("minSalary") Integer minSalary,
        @Param("maxSalary") Integer maxSalary,
        @Param("experience") Integer experience,
        Pageable pageable
    );

    long countByEmployerId(Long employerId);
    long countByEmployerIdAndStatus(Long employerId, JobStatus status);
}
