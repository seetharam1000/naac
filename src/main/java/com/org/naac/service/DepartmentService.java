package com.org.naac.service;

import com.org.naac.dto.DepartmentInput;
import com.org.naac.model.Department;
import com.org.naac.repository.DepartmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public Department getDepartment(String id) {
        return departmentRepository.findById(id).orElse(null);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department saveDepartment(DepartmentInput input) {
        return departmentRepository.save(new Department(input.id(), input.departmentName(), input.hod(),
                input.facultyCount(), input.studentCount(), input.program(), input.status()));
    }
}