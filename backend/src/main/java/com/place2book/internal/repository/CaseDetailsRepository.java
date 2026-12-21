package com.place2book.internal.repository;

import java.util.Optional;

import com.place2book.internal.model.CaseDetails;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Reads and saves the corrected details of a case
 */
@Repository
public class CaseDetailsRepository {
    private static final String COLUMNS = "case_id, correct_registration_number, correct_account_number, contact, email, phone";

    private final JdbcClient jdbc;

    CaseDetailsRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<CaseDetails> findByCaseId(long caseId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM case_details WHERE case_id = ?")
                .param(caseId)
                .query(CaseDetails.class)
                .optional();
    }

    /**
     * Saves the details, or updates them if the case already has some
     */
    public CaseDetails upsert(CaseDetails details) {
        return jdbc.sql("""
                INSERT INTO case_details (case_id, correct_registration_number, correct_account_number,
                                          contact, email, phone)
                VALUES (:caseId, :correctRegistrationNumber, :correctAccountNumber,
                        :contact, :email, :phone)
                ON CONFLICT (case_id) DO UPDATE SET
                    correct_registration_number = EXCLUDED.correct_registration_number,
                    correct_account_number = EXCLUDED.correct_account_number,
                    contact = EXCLUDED.contact,
                    email = EXCLUDED.email,
                    phone = EXCLUDED.phone
                """ + " RETURNING " + COLUMNS)
                .param("caseId", details.getCaseId())
                .param("correctRegistrationNumber", details.getCorrectRegistrationNumber())
                .param("correctAccountNumber", details.getCorrectAccountNumber())
                .param("contact", details.getContact())
                .param("email", details.getEmail())
                .param("phone", details.getPhone())
                .query(CaseDetails.class)
                .single();
    }
}
