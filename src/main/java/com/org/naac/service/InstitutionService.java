package com.org.naac.service;

import com.org.naac.dto.InstitutionInput;
import com.org.naac.dto.InstitutionPayload;
import com.org.naac.model.Institution;
import com.org.naac.repository.InstitutionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class InstitutionService {
    private final InstitutionRepository institutionRepository;
    private final CurrentUserService currentUserService;

    public InstitutionService(InstitutionRepository institutionRepository, CurrentUserService currentUserService) {
        this.institutionRepository = institutionRepository;
        this.currentUserService = currentUserService;
    }

    public InstitutionPayload getInstitution(String academicYear) {
        return institutionRepository.findById(academicYear)
                .map(institution -> toPayload(institution, true, "Institution profile loaded"))
                .orElse(null);
    }

    public List<InstitutionPayload> getInstitutions() {
        return institutionRepository.findAll().stream()
                .map(institution -> toPayload(institution, true, "Institution profile loaded"))
                .toList();
    }

    public InstitutionPayload saveInstitution(InstitutionInput input) {
        Instant now = Instant.now();
        Institution existing = institutionRepository.findById(input.academicYear()).orElse(null);
        Instant createdDate = existing == null ? now : existing.createdDate();
        String actorEnrollId = currentUserService.currentEnrollId();
        String createdBy = existing == null || existing.createdBy() == null
                ? actorEnrollId : existing.createdBy();
        Institution institution = institutionRepository.save(new Institution(input.academicYear(),
                input.institutionName(), input.profileTitle() == null && existing != null
                ? existing.profileTitle() : input.profileTitle(),
                input.description() == null && existing != null ? existing.description() : input.description(),
                input.institutionType(), input.affiliationStatus(),
                input.affiliatingUniversity(), createdDate, now, createdBy, actorEnrollId));
        return toPayload(institution, true, "Institution profile saved");
    }

    private InstitutionPayload toPayload(Institution institution, boolean status, String message) {
        return new InstitutionPayload(institution.academicYear(), institution.institutionName(),
                institution.profileTitle(), institution.description(), institution.institutionType(),
                institution.affiliationStatus(), institution.affiliatingUniversity(),
                institution.createdDate().toString(), institution.updatedDate().toString(), institution.createdBy(),
                institution.updatedBy(), status, message);
    }
}