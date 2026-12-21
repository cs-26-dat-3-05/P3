package com.place2book.internal.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.repository.CaseRepository;
import com.place2book.internal.repository.EmailRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@TestPropertySource(properties = {"app.job.mail-interval=1 day", "app.job.mail-retry-interval=1 hour"})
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
    void findCasesToMail_filtersCaseStatus() {
        Case inserted1 = CaseTestUtils.insertCase("it-1", CaseStatus.ORGANIZER_IDENTIFIED, caseRepo);
        Case inserted2 = CaseTestUtils.insertCase("it-2", CaseStatus.BANK_DETAILS_REQUESTED, caseRepo);
        Case inserted3 = CaseTestUtils.insertCase("it-3", CaseStatus.REGISTERED, caseRepo);
        
        List<Case> cases = mailRepo.findCasesToMail();
        
        assertThat(CaseTestUtils.ids(cases)).contains(inserted1.getId(), inserted2.getId());
        assertThat(CaseTestUtils.ids(cases)).doesNotContain(inserted3.getId());
    }
    
    @Test
    void findCasesToMail_resendsFailStatus() {
        Case case1 = CaseTestUtils.insertCase("it-1", CaseStatus.BANK_DETAILS_REQUESTED, caseRepo);
        CaseTestUtils.insertMail(case1.getId(), "test@p2b.dk", status.FAIL, LocalDateTime.now().minusHours(2), mailRepo, jdbc);
        
        List<Case> cases = mailRepo.findCasesToMail();
        
        assertThat(CaseTestUtils.ids(cases)).contains(case1.getId());
    }
    
    @Test
    void findCasesToMail_excludesRecentSuccess() {
        Case c = CaseTestUtils.insertCase("it-1", CaseStatus.BANK_DETAILS_RECEIVED, caseRepo);
        CaseTestUtils.insertMail(c.getId(), "test@p2b.dk", status.SUCCESS, LocalDateTime.now().minusMinutes(67), mailRepo, jdbc);
        
        List<Case> cases = mailRepo.findCasesToMail();
        
        assertThat(CaseTestUtils.ids(cases)).doesNotContain(c.getId());
    }
    
    @Test
    void findCasesToMail_includesOldSuccess() {
        Case c = CaseTestUtils.insertCase("it-1", CaseStatus.BANK_DETAILS_REQUESTED, caseRepo);
        CaseTestUtils.insertMail(c.getId(), "test@p2b.dk", status.SUCCESS, LocalDateTime.now().minusDays(2), mailRepo, jdbc);
        
        List<Case> cases = mailRepo.findCasesToMail();
        
        assertThat(CaseTestUtils.ids(cases)).contains(c.getId());
    }
    
    @Test
    void findCasesToMail_excludesRecentFail() {
        Case c = CaseTestUtils.insertCase("it-1", CaseStatus.BANK_DETAILS_REQUESTED, caseRepo);
        CaseTestUtils.insertMail(c.getId(), "test@p2b.dk", status.FAIL, LocalDateTime.now().minusMinutes(10), mailRepo, jdbc);
        
        List<Case> cases = mailRepo.findCasesToMail();
        
        assertThat(CaseTestUtils.ids(cases)).doesNotContain(c.getId());
    }
    
    @Test
    void findCaseIdByMail_returnsNewestOpenCase_whenOrganizerHasSeveralCases() {
        CaseTestUtils.insertCase("it-1", CaseStatus.BANK_DETAILS_REQUESTED, caseRepo);
        Case newest = CaseTestUtils.insertCase("it-1", CaseStatus.ORGANIZER_IDENTIFIED, caseRepo);
        
        Optional<Long> caseId = mailRepo.findCaseIdByMail("one@example.com");
        
        assertThat(caseId).contains(newest.getId());
    }
    
    @Test
    void findCaseIdByMail_ignoresRetransferredCases() {
        CaseTestUtils.insertCase("it-1", CaseStatus.RETRANSFERRED, caseRepo);
        
        Optional<Long> caseId = mailRepo.findCaseIdByMail("one@example.com");
        
        assertThat(caseId).isEmpty();
    }
    
    @Test
    void findCaseIdByMessageId_returnsCaseOfMail() {
        Case c = CaseTestUtils.insertCase("it-1", CaseStatus.BANK_DETAILS_REQUESTED, caseRepo);
        jdbc.sql("""
                INSERT INTO mails (case_id, message_id, sender, subject, body, recipient, status)
                VALUES (:caseId, '<case-it@place2book.dk>', 'no-reply@place2book.dk', 's', 'b', 'one@example.com', 'SUCCESS')
                """)
            .param("caseId", c.getId())
            .update();
        
        assertThat(mailRepo.findCaseIdByMessageId("<case-it@place2book.dk>")).contains(c.getId());
        assertThat(mailRepo.existsByMessageId("<case-it@place2book.dk>")).isTrue();
        assertThat(mailRepo.existsByMessageId("<unknown@place2book.dk>")).isFalse();
    }
}
