package com.org.naac.controller;

import com.org.naac.dto.DepartmentInput;
import com.org.naac.model.Department;
import com.org.naac.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class DepartmentController {
    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @QueryMapping
    public Department department(@Argument String id) {
        return departmentService.getDepartment(id);
    }

    @QueryMapping
    public List<Department> departments() {
        return departmentService.getAllDepartments();
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Department saveDepartment(@Argument @Valid DepartmentInput input) {
        return departmentService.saveDepartment(input);
    }
}