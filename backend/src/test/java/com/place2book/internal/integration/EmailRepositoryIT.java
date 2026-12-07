package com.place2book.internal.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.repository.CaseRepository;
import com.place2book.internal.repository.EmailRepository;
import com.place2book.internal.integration.CaseTestUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class EmailRepositoryIT {
    private final EmailRepository mailRepo;
    private final JdbcClient jdbc;
    private final CaseRepository caseRepo;
    
    @Autowired
    EmailRepositoryIT(EmailRepository mailRepo, JdbcClient jdbc, CaseRepository caseRepo) {
        this.mailRepo = mailRepo;
        this.jdbc = jdbc;
        this.caseRepo = caseRepo;
    }
    
    @BeforeEach
    void init() {
        CaseTestUtils.insertOrganizersAndTransaction(jdbc);
    }

    @Test
    void findCasesToMail() {
        Case inserted1 = CaseTestUtils.insertCase("it-1", CaseStatus.ORGANIZER_IDENTIFIED, caseRepo);
        Case inserted2 = CaseTestUtils.insertCase("it-2", CaseStatus.BANK_DETAILS_REQUESTED, caseRepo);
        Case inserted3 = CaseTestUtils.insertCase("it-3", CaseStatus.REGISTERED, caseRepo);
        
        List<Case> cases = mailRepo.findCasesToMail();
        
        assertThat(CaseTestUtils.ids(cases)).contains(inserted1.getId(), inserted2.getId());
        assertThat(CaseTestUtils.ids(cases)).doesNotContain(inserted3.getId());
    }
}

// TODO: lav også IT på de andre metoder
