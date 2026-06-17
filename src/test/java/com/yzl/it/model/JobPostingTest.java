package com.yzl.it.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class JobPostingTest {

    private JobPosting jobPosting;

    @BeforeEach
    void setUp() {
        jobPosting = new JobPosting();
    }

    @Test
    void idGetterSetter() {
        jobPosting.setId(1L);
        assertEquals(1L, jobPosting.getId());
    }

    @Test
    void companyNameGetterSetter() {
        jobPosting.setCompanyName("Acme Corp");
        assertEquals("Acme Corp", jobPosting.getCompanyName());
    }

    @Test
    void jobTitleGetterSetter() {
        jobPosting.setJobTitle("Backend Developer");
        assertEquals("Backend Developer", jobPosting.getJobTitle());
    }

    @Test
    void salaryGetterSetter() {
        jobPosting.setSalary("15k-25k");
        assertEquals("15k-25k", jobPosting.getSalary());
    }

    @Test
    void requirementsGetterSetter() {
        jobPosting.setRequirements("3 years experience");
        assertEquals("3 years experience", jobPosting.getRequirements());
    }

    @Test
    void locationGetterSetter() {
        jobPosting.setLocation("Beijing");
        assertEquals("Beijing", jobPosting.getLocation());
    }

    @Test
    void descriptionGetterSetter() {
        jobPosting.setDescription("Develop REST APIs");
        assertEquals("Develop REST APIs", jobPosting.getDescription());
    }

    @Test
    void applicationDateGetterSetter() {
        LocalDate date = LocalDate.of(2026, 1, 15);
        jobPosting.setApplicationDate(date);
        assertEquals(date, jobPosting.getApplicationDate());
    }

    @Test
    void statusGetterSetter() {
        jobPosting.setStatus("pending");
        assertEquals("pending", jobPosting.getStatus());
    }

    @Test
    void notesGetterSetter() {
        jobPosting.setNotes("Applied via website");
        assertEquals("Applied via website", jobPosting.getNotes());
    }

    @Test
    void defaultValuesAreNull() {
        assertNull(jobPosting.getId());
        assertNull(jobPosting.getCompanyName());
        assertNull(jobPosting.getJobTitle());
        assertNull(jobPosting.getSalary());
        assertNull(jobPosting.getRequirements());
        assertNull(jobPosting.getLocation());
        assertNull(jobPosting.getDescription());
        assertNull(jobPosting.getApplicationDate());
        assertNull(jobPosting.getStatus());
        assertNull(jobPosting.getNotes());
    }
}
