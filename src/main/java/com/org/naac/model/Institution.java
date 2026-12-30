package com.org.naac.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@Document("institutions")
public record Institution(@Id @NotBlank String academicYear,
                          @Field("InstitutionName") @NotBlank String institutionName,
                          @Field("ProfileTitle") String profileTitle,
                          @Field("Description") String description,
                          @Field("InstitutionType") @NotBlank String institutionType,
                          @Field("AffiliationStatus") @NotBlank String affiliationStatus,
                          @Field("AffiliatingUniversity") String affiliatingUniversity,
                          @Field("CreatedDate") @NotNull Instant createdDate,
                          @Field("UpdatedDate") @NotNull Instant updatedDate,
                          @Field("CreatedBy") String createdBy,
                          @Field("UpdatedBy") String updatedBy) {
}