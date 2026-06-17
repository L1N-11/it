package com.yzl.it.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.yzl.it.model.JobPosting;
import com.yzl.it.service.JobPostingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobPostingController.class)
class JobPostingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobPostingService jobPostingService;

    private ObjectMapper objectMapper;
    private JobPosting sampleJob;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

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
    void addJobPosting_returnsCreatedStatus() throws Exception {
        when(jobPostingService.addJobPosting(any(JobPosting.class))).thenReturn(sampleJob);

        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleJob)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyName").value("Acme Corp"))
                .andExpect(jsonPath("$.jobTitle").value("Backend Developer"))
                .andExpect(jsonPath("$.salary").value("15k-25k"));
    }

    @Test
    void getAllJobPostings_returnsOkWithList() throws Exception {
        JobPosting job2 = new JobPosting();
        job2.setId(2L);
        job2.setCompanyName("TechCo");
        job2.setJobTitle("Frontend Developer");

        when(jobPostingService.getAllJobPostings()).thenReturn(Arrays.asList(sampleJob, job2));

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].companyName").value("Acme Corp"))
                .andExpect(jsonPath("$[1].companyName").value("TechCo"));
    }

    @Test
    void getAllJobPostings_returnsEmptyList() throws Exception {
        when(jobPostingService.getAllJobPostings()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getJobPostingById_returnsOkWhenFound() throws Exception {
        when(jobPostingService.getJobPostingById(1L)).thenReturn(Optional.of(sampleJob));

        mockMvc.perform(get("/api/jobs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Acme Corp"))
                .andExpect(jsonPath("$.jobTitle").value("Backend Developer"));
    }

    @Test
    void getJobPostingById_returnsNotFoundWhenMissing() throws Exception {
        when(jobPostingService.getJobPostingById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/jobs/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateJobPosting_returnsOkWhenFound() throws Exception {
        JobPosting updatedJob = new JobPosting();
        updatedJob.setId(1L);
        updatedJob.setCompanyName("Updated Corp");
        updatedJob.setJobTitle("Senior Developer");

        when(jobPostingService.updateJobPosting(eq(1L), any(JobPosting.class))).thenReturn(updatedJob);

        mockMvc.perform(put("/api/jobs/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedJob)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Updated Corp"))
                .andExpect(jsonPath("$.jobTitle").value("Senior Developer"));
    }

    @Test
    void updateJobPosting_returnsNotFoundWhenMissing() throws Exception {
        when(jobPostingService.updateJobPosting(eq(99L), any(JobPosting.class)))
                .thenThrow(new RuntimeException("Job posting not found with id: 99"));

        mockMvc.perform(put("/api/jobs/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleJob)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteJobPosting_returnsNoContentWhenFound() throws Exception {
        doNothing().when(jobPostingService).deleteJobPosting(1L);

        mockMvc.perform(delete("/api/jobs/1"))
                .andExpect(status().isNoContent());

        verify(jobPostingService).deleteJobPosting(1L);
    }

    @Test
    void deleteJobPosting_returnsNotFoundWhenMissing() throws Exception {
        doThrow(new RuntimeException("Job posting not found with id: 99"))
                .when(jobPostingService).deleteJobPosting(99L);

        mockMvc.perform(delete("/api/jobs/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchJobPostings_byStatus() throws Exception {
        when(jobPostingService.filterByStatus("pending")).thenReturn(List.of(sampleJob));

        mockMvc.perform(get("/api/jobs/search").param("status", "pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("pending"));
    }

    @Test
    void searchJobPostings_byCompanyNameAndJobTitle() throws Exception {
        when(jobPostingService.searchByCompanyAndJobTitle("Acme", "Backend"))
                .thenReturn(List.of(sampleJob));

        mockMvc.perform(get("/api/jobs/search")
                        .param("companyName", "Acme")
                        .param("jobTitle", "Backend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].companyName").value("Acme Corp"));
    }

    @Test
    void searchJobPostings_byCompanyNameOnly() throws Exception {
        when(jobPostingService.searchByCompanyName("Acme")).thenReturn(List.of(sampleJob));

        mockMvc.perform(get("/api/jobs/search").param("companyName", "Acme"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void searchJobPostings_byJobTitleOnly() throws Exception {
        when(jobPostingService.searchByJobTitle("Backend")).thenReturn(List.of(sampleJob));

        mockMvc.perform(get("/api/jobs/search").param("jobTitle", "Backend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void searchJobPostings_noParams_returnsAll() throws Exception {
        when(jobPostingService.getAllJobPostings()).thenReturn(List.of(sampleJob));

        mockMvc.perform(get("/api/jobs/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void searchJobPostings_statusTakesPrecedenceOverOtherParams() throws Exception {
        when(jobPostingService.filterByStatus("pending")).thenReturn(List.of(sampleJob));

        mockMvc.perform(get("/api/jobs/search")
                        .param("status", "pending")
                        .param("companyName", "Acme")
                        .param("jobTitle", "Backend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        verify(jobPostingService).filterByStatus("pending");
        verify(jobPostingService, never()).searchByCompanyAndJobTitle(any(), any());
    }
}
