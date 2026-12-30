package com.org.naac.model;

import com.org.naac.enums.Gender;
import com.org.naac.enums.UsersRole;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

@Document("users")
public record Users(@Id @NotNull @Positive Integer sno,
                    @Indexed(unique = true, sparse = true) @Field("Username") @NotBlank String username,
                    @Field("EnrollId") @NotBlank String enrollId,
                    @Field("Password") @NotBlank String password,
                    @Field("Role") @NotNull UsersRole role,
                    @Field("EmailId") @NotBlank @Email String emailId,
                    @Field("PrimaryMobileNumber") @NotBlank String primaryMobileNumber,
                    @Field("SecondaryMobileNumber") String secondaryMobileNumber,
                    @Field("Gender") @NotNull Gender gender,
                    @Field("Department") @NotBlank String department,
                    @Field("DepartmentId") @NotBlank String departmentId,
                    @Field("Category") @NotBlank String category,
                    @Field("Designation") @NotBlank String designation,
                    @Field("DOB") @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String dob,
                    @Field("DOJ") @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String doj,
                    @Field("DOE") @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}") String doe,
                    @Field("DOEReason") String doeReason,
                    @Field("CreatedDate") @NotNull Instant createdDate,
                    @Field("UpdatedDate") Instant updatedDate,
                    @Field("CreatedBy") String createdBy,
                    @Field("UpdatedBy") String updatedBy,
                    @Field("ProfileImage") String profileImage) {
}