package com.yzl.it.controller;

import com.yzl.it.model.JobPosting;
import com.yzl.it.service.JobPostingService;
import jakarta.validation.Valid;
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
    public ResponseEntity<JobPosting> addJobPosting(@Valid @RequestBody JobPosting jobPosting) {
        JobPosting savedJob = jobPostingService.addJobPosting(jobPosting);
        return new ResponseEntity<>(savedJob, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<JobPosting>> getAllJobPostings() {
        List<JobPosting> jobs = jobPostingService.getAllJobPostings();
        return ResponseEntity.ok(jobs);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<JobPosting> getJobPostingById(@PathVariable Long id) {
        return jobPostingService.getJobPostingById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<JobPosting> updateJobPosting(@PathVariable Long id, @Valid @RequestBody JobPosting jobPosting) {
        JobPosting updatedJob = jobPostingService.updateJobPosting(id, jobPosting);
        return ResponseEntity.ok(updatedJob);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJobPosting(@PathVariable Long id) {
        jobPostingService.deleteJobPosting(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<JobPosting>> searchJobPostings(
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
        
        return ResponseEntity.ok(results);
    }
}