package com.org.naac.service;

import com.org.naac.enums.DepartmentStatus;
import com.org.naac.enums.DepartmentProgram;
import com.org.naac.model.Department;
import com.org.naac.repository.DepartmentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(name = "app.mongodb.initialize-sample-data", havingValue = "true")
public class DepartmentSampleDataInitializer implements ApplicationRunner {
    private final DepartmentRepository departmentRepository;

    public DepartmentSampleDataInitializer(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        removeUnmodifiedLegacySamples();

        List<Department> departments = List.of(
                new Department("cse-be", "CSE", "Dr. K. Ramesh", 24, 480, DepartmentProgram.BE,
                        DepartmentStatus.ACTIVE),
                new Department("cse-me", "CSE", "Dr. K. Ramesh", 24, 480, DepartmentProgram.ME,
                        DepartmentStatus.ACTIVE),
                new Department("ece-be", "ECE", "Dr. S. Lakshmi", 20, 360, DepartmentProgram.BE,
                        DepartmentStatus.ACTIVE),
                new Department("ece-me", "ECE", "Dr. S. Lakshmi", 20, 360, DepartmentProgram.ME,
                        DepartmentStatus.ACTIVE),
                new Department("eee-be", "EEE", "Dr. M. Suresh", 18, 320, DepartmentProgram.BE,
                        DepartmentStatus.ACTIVE),
                new Department("eee-me", "EEE", "Dr. M. Suresh", 18, 320, DepartmentProgram.ME,
                        DepartmentStatus.ACTIVE),
                new Department("mech-be", "MECH", "Dr. N. Anitha", 22, 400, DepartmentProgram.BE,
                        DepartmentStatus.ACTIVE),
                new Department("mech-me", "MECH", "Dr. N. Anitha", 22, 400, DepartmentProgram.ME,
                        DepartmentStatus.ACTIVE),
                new Department("civil-be", "CIVIL", "Dr. P. Geetha", 18, 300, DepartmentProgram.BE,
                        DepartmentStatus.ACTIVE),
                new Department("civil-me", "CIVIL", "Dr. P. Geetha", 18, 300, DepartmentProgram.ME,
                        DepartmentStatus.ACTIVE),
                new Department("it-be", "IT", "Dr. R. Balaji", 20, 360, DepartmentProgram.BE,
                        DepartmentStatus.ACTIVE),
                new Department("aids-be", "AIDS", "Dr. V. Priya", 16, 280, DepartmentProgram.BE,
                        DepartmentStatus.ACTIVE),
                new Department("cse-cys-be", "CSE-CYS", "Dr. A. Kumar", 16, 240, DepartmentProgram.BE,
                        DepartmentStatus.ACTIVE));

        for (Department department : departments) {
            if (!departmentRepository.existsById(department.id())) {
                departmentRepository.save(department);
            }
        }
    }

    private void removeUnmodifiedLegacySamples() {
        List<Department> legacySamples = List.of(
                new Department("computer-science", "Computer Science", "Dr. K. Ramesh", 18, 312, null,
                        DepartmentStatus.ACTIVE),
                new Department("mathematics", "Mathematics", "Dr. S. Lakshmi", 14, 245, null,
                        DepartmentStatus.ACTIVE),
                new Department("physics", "Physics", "Dr. M. Suresh", 13, 198, null,
                        DepartmentStatus.ACTIVE),
                new Department("chemistry", "Chemistry", "Dr. N. Anitha", 15, 226, null,
                        DepartmentStatus.ACTIVE),
                new Department("english", "English", "Dr. P. Geetha", 12, 180, null,
                        DepartmentStatus.ACTIVE),
                new Department("commerce", "Commerce", "Dr. R. Balaji", 16, 289, null,
                        DepartmentStatus.ACTIVE),
                new Department("computer-science-engineering", "Computer Science and Engineering",
                        "Dr. K. Ramesh", 24, 480, null, DepartmentStatus.ACTIVE),
                new Department("electronics-communication-engineering", "Electronics and Communication Engineering",
                        "Dr. S. Lakshmi", 20, 360, null, DepartmentStatus.ACTIVE),
                new Department("electrical-electronics-engineering", "Electrical and Electronics Engineering",
                        "Dr. M. Suresh", 18, 320, null, DepartmentStatus.ACTIVE),
                new Department("mechanical-engineering", "Mechanical Engineering", "Dr. N. Anitha",
                        22, 400, null, DepartmentStatus.ACTIVE),
                new Department("civil-engineering", "Civil Engineering", "Dr. P. Geetha", 18, 300, null,
                        DepartmentStatus.ACTIVE),
                new Department("information-technology", "Information Technology", "Dr. R. Balaji",
                        20, 360, null, DepartmentStatus.ACTIVE),
                new Department("artificial-intelligence-data-science", "Artificial Intelligence and Data Science",
                        "Dr. V. Priya", 16, 280, null, DepartmentStatus.ACTIVE),
                new Department("computer-science-cyber-security", "Computer Science and Engineering (Cyber Security)",
                        "Dr. A. Kumar", 16, 240, null, DepartmentStatus.ACTIVE));

        for (Department legacySample : legacySamples) {
            departmentRepository.findById(legacySample.id())
                    .filter(legacySample::equals)
                    .ifPresent(department -> departmentRepository.deleteById(department.id()));
        }
    }
}