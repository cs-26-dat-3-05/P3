package com.place2book.internal.integration;

import java.math.BigDecimal;
import java.util.List;

import com.place2book.internal.model.Case;
import com.place2book.internal.model.CaseStatus;
import com.place2book.internal.repository.CaseRepository;

import org.springframework.jdbc.core.simple.JdbcClient;

class CaseTestUtils {
    static void insertOrganizersAndTransaction(JdbcClient jdbc) {
        jdbc.sql("""
                INSERT INTO Organizer (OrganizerID, Name, Email, RegistrationNumber, AccountNumber) VALUES
                    ('it-1', 'IT organizer 1', 'one@example.com', '1234', '1234567890'),
                    ('it-2', 'IT organizer 2', 'two@example.com', '1234', '1234567890'),
                 ('it-3', 'IT organizer 3', 'three@example.com', '1234', '1234567890')
                """).update();
        jdbc.sql("""
                INSERT INTO Transaction (TransactionID, ULID, BookingDate, Amount, Currency, CreatedAt)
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
                 
    static List<Long> ids(List<Case> cases) {
        return cases.stream().map(Case::getId).toList();
    }
}
