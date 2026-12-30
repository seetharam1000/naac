package com.org.naac.dto;

import com.org.naac.enums.Gender;
import com.org.naac.enums.UsersRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.Instant;

public record UserPayload(@NotBlank String username,
                          @NotBlank String password,
                          @NotBlank String enrollId,
                          @NotBlank String department,
                          @NotBlank String departmentId,
                          @NotBlank String category,
                          @NotBlank String designation,
                          @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String dob,
                          @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String doj,
                          @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}")
                          String doe,
                          String doeReason,
                          Instant createdDate,
                          Instant updatedDate,
                          String createdBy,
                          String updatedBy,
                          @NotNull UsersRole role,
                          @NotBlank @Email String emailId,
                          @NotBlank String primaryMobileNumber,
                          String secondaryMobileNumber,
                          @NotNull Gender gender,
                          Boolean status,
                          String token,
                          String message,
                          String profileImage) {
}
