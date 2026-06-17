package com.yzl.it.service.impl;

import com.yzl.it.model.JobPosting;
import com.yzl.it.repository.JobPostingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobPostingServiceImplTest {

    @Mock
    private JobPostingRepository jobPostingRepository;

    @InjectMocks
    private JobPostingServiceImpl jobPostingService;

    private JobPosting sampleJob;

    @BeforeEach
    void setUp() {
        sampleJob = new JobPosting();
        sampleJob.setId(1L);
        sampleJob.setCompanyName("Acme Corp");
        sampleJob.setJobTitle("Backend Developer");
        sampleJob.setSalary("15k-25k");
        sampleJob.setRequirements("3 years Java experience");
        sampleJob.setLocation("Beijing");
        sampleJob.setDescription("Develop REST APIs");
        sampleJob.setApplicationDate(LocalDate.of(2026, 1, 15));
        sampleJob.setStatus("pending");
        sampleJob.setNotes("Applied via website");
    }

    @Test
    void addJobPosting_savesAndReturnsJobPosting() {
        when(jobPostingRepository.save(any(JobPosting.class))).thenReturn(sampleJob);

        JobPosting result = jobPostingService.addJobPosting(sampleJob);

        assertNotNull(result);
        assertEquals("Acme Corp", result.getCompanyName());
        assertEquals("Backend Developer", result.getJobTitle());
        verify(jobPostingRepository, times(1)).save(sampleJob);
    }

    @Test
    void getAllJobPostings_returnsAllJobs() {
        JobPosting job2 = new JobPosting();
        job2.setId(2L);
        job2.setCompanyName("TechCo");
        job2.setJobTitle("Frontend Developer");

        when(jobPostingRepository.findAll()).thenReturn(Arrays.asList(sampleJob, job2));

        List<JobPosting> result = jobPostingService.getAllJobPostings();

        assertEquals(2, result.size());
        verify(jobPostingRepository, times(1)).findAll();
    }

    @Test
    void getAllJobPostings_returnsEmptyListWhenNoJobs() {
        when(jobPostingRepository.findAll()).thenReturn(Collections.emptyList());

        List<JobPosting> result = jobPostingService.getAllJobPostings();

        assertTrue(result.isEmpty());
        verify(jobPostingRepository, times(1)).findAll();
    }

    @Test
    void getJobPostingById_returnsJobWhenFound() {
        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(sampleJob));

        Optional<JobPosting> result = jobPostingService.getJobPostingById(1L);

        assertTrue(result.isPresent());
        assertEquals("Acme Corp", result.get().getCompanyName());
        verify(jobPostingRepository, times(1)).findById(1L);
    }

    @Test
    void getJobPostingById_returnsEmptyWhenNotFound() {
        when(jobPostingRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<JobPosting> result = jobPostingService.getJobPostingById(99L);

        assertFalse(result.isPresent());
        verify(jobPostingRepository, times(1)).findById(99L);
    }

    @Test
    void updateJobPosting_updatesAllFieldsWhenFound() {
        JobPosting updatedData = new JobPosting();
        updatedData.setCompanyName("New Corp");
        updatedData.setJobTitle("Senior Developer");
        updatedData.setSalary("30k-40k");
        updatedData.setRequirements("5 years experience");
        updatedData.setLocation("Shanghai");
        updatedData.setDescription("Lead development");
        updatedData.setApplicationDate(LocalDate.of(2026, 6, 1));
        updatedData.setStatus("interviewing");
        updatedData.setNotes("Second round");

        when(jobPostingRepository.findById(1L)).thenReturn(Optional.of(sampleJob));
        when(jobPostingRepository.save(any(JobPosting.class))).thenAnswer(inv -> inv.getArgument(0));

        JobPosting result = jobPostingService.updateJobPosting(1L, updatedData);

        assertEquals("New Corp", result.getCompanyName());
        assertEquals("Senior Developer", result.getJobTitle());
        assertEquals("30k-40k", result.getSalary());
        assertEquals("5 years experience", result.getRequirements());
        assertEquals("Shanghai", result.getLocation());
        assertEquals("Lead development", result.getDescription());
        assertEquals(LocalDate.of(2026, 6, 1), result.getApplicationDate());
        assertEquals("interviewing", result.getStatus());
        assertEquals("Second round", result.getNotes());
        verify(jobPostingRepository).findById(1L);
        verify(jobPostingRepository).save(any(JobPosting.class));
    }

    @Test
    void updateJobPosting_throwsExceptionWhenNotFound() {
        when(jobPostingRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> jobPostingService.updateJobPosting(99L, sampleJob));

        assertEquals("Job posting not found with id: 99", ex.getMessage());
        verify(jobPostingRepository).findById(99L);
        verify(jobPostingRepository, never()).save(any());
    }

    @Test
    void deleteJobPosting_deletesWhenFound() {
        when(jobPostingRepository.existsById(1L)).thenReturn(true);

        jobPostingService.deleteJobPosting(1L);

        verify(jobPostingRepository).existsById(1L);
        verify(jobPostingRepository).deleteById(1L);
    }

    @Test
    void deleteJobPosting_throwsExceptionWhenNotFound() {
        when(jobPostingRepository.existsById(99L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> jobPostingService.deleteJobPosting(99L));

        assertEquals("Job posting not found with id: 99", ex.getMessage());
        verify(jobPostingRepository).existsById(99L);
        verify(jobPostingRepository, never()).deleteById(any());
    }

    @Test
    void searchByCompanyName_returnsMatchingJobs() {
        when(jobPostingRepository.findByCompanyNameContaining("Acme"))
                .thenReturn(List.of(sampleJob));

        List<JobPosting> result = jobPostingService.searchByCompanyName("Acme");

        assertEquals(1, result.size());
        assertEquals("Acme Corp", result.get(0).getCompanyName());
        verify(jobPostingRepository).findByCompanyNameContaining("Acme");
    }

    @Test
    void searchByJobTitle_returnsMatchingJobs() {
        when(jobPostingRepository.findByJobTitleContaining("Backend"))
                .thenReturn(List.of(sampleJob));

        List<JobPosting> result = jobPostingService.searchByJobTitle("Backend");

        assertEquals(1, result.size());
        assertEquals("Backend Developer", result.get(0).getJobTitle());
        verify(jobPostingRepository).findByJobTitleContaining("Backend");
    }

    @Test
    void filterByStatus_returnsMatchingJobs() {
        when(jobPostingRepository.findByStatus("pending"))
                .thenReturn(List.of(sampleJob));

        List<JobPosting> result = jobPostingService.filterByStatus("pending");

        assertEquals(1, result.size());
        assertEquals("pending", result.get(0).getStatus());
        verify(jobPostingRepository).findByStatus("pending");
    }

    @Test
    void filterByStatus_returnsEmptyListWhenNoMatch() {
        when(jobPostingRepository.findByStatus("rejected"))
                .thenReturn(Collections.emptyList());

        List<JobPosting> result = jobPostingService.filterByStatus("rejected");

        assertTrue(result.isEmpty());
        verify(jobPostingRepository).findByStatus("rejected");
    }

    @Test
    void searchByCompanyAndJobTitle_returnsMatchingJobs() {
        when(jobPostingRepository.findByCompanyNameContainingAndJobTitleContaining("Acme", "Backend"))
                .thenReturn(List.of(sampleJob));

        List<JobPosting> result = jobPostingService.searchByCompanyAndJobTitle("Acme", "Backend");

        assertEquals(1, result.size());
        verify(jobPostingRepository)
                .findByCompanyNameContainingAndJobTitleContaining("Acme", "Backend");
    }
}
