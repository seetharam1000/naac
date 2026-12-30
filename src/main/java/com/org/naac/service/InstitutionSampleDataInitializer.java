package com.org.naac.service;

import com.org.naac.model.Institution;
import com.org.naac.repository.InstitutionRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.mongodb.initialize-sample-data", havingValue = "true")
public class InstitutionSampleDataInitializer implements ApplicationRunner {
    private final InstitutionRepository institutionRepository;

    public InstitutionSampleDataInitializer(InstitutionRepository institutionRepository) {
        this.institutionRepository = institutionRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        Instant now = Instant.now();
        List<Institution> samples = List.of(
                new Institution("2024-2025", "Sample College of Arts and Science",
                        "College Profile", "An affiliated arts and science college offering undergraduate and postgraduate programs.",
                        "College", "Affiliated", "Sample State University", now, now, "admin", "admin"),
                new Institution("2025-2026", "Sample Institute of Technology",
                        "Technology Institute Profile", "An autonomous technology institute focused on engineering education, research, and innovation.",
                        "Autonomous Institution", "Autonomous", null, now, now, "admin", "admin"));

        for (Institution sample : samples) {
            Institution existing = institutionRepository.findById(sample.academicYear()).orElse(null);
            if (existing == null) {
                institutionRepository.save(sample);
            } else if (existing.profileTitle() == null || existing.description() == null
                    || existing.createdBy() == null || existing.updatedBy() == null) {
                institutionRepository.save(new Institution(existing.academicYear(), existing.institutionName(),
                        existing.profileTitle() == null ? sample.profileTitle() : existing.profileTitle(),
                        existing.description() == null ? sample.description() : existing.description(),
                        existing.institutionType(), existing.affiliationStatus(), existing.affiliatingUniversity(),
                        existing.createdDate(), now,
                        existing.createdBy() == null ? "admin" : existing.createdBy(),
                        existing.updatedBy() == null ? "admin" : existing.updatedBy()));
            }
        }
    }
}