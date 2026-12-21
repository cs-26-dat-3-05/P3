package com.place2book.internal.repository;

import com.place2book.internal.model.Organizer;
import com.place2book.internal.model.Transaction;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Saves bank statements, their transactions and the organizers they belong to
 */
@Repository
public class BankStatementRepository{

    private final JdbcClient jdbc;

    BankStatementRepository (JdbcClient jdbc){
        this.jdbc = jdbc;
    }

    /**
     * Creates an empty bank statement and returns its id
     */
    public long insertBankStatement(){
        return jdbc.sql("INSERT INTO bank_statement DEFAULT VALUES RETURNING id")
        .query(Long.class)
        .single();
    }
    
    public boolean organizerExists(String name, String email){
        return jdbc.sql("""
            SELECT EXISTS (SELECT 1 FROM organizers
                           WHERE (name = :name AND email = :email))
            """)
            .param("name", name)
            .param("email", email)
            .query(Boolean.class)
                .single();
    }

    /**
     * Checks if a transaction has already been imported
     */
    public boolean existsByUlid(String ulid){
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM transactions WHERE ulid = ?)")
            .param(ulid)
            .query(Boolean.class)
            .single();
    }
    
    public boolean organizerExistsById(String id) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM organizers WHERE id = ?)")
            .param(id)
            .query(Boolean.class)
            .single();
    }
    
    /**
     * Saves an organizer from Place2Book in our own database
     */
    public Organizer insert(Organizer o) {
        return jdbc.sql("""
            INSERT INTO organizers (id, name, email, contact, phone, registration_number, account_number)
                 VALUES (:id, :name, :email, :contact, :phone, :registration_number, :account_number)
                 RETURNING id, name, email, contact, phone, registration_number, account_number
            """)
            .param("id", o.getId())
            .param("name", o.getName())
            .param("email", o.getEmail())
            .param("contact", o.getContact())
            .param("phone", o.getPhone())
            .param("registration_number", o.getAccPrefix())
            .param("account_number", o.getAccMain())
            .query(Organizer.class)
                 .single();
    }
        
    /**
     * Saves a transaction and returns its id
     */
    public long insertTransaction(Transaction tx){
        return jdbc.sql("""
            INSERT INTO transactions (ulid, bank_statement_id, booking_date, amount, currency, remittance_text, created_at)
            VALUES (:ulid, :bankStatementId, :bookingDate, :amount, :currency, :remittanceText, now())
            RETURNING id
        """)
        .param("ulid", tx.getUlid())
        .param("bankStatementId", tx.getBankStatementId())
        .param("bookingDate", tx.getBookingDate())
        .param("amount", tx.getAmount())
        .param("currency", tx.getCurrency())
        .param("remittanceText", tx.getRemittanceText())
        .query(Long.class)
        .single();
        
    }
}
