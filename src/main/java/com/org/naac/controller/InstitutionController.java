package com.org.naac.controller;

import com.org.naac.dto.InstitutionInput;
import com.org.naac.dto.InstitutionPayload;
import com.org.naac.service.InstitutionService;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class InstitutionController {
    private final InstitutionService institutionService;

    public InstitutionController(InstitutionService institutionService) {
        this.institutionService = institutionService;
    }

    @QueryMapping
    public InstitutionPayload institution(@Argument String academicYear) {
        return institutionService.getInstitution(academicYear);
    }

    @QueryMapping
    public List<InstitutionPayload> institutions() {
        return institutionService.getInstitutions();
    }

    @MutationMapping
    @PreAuthorize("hasRole('ADMIN')")
    public InstitutionPayload saveInstitution(@Argument @Valid InstitutionInput input) {
        return institutionService.saveInstitution(input);
    }
}