package com.yzl.it.util;

import com.yzl.it.model.JobPosting;

/**
 * Utility for copying non-null fields from a source entity to a target entity,
 * eliminating repetitive manual setter chains.
 */
public final class EntityUpdateUtil {

    private EntityUpdateUtil() {
    }

    public static void copyNonNullFields(JobPosting source, JobPosting target) {
        if (source.getCompanyName() != null) {
            target.setCompanyName(source.getCompanyName());
        }
        if (source.getJobTitle() != null) {
            target.setJobTitle(source.getJobTitle());
        }
        if (source.getSalary() != null) {
            target.setSalary(source.getSalary());
        }
        if (source.getRequirements() != null) {
            target.setRequirements(source.getRequirements());
        }
        if (source.getLocation() != null) {
            target.setLocation(source.getLocation());
        }
        if (source.getDescription() != null) {
            target.setDescription(source.getDescription());
        }
        if (source.getApplicationDate() != null) {
            target.setApplicationDate(source.getApplicationDate());
        }
        if (source.getStatus() != null) {
            target.setStatus(source.getStatus());
        }
        if (source.getNotes() != null) {
            target.setNotes(source.getNotes());
        }
    }
}
