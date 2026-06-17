package com.yzl.it.service.impl;

import com.yzl.it.exception.ResourceNotFoundException;
import com.yzl.it.model.JobPosting;
import com.yzl.it.repository.JobPostingRepository;
import com.yzl.it.service.JobPostingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class JobPostingServiceImpl implements JobPostingService {

    private static final Logger logger = LoggerFactory.getLogger(JobPostingServiceImpl.class);
    
    private final JobPostingRepository jobPostingRepository;
    
    @Autowired
    public JobPostingServiceImpl(JobPostingRepository jobPostingRepository) {
        this.jobPostingRepository = jobPostingRepository;
    }
    
    @Override
    public JobPosting addJobPosting(JobPosting jobPosting) {
        return jobPostingRepository.save(jobPosting);
    }
    
    @Override
    public List<JobPosting> getAllJobPostings() {
        return jobPostingRepository.findAll();
    }
    
    @Override
    public Optional<JobPosting> getJobPostingById(Long id) {
        return jobPostingRepository.findById(id);
    }
    
    @Override
    public JobPosting updateJobPosting(Long id, JobPosting jobPosting) {
        JobPosting existingJob = jobPostingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("JobPosting", "id", id));
        existingJob.setCompanyName(jobPosting.getCompanyName());
        existingJob.setJobTitle(jobPosting.getJobTitle());
        existingJob.setSalary(jobPosting.getSalary());
        existingJob.setRequirements(jobPosting.getRequirements());
        existingJob.setLocation(jobPosting.getLocation());
        existingJob.setDescription(jobPosting.getDescription());
        existingJob.setApplicationDate(jobPosting.getApplicationDate());
        existingJob.setStatus(jobPosting.getStatus());
        existingJob.setNotes(jobPosting.getNotes());
        logger.info("Updated job posting with id: {}", id);
        return jobPostingRepository.save(existingJob);
    }
    
    @Override
    public void deleteJobPosting(Long id) {
        if (!jobPostingRepository.existsById(id)) {
            throw new ResourceNotFoundException("JobPosting", "id", id);
        }
        jobPostingRepository.deleteById(id);
        logger.info("Deleted job posting with id: {}", id);
    }
    
    @Override
    public List<JobPosting> searchByCompanyName(String companyName) {
        return jobPostingRepository.findByCompanyNameContaining(companyName);
    }
    
    @Override
    public List<JobPosting> searchByJobTitle(String jobTitle) {
        return jobPostingRepository.findByJobTitleContaining(jobTitle);
    }
    
    @Override
    public List<JobPosting> filterByStatus(String status) {
        return jobPostingRepository.findByStatus(status);
    }
    
    @Override
    public List<JobPosting> searchByCompanyAndJobTitle(String companyName, String jobTitle) {
        return jobPostingRepository.findByCompanyNameContainingAndJobTitleContaining(companyName, jobTitle);
    }
}