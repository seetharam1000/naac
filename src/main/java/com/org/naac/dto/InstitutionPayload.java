package com.org.naac.dto;

public record InstitutionPayload(String academicYear,
                                 String institutionName,
                                 String profileTitle,
                                 String description,
                                 String institutionType,
                                 String affiliationStatus,
                                 String affiliatingUniversity,
                                 String createdDate,
                                 String updatedDate,
                                 String createdBy,
                                 String updatedBy,
                                 Boolean status,
                                 String message) {
}