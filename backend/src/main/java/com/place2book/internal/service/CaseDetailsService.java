package com.place2book.internal.service;

import com.place2book.internal.common.exceptions.NotFoundException;
import com.place2book.internal.dto.UpdateCaseDetailsRequest;
import com.place2book.internal.model.CaseDetails;
import com.place2book.internal.repository.CaseDetailsRepository;
import com.place2book.internal.repository.CaseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CaseDetailsService {
    private final CaseDetailsRepository detailsRepository;
    private final CaseRepository caseRepository;

    CaseDetailsService(CaseDetailsRepository detailsRepository, CaseRepository caseRepository) {
        this.detailsRepository = detailsRepository;
        this.caseRepository = caseRepository;
    }

    public CaseDetails findByCaseId(long caseId) {
        requireCase(caseId);
        return detailsRepository.findByCaseId(caseId).orElseGet(() -> {
            CaseDetails empty = new CaseDetails();
            empty.setCaseId(caseId);
            return empty;
        });
    }

    @Transactional
    public CaseDetails update(long caseId, UpdateCaseDetailsRequest request) {
        requireCase(caseId);

        CaseDetails details = new CaseDetails();
        details.setCaseId(caseId);
        details.setCorrectRegistrationNumber(request.correctRegistrationNumber().strip());
        details.setCorrectAccountNumber(request.correctAccountNumber().strip());
        details.setContact(request.contact().strip());
        details.setEmail(request.email().strip());
        details.setPhone(request.phone().strip());
        return detailsRepository.upsert(details);
    }

    private void requireCase(long caseId) {
        if (caseRepository.findById(caseId).isEmpty()) {
            throw new NotFoundException("Case with id " + caseId + " not found");
        }
    }
}
