package com.org.naac.model;

import com.org.naac.enums.DepartmentStatus;
import com.org.naac.enums.DepartmentProgram;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document("departments")
public record Department(@Id @NotBlank String id,
                         @Field("DepartmentName") @NotBlank String departmentName,
                         @Field("HOD") @NotBlank String hod,
                         @Field("FacultyCount") @Min(0) int facultyCount,
                         @Field("StudentCount") @Min(0) int studentCount,
                         @Field("Program") @NotNull DepartmentProgram program,
                         @Field("Status") @NotNull DepartmentStatus status) {
}