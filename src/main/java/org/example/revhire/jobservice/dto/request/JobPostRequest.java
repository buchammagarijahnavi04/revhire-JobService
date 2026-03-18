package org.example.revhire.jobservice.dto.request;

import org.example.revhire.jobservice.enums.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class JobPostRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    @NotBlank(message = "Job description is required")
    private String description;

    private String requirements;
    private String requiredEducationLevel;
    private String skillsRequired;
    private String location;
    private Boolean isRemote = false;
    private Integer salaryMin;
    private Integer salaryMax;

    @NotNull(message = "Job type is required")
    private JobType jobType;

    private Integer experienceYears;
    private Integer maxExperienceYears;
    private Integer openings;
    private LocalDate deadline;
    private List<String> skills;
}
