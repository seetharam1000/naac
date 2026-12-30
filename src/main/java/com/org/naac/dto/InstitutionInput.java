package com.org.naac.dto;

import jakarta.validation.constraints.NotBlank;

public record InstitutionInput(@NotBlank String academicYear,
                               @NotBlank String institutionName,
                               String profileTitle,
                               String description,
                               @NotBlank String institutionType,
                               @NotBlank String affiliationStatus,
                               String affiliatingUniversity) {
}