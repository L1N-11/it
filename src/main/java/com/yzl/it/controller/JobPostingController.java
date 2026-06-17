package com.yzl.it.controller;

import com.yzl.it.dto.ApiResponse;
import com.yzl.it.model.JobPosting;
import com.yzl.it.service.JobPostingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobPostingController {
    
    private final JobPostingService jobPostingService;
    
    @Autowired
    public JobPostingController(JobPostingService jobPostingService) {
        this.jobPostingService = jobPostingService;
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<JobPosting>> addJobPosting(@RequestBody JobPosting jobPosting) {
        JobPosting savedJob = jobPostingService.addJobPosting(jobPosting);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(savedJob));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<JobPosting>>> getAllJobPostings() {
        List<JobPosting> jobs = jobPostingService.getAllJobPostings();
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobPosting>> getJobPostingById(@PathVariable Long id) {
        return jobPostingService.getJobPostingById(id)
                .map(job -> ResponseEntity.ok(ApiResponse.success(job)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Job posting not found with id: " + id)));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<JobPosting>> updateJobPosting(@PathVariable Long id, @RequestBody JobPosting jobPosting) {
        JobPosting updatedJob = jobPostingService.updateJobPosting(id, jobPosting);
        return ResponseEntity.ok(ApiResponse.success(updatedJob));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteJobPosting(@PathVariable Long id) {
        jobPostingService.deleteJobPosting(id);
        return ResponseEntity.ok(ApiResponse.success("Job posting deleted successfully", null));
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<JobPosting>>> searchJobPostings(
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String jobTitle,
            @RequestParam(required = false) String status) {
        
        List<JobPosting> results;
        
        if (status != null) {
            results = jobPostingService.filterByStatus(status);
        } else if (companyName != null && jobTitle != null) {
            results = jobPostingService.searchByCompanyAndJobTitle(companyName, jobTitle);
        } else if (companyName != null) {
            results = jobPostingService.searchByCompanyName(companyName);
        } else if (jobTitle != null) {
            results = jobPostingService.searchByJobTitle(jobTitle);
        } else {
            results = jobPostingService.getAllJobPostings();
        }
        
        return ResponseEntity.ok(ApiResponse.success(results));
    }
}
