package com.place2book.internal.repository;

import java.util.List;
import java.util.Optional;

import com.place2book.internal.model.Case;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Organizer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Reads and saves the mails on cases, and finds the cases mails belong to
 */
@Repository
public class EmailRepository {
    @Value("${app.job.mail-interval}")
    private String mailInterval;
    @Value("${app.job.mail-retry-interval}")
    private String mailRetryInterval; 
    private final JdbcClient jdbc;
    
    EmailRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    private final String COLUMNS = "id, case_id, message_id, in_reply_to, sender, direction, subject, body, recipient, created_at, sent_at, status AS mail_status";
    
    /**
     * Finds all mails on a case - oldest first
     */
    public List<Mail> findMailThreadByCaseId(Long caseId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM mails WHERE case_id = ? ORDER BY created_at")
            .param(caseId)
            .query(Mail.class)
            .list();
    }
    
    public Optional<Organizer> findOrganizerById(String id) {
        String organizerCols = "id, name, email, phone, registration_number, account_number";
        return jdbc.sql("SELECT " + organizerCols + " FROM organizers WHERE id = ?")
            .param(id)
            .query(Organizer.class)
            .optional();
    }
    
  
    /**
     * Finds cases that are missing new bank details and are due for a mail. A case is skipped if a
     * mail was sent within {@code app.job.mail-interval} or failed within {@code app.job.mail-retry-interval}
     */
    public List<Case> findCasesToMail() {
        return jdbc.sql(
            """
            SELECT * FROM cases c
            WHERE (c.status = 'ORGANIZER_IDENTIFIED' OR c.status = 'BANK_DETAILS_REQUESTED')
            AND NOT EXISTS(
                SELECT 1 FROM mails m
                WHERE m.case_id = c.id
                AND m.status = 'SUCCESS'
                AND m.sent_at > now() - CAST(:jobInterval AS INTERVAL)
                )
            AND NOT EXISTS(
                SELECT 1 FROM mails m
                WHERE m.case_id = c.id
                AND m.status = 'FAIL'
                AND m.created_at > now() - CAST(:retryInterval AS INTERVAL)
                )
            """
            )
            .param("jobInterval", mailInterval)
            .param("retryInterval", mailRetryInterval)
            .query(Case.class)
            .list();
    }

    /**
     * Inserts the mail and returns it with id and createdAt set
     */
    public Mail insert(Mail mail) {
        return jdbc.sql("""
                        INSERT INTO mails (case_id, message_id, in_reply_to, sender, direction, subject, body, recipient, status, sent_at)
                        VALUES (:caseId, :message_id, :in_reply_to, :sender, :direction, :subject, :body, :recipient, :mailStatus,
                                CASE WHEN :mailStatus = 'SUCCESS' THEN now() ELSE NULL END)
                        """ + "RETURNING " + COLUMNS)
                        .param("caseId", mail.getCaseId())
                        .param("message_id", mail.getMessageId())
                        .param("in_reply_to", mail.getInReplyTo())
                        .param("sender", mail.getSender())
                        .param("direction", mail.getDirection().name())
                        .param("subject", mail.getSubject())
                        .param("body", mail.getBody())
                        .param("recipient", mail.getRecipient())
                        .param("mailStatus", mail.getMailStatus().name())
                        .query(Mail.class)
                        .single();
                        }
    
    /**
     * Checks if a mail has already been saved
     */
    public boolean existsByMessageId(String messageId) {
        return jdbc.sql("SELECT EXISTS(SELECT 1 FROM mails WHERE message_id = ?)")
            .param(messageId)
            .query(Boolean.class)
            .single();
    }

    /**
     * Finds the case of the mail with the given Message-ID, used to place replies in the right case
     */
    public Optional<Long> findCaseIdByMessageId(String messageId) {
        return jdbc.sql("SELECT case_id FROM mails WHERE message_id = ?")
            .param(messageId)
            .query(Long.class)
            .optional();
    }

    /**
     * Finds the newest open (not yet retransferred) case of the organizer with the given email
     */
    public Optional<Long> findCaseIdByMail(String mail) {
        return jdbc.sql(
            """
            SELECT c.id FROM cases c
            JOIN organizers o ON o.id = c.organizer_id
            WHERE o.email = :mail
            AND c.status <> 'RETRANSFERRED'
            ORDER BY c.created_at DESC, c.id DESC
            LIMIT 1
            """
            )
            .param("mail", mail)
            .query(Long.class)
            .optional();
    }
}
