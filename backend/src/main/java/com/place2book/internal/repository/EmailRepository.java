package com.place2book.internal.repository;

import com.place2book.internal.model.Mail;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EmailRepository {
    private final JdbcClient jdbc;
    
    EmailRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }
    
    private static final String COLUMNS = """
        id, case_id, subject, body, recipient, created_at, sent_at, status AS mail_status """;
    
    public Mail insert(Mail mail) {
        return jdbc.sql("""
                        INSERT INTO mails (case_id, subject, body, recipient, status, sent_at)
                        VALUES (:caseId, :subject, :body, :recipient, :mailStatus,
                                CASE WHEN :mailStatus = 'SUCCESS' THEN now() ELSE NULL END)
                        """ + "RETURNING " + COLUMNS)
                        .param("caseId", mail.getCaseId())
                        .param("subject", mail.getSubject())
                        .param("body", mail.getBody())
                        .param("recipient", mail.getRecipient())
                        .param("mailStatus", mail.getMailStatus().name())
                        .query(Mail.class)
                        .single();
                        }   
}
