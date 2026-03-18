package org.example.revhire.jobservice.dto.response;

import org.example.revhire.jobservice.enums.JobStatus;
import org.example.revhire.jobservice.enums.JobType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {
    private Long id;
    private Long employerId;
    private String employerName;
    private String companyName;
    private String companyLogoUrl;
    private String title;
    private String description;
    private String requirements;
    private String requiredEducationLevel;
    private String skillsRequired;
    private String location;
    private Boolean isRemote;
    private Integer salaryMin;
    private Integer salaryMax;
    private JobType jobType;
    private Integer experienceYears;
    private Integer maxExperienceYears;
    private Integer openings;
    private Integer applicantCount;
    private Integer viewCount;
    private LocalDate deadline;
    private JobStatus status;
    private List<String> skills;
    private LocalDateTime createdAt;
    private boolean isSaved;
}
