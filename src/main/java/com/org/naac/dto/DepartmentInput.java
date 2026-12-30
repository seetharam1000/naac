package com.org.naac.dto;

import com.org.naac.enums.DepartmentProgram;
import com.org.naac.enums.DepartmentStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DepartmentInput(@NotBlank String id,
                              @NotBlank String departmentName,
                              @NotBlank String hod,
                              @Min(0) int facultyCount,
                              @Min(0) int studentCount,
                              @NotNull DepartmentProgram program,
                              @NotNull DepartmentStatus status) {
}