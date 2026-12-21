package com.place2book.internal.integration;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Mail.direction;
import com.place2book.internal.model.Mail.status;
import com.place2book.internal.repository.CaseRepository;
import com.place2book.internal.repository.EmailRepository;

import org.springframework.jdbc.core.simple.JdbcClient;

class CaseTestUtils {
    static void insertOrganizersAndTransaction(JdbcClient jdbc) {
        jdbc.sql("""
                INSERT INTO organizers (id, name, email, registration_number, account_number) VALUES
                    ('it-1', 'IT organizer 1', 'one@example.com', '1234', '1234567890'),
                    ('it-2', 'IT organizer 2', 'two@example.com', '1234', '1234567890'),
                 ('it-3', 'IT organizer 3', 'three@example.com', '1234', '1234567890')
                """).update();
        jdbc.sql("""
                INSERT INTO transactions (id, ulid, booking_date, amount, currency, created_at)
                OVERRIDING SYSTEM VALUE
                VALUES (900001, '01ITTESTITTESTITTESTITTEST', '2026-11-01', 100.00, 'DKK', '2026-11-01 09:00:00')
                """).update();
    }
                 
    static Case insertCase(String organizerId, CaseStatus status, CaseRepository caseRepository) {
        Case c = new Case();
        c.setOrganizerId(organizerId);
        c.setTransactionId(900001L);
        c.setStatus(status);
        c.setEventId("event");
        c.setRejectedRegistrationNumber("1234");
        c.setRejectedAccountNumber("1234567890");
        c.setAmount(new BigDecimal("100.00"));
        return caseRepository.insert(c);
    }
                 
    static Mail insertMail(long caseId, String sender, status status, LocalDateTime time, EmailRepository mailRepo, JdbcClient jdbc) {
        Mail m = new Mail();
        m.setCaseId(caseId);
        m.setSender(sender);
        m.setSubject("subject");
        m.setBody("body");
        m.setRecipient("test@test.dk");
        m.setCreatedAt(time);
        m.setSentAt(time);
        m.setMailStatus(status);
        m.setDirection(direction.OUTGOING);
        Mail inserted = mailRepo.insert(m);
        jdbc.sql("UPDATE mails SET sent_at = :time, created_at = :time WHERE (id = :id)")
            .param("time", time)
            .param("id", inserted.getId())
            .update();
        return inserted;
    }
                 
    static List<Long> ids(List<Case> cases) {
        return cases.stream().map(Case::getId).toList();
    }
}
