package com.place2book.internal.repository;

import java.util.List;
import java.util.Optional;

import com.place2book.internal.model.Case;
import com.place2book.internal.model.Mail;
import com.place2book.internal.model.Organizer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class EmailRepository {
    @Value("${app.job.mail-interval}")
    private String mailInterval; // the interval describing how often BBAN request mails are retried
    private final JdbcClient jdbc;
    
    EmailRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    private final String COLUMNS = "id, case_id, message_id, in_reply_to, sender, direction, subject, body, recipient, created_at, sent_at, status AS mail_status";
    
    public List<Mail> findMailThreadByCaseId(Long caseId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM mails WHERE case_id = ? ORDER BY created_at")
            .param(caseId)
            .query(Mail.class)
            .list();
    }
    
    public Optional<Organizer> findOrganizerById(String id) {
        String organizerCols = "organizerId, name, email, phone, registrationNumber, accountNumber";
        return jdbc.sql("SELECT " + organizerCols + " FROM organizer WHERE organizerId = ?")
            .param(id)
            .query(Organizer.class)
            .optional();
    }
    
  
    /**
     * Finds cases that should get a BBAN request mail: cases with status
     * ORGANIZER_IDENTIFIED or BANK_DETAILS_REQUESTED that have not had a
     * successful mail within the last {@code app.job.mail-interval}.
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
            """
            )
            .param("jobInterval", mailInterval)
            .query(Case.class)
            .list();
    }
    /**
     * Inserts mail into mails table and returns mail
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
    
        public boolean mailHasOpenCase(String email) {
            return jdbc.sql("SELECT EXISTS(SELECT 1 FROM organizer WHERE email = ?)")
                .param(email)
                .query(boolean.class)
                    .single();
        }
        
        public Optional<Long> findCaseIdByMail(String mail) {
            return jdbc.sql(
                """
                SELECT c.id FROM cases c
                JOIN organizer o ON o.organizerid = c.organizer_id
                WHERE o.email = :mail
                """
                )
                .param("mail", mail)
                .query(Long.class)
                    .optional();
        }
    }
